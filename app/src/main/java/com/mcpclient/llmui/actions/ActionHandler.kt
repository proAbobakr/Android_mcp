package com.mcpclient.llmui.actions

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.mcpclient.llmui.models.*
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/**
 * Action Handler for LLM UI-Driven Design
 *
 * Processes UI actions triggered by user interactions and routes them
 * to appropriate handlers (navigation, LLM communication, state updates, etc.)
 */
class ActionHandler(
    private val context: Context,
    private val onSendMessage: suspend (String, Map<String, Any>?) -> Unit,
    private val onCallTool: suspend (String, Map<String, Any>) -> Unit,
    private val onNavigate: (String, Map<String, String>) -> Unit,
    private val onStateUpdate: (String, Map<String, Any>) -> Unit
) {
    private val _actionEvents = MutableSharedFlow<ActionEvent>()
    val actionEvents: SharedFlow<ActionEvent> = _actionEvents.asSharedFlow()

    private val _dialogState = MutableSharedFlow<DialogSpec?>()
    val dialogState: SharedFlow<DialogSpec?> = _dialogState.asSharedFlow()

    private val _snackbarState = MutableSharedFlow<SnackbarSpec?>()
    val snackbarState: SharedFlow<SnackbarSpec?> = _snackbarState.asSharedFlow()

    suspend fun handleAction(action: UIAction, formData: Map<String, Any>? = null) {
        _actionEvents.emit(ActionEvent.ActionStarted(action))

        try {
            when (action) {
                is NavigateAction -> handleNavigateAction(action)
                is SendMessageAction -> handleSendMessageAction(action, formData)
                is CallToolAction -> handleCallToolAction(action)
                is UpdateStateAction -> handleUpdateStateAction(action)
                is SubmitFormAction -> handleSubmitFormAction(action, formData)
                is OpenUrlAction -> handleOpenUrlAction(action)
                is ShowDialogAction -> handleShowDialogAction(action)
                is DismissDialogAction -> handleDismissDialogAction()
                is ShowSnackbarAction -> handleShowSnackbarAction(action)
                is CopyToClipboardAction -> handleCopyToClipboardAction(action)
                is CustomAction -> handleCustomAction(action, formData)
            }
            _actionEvents.emit(ActionEvent.ActionCompleted(action))
        } catch (e: Exception) {
            _actionEvents.emit(ActionEvent.ActionFailed(action, e))
        }
    }

    private fun handleNavigateAction(action: NavigateAction) {
        onNavigate(action.route, action.params)
    }

    private suspend fun handleSendMessageAction(action: SendMessageAction, formData: Map<String, Any>?) {
        val dataToSend = if (action.includeFormData) formData else null
        onSendMessage(action.message, dataToSend)
    }

    private suspend fun handleCallToolAction(action: CallToolAction) {
        onCallTool(action.toolName, action.arguments)
    }

    private fun handleUpdateStateAction(action: UpdateStateAction) {
        onStateUpdate(action.componentId, action.updates)
    }

    private suspend fun handleSubmitFormAction(action: SubmitFormAction, formData: Map<String, Any>?) {
        // First handle the target action if present
        action.targetAction?.let { targetAction ->
            when (targetAction) {
                is SendMessageAction -> {
                    onSendMessage(targetAction.message, formData)
                }
                is CallToolAction -> {
                    val combinedArgs = targetAction.arguments.toMutableMap()
                    formData?.let { combinedArgs.putAll(it.mapValues { entry -> entry.value }) }
                    onCallTool(targetAction.toolName, combinedArgs)
                }
                else -> handleAction(targetAction, formData)
            }
        } ?: run {
            // Default behavior: send form data as a message
            formData?.let {
                val formSummary = it.entries.joinToString(", ") { entry ->
                    "${entry.key}: ${entry.value}"
                }
                onSendMessage("Form submitted: $formSummary", formData)
            }
        }
    }

    private fun handleOpenUrlAction(action: OpenUrlAction) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(action.url)).apply {
            if (action.external) {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
        context.startActivity(intent)
    }

    private suspend fun handleShowDialogAction(action: ShowDialogAction) {
        _dialogState.emit(
            DialogSpec(
                id = action.actionId,
                title = action.title,
                content = action.content,
                actions = action.actions,
                dismissible = action.dismissible
            )
        )
    }

    private suspend fun handleDismissDialogAction() {
        _dialogState.emit(null)
    }

    private suspend fun handleShowSnackbarAction(action: ShowSnackbarAction) {
        _snackbarState.emit(
            SnackbarSpec(
                message = action.message,
                actionLabel = action.actionLabel,
                onAction = action.onAction,
                duration = action.duration
            )
        )
    }

    private suspend fun handleCopyToClipboardAction(action: CopyToClipboardAction) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("Copied Text", action.text)
        clipboard.setPrimaryClip(clip)

        if (action.showConfirmation) {
            _snackbarState.emit(
                SnackbarSpec(
                    message = "Copied to clipboard",
                    duration = SnackbarDuration.SHORT
                )
            )
        }
    }

    private suspend fun handleCustomAction(action: CustomAction, formData: Map<String, Any>?) {
        // Emit custom action event for external handling
        _actionEvents.emit(ActionEvent.CustomActionTriggered(action, formData))
    }
}

/**
 * Action events for observing action lifecycle
 */
sealed class ActionEvent {
    data class ActionStarted(val action: UIAction) : ActionEvent()
    data class ActionCompleted(val action: UIAction) : ActionEvent()
    data class ActionFailed(val action: UIAction, val error: Exception) : ActionEvent()
    data class CustomActionTriggered(val action: CustomAction, val data: Map<String, Any>?) : ActionEvent()
}

/**
 * Action result for tracking outcomes
 */
sealed class ActionResult {
    data object Success : ActionResult()
    data class Error(val message: String, val exception: Exception? = null) : ActionResult()
    data class NavigationResult(val route: String) : ActionResult()
    data class DataResult(val data: Map<String, Any>) : ActionResult()
}
