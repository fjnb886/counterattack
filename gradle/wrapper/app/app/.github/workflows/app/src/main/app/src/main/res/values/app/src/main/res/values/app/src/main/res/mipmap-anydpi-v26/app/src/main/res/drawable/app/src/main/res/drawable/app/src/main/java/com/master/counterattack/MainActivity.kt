package com.master.counterattack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import com.master.counterattack.ui.DeniedScreen
import com.master.counterattack.ui.ThemeScreen

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var rootState by remember { mutableStateOf(RootState.Checking) }

            LaunchedEffect(Unit) {
                rootState = if (RootChecker.hasRoot()) RootState.Granted else RootState.Denied
            }

            when (rootState) {
                RootState.Checking -> Unit
                RootState.Granted -> ThemeScreen()
                RootState.Denied -> DeniedScreen(onExit = { finish() })
            }
        }
    }
}

enum class RootState { Checking, Granted, Denied }
