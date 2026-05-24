package com.example.ai_remote_controller // 请确保这行与你创建项目时填写的包名一致

import SocketViewModel
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai_remote_controller.ui.theme.AIRemoteControllerTheme // 替换为你的项目主题名

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AIRemoteControllerTheme {
                // A surface container using the 'background' color from the theme
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    RemoteConsole()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class) // 针对部分 Material3 组件可能需要的注解
@Composable
fun RemoteConsole(viewModel: SocketViewModel = viewModel()) {
    var commandText by remember { mutableStateOf("") }
    val logs by viewModel.logs // 配合 ViewModel 中的 mutableStateOf
    val scrollState = rememberScrollState()

    // 自动滚动到日志底部
    LaunchedEffect(logs) {
        scrollState.animateScrollTo(scrollState.maxValue)
    }

    Column(
        modifier = Modifier
            .padding(16.dp)
            .fillMaxSize()
    ) {
        Text(
            text = "AI 远程控制终端",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // 1. 状态与日志显示区
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(Color(0xFF1E1E1E)) // 深色背景模拟终端
                .verticalScroll(scrollState)
        ) {
            Text(
                text = logs,
                color = Color(0xFF00FF00), // 经典终端绿
                modifier = Modifier.padding(8.dp),
                style = MaterialTheme.typography.bodySmall
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 2. 指令输入区
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            TextField(
                value = commandText,
                onValueChange = { commandText = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("输入指令...") },
                singleLine = true
            )
            Button(
                onClick = {
                    if (commandText.isNotBlank()) {
                        viewModel.sendCommand(commandText)
                        commandText = ""
                    }
                },
                modifier = Modifier.padding(start = 8.dp)
            ) {
                Text("执行")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 3. 连接控制区
        Button(
            onClick = {
                // 注意：请替换为你的腾讯云实际公网 IP
                viewModel.connect("ws://1.12.207.25:8000/ws/app")
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
        ) {
            Text("连接到中继服务器")
        }
    }
}