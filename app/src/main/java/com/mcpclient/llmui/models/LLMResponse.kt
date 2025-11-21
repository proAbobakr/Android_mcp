package com.mcpclient.llmui.models

import java.util.UUID

/**
 * LLM Response Models
 *
 * These models represent the structured responses from an LLM
 * that define what UI should be rendered.
 */

/**
 * Complete screen specification from LLM
 */
data class LLMScreen(
    val id: String = UUID.randomUUID().toString(),
    val title: String? = null,
    val components: List<UIComponent>,
    val appBar: AppBarSpec? = null,
    val floatingActionButton: FloatingActionButtonSpec? = null,
    val bottomBar: BottomBarSpec? = null,
    val drawer: DrawerSpec? = null,
    val dialog: DialogSpec? = null,
    val snackbar: SnackbarSpec? = null
)

/**
 * App bar specification
 */
data class AppBarSpec(
    val title: String? = null,
    val subtitle: String? = null,
    val navigationIcon: IconSpec? = null,
    val onNavigationClick: UIAction? = null,
    val actions: List<AppBarAction> = emptyList(),
    val elevated: Boolean = false
)

data class AppBarAction(
    val id: String = UUID.randomUUID().toString(),
    val icon: IconSpec,
    val contentDescription: String? = null,
    val onClick: UIAction
)

/**
 * Floating action button specification
 */
data class FloatingActionButtonSpec(
    val id: String = UUID.randomUUID().toString(),
    val icon: IconSpec,
    val text: String? = null,
    val onClick: UIAction,
    val extended: Boolean = false
)

/**
 * Bottom bar specification
 */
data class BottomBarSpec(
    val items: List<BottomBarItem>,
    val selectedIndex: Int = 0
)

data class BottomBarItem(
    val id: String = UUID.randomUUID().toString(),
    val icon: IconSpec,
    val label: String,
    val onClick: UIAction,
    val badge: BadgeSpec? = null
)

data class BadgeSpec(
    val count: Int? = null,
    val show: Boolean = true
)

/**
 * Drawer specification
 */
data class DrawerSpec(
    val header: DrawerHeader? = null,
    val items: List<DrawerItem>,
    val selectedItemId: String? = null
)

data class DrawerHeader(
    val title: String? = null,
    val subtitle: String? = null,
    val image: String? = null
)

data class DrawerItem(
    val id: String = UUID.randomUUID().toString(),
    val icon: IconSpec? = null,
    val label: String,
    val onClick: UIAction,
    val dividerAfter: Boolean = false
)

/**
 * Dialog specification
 */
data class DialogSpec(
    val id: String = UUID.randomUUID().toString(),
    val title: String? = null,
    val content: List<UIComponent>,
    val actions: List<ButtonComponent> = emptyList(),
    val dismissible: Boolean = true,
    val onDismiss: UIAction? = null
)

/**
 * Snackbar specification
 */
data class SnackbarSpec(
    val message: String,
    val actionLabel: String? = null,
    val onAction: UIAction? = null,
    val duration: SnackbarDuration = SnackbarDuration.SHORT
)

/**
 * Chat message from the conversation
 */
data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val role: MessageRole,
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val uiResponse: LLMUIResponse? = null,
    val isStreaming: Boolean = false
)

enum class MessageRole {
    USER,
    ASSISTANT,
    SYSTEM
}

/**
 * Complete LLM UI Response
 */
data class LLMUIResponse(
    val type: ResponseType,
    val screen: LLMScreen? = null,
    val components: List<UIComponent>? = null,
    val updates: List<ComponentUpdate>? = null,
    val action: UIAction? = null,
    val error: ErrorResponse? = null,
    val metadata: Map<String, Any> = emptyMap()
)

enum class ResponseType {
    FULL_SCREEN,      // Replace entire screen
    PARTIAL_UPDATE,   // Update specific components
    APPEND,           // Add components to chat
    ACTION,           // Execute an action
    ERROR             // Error response
}

/**
 * Component update specification
 */
data class ComponentUpdate(
    val componentId: String,
    val updates: Map<String, Any>
)

/**
 * Error response
 */
data class ErrorResponse(
    val code: String,
    val message: String,
    val details: String? = null,
    val recoverable: Boolean = true,
    val retryAction: UIAction? = null
)

/**
 * Streaming response chunk
 */
data class StreamChunk(
    val id: String,
    val delta: String,
    val isComplete: Boolean = false,
    val uiResponse: LLMUIResponse? = null
)

/**
 * User interaction event sent to LLM
 */
data class UserInteractionEvent(
    val eventType: InteractionType,
    val componentId: String,
    val actionId: String? = null,
    val payload: Map<String, Any> = emptyMap(),
    val formData: Map<String, Any>? = null,
    val timestamp: Long = System.currentTimeMillis()
)

enum class InteractionType {
    BUTTON_CLICK,
    INPUT_CHANGE,
    SELECTION_CHANGE,
    FORM_SUBMIT,
    LIST_ITEM_CLICK,
    NAVIGATION,
    CUSTOM
}
