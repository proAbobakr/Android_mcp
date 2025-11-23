package com.mcpclient.examples.data.repository

import com.mcpclient.examples.domain.model.Tool
import com.mcpclient.examples.domain.model.ToolResult
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for Tool operations.
 * Defined in domain layer, implemented in data layer.
 */
interface ToolRepository {

    /**
     * Get all available tools from the server
     */
    suspend fun getTools(): Result<List<Tool>>

    /**
     * Get a specific tool by name
     */
    suspend fun getToolByName(name: String): Result<Tool?>

    /**
     * Execute a tool with given arguments
     */
    suspend fun executeTool(toolName: String, arguments: Map<String, Any>): Result<ToolResult>

    /**
     * Observe tools as a Flow (for real-time updates)
     */
    fun observeTools(): Flow<List<Tool>>

    /**
     * Get cached tools (offline support)
     */
    suspend fun getCachedTools(): List<Tool>

    /**
     * Refresh tools from server and update cache
     */
    suspend fun refreshTools(): Result<Unit>
}
