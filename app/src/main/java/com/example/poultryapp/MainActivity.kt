package com.example.poultryapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.poultryapp.navigation.AppNavHost
import com.example.poultryapp.viewmodel.AppViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: AppViewModel = viewModel()
            val snackbarHostState = remember { SnackbarHostState() }
            val message by viewModel.message.collectAsState()

            LaunchedEffect(message) {
                message?.let { uiMsg ->
                    if (uiMsg.pdfFile != null) {
                        val result = snackbarHostState.showSnackbar(
                            message = uiMsg.text,
                            actionLabel = "OPEN",
                            duration = SnackbarDuration.Short
                        )
                        if (result == SnackbarResult.ActionPerformed) {
                            viewModel.openPdf(uiMsg.pdfFile)
                        }
                    } else {
                        snackbarHostState.showSnackbar(uiMsg.text)
                    }
                    viewModel.clearMessage()
                }
            }

            MaterialTheme {
                Scaffold(
                    snackbarHost = { SnackbarHost(snackbarHostState) }
                ) { innerPadding ->
                    AppNavHost(
                        modifier = Modifier.padding(innerPadding),
                        viewModel = viewModel,
                    )
                }
            }
        }
    }
}
