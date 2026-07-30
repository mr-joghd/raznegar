package com.joghdstudio.raznegar.pquvwy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.joghdstudio.raznegar.pquvwy.ui.screens.MainVaultLayout
import com.joghdstudio.raznegar.pquvwy.ui.theme.MyApplicationTheme
import com.joghdstudio.raznegar.pquvwy.viewmodel.RazNegarViewModel

class MainActivity : ComponentActivity() {
  private val viewModel: RazNegarViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    viewModel.initPreferences(applicationContext)
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        MainVaultLayout(viewModel = viewModel)
      }
    }
  }
}
