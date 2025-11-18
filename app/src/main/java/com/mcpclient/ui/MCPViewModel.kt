package com.mcpclient.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mcpclient.models.*
import com.mcpclient.network.MCPClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class MCPUiState(
    val isConnected: Boolean = false,
    val isLoading: Boolean = false,
    val serverInfo: ServerInfo? = null,
    val tools: List<MCPTool> = emptyList(),
    val resources: List<MCPResource> = emptyList(),
    val executionResults: List<ToolExecutionResult> = emptyList(),
    val error: String? = null,
    val serverUrl: String = ""
)

class MCPViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(MCPUiState())
    val uiState: StateFlow<MCPUiState> = _uiState.asStateFlow()

    private var mcpClient: MCPClient? = null

    fun connectToServer(serverUrl: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null,
                serverUrl = serverUrl
            )

            try {
                mcpClient = MCPClient(serverUrl)
                val result = mcpClient?.initialize()

                result?.onSuccess { info ->
                    _uiState.value = _uiState.value.copy(
                        isConnected = true,
                        isLoading = false,
                        serverInfo = info,
                        error = null
                    )
                    loadTools()
                    loadResources()
                }?.onFailure { exception ->
                    _uiState.value = _uiState.value.copy(
                        isConnected = false,
                        isLoading = false,
                        error = "Connection failed: ${exception.message}"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isConnected = false,
                    isLoading = false,
                    error = "Connection error: ${e.message}"
                )
            }
        }
    }

    fun disconnect() {
        mcpClient?.disconnect()
        _uiState.value = MCPUiState()
        mcpClient = null
    }

    private fun loadTools() {
        viewModelScope.launch {
            mcpClient?.listTools()?.onSuccess { tools ->
                _uiState.value = _uiState.value.copy(tools = tools)
            }?.onFailure { exception ->
                _uiState.value = _uiState.value.copy(
                    error = "Failed to load tools: ${exception.message}"
                )
            }
        }
    }

    private fun loadResources() {
        viewModelScope.launch {
            mcpClient?.listResources()?.onSuccess { resources ->
                _uiState.value = _uiState.value.copy(resources = resources)
            }?.onFailure { exception ->
                // Resources are optional, don't show error
            }
        }
    }

    fun executeTool(toolName: String, arguments: Map<String, Any> = emptyMap()) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            mcpClient?.callTool(toolName, arguments)?.onSuccess { result ->
                val updatedResults = _uiState.value.executionResults + result
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    executionResults = updatedResults,
                    error = null
                )
            }?.onFailure { exception ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Tool execution failed: ${exception.message}"
                )
            }
        }
    }

    fun readResource(uri: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            mcpClient?.readResource(uri)?.onSuccess { resourceContent ->
                val content = when {
                    resourceContent.text != null -> {
                        ContentItem.TextContent(
                            id = System.currentTimeMillis().toString(),
                            text = resourceContent.text
                        )
                    }
                    resourceContent.blob != null -> {
                        ContentItem.ImageContent(
                            id = System.currentTimeMillis().toString(),
                            url = "data:${resourceContent.mimeType};base64,${resourceContent.blob}"
                        )
                    }
                    else -> {
                        ContentItem.TextContent(
                            id = System.currentTimeMillis().toString(),
                            text = "Empty resource"
                        )
                    }
                }

                val result = ToolExecutionResult(
                    toolName = "Resource: $uri",
                    content = listOf(content)
                )

                val updatedResults = _uiState.value.executionResults + result
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    executionResults = updatedResults
                )
            }?.onFailure { exception ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Resource read failed: ${exception.message}"
                )
            }
        }
    }

    fun clearResults() {
        _uiState.value = _uiState.value.copy(executionResults = emptyList())
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}
