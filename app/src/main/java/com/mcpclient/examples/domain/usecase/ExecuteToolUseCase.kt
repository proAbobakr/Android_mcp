package com.mcpclient.examples.domain.usecase

import com.mcpclient.examples.data.repository.ToolRepository
import com.mcpclient.examples.domain.model.Tool
import com.mcpclient.examples.domain.model.ToolResult
import com.mcpclient.examples.domain.model.ValidationResult

/**
 * Use Case for executing a tool.
 *
 * This use case demonstrates:
 * - Input validation before execution
 * - Combining multiple repository operations
 * - Business logic encapsulation
 * - Error handling with meaningful messages
 */
class ExecuteToolUseCase(
    private val repository: ToolRepository
) {
    /**
     * Execute a tool with the given arguments.
     *
     * @param toolName Name of the tool to execute
     * @param arguments Map of argument name to value
     * @return Result containing ToolResult on success or exception on failure
     */
    suspend operator fun invoke(
        toolName: String,
        arguments: Map<String, Any> = emptyMap()
    ): Result<ToolResult> {
        // Validate tool name
        if (toolName.isBlank()) {
            return Result.failure(
                IllegalArgumentException("Tool name cannot be blank")
            )
        }

        // Get tool to validate arguments
        val toolResult = repository.getToolByName(toolName)
        val tool = toolResult.getOrNull()

        if (tool == null) {
            return Result.failure(
                ToolNotFoundException("Tool '$toolName' not found")
            )
        }

        // Validate arguments against tool schema
        val validation = tool.validateArguments(arguments)
        if (validation is ValidationResult.Invalid) {
            return Result.failure(
                InvalidArgumentsException(validation.message)
            )
        }

        // Execute the tool
        return repository.executeTool(toolName, arguments)
    }
}

/**
 * Execute tool with validation disabled (for advanced users)
 */
class ExecuteToolDirectUseCase(
    private val repository: ToolRepository
) {
    suspend operator fun invoke(
        toolName: String,
        arguments: Map<String, Any> = emptyMap()
    ): Result<ToolResult> {
        return repository.executeTool(toolName, arguments)
    }
}

// Custom exceptions for better error handling
class ToolNotFoundException(message: String) : Exception(message)
class InvalidArgumentsException(message: String) : Exception(message)


// ============================================================================
// USE CASE WITH FLOW EXAMPLE (for reactive execution tracking)
// ============================================================================

/**
 * Use Case that emits execution progress as a Flow.
 * Useful for long-running operations with progress updates.
 */
/*
class ExecuteToolWithProgressUseCase(
    private val repository: ToolRepository
) {
    sealed class ExecutionState {
        data object Idle : ExecutionState()
        data object Validating : ExecutionState()
        data object Executing : ExecutionState()
        data class Success(val result: ToolResult) : ExecutionState()
        data class Error(val message: String) : ExecutionState()
    }

    operator fun invoke(
        toolName: String,
        arguments: Map<String, Any>
    ): Flow<ExecutionState> = flow {
        emit(ExecutionState.Validating)

        // Validate
        val tool = repository.getToolByName(toolName).getOrNull()
        if (tool == null) {
            emit(ExecutionState.Error("Tool not found"))
            return@flow
        }

        emit(ExecutionState.Executing)

        // Execute
        repository.executeTool(toolName, arguments).fold(
            onSuccess = { result ->
                emit(ExecutionState.Success(result))
            },
            onFailure = { error ->
                emit(ExecutionState.Error(error.message ?: "Unknown error"))
            }
        )
    }
}
*/


// ============================================================================
// USE CASE FACTORY PATTERN EXAMPLE
// ============================================================================

/**
 * Factory for creating use cases with dependencies.
 * Useful when using manual DI or for testing.
 */
class UseCaseFactory(
    private val toolRepository: ToolRepository
) {
    fun createGetToolsUseCase(): GetToolsUseCase {
        return GetToolsUseCase(toolRepository)
    }

    fun createExecuteToolUseCase(): ExecuteToolUseCase {
        return ExecuteToolUseCase(toolRepository)
    }

    fun createSearchToolsUseCase(): SearchToolsUseCase {
        return SearchToolsUseCase(toolRepository)
    }
}
