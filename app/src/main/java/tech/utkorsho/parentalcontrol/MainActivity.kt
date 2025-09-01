package tech.utkorsho.parentalcontrol

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.launch
import tech.utkorsho.parentalcontrol.grpc.ControlClient
import tech.utkorsho.parentalcontrol.ui.screens.HomeScreen

class MainActivity : ComponentActivity() {
    private val client by lazy { ControlClient("10.0.2.2", 9090) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HomeScreen()
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                client.subscribe(childId = "child123")
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        client.shutdown()
    }
}
