package com.mcpclient.llmui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mcpclient.llmui.actions.ActionHandler
import com.mcpclient.llmui.models.*
import com.mcpclient.network.MCPClient
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

/**
 * ViewModel for LLM UI-Driven Design
 *
 * Manages conversation state, UI rendering, and communication
 * between the user interface and LLM backend.
 */
class LLMUIViewModel(application: Application) : AndroidViewModel(application) {

    // ==================== State ====================

    private val _uiState = MutableStateFlow(LLMUIState())
    val uiState: StateFlow<LLMUIState> = _uiState.asStateFlow()

    private val _currentScreen = MutableStateFlow<LLMScreen?>(null)
    val currentScreen: StateFlow<LLMScreen?> = _currentScreen.asStateFlow()

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _formState = MutableStateFlow<MutableMap<String, Any>>(mutableMapOf())
    val formState: StateFlow<Map<String, Any>> = _formState.asStateFlow()

    private val _dialogState = MutableStateFlow<DialogSpec?>(null)
    val dialogState: StateFlow<DialogSpec?> = _dialogState.asStateFlow()

    private val _snackbarState = MutableStateFlow<SnackbarSpec?>(null)
    val snackbarState: StateFlow<SnackbarSpec?> = _snackbarState.asStateFlow()

    private var mcpClient: MCPClient? = null

    // Action handler
    val actionHandler: ActionHandler by lazy {
        ActionHandler(
            context = application,
            onSendMessage = { message, formData -> sendMessage(message, formData) },
            onCallTool = { toolName, args -> callTool(toolName, args) },
            onNavigate = { route, params -> navigate(route, params) },
            onStateUpdate = { componentId, updates -> updateComponentState(componentId, updates) }
        )
    }

    init {
        // Observe action handler events
        viewModelScope.launch {
            actionHandler.dialogState.collect { dialog ->
                _dialogState.value = dialog
            }
        }
        viewModelScope.launch {
            actionHandler.snackbarState.collect { snackbar ->
                _snackbarState.value = snackbar
            }
        }
    }

    // ==================== Connection ====================

    fun connectToServer(serverUrl: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            try {
                mcpClient = MCPClient(serverUrl)
                val result = mcpClient?.initialize()

                result?.onSuccess { serverInfo ->
                    _uiState.update {
                        it.copy(
                            isConnected = true,
                            isLoading = false,
                            serverUrl = serverUrl,
                            serverInfo = serverInfo
                        )
                    }

                    // Add system message
                    addMessage(ChatMessage(
                        role = MessageRole.SYSTEM,
                        content = "Connected to ${serverInfo.name} v${serverInfo.version}"
                    ))

                    // Load available tools
                    loadTools()

                }?.onFailure { e ->
                    _uiState.update {
                        it.copy(
                            isConnected = false,
                            isLoading = false,
                            error = "Connection failed: ${e.message}"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isConnected = false,
                        isLoading = false,
                        error = "Connection error: ${e.message}"
                    )
                }
            }
        }
    }

    fun disconnect() {
        mcpClient?.disconnect()
        mcpClient = null
        _uiState.value = LLMUIState()
        _messages.value = emptyList()
        _currentScreen.value = null
        _formState.value = mutableMapOf()
    }

    private fun loadTools() {
        viewModelScope.launch {
            mcpClient?.listTools()?.onSuccess { tools ->
                _uiState.update { it.copy(availableTools = tools.map { tool -> tool.name }) }
            }
        }
    }

    // ==================== Messaging ====================

    fun sendUserMessage(message: String) {
        viewModelScope.launch {
            sendMessage(message, _formState.value.toMap())
        }
    }

    private suspend fun sendMessage(message: String, formData: Map<String, Any>?) {
        // Add user message
        addMessage(ChatMessage(
            role = MessageRole.USER,
            content = message
        ))

        _uiState.update { it.copy(isLoading = true) }

        try {
            // Process message through MCP tools or LLM
            // This is where you would integrate with an actual LLM API
            // For now, we'll simulate with tool calls based on message content

            val response = processMessage(message, formData)

            // Add assistant response
            addMessage(ChatMessage(
                role = MessageRole.ASSISTANT,
                content = response.textContent,
                uiResponse = response.uiResponse
            ))

            // Apply UI response if present
            response.uiResponse?.let { applyUIResponse(it) }

        } catch (e: Exception) {
            addMessage(ChatMessage(
                role = MessageRole.ASSISTANT,
                content = "Error: ${e.message}",
                uiResponse = LLMUIResponse(
                    type = ResponseType.ERROR,
                    error = ErrorResponse(
                        code = "PROCESSING_ERROR",
                        message = e.message ?: "Unknown error"
                    )
                )
            ))
        } finally {
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    private suspend fun processMessage(message: String, formData: Map<String, Any>?): MessageResponse {
        // Simulate LLM processing - in production, this would call an actual LLM API
        // The LLM would return structured UI responses based on the conversation

        val lowerMessage = message.lowercase()

        return when {
            lowerMessage.contains("help") -> createHelpResponse()
            lowerMessage.contains("form") || lowerMessage.contains("input") -> createFormResponse()
            lowerMessage.contains("list") -> createListResponse()
            lowerMessage.contains("chart") || lowerMessage.contains("data") -> createChartResponse()
            lowerMessage.contains("tool") -> createToolsResponse()
            else -> createDefaultResponse(message)
        }
    }

    private fun createHelpResponse(): MessageResponse {
        val components = listOf(
            TextComponent(
                text = "LLM UI Assistant",
                textType = TextType.HEADING2
            ),
            TextComponent(
                text = "I can help you with:",
                textType = TextType.BODY
            ),
            ListComponent(
                items = listOf(
                    "Creating dynamic forms",
                    "Displaying data in lists and tables",
                    "Visualizing data with charts",
                    "Executing MCP tools",
                    "Building interactive UI components"
                ),
                ordered = true
            ),
            TextComponent(
                text = "Try asking me to show a form, list, or chart!",
                textType = TextType.CAPTION
            )
        )

        return MessageResponse(
            textContent = "Here's what I can help you with:",
            uiResponse = LLMUIResponse(
                type = ResponseType.APPEND,
                components = components
            )
        )
    }

    private fun createFormResponse(): MessageResponse {
        val formComponent = FormComponent(
            id = "sample_form",
            fields = listOf(
                InputComponent(
                    id = "name_input",
                    label = "Your Name",
                    placeholder = "Enter your name",
                    validation = ValidationRule(required = true, minLength = 2)
                ),
                InputComponent(
                    id = "email_input",
                    label = "Email Address",
                    placeholder = "your@email.com",
                    inputType = InputType.EMAIL,
                    validation = ValidationRule(required = true)
                ),
                DropdownComponent(
                    id = "category_select",
                    label = "Category",
                    options = listOf(
                        DropdownOption("general", "General Inquiry"),
                        DropdownOption("support", "Technical Support"),
                        DropdownOption("feedback", "Feedback")
                    ),
                    placeholder = "Select a category"
                ),
                InputComponent(
                    id = "message_input",
                    label = "Message",
                    placeholder = "Type your message here...",
                    multiline = true
                ),
                SelectionComponent(
                    id = "newsletter_check",
                    label = "Subscribe to newsletter",
                    selectionType = SelectionType.CHECKBOX
                )
            ),
            submitButton = ButtonComponent(
                text = "Submit",
                buttonType = ButtonType.FILLED,
                icon = IconSpec(name = "send"),
                action = SendMessageAction(message = "Form submitted")
            ),
            onSubmit = SendMessageAction(
                message = "User submitted form",
                includeFormData = true
            )
        )

        return MessageResponse(
            textContent = "Here's a sample form:",
            uiResponse = LLMUIResponse(
                type = ResponseType.APPEND,
                components = listOf(
                    TextComponent(text = "Sample Form", textType = TextType.HEADING3),
                    formComponent
                )
            )
        )
    }

    private fun createListResponse(): MessageResponse {
        val listComponent = ListComponent(
            items = listOf(
                ListItem(
                    title = "First Item",
                    subtitle = "Description of the first item",
                    leadingContent = ChipComponent(
                        text = "New",
                        chipType = ChipType.ASSIST
                    ),
                    onClick = SendMessageAction(message = "Selected: First Item")
                ),
                ListItem(
                    title = "Second Item",
                    subtitle = "Description of the second item",
                    onClick = SendMessageAction(message = "Selected: Second Item")
                ),
                ListItem(
                    title = "Third Item",
                    subtitle = "Description of the third item",
                    trailingContent = ButtonComponent(
                        text = "Action",
                        buttonType = ButtonType.TEXT,
                        action = SendMessageAction(message = "Action clicked on Third Item")
                    ),
                    onClick = SendMessageAction(message = "Selected: Third Item")
                )
            ),
            dividers = true
        )

        return MessageResponse(
            textContent = "Here's a sample list:",
            uiResponse = LLMUIResponse(
                type = ResponseType.APPEND,
                components = listOf(
                    TextComponent(text = "Interactive List", textType = TextType.HEADING3),
                    listComponent
                )
            )
        )
    }

    private fun createChartResponse(): MessageResponse {
        val chartComponent = ChartComponent(
            chartType = ChartComponentType.BAR,
            title = "Sample Data Visualization",
            data = ChartDataSpec(
                labels = listOf("Jan", "Feb", "Mar", "Apr", "May"),
                datasets = listOf(
                    DatasetSpec(
                        label = "Sales",
                        values = listOf(120f, 190f, 150f, 220f, 180f),
                        color = "#4CAF50"
                    ),
                    DatasetSpec(
                        label = "Expenses",
                        values = listOf(80f, 110f, 95f, 130f, 105f),
                        color = "#F44336"
                    )
                )
            )
        )

        val tableComponent = TableComponent(
            title = "Monthly Data",
            headers = listOf("Month", "Sales", "Expenses", "Profit"),
            rows = listOf(
                listOf("January", "$120", "$80", "$40"),
                listOf("February", "$190", "$110", "$80"),
                listOf("March", "$150", "$95", "$55"),
                listOf("April", "$220", "$130", "$90"),
                listOf("May", "$180", "$105", "$75")
            )
        )

        return MessageResponse(
            textContent = "Here's some data visualization:",
            uiResponse = LLMUIResponse(
                type = ResponseType.APPEND,
                components = listOf(
                    TextComponent(text = "Data Dashboard", textType = TextType.HEADING3),
                    chartComponent,
                    SpacerComponent(height = 16),
                    tableComponent
                )
            )
        )
    }

    private fun createToolsResponse(): MessageResponse {
        val tools = _uiState.value.availableTools

        if (tools.isEmpty()) {
            return MessageResponse(
                textContent = "No tools are currently available. Please connect to an MCP server first.",
                uiResponse = null
            )
        }

        val toolCards = tools.map { toolName ->
            CardComponent(
                content = listOf(
                    TextComponent(text = toolName, textType = TextType.TITLE),
                    ButtonComponent(
                        text = "Execute",
                        buttonType = ButtonType.TONAL,
                        icon = IconSpec(name = "play"),
                        action = CallToolAction(toolName = toolName)
                    )
                ),
                onClick = CallToolAction(toolName = toolName)
            )
        }

        return MessageResponse(
            textContent = "Available MCP Tools:",
            uiResponse = LLMUIResponse(
                type = ResponseType.APPEND,
                components = listOf(
                    TextComponent(text = "Available Tools", textType = TextType.HEADING3),
                    ContainerComponent(
                        children = toolCards,
                        layout = LayoutSpec(type = LayoutType.COLUMN, spacing = 8)
                    )
                )
            )
        )
    }

    private fun createDefaultResponse(message: String): MessageResponse {
        return MessageResponse(
            textContent = "I received your message: \"$message\". Try asking about help, forms, lists, charts, or tools!",
            uiResponse = LLMUIResponse(
                type = ResponseType.APPEND,
                components = listOf(
                    CardComponent(
                        content = listOf(
                            TextComponent(
                                text = "Quick Actions",
                                textType = TextType.SUBTITLE
                            ),
                            ContainerComponent(
                                children = listOf(
                                    ChipComponent(
                                        text = "Show Form",
                                        chipType = ChipType.SUGGESTION,
                                        onClick = SendMessageAction(message = "Show me a form")
                                    ),
                                    ChipComponent(
                                        text = "Show List",
                                        chipType = ChipType.SUGGESTION,
                                        onClick = SendMessageAction(message = "Show me a list")
                                    ),
                                    ChipComponent(
                                        text = "Show Chart",
                                        chipType = ChipType.SUGGESTION,
                                        onClick = SendMessageAction(message = "Show me a chart")
                                    ),
                                    ChipComponent(
                                        text = "Help",
                                        chipType = ChipType.SUGGESTION,
                                        onClick = SendMessageAction(message = "Help")
                                    )
                                ),
                                layout = LayoutSpec(type = LayoutType.ROW, spacing = 8, scrollable = true)
                            )
                        )
                    )
                )
            )
        )
    }

    // ==================== Tool Execution ====================

    private suspend fun callTool(toolName: String, arguments: Map<String, Any>) {
        _uiState.update { it.copy(isLoading = true) }

        mcpClient?.callTool(toolName, arguments)?.onSuccess { result ->
            addMessage(ChatMessage(
                role = MessageRole.ASSISTANT,
                content = "Tool '$toolName' executed successfully",
                uiResponse = LLMUIResponse(
                    type = ResponseType.APPEND,
                    components = listOf(
                        CardComponent(
                            content = listOf(
                                TextComponent(text = "Tool Result: $toolName", textType = TextType.SUBTITLE),
                                TextComponent(
                                    text = result.content.joinToString("\n") {
                                        when (it) {
                                            is com.mcpclient.models.ContentItem.TextContent -> it.text
                                            else -> it.toString()
                                        }
                                    },
                                    textType = TextType.BODY
                                )
                            )
                        )
                    )
                )
            ))
        }?.onFailure { e ->
            addMessage(ChatMessage(
                role = MessageRole.ASSISTANT,
                content = "Tool execution failed: ${e.message}"
            ))
        }

        _uiState.update { it.copy(isLoading = false) }
    }

    // ==================== UI State Management ====================

    private fun addMessage(message: ChatMessage) {
        _messages.update { currentMessages -> currentMessages + message }
    }

    private fun applyUIResponse(response: LLMUIResponse) {
        when (response.type) {
            ResponseType.FULL_SCREEN -> {
                response.screen?.let { _currentScreen.value = it }
            }
            ResponseType.PARTIAL_UPDATE -> {
                response.updates?.forEach { update ->
                    updateComponentState(update.componentId, update.updates)
                }
            }
            ResponseType.ACTION -> {
                response.action?.let { action ->
                    viewModelScope.launch {
                        actionHandler.handleAction(action, _formState.value)
                    }
                }
            }
            else -> { /* APPEND and ERROR are handled in message display */ }
        }
    }

    private fun updateComponentState(componentId: String, updates: Map<String, Any>) {
        _formState.update { currentState ->
            currentState.apply {
                updates.forEach { (key, value) ->
                    this["$componentId.$key"] = value
                }
            }
        }
    }

    private fun navigate(route: String, params: Map<String, String>) {
        // Navigation handling - would integrate with Navigation component
        _uiState.update { it.copy(currentRoute = route, routeParams = params) }
    }

    fun updateFormField(fieldId: String, value: Any) {
        _formState.update { currentState ->
            currentState.apply { this[fieldId] = value }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun dismissDialog() {
        _dialogState.value = null
    }

    fun dismissSnackbar() {
        _snackbarState.value = null
    }

    fun handleAction(action: UIAction) {
        viewModelScope.launch {
            actionHandler.handleAction(action, _formState.value)
        }
    }
}

/**
 * UI State for LLM UI-Driven screens
 */
data class LLMUIState(
    val isConnected: Boolean = false,
    val isLoading: Boolean = false,
    val serverUrl: String = "",
    val serverInfo: com.mcpclient.models.ServerInfo? = null,
    val error: String? = null,
    val availableTools: List<String> = emptyList(),
    val currentRoute: String = "home",
    val routeParams: Map<String, String> = emptyMap()
)

/**
 * Internal message response structure
 */
data class MessageResponse(
    val textContent: String,
    val uiResponse: LLMUIResponse?
)
