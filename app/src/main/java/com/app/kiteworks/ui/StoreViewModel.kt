package com.app.kiteworks.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.app.kiteworks.AppContainer
import com.app.kiteworks.data.AppEntry
import com.app.kiteworks.data.AppStatus
import com.app.kiteworks.data.appStatus
import com.app.kiteworks.install.InstallState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AppUi(
    val app: AppEntry,
    val installedVersionCode: Long?,
    val installedVersionName: String?,
    val status: AppStatus,
    val install: InstallState?,
)

data class StoreUi(
    val loading: Boolean = true,
    val refreshing: Boolean = false,
    val error: String? = null,
    val apps: List<AppUi> = emptyList(),
) {
    val updates: List<AppUi> get() = apps.filter { it.status == AppStatus.UPDATE }

    fun app(id: String): AppUi? = apps.firstOrNull { it.app.id == id }
}

class StoreViewModel(private val container: AppContainer) : ViewModel() {
    private val catalog = container.catalog
    private val installed = container.installed
    private val installer = container.installer

    private data class Base(
        val loading: Boolean,
        val refreshing: Boolean,
        val error: String?,
        val apps: List<AppUi>,
    )

    private val base = combine(
        catalog.apps,
        catalog.refreshing,
        catalog.error,
        installed.revision,
    ) { apps, refreshing, error, _ ->
        Base(
            loading = apps == null && error == null,
            refreshing = refreshing,
            error = error,
            apps = apps.orEmpty().map { app ->
                val code = installed.versionCode(app.packageId)
                AppUi(app, code, installed.versionName(app.packageId), appStatus(code, app.versionCode), null)
            },
        )
    }

    val ui: StateFlow<StoreUi> = combine(base, installer.states) { b, states ->
        StoreUi(
            loading = b.loading,
            refreshing = b.refreshing,
            error = b.error,
            apps = b.apps.map { it.copy(install = states[it.app.id]) },
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StoreUi())

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch { catalog.refresh() }
    }

    fun refreshInstalled() = installed.refresh()

    fun install(app: AppEntry) = installer.install(app)

    fun updateAll() = installer.installAll(ui.value.updates.map { it.app })

    fun open(app: AppEntry) {
        installed.open(app.packageId)
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer { StoreViewModel(container) }
        }
    }
}
