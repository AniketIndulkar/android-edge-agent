package dev.novanest.android_edge_agent

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dagger.hilt.android.AndroidEntryPoint
import dev.novanest.android_edge_agent.navigation.EdgeAgentNavGraph
import dev.novanest.android_edge_agent.ui.theme.AndroidedgeagentTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AndroidedgeagentTheme {
                EdgeAgentNavGraph()
            }
        }
    }
}
