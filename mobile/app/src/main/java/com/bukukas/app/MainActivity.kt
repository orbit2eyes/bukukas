package com.bukukas.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.bukukas.app.data.DbHelper
import com.bukukas.app.data.Transaction
import com.bukukas.app.ui.screens.ReportsScreen
import com.bukukas.app.ui.screens.TransactionsScreen
import com.bukukas.app.ui.screens.ScanResult
import com.bukukas.app.ui.screens.CameraReceiptScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val db = DbHelper(this)

        setContent {
            MaterialTheme {
                var tab by remember { mutableStateOf(0) }
                var showCamera by remember { mutableStateOf(false) }
                var onScanResult by remember { mutableStateOf<((ScanResult) -> Unit)?>(null) }

                Box(modifier = Modifier.fillMaxSize()) {
                    Scaffold(
                        bottomBar = {
                            NavigationBar {
                                NavigationBarItem(
                                    selected = tab == 0,
                                    onClick = { tab = 0 },
                                    icon = { Text("T") },
                                    label = { Text("Transactions") }
                                )
                                NavigationBarItem(
                                    selected = tab == 1,
                                    onClick = { tab = 1 },
                                    icon = { Text("R") },
                                    label = { Text("Reports") }
                                )
                            }
                        }
                    ) {
                        when (tab) {
                            0 -> TransactionsScreen(db, onScan = { callback ->
                                onScanResult = callback
                                showCamera = true
                            })
                            1 -> ReportsScreen(db)
                        }
                    }

                    // Camera overlay — covers full screen including bottom bar
                    if (showCamera) {
                        CameraReceiptScreen(
                            onResult = { result ->
                                showCamera = false
                                onScanResult?.invoke(result)
                                onScanResult = null
                            },
                            onCancel = {
                                showCamera = false
                                onScanResult = null
                            }
                        )
                    }
                }
            }
        }
    }
}