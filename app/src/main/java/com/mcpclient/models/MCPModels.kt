package com.mcpclient.models

import com.google.gson.annotations.SerializedName

// MCP Protocol Models
data class MCPRequest(
    val jsonrpc: String = "2.0",
    val method: String,
    val params: Map<String, Any>? = null,
    val id: String = System.currentTimeMillis().toString()
)

data class MCPResponse(
    val jsonrpc: String,
    val result: Map<String, Any>? = null,
    val error: MCPError? = null,
    val id: String
)

data class MCPError(
    val code: Int,
    val message: String,
    val data: Any? = null
)

data class MCPTool(
    val name: String,
    val description: String?,
    val inputSchema: Map<String, Any>?
)

data class MCPResource(
    val uri: String,
    val name: String,
    val description: String?,
    val mimeType: String?
)

data class MCPPrompt(
    val name: String,
    val description: String?,
    val arguments: List<MCPArgument>?
)

data class MCPArgument(
    val name: String,
    val description: String?,
    val required: Boolean = false
)

// Server Info
data class ServerInfo(
    val name: String,
    val version: String,
    val protocolVersion: String = "2024-11-05",
    val capabilities: ServerCapabilities? = null
)

data class ServerCapabilities(
    val tools: ToolsCapability? = null,
    val resources: ResourcesCapability? = null,
    val prompts: PromptsCapability? = null
)

data class ToolsCapability(
    val listChanged: Boolean? = false
)

data class ResourcesCapability(
    val subscribe: Boolean? = false,
    val listChanged: Boolean? = false
)

data class PromptsCapability(
    val listChanged: Boolean? = false
)

// Initialize Request/Response
data class InitializeRequest(
    val protocolVersion: String = "2024-11-05",
    val capabilities: ClientCapabilities,
    val clientInfo: ClientInfo
)

data class ClientCapabilities(
    val experimental: Map<String, Any>? = null,
    val sampling: Map<String, Any>? = null
)

data class ClientInfo(
    val name: String = "Android MCP Client",
    val version: String = "1.0.0"
)

data class InitializeResult(
    val protocolVersion: String,
    val capabilities: ServerCapabilities,
    val serverInfo: ServerInfo
)
