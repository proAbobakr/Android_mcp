package com.mcpclient.examples.data.datasource.remote

import com.mcpclient.examples.data.entity.ToolEntity
import com.mcpclient.examples.data.entity.ToolExecutionEntity
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

/**
 * Remote data source for Tool operations.
 * Handles all network communication with MCP server.
 */
class ToolRemoteDataSource(
    private val serverUrl: String,
    private val httpClient: OkHttpClient = createDefaultClient(),
    private val gson: Gson = Gson()
) {
    companion object {
        private val JSON_MEDIA_TYPE = "application/json".toMediaType()

        private fun createDefaultClient(): OkHttpClient {
            return OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build()
        }
    }

    private var requestId = 0

    /**
     * Fetch all available tools from MCP server
     */
    suspend fun fetchTools(): Result<List<ToolEntity>> = withContext(Dispatchers.IO) {
        try {
            val request = createJsonRpcRequest("tools/list", emptyMap<String, Any>())
            val response = executeRequest(request)

            response.fold(
                onSuccess = { json ->
                    val tools = parseToolsFromResponse(json)
                    Result.success(tools)
                },
                onFailure = { Result.failure(it) }
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Execute a tool on the MCP server
     */
    suspend fun executeTool(
        toolName: String,
        arguments: Map<String, Any>
    ): Result<ToolExecutionEntity> = withContext(Dispatchers.IO) {
        try {
            val params = mapOf(
                "name" to toolName,
                "arguments" to arguments
            )
            val request = createJsonRpcRequest("tools/call", params)
            val response = executeRequest(request)

            response.fold(
                onSuccess = { json ->
                    val execution = parseExecutionFromResponse(json, toolName)
                    Result.success(execution)
                },
                onFailure = { Result.failure(it) }
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun createJsonRpcRequest(method: String, params: Map<String, Any>): String {
        val request = mapOf(
            "jsonrpc" to "2.0",
            "id" to ++requestId,
            "method" to method,
            "params" to params
        )
        return gson.toJson(request)
    }

    private fun executeRequest(jsonBody: String): Result<Map<String, Any>> {
        val request = Request.Builder()
            .url(serverUrl)
            .post(jsonBody.toRequestBody(JSON_MEDIA_TYPE))
            .build()

        return try {
            val response = httpClient.newCall(request).execute()

            if (!response.isSuccessful) {
                return Result.failure(Exception("HTTP Error: ${response.code}"))
            }

            val body = response.body?.string() ?: return Result.failure(Exception("Empty response"))

            @Suppress("UNCHECKED_CAST")
            val json = gson.fromJson(body, Map::class.java) as Map<String, Any>

            // Check for JSON-RPC error
            if (json.containsKey("error")) {
                val error = json["error"] as? Map<*, *>
                val message = error?.get("message")?.toString() ?: "Unknown error"
                return Result.failure(Exception(message))
            }

            Result.success(json)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun parseToolsFromResponse(json: Map<String, Any>): List<ToolEntity> {
        val result = json["result"] as? Map<String, Any> ?: return emptyList()
        val tools = result["tools"] as? List<Map<String, Any>> ?: return emptyList()

        return tools.map { toolMap ->
            ToolEntity(
                name = toolMap["name"]?.toString() ?: "",
                description = toolMap["description"]?.toString(),
                inputSchema = toolMap["inputSchema"] as? Map<String, Any>
            )
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun parseExecutionFromResponse(
        json: Map<String, Any>,
        toolName: String
    ): ToolExecutionEntity {
        val result = json["result"] as? Map<String, Any>
        val content = result?.get("content") as? List<Map<String, Any>> ?: emptyList()
        val isError = result?.get("isError") as? Boolean ?: false

        return ToolExecutionEntity(
            toolName = toolName,
            content = content,
            isError = isError,
            timestamp = System.currentTimeMillis()
        )
    }
}
