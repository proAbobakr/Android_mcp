package com.mcpclient.examples.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mcpclient.examples.domain.model.Tool
import com.mcpclient.examples.domain.model.ToolResult
import com.mcpclient.examples.domain.usecase.ExecuteToolUseCase
import com.mcpclient.examples.domain.usecase.GetToolsUseCase
import com.mcpclient.examples.domain.usecase.RefreshToolsUseCase
import com.mcpclient.examples.domain.usecase.SearchToolsUseCase
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

/**
 * UI State for Tool List Screen
 *
 * Use data class to represent the complete UI state.
 * This makes state management predictable and testable.
 */
data class ToolListUiState(
    val tools: List<Tool> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val searchQuery: String = ""
)

/**
 * UI State for Tool Detail Screen
 */
data class ToolDetailUiState(
    val tool: Tool? = null,
    val result: ToolResult? = null,
    val isExecuting: Boolean = false,
    val error: String? = null
)

/**
 * ViewModel for Tool List and Detail screens
 *
 * Demonstrates:
 * - StateFlow for reactive UI state
 * - Use case integration
 * - Event handling with sealed classes
 * - Error handling and loading states
 */
class ToolListViewModel(
    private val getToolsUseCase: GetToolsUseCase,
    private val searchToolsUseCase: SearchToolsUseCase,
    private val refreshToolsUseCase: RefreshToolsUseCase,
    private val executeToolUseCase: ExecuteToolUseCase
) : ViewModel() {

    // Private mutable state
    private val _listUiState = MutableStateFlow(ToolListUiState())
    private val _detailUiState = MutableStateFlow(ToolDetailUiState())

    // Public immutable state for UI
    val listUiState: StateFlow<ToolListUiState> = _listUiState.asStateFlow()
    val detailUiState: StateFlow<ToolDetailUiState> = _detailUiState.asStateFlow()

    // Events for one-time actions (navigation, snackbar, etc.)
    private val _events = MutableSharedFlow<ToolListEvent>()
    val events: SharedFlow<ToolListEvent> = _events.asSharedFlow()

    init {
        loadTools()
    }

    /**
     * Load tools from repository
     */
    fun loadTools() {
        viewModelScope.launch {
            _listUiState.update { it.copy(isLoading = true, error = null) }

            getToolsUseCase().fold(
                onSuccess = { tools ->
                    _listUiState.update {
                        it.copy(
                            tools = tools,
                            isLoading = false,
                            error = null
                        )
                    }
                },
                onFailure = { exception ->
                    _listUiState.update {
                        it.copy(
                            isLoading = false,
                            error = exception.message ?: "Failed to load tools"
                        )
                    }
                }
            )
        }
    }

    /**
     * Search tools by query
     */
    fun searchTools(query: String) {
        _listUiState.update { it.copy(searchQuery = query) }

        viewModelScope.launch {
            searchToolsUseCase(query).fold(
                onSuccess = { tools ->
                    _listUiState.update { it.copy(tools = tools) }
                },
                onFailure = { /* Keep current list on search failure */ }
            )
        }
    }

    /**
     * Refresh tools from server
     */
    fun refreshTools() {
        viewModelScope.launch {
            _listUiState.update { it.copy(isLoading = true) }

            refreshToolsUseCase().fold(
                onSuccess = {
                    loadTools() // Reload after refresh
                    _events.emit(ToolListEvent.ShowMessage("Tools refreshed"))
                },
                onFailure = { exception ->
                    _listUiState.update {
                        it.copy(
                            isLoading = false,
                            error = exception.message
                        )
                    }
                }
            )
        }
    }

    /**
     * Select a tool for detail view
     */
    fun selectTool(tool: Tool) {
        _detailUiState.update {
            ToolDetailUiState(tool = tool)
        }
        viewModelScope.launch {
            _events.emit(ToolListEvent.NavigateToDetail(tool.name))
        }
    }

    /**
     * Execute selected tool with arguments
     */
    fun executeTool(arguments: Map<String, Any>) {
        val tool = _detailUiState.value.tool ?: return

        viewModelScope.launch {
            _detailUiState.update { it.copy(isExecuting = true, error = null) }

            executeToolUseCase(tool.name, arguments).fold(
                onSuccess = { result ->
                    _detailUiState.update {
                        it.copy(
                            result = result,
                            isExecuting = false
                        )
                    }
                    _events.emit(ToolListEvent.ShowMessage("Tool executed successfully"))
                },
                onFailure = { exception ->
                    _detailUiState.update {
                        it.copy(
                            isExecuting = false,
                            error = exception.message
                        )
                    }
                    _events.emit(ToolListEvent.ShowMessage("Execution failed: ${exception.message}"))
                }
            )
        }
    }

    /**
     * Clear current error
     */
    fun clearError() {
        _listUiState.update { it.copy(error = null) }
        _detailUiState.update { it.copy(error = null) }
    }
}

/**
 * Sealed class for one-time events
 *
 * Use sealed classes for events that should only be handled once
 * (navigation, snackbar messages, etc.)
 */
sealed class ToolListEvent {
    data class NavigateToDetail(val toolName: String) : ToolListEvent()
    data class ShowMessage(val message: String) : ToolListEvent()
    data object NavigateBack : ToolListEvent()
}


// ============================================================================
// VIEWMODEL WITH SAVED STATE HANDLE (for process death)
// ============================================================================

/*
class ToolListViewModelWithState(
    private val savedStateHandle: SavedStateHandle,
    private val getToolsUseCase: GetToolsUseCase,
    // ... other use cases
) : ViewModel() {

    // Persist search query across process death
    private val searchQuery = savedStateHandle.getStateFlow("search_query", "")

    // Combine with tools flow
    val uiState: StateFlow<ToolListUiState> = combine(
        searchQuery,
        toolsFlow
    ) { query, tools ->
        ToolListUiState(
            tools = tools.filter { it.name.contains(query, ignoreCase = true) },
            searchQuery = query
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ToolListUiState()
    )

    fun updateSearchQuery(query: String) {
        savedStateHandle["search_query"] = query
    }
}
*/


// ============================================================================
// VIEWMODEL FACTORY (for manual DI)
// ============================================================================

/*
class ToolListViewModelFactory(
    private val getToolsUseCase: GetToolsUseCase,
    private val searchToolsUseCase: SearchToolsUseCase,
    private val refreshToolsUseCase: RefreshToolsUseCase,
    private val executeToolUseCase: ExecuteToolUseCase
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ToolListViewModel::class.java)) {
            return ToolListViewModel(
                getToolsUseCase,
                searchToolsUseCase,
                refreshToolsUseCase,
                executeToolUseCase
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
*/
