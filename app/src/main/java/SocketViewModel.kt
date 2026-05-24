import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import okhttp3.*
import okio.ByteString

class SocketViewModel : ViewModel() {
    private val client = OkHttpClient()
    private var webSocket: WebSocket? = null

    // UI 会观察这个变量，实时显示控制台输出
    val logs = mutableStateOf("等待连接...\n")

    fun connect(url: String) {
        try {
            val request = Request.Builder().url(url).build()
            webSocket = client.newWebSocket(request, object : WebSocketListener() {
                override fun onOpen(webSocket: WebSocket, response: Response) {
                    logs.value += "✅ 已成功连接云端中继\n"
                }

                override fun onMessage(webSocket: WebSocket, text: String) {
                    // 收到笔记本回传的 Claude 输出
                    logs.value += "💻 > $text\n"
                }

                override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                    logs.value += "❌ 连接失败: ${t.message}\n"
                }
            })
        } catch (e: Exception) {
            logs.value += "❌ 无法初始化连接: ${e.message}\n"
        }
    }

    fun sendCommand(cmd: String) {
        if (webSocket?.send(cmd) == true) {
            logs.value += "📱 发送指令: $cmd\n"
        } else {
            logs.value += "⚠️ 发送失败，请检查连接\n"
        }
    }
}