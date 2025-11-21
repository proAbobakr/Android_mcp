package com.mcpclient.llmui.models

import com.google.gson.annotations.SerializedName
import java.util.UUID

/**
 * LLM UI Schema Models
 *
 * These models define the contract between an LLM and the Android UI.
 * The LLM can specify UI components, layouts, and actions using these schemas,
 * and the Android app will render them dynamically.
 */

// ==================== Core UI Component Schema ====================

/**
 * Base sealed class for all UI components that an LLM can specify
 */
sealed class UIComponent {
    abstract val id: String
    abstract val visible: Boolean
    abstract val enabled: Boolean
    abstract val style: ComponentStyle?
}

/**
 * Text component for displaying text content
 */
data class TextComponent(
    override val id: String = UUID.randomUUID().toString(),
    override val visible: Boolean = true,
    override val enabled: Boolean = true,
    override val style: ComponentStyle? = null,
    val text: String,
    val textType: TextType = TextType.BODY,
    val selectable: Boolean = false,
    val maxLines: Int? = null
) : UIComponent()

enum class TextType {
    @SerializedName("title") TITLE,
    @SerializedName("subtitle") SUBTITLE,
    @SerializedName("body") BODY,
    @SerializedName("caption") CAPTION,
    @SerializedName("label") LABEL,
    @SerializedName("heading1") HEADING1,
    @SerializedName("heading2") HEADING2,
    @SerializedName("heading3") HEADING3,
    @SerializedName("code") CODE
}

/**
 * Button component for user actions
 */
data class ButtonComponent(
    override val id: String = UUID.randomUUID().toString(),
    override val visible: Boolean = true,
    override val enabled: Boolean = true,
    override val style: ComponentStyle? = null,
    val text: String,
    val buttonType: ButtonType = ButtonType.FILLED,
    val icon: IconSpec? = null,
    val action: UIAction,
    val loading: Boolean = false
) : UIComponent()

enum class ButtonType {
    @SerializedName("filled") FILLED,
    @SerializedName("outlined") OUTLINED,
    @SerializedName("text") TEXT,
    @SerializedName("elevated") ELEVATED,
    @SerializedName("tonal") TONAL
}

/**
 * Input field component for text input
 */
data class InputComponent(
    override val id: String = UUID.randomUUID().toString(),
    override val visible: Boolean = true,
    override val enabled: Boolean = true,
    override val style: ComponentStyle? = null,
    val label: String? = null,
    val placeholder: String? = null,
    val value: String = "",
    val inputType: InputType = InputType.TEXT,
    val multiline: Boolean = false,
    val maxLength: Int? = null,
    val validation: ValidationRule? = null,
    val leadingIcon: IconSpec? = null,
    val trailingIcon: IconSpec? = null,
    val onValueChange: UIAction? = null
) : UIComponent()

enum class InputType {
    @SerializedName("text") TEXT,
    @SerializedName("number") NUMBER,
    @SerializedName("email") EMAIL,
    @SerializedName("password") PASSWORD,
    @SerializedName("phone") PHONE,
    @SerializedName("url") URL,
    @SerializedName("search") SEARCH
}

/**
 * Image component for displaying images
 */
data class ImageComponent(
    override val id: String = UUID.randomUUID().toString(),
    override val visible: Boolean = true,
    override val enabled: Boolean = true,
    override val style: ComponentStyle? = null,
    val url: String,
    val contentDescription: String? = null,
    val aspectRatio: Float? = null,
    val placeholder: String? = null,
    val onClick: UIAction? = null
) : UIComponent()

/**
 * Card component for grouped content
 */
data class CardComponent(
    override val id: String = UUID.randomUUID().toString(),
    override val visible: Boolean = true,
    override val enabled: Boolean = true,
    override val style: ComponentStyle? = null,
    val content: List<UIComponent>,
    val onClick: UIAction? = null,
    val elevation: Float = 4f
) : UIComponent()

/**
 * List component for displaying scrollable lists
 */
data class ListComponent(
    override val id: String = UUID.randomUUID().toString(),
    override val visible: Boolean = true,
    override val enabled: Boolean = true,
    override val style: ComponentStyle? = null,
    val items: List<ListItem>,
    val listType: ListType = ListType.VERTICAL,
    val dividers: Boolean = true
) : UIComponent()

data class ListItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val subtitle: String? = null,
    val leadingContent: UIComponent? = null,
    val trailingContent: UIComponent? = null,
    val onClick: UIAction? = null
)

enum class ListType {
    @SerializedName("vertical") VERTICAL,
    @SerializedName("horizontal") HORIZONTAL,
    @SerializedName("grid") GRID
}

/**
 * Selection components (checkbox, radio, switch)
 */
data class SelectionComponent(
    override val id: String = UUID.randomUUID().toString(),
    override val visible: Boolean = true,
    override val enabled: Boolean = true,
    override val style: ComponentStyle? = null,
    val label: String,
    val selected: Boolean = false,
    val selectionType: SelectionType = SelectionType.CHECKBOX,
    val groupId: String? = null,
    val onSelectionChange: UIAction? = null
) : UIComponent()

enum class SelectionType {
    @SerializedName("checkbox") CHECKBOX,
    @SerializedName("radio") RADIO,
    @SerializedName("switch") SWITCH
}

/**
 * Dropdown/Select component
 */
data class DropdownComponent(
    override val id: String = UUID.randomUUID().toString(),
    override val visible: Boolean = true,
    override val enabled: Boolean = true,
    override val style: ComponentStyle? = null,
    val label: String? = null,
    val options: List<DropdownOption>,
    val selectedValue: String? = null,
    val placeholder: String? = null,
    val onSelect: UIAction? = null
) : UIComponent()

data class DropdownOption(
    val value: String,
    val label: String,
    val icon: IconSpec? = null
)

/**
 * Progress indicator component
 */
data class ProgressComponent(
    override val id: String = UUID.randomUUID().toString(),
    override val visible: Boolean = true,
    override val enabled: Boolean = true,
    override val style: ComponentStyle? = null,
    val progressType: ProgressType = ProgressType.CIRCULAR,
    val progress: Float? = null, // null for indeterminate
    val label: String? = null
) : UIComponent()

enum class ProgressType {
    @SerializedName("circular") CIRCULAR,
    @SerializedName("linear") LINEAR
}

/**
 * Chip component for tags and filters
 */
data class ChipComponent(
    override val id: String = UUID.randomUUID().toString(),
    override val visible: Boolean = true,
    override val enabled: Boolean = true,
    override val style: ComponentStyle? = null,
    val text: String,
    val chipType: ChipType = ChipType.ASSIST,
    val icon: IconSpec? = null,
    val selected: Boolean = false,
    val onClick: UIAction? = null,
    val onDismiss: UIAction? = null
) : UIComponent()

enum class ChipType {
    @SerializedName("assist") ASSIST,
    @SerializedName("filter") FILTER,
    @SerializedName("input") INPUT,
    @SerializedName("suggestion") SUGGESTION
}

/**
 * Divider component
 */
data class DividerComponent(
    override val id: String = UUID.randomUUID().toString(),
    override val visible: Boolean = true,
    override val enabled: Boolean = true,
    override val style: ComponentStyle? = null,
    val vertical: Boolean = false
) : UIComponent()

/**
 * Spacer component for layout spacing
 */
data class SpacerComponent(
    override val id: String = UUID.randomUUID().toString(),
    override val visible: Boolean = true,
    override val enabled: Boolean = true,
    override val style: ComponentStyle? = null,
    val height: Int? = null,
    val width: Int? = null,
    val flex: Float? = null
) : UIComponent()

/**
 * Container component for grouping with layout
 */
data class ContainerComponent(
    override val id: String = UUID.randomUUID().toString(),
    override val visible: Boolean = true,
    override val enabled: Boolean = true,
    override val style: ComponentStyle? = null,
    val children: List<UIComponent>,
    val layout: LayoutSpec = LayoutSpec()
) : UIComponent()

/**
 * Form component for structured data input
 */
data class FormComponent(
    override val id: String = UUID.randomUUID().toString(),
    override val visible: Boolean = true,
    override val enabled: Boolean = true,
    override val style: ComponentStyle? = null,
    val fields: List<UIComponent>,
    val submitButton: ButtonComponent? = null,
    val onSubmit: UIAction? = null
) : UIComponent()

/**
 * Markdown component for rich text
 */
data class MarkdownComponent(
    override val id: String = UUID.randomUUID().toString(),
    override val visible: Boolean = true,
    override val enabled: Boolean = true,
    override val style: ComponentStyle? = null,
    val content: String
) : UIComponent()

/**
 * Code block component with syntax highlighting
 */
data class CodeBlockComponent(
    override val id: String = UUID.randomUUID().toString(),
    override val visible: Boolean = true,
    override val enabled: Boolean = true,
    override val style: ComponentStyle? = null,
    val code: String,
    val language: String? = null,
    val showLineNumbers: Boolean = true,
    val copyable: Boolean = true
) : UIComponent()

/**
 * Chart component for data visualization
 */
data class ChartComponent(
    override val id: String = UUID.randomUUID().toString(),
    override val visible: Boolean = true,
    override val enabled: Boolean = true,
    override val style: ComponentStyle? = null,
    val chartType: ChartComponentType,
    val data: ChartDataSpec,
    val title: String? = null
) : UIComponent()

enum class ChartComponentType {
    @SerializedName("line") LINE,
    @SerializedName("bar") BAR,
    @SerializedName("pie") PIE,
    @SerializedName("donut") DONUT,
    @SerializedName("scatter") SCATTER
}

data class ChartDataSpec(
    val labels: List<String> = emptyList(),
    val datasets: List<DatasetSpec> = emptyList()
)

data class DatasetSpec(
    val label: String,
    val values: List<Float>,
    val color: String? = null
)

/**
 * Table component
 */
data class TableComponent(
    override val id: String = UUID.randomUUID().toString(),
    override val visible: Boolean = true,
    override val enabled: Boolean = true,
    override val style: ComponentStyle? = null,
    val headers: List<String>,
    val rows: List<List<String>>,
    val title: String? = null,
    val sortable: Boolean = false
) : UIComponent()

// ==================== Styling ====================

data class ComponentStyle(
    val padding: PaddingSpec? = null,
    val margin: PaddingSpec? = null,
    val backgroundColor: String? = null,
    val textColor: String? = null,
    val borderRadius: Float? = null,
    val borderColor: String? = null,
    val borderWidth: Float? = null,
    val width: DimensionSpec? = null,
    val height: DimensionSpec? = null,
    val minWidth: DimensionSpec? = null,
    val minHeight: DimensionSpec? = null,
    val maxWidth: DimensionSpec? = null,
    val maxHeight: DimensionSpec? = null,
    val alignment: AlignmentSpec? = null,
    val opacity: Float? = null
)

data class PaddingSpec(
    val all: Int? = null,
    val horizontal: Int? = null,
    val vertical: Int? = null,
    val start: Int? = null,
    val end: Int? = null,
    val top: Int? = null,
    val bottom: Int? = null
)

data class DimensionSpec(
    val value: Float,
    val unit: DimensionUnit = DimensionUnit.DP
)

enum class DimensionUnit {
    @SerializedName("dp") DP,
    @SerializedName("percent") PERCENT,
    @SerializedName("wrap") WRAP,
    @SerializedName("fill") FILL
}

data class AlignmentSpec(
    val horizontal: HorizontalAlignment = HorizontalAlignment.START,
    val vertical: VerticalAlignment = VerticalAlignment.TOP
)

enum class HorizontalAlignment {
    @SerializedName("start") START,
    @SerializedName("center") CENTER,
    @SerializedName("end") END
}

enum class VerticalAlignment {
    @SerializedName("top") TOP,
    @SerializedName("center") CENTER,
    @SerializedName("bottom") BOTTOM
}

// ==================== Layout ====================

data class LayoutSpec(
    val type: LayoutType = LayoutType.COLUMN,
    val spacing: Int = 8,
    val horizontalAlignment: HorizontalAlignment = HorizontalAlignment.START,
    val verticalAlignment: VerticalAlignment = VerticalAlignment.TOP,
    val scrollable: Boolean = false
)

enum class LayoutType {
    @SerializedName("column") COLUMN,
    @SerializedName("row") ROW,
    @SerializedName("stack") STACK,
    @SerializedName("grid") GRID
}

// ==================== Actions ====================

sealed class UIAction {
    abstract val actionId: String
}

/**
 * Navigate to another screen/route
 */
data class NavigateAction(
    override val actionId: String = UUID.randomUUID().toString(),
    val route: String,
    val params: Map<String, String> = emptyMap(),
    val clearStack: Boolean = false
) : UIAction()

/**
 * Send a message to the LLM
 */
data class SendMessageAction(
    override val actionId: String = UUID.randomUUID().toString(),
    val message: String,
    val includeFormData: Boolean = false,
    val formId: String? = null
) : UIAction()

/**
 * Call an MCP tool
 */
data class CallToolAction(
    override val actionId: String = UUID.randomUUID().toString(),
    val toolName: String,
    val arguments: Map<String, Any> = emptyMap()
) : UIAction()

/**
 * Update component state
 */
data class UpdateStateAction(
    override val actionId: String = UUID.randomUUID().toString(),
    val componentId: String,
    val updates: Map<String, Any>
) : UIAction()

/**
 * Submit form data
 */
data class SubmitFormAction(
    override val actionId: String = UUID.randomUUID().toString(),
    val formId: String,
    val targetAction: UIAction? = null
) : UIAction()

/**
 * Open external URL
 */
data class OpenUrlAction(
    override val actionId: String = UUID.randomUUID().toString(),
    val url: String,
    val external: Boolean = true
) : UIAction()

/**
 * Show dialog/modal
 */
data class ShowDialogAction(
    override val actionId: String = UUID.randomUUID().toString(),
    val title: String? = null,
    val content: List<UIComponent>,
    val actions: List<ButtonComponent> = emptyList(),
    val dismissible: Boolean = true
) : UIAction()

/**
 * Dismiss dialog
 */
data class DismissDialogAction(
    override val actionId: String = UUID.randomUUID().toString()
) : UIAction()

/**
 * Show snackbar/toast
 */
data class ShowSnackbarAction(
    override val actionId: String = UUID.randomUUID().toString(),
    val message: String,
    val actionLabel: String? = null,
    val onAction: UIAction? = null,
    val duration: SnackbarDuration = SnackbarDuration.SHORT
) : UIAction()

enum class SnackbarDuration {
    @SerializedName("short") SHORT,
    @SerializedName("long") LONG,
    @SerializedName("indefinite") INDEFINITE
}

/**
 * Copy text to clipboard
 */
data class CopyToClipboardAction(
    override val actionId: String = UUID.randomUUID().toString(),
    val text: String,
    val showConfirmation: Boolean = true
) : UIAction()

/**
 * Custom action for extensibility
 */
data class CustomAction(
    override val actionId: String = UUID.randomUUID().toString(),
    val type: String,
    val payload: Map<String, Any> = emptyMap()
) : UIAction()

// ==================== Icons ====================

data class IconSpec(
    val name: String,
    val iconType: IconType = IconType.MATERIAL,
    val size: Int = 24,
    val tint: String? = null
)

enum class IconType {
    @SerializedName("material") MATERIAL,
    @SerializedName("url") URL
}

// ==================== Validation ====================

data class ValidationRule(
    val required: Boolean = false,
    val minLength: Int? = null,
    val maxLength: Int? = null,
    val pattern: String? = null,
    val errorMessage: String? = null
)
