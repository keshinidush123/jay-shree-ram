package com.example

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.LockCraftScreen
import com.example.ui.LockCraftViewModel
import com.example.ui.theme.LockCraftTheme

class MainActivity : ComponentActivity() {
  private var pendingEdgeAction by mutableStateOf<String?>(null)

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    pendingEdgeAction = intent?.getStringExtra(EXTRA_EDGE_ACTION)

    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
    )
    setContent {
      LockCraftTheme {
        val lockCraftViewModel: LockCraftViewModel = viewModel()
        LockCraftScreen(
          viewModel = lockCraftViewModel,
          pendingEdgeAction = pendingEdgeAction,
          onEdgeActionHandled = { pendingEdgeAction = null },
        )
      }
    }
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    setIntent(intent)
    val action = intent.getStringExtra(EXTRA_EDGE_ACTION)
    if (!action.isNullOrBlank()) {
      pendingEdgeAction = action
    }
  }

  companion object {
    const val EXTRA_EDGE_ACTION = "com.example.EXTRA_EDGE_ACTION"
    const val EDGE_ACTION_SMART_SELECT = "smart_select"
    const val EDGE_ACTION_OCR_PICK = "ocr_pick"
    const val EDGE_ACTION_EDGE_STUDIO = "edge_studio"
  }
}
