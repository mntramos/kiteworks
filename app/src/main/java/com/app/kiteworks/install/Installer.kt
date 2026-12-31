package com.app.kiteworks.install

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.os.SystemClock
import com.app.kiteworks.data.AppEntry
import com.app.kiteworks.data.InstalledApps
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.security.MessageDigest
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

sealed interface InstallState {
    data class Downloading(val bytes: Long, val total: Long) : InstallState
    data object Verifying : InstallState
    data object AwaitingConfirmation : InstallState
    data class Failed(val message: String) : InstallState
}

sealed interface Outcome {
    data object Success : Outcome
    data object Cancelled : Outcome
    data class Failed(val message: String) : Outcome
}

// One download at a time, in order. The system confirmation dialog blocks the queue until it closes.
class Installer(
    private val context: Context,
    private val client: OkHttpClient,
    private val installed: InstalledApps,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val _states = MutableStateFlow<Map<String, InstallState>>(emptyMap())
    val states: StateFlow<Map<String, InstallState>> = _states.asStateFlow()

    private val lock = Any()
    private val queue = ArrayDeque<AppEntry>()
    private var worker: Job? = null
    private val pending = ConcurrentHashMap<String, CompletableDeferred<Outcome>>()

    fun canInstall(): Boolean = context.packageManager.canRequestPackageInstalls()

    fun install(app: AppEntry) = enqueue(listOf(app))

    fun installAll(apps: List<AppEntry>) = enqueue(apps)

    private fun enqueue(apps: List<AppEntry>) {
        if (apps.isEmpty()) return
        synchronized(lock) {
            queue.addAll(apps)
            if (worker == null) worker = scope.launch { drain() }
        }
    }

    private suspend fun drain() {
        while (true) {
            val next = synchronized(lock) { queue.removeFirstOrNull() ?: run { worker = null; return } }
            if (installOne(next) is Outcome.Cancelled) {
                synchronized(lock) { queue.clear() }
            }
        }
    }

    private suspend fun installOne(app: AppEntry): Outcome {
        if (!canInstall()) {
            setState(app.id, InstallState.Failed("Allow installs from Kiteworks in Settings, then try again."))
            return Outcome.Failed("no permission")
        }
        val apk = File(context.cacheDir, "apks/${app.id}-${app.versionName}.apk")
        val part = File(apk.path + ".part")
        return try {
            apk.parentFile?.mkdirs()
            download(app, part)
            setState(app.id, InstallState.Verifying)
            verify(app, part)
            if (!part.renameTo(apk)) throw IOException("Couldn't save the downloaded APK")
            commit(app, apk)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val message = e.message ?: "Install failed"
            setState(app.id, InstallState.Failed(message))
            Outcome.Failed(message)
        } finally {
            part.delete()
        }
    }

    private fun download(app: AppEntry, dest: File) {
        setState(app.id, InstallState.Downloading(0, app.sizeBytes))
        client.newCall(Request.Builder().url(app.apkUrl).build()).execute().use { response ->
            if (!response.isSuccessful) throw IOException("Download failed (HTTP ${response.code})")
            val body = response.body ?: throw IOException("Download returned nothing")
            val total = body.contentLength().takeIf { it > 0 } ?: app.sizeBytes
            body.byteStream().use { input ->
                FileOutputStream(dest).use { out ->
                    val buffer = ByteArray(64 * 1024)
                    var done = 0L
                    var lastTick = 0L
                    while (true) {
                        val read = input.read(buffer)
                        if (read < 0) break
                        out.write(buffer, 0, read)
                        done += read
                        val now = SystemClock.elapsedRealtime()
                        if (now - lastTick >= 100) {
                            lastTick = now
                            setState(app.id, InstallState.Downloading(done, total))
                        }
                    }
                    setState(app.id, InstallState.Downloading(done, total))
                }
            }
        }
    }

    private fun verify(app: AppEntry, file: File) {
        val digest = MessageDigest.getInstance("SHA-256")
        FileInputStream(file).use { input ->
            val buffer = ByteArray(64 * 1024)
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                digest.update(buffer, 0, read)
            }
        }
        val actual = digest.digest().joinToString("") { String.format(Locale.ROOT, "%02x", it) }
        if (!actual.equals(app.sha256, ignoreCase = true)) {
            throw IOException("Checksum mismatch — the download was corrupted or replaced.")
        }
    }

    private suspend fun commit(app: AppEntry, apk: File): Outcome {
        val installer = context.packageManager.packageInstaller
        val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL).apply {
            setSize(apk.length())
        }
        val sessionId = installer.createSession(params)
        var committed = false
        try {
            installer.openSession(sessionId).use { session ->
                FileInputStream(apk).use { input ->
                    session.openWrite("base.apk", 0, apk.length()).use { out ->
                        input.copyTo(out, 64 * 1024)
                        session.fsync(out)
                    }
                }
                val result = CompletableDeferred<Outcome>()
                pending[app.id] = result
                val intent = Intent(context, InstallResultReceiver::class.java)
                    .setAction(InstallResultReceiver.ACTION_RESULT)
                    .putExtra(InstallResultReceiver.EXTRA_APP_ID, app.id)
                    .putExtra(InstallResultReceiver.EXTRA_SESSION_ID, sessionId)
                val callback = PendingIntent.getBroadcast(
                    context,
                    sessionId,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE,
                )
                setState(app.id, InstallState.AwaitingConfirmation)
                session.commit(callback.intentSender)
                committed = true
                return result.await()
            }
        } finally {
            if (!committed) {
                pending.remove(app.id)
                runCatching { installer.abandonSession(sessionId) }
            }
        }
    }

    fun onPendingUserAction(appId: String) {
        setState(appId, InstallState.AwaitingConfirmation)
    }

    fun onResult(appId: String, sessionId: Int, outcome: Outcome) {
        if (outcome !is Outcome.Success) {
            runCatching { context.packageManager.packageInstaller.abandonSession(sessionId) }
        }
        when (outcome) {
            Outcome.Success -> {
                setState(appId, null)
                installed.refresh()
            }
            Outcome.Cancelled -> setState(appId, null)
            is Outcome.Failed -> setState(appId, InstallState.Failed(outcome.message))
        }
        pending.remove(appId)?.complete(outcome)
    }

    private fun setState(appId: String, state: InstallState?) = _states.update { current ->
        if (state == null) current - appId else current + (appId to state)
    }
}
