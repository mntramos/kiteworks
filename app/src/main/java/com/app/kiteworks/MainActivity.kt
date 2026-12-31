package com.app.kiteworks

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.app.kiteworks.ui.KiteworksRoot
import com.app.kiteworks.ui.StoreViewModel
import com.app.kiteworks.ui.theme.KiteworksTheme
import kotlinx.coroutines.flow.MutableStateFlow

class MainActivity : ComponentActivity() {
    private val viewModel: StoreViewModel by viewModels {
        StoreViewModel.factory((application as KiteworksApp).container)
    }
    private val tabRequest = MutableStateFlow<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (savedInstanceState == null) tabRequest.value = intent?.getStringExtra(EXTRA_TAB)
        setContent {
            KiteworksTheme {
                val requestedTab by tabRequest.collectAsStateWithLifecycle()
                KiteworksRoot(
                    vm = viewModel,
                    requestedTab = requestedTab,
                    onTabRequestHandled = { tabRequest.value = null },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        tabRequest.value = intent.getStringExtra(EXTRA_TAB)
    }

    companion object {
        const val EXTRA_TAB = "tab"
        const val TAB_UPDATES = "updates"
    }
}
