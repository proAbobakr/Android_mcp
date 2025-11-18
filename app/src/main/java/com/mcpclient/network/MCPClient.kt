package com.mcpclient.network

import android.util.Log
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.mcpclient.models.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.util.concurrent.TimeUnit

class MCPClient(private val serverUrl: String) {
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .addInterceptor(HttpLoggingInterceptor { message ->
            Log.d(TAG, message)
        }.apply {
            level = HttpLoggingInterceptor.Level.BODY
        })
        .build()

    private val gson = Gson()
    private var webSocket: WebSocket? = null
    private var isInitialized = false
    private var serverInfo: ServerInfo? = null

    companion object {
        private const val TAG = "MCPClient"
        private val JSON_MEDIA_TYPE = "application/json".toMediaType()
    }

    suspend fun initialize(): Result<ServerInfo> = withContext(Dispatchers.IO) {
        try {
            val initRequest = MCPRequest(
                method = "initialize",
                params = mapOf(
                    "protocolVersion" to "2024-11-05",
                    "capabilities" to mapOf<String, Any>(),
                    "clientInfo" to mapOf(
                        "name" to "Android MCP Client",
                        "version" to "1.0.0"
                    )
                )
            )

            val response = sendRequest(initRequest)

            if (response.error != null) {
                return@withContext Result.failure(Exception(response.error.message))
            }

            val result = response.result ?: return@withContext Result.failure(
                Exception("No result in initialize response")
            )

            serverInfo = parseServerInfo(result)
            isInitialized = true

            // Send initialized notification
            sendNotification("notifications/initialized")

            Result.success(serverInfo!!)
        } catch (e: Exception) {
            Log.e(TAG, "Initialize failed", e)
            Result.failure(e)
        }
    }

    suspend fun listTools(): Result<List<MCPTool>> = withContext(Dispatchers.IO) {
        if (!isInitialized) {
            return@withContext Result.failure(Exception("Client not initialized"))
        }

        try {
            val request = MCPRequest(method = "tools/list")
            val response = sendRequest(request)

            if (response.error != null) {
                return@withContext Result.failure(Exception(response.error.message))
            }

            val tools = parseTools(response.result)
            Result.success(tools)
        } catch (e: Exception) {
            Log.e(TAG, "List tools failed", e)
            Result.failure(e)
        }
    }

    suspend fun callTool(toolName: String, arguments: Map<String, Any> = emptyMap()): Result<ToolExecutionResult> =
        withContext(Dispatchers.IO) {
            if (!isInitialized) {
                return@withContext Result.failure(Exception("Client not initialized"))
            }

            try {
                val request = MCPRequest(
                    method = "tools/call",
                    params = mapOf(
                        "name" to toolName,
                        "arguments" to arguments
                    )
                )

                val response = sendRequest(request)

                if (response.error != null) {
                    val errorContent = ContentItem.ErrorContent(
                        id = System.currentTimeMillis().toString(),
                        message = response.error.message,
                        details = response.error.data?.toString()
                    )
                    return@withContext Result.success(
                        ToolExecutionResult(
                            toolName = toolName,
                            content = listOf(errorContent),
                            isError = true
                        )
                    )
                }

                val content = parseToolResult(response.result)
                Result.success(
                    ToolExecutionResult(
                        toolName = toolName,
                        content = content
                    )
                )
            } catch (e: Exception) {
                Log.e(TAG, "Call tool failed", e)
                val errorContent = ContentItem.ErrorContent(
                    id = System.currentTimeMillis().toString(),
                    message = "Tool execution failed: ${e.message}",
                    details = e.stackTraceToString()
                )
                Result.success(
                    ToolExecutionResult(
                        toolName = toolName,
                        content = listOf(errorContent),
                        isError = true
                    )
                )
            }
        }

    suspend fun listResources(): Result<List<MCPResource>> = withContext(Dispatchers.IO) {
        if (!isInitialized) {
            return@withContext Result.failure(Exception("Client not initialized"))
        }

        try {
            val request = MCPRequest(method = "resources/list")
            val response = sendRequest(request)

            if (response.error != null) {
                return@withContext Result.failure(Exception(response.error.message))
            }

            val resources = parseResources(response.result)
            Result.success(resources)
        } catch (e: Exception) {
            Log.e(TAG, "List resources failed", e)
            Result.failure(e)
        }
    }

    suspend fun readResource(uri: String): Result<ResourceContent> = withContext(Dispatchers.IO) {
        if (!isInitialized) {
            return@withContext Result.failure(Exception("Client not initialized"))
        }

        try {
            val request = MCPRequest(
                method = "resources/read",
                params = mapOf("uri" to uri)
            )
            val response = sendRequest(request)

            if (response.error != null) {
                return@withContext Result.failure(Exception(response.error.message))
            }

            val resourceContent = parseResourceContent(response.result)
            Result.success(resourceContent)
        } catch (e: Exception) {
            Log.e(TAG, "Read resource failed", e)
            Result.failure(e)
        }
    }

    private suspend fun sendRequest(request: MCPRequest): MCPResponse = withContext(Dispatchers.IO) {
        val json = gson.toJson(request)
        val body = json.toRequestBody(JSON_MEDIA_TYPE)

        val httpRequest = Request.Builder()
            .url(serverUrl)
            .post(body)
            .build()

        val response = client.newCall(httpRequest).execute()
        val responseBody = response.body?.string() ?: throw IOException("Empty response")

        if (!response.isSuccessful) {
            throw IOException("HTTP ${response.code}: $responseBody")
        }

        gson.fromJson(responseBody, MCPResponse::class.java)
    }

    private suspend fun sendNotification(method: String) = withContext(Dispatchers.IO) {
        try {
            val notification = mapOf(
                "jsonrpc" to "2.0",
                "method" to method
            )
            val json = gson.toJson(notification)
            val body = json.toRequestBody(JSON_MEDIA_TYPE)

            val request = Request.Builder()
                .url(serverUrl)
                .post(body)
                .build()

            client.newCall(request).execute().use { response ->
                Log.d(TAG, "Notification sent: $method, response: ${response.code}")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to send notification", e)
        }
    }

    private fun parseServerInfo(result: Map<String, Any>?): ServerInfo {
        val serverInfoMap = result?.get("serverInfo") as? Map<*, *>
        return ServerInfo(
            name = serverInfoMap?.get("name") as? String ?: "Unknown",
            version = serverInfoMap?.get("version") as? String ?: "0.0.0",
            protocolVersion = result?.get("protocolVersion") as? String ?: "2024-11-05"
        )
    }

    private fun parseTools(result: Map<String, Any>?): List<MCPTool> {
        val toolsList = result?.get("tools") as? List<*> ?: return emptyList()
        return toolsList.mapNotNull { toolData ->
            val toolMap = toolData as? Map<*, *> ?: return@mapNotNull null
            MCPTool(
                name = toolMap["name"] as? String ?: return@mapNotNull null,
                description = toolMap["description"] as? String,
                inputSchema = toolMap["inputSchema"] as? Map<String, Any>
            )
        }
    }

    private fun parseResources(result: Map<String, Any>?): List<MCPResource> {
        val resourcesList = result?.get("resources") as? List<*> ?: return emptyList()
        return resourcesList.mapNotNull { resourceData ->
            val resourceMap = resourceData as? Map<*, *> ?: return@mapNotNull null
            MCPResource(
                uri = resourceMap["uri"] as? String ?: return@mapNotNull null,
                name = resourceMap["name"] as? String ?: "",
                description = resourceMap["description"] as? String,
                mimeType = resourceMap["mimeType"] as? String
            )
        }
    }

    private fun parseResourceContent(result: Map<String, Any>?): ResourceContent {
        val contentsList = result?.get("contents") as? List<*>
        val firstContent = contentsList?.firstOrNull() as? Map<*, *>

        return ResourceContent(
            uri = firstContent?.get("uri") as? String ?: "",
            mimeType = firstContent?.get("mimeType") as? String,
            text = firstContent?.get("text") as? String,
            blob = firstContent?.get("blob") as? String
        )
    }

    private fun parseToolResult(result: Map<String, Any>?): List<ContentItem> {
        val contentList = result?.get("content") as? List<*> ?: return emptyList()
        return contentList.mapNotNull { contentData ->
            parseContentItem(contentData as? Map<*, *>)
        }
    }

    private fun parseContentItem(contentMap: Map<*, *>?): ContentItem? {
        if (contentMap == null) return null

        val type = contentMap["type"] as? String ?: "text"
        val id = System.currentTimeMillis().toString()

        return when (type) {
            "text" -> {
                val text = contentMap["text"] as? String ?: return null
                ContentItem.TextContent(id = id, text = text)
            }
            "image" -> {
                val data = contentMap["data"] as? String
                val url = contentMap["url"] as? String
                val imageUrl = url ?: "data:image/png;base64,$data"
                ContentItem.ImageContent(
                    id = id,
                    url = imageUrl,
                    caption = contentMap["caption"] as? String
                )
            }
            "resource" -> {
                val resource = contentMap["resource"] as? Map<*, *>
                val text = resource?.get("text") as? String ?: contentMap["text"] as? String
                text?.let {
                    ContentItem.TextContent(id = id, text = it)
                }
            }
            else -> {
                // Default to text
                val text = contentMap.toString()
                ContentItem.TextContent(id = id, text = text)
            }
        }
    }

    fun disconnect() {
        webSocket?.close(1000, "Client disconnected")
        webSocket = null
        isInitialized = false
    }
}

class HttpLoggingInterceptor(private val logger: (String) -> Unit) : Interceptor {
    enum class Level {
        NONE, BASIC, HEADERS, BODY
    }

    var level = Level.NONE

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()

        if (level == Level.NONE) {
            return chain.proceed(request)
        }

        logger("→ ${request.method} ${request.url}")

        if (level == Level.BODY) {
            request.body?.let { body ->
                val buffer = okio.Buffer()
                body.writeTo(buffer)
                logger("→ Body: ${buffer.readUtf8()}")
            }
        }

        val response = chain.proceed(request)

        logger("← ${response.code} ${response.message}")

        if (level == Level.BODY) {
            val source = response.body?.source()
            source?.request(Long.MAX_VALUE)
            val buffer = source?.buffer
            buffer?.let {
                logger("← Body: ${it.clone().readUtf8()}")
            }
        }

        return response
    }
}
