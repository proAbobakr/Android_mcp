package com.mcpclient.examples.domain.usecase

import com.mcpclient.examples.data.repository.ToolRepository
import com.mcpclient.examples.domain.model.Tool
import kotlinx.coroutines.flow.Flow

/**
 * Use Case for getting available tools.
 *
 * Use Cases (also called Interactors) encapsulate business logic:
 * - Single responsibility (one action per use case)
 * - Independent of UI and data layer implementation details
 * - Can combine multiple repositories
 * - Can apply business rules and transformations
 *
 * Naming Convention: [Action][Entity]UseCase
 * Examples: GetToolsUseCase, ExecuteToolUseCase, RefreshResourcesUseCase
 */
class GetToolsUseCase(
    private val repository: ToolRepository
) {
    /**
     * Execute the use case to get all tools.
     *
     * operator fun invoke() allows calling the use case like a function:
     * val tools = getToolsUseCase()
     */
    suspend operator fun invoke(): Result<List<Tool>> {
        return repository.getTools()
    }

    /**
     * Get tools as a Flow for reactive UI updates
     */
    fun asFlow(): Flow<List<Tool>> {
        return repository.observeTools()
    }
}


/**
 * Use Case for getting a specific tool by name
 */
class GetToolByNameUseCase(
    private val repository: ToolRepository
) {
    suspend operator fun invoke(name: String): Result<Tool?> {
        if (name.isBlank()) {
            return Result.failure(IllegalArgumentException("Tool name cannot be blank"))
        }
        return repository.getToolByName(name)
    }
}


/**
 * Use Case for searching/filtering tools
 */
class SearchToolsUseCase(
    private val repository: ToolRepository
) {
    suspend operator fun invoke(query: String): Result<List<Tool>> {
        if (query.isBlank()) {
            return repository.getTools()
        }

        return repository.getTools().map { tools ->
            tools.filter { tool ->
                tool.name.contains(query, ignoreCase = true) ||
                tool.description.contains(query, ignoreCase = true)
            }
        }
    }
}


/**
 * Use Case for refreshing tools from server
 */
class RefreshToolsUseCase(
    private val repository: ToolRepository
) {
    suspend operator fun invoke(): Result<Unit> {
        return repository.refreshTools()
    }
}
