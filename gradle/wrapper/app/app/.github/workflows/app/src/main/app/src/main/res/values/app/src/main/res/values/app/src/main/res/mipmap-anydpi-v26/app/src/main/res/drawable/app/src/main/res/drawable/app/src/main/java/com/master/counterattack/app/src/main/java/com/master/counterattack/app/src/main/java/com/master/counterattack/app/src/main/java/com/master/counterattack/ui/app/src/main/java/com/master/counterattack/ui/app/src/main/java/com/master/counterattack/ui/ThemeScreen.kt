package com.master.counterattack.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.Alignment.Companion.TopStart
import com.master.counterattack.ModuleInstaller

@Composable
fun ThemeScreen() {
    val context = LocalContext.current
    var installing by remember { mutableStateOf(false) }
    var dialogMsg by remember { mutableStateOf<String?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        GridBackground()

        Text(
            text = "反击一键隐藏",
            color = Color(0xFFE8E8E8),
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            style = TextStyle(
                shadow = Shadow(
                    color = Color(0xCCFFFFFF),
                    offset = Offset.Zero,
                    blurRadius = 24f
                )
            ),
            modifier = Modifier
                .align(TopStart)
                .padding(start = 24.dp, top = 48.dp)
        )

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Button(
                onClick = {
                    if (!installing) {
                        installing = true
                        Thread {
                            val result = ModuleInstaller.installAll(context)
                            dialogMsg = when (result) {
                                is ModuleInstaller.Result.Success -> "安装成功，请手动重启"
                                is ModuleInstaller.Result.Failed -> "安装失败：${result.reason}"
                                ModuleInstaller.Result.NoModule -> "assets 里没有找到模块 zip"
                            }
                            installing = false
                        }.start()
                    }
                },
                enabled = !installing,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2A2A2A))
            ) {
                Text(
                    text = if (installing) "正在安装…" else "一键安装全部模块",
                    color = Color(0xFFE8E8E8),
                    fontSize = 18.sp
                )
            }
        }

        dialogMsg?.let { msg ->
            androidx.compose.material3.AlertDialog(
                onDismissRequest = { dialogMsg = null },
                confirmButton = {
                    Button(
                        onClick = { dialogMsg = null },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2A2A2A))
                    ) { Text("确定", color = Color(0xFFE8E8E8)) }
                },
                title = { Text("提示", color = Color(0xFFE8E8E8)) },
                text = { Text(msg, color = Color(0xFFE8E8E8)) },
                containerColor = Color(0xFF1A1A1A)
            )
        }
    }
}
