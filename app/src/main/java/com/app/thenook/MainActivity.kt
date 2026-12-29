package com.app.thenook

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.app.thenook.ui.NookApp
import com.app.thenook.ui.StoreViewModel
import com.app.thenook.ui.theme.NookTheme
import kotlinx.coroutines.flow.MutableStateFlow

class MainActivity : ComponentActivity() {
    private val viewModel: StoreViewModel by viewModels {
        StoreViewModel.factory((application as TheNookApp).container)
    }
    private val tabRequest = MutableStateFlow<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (savedInstanceState == null) tabRequest.value = intent?.getStringExtra(EXTRA_TAB)
        setContent {
            NookTheme {
                val requestedTab by tabRequest.collectAsStateWithLifecycle()
                NookApp(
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
