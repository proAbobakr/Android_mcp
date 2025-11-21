package com.mcpclient.llmui.parser

import com.google.gson.*
import com.google.gson.reflect.TypeToken
import com.mcpclient.llmui.models.*
import java.lang.reflect.Type

/**
 * LLM Response Parser
 *
 * Parses JSON responses from LLMs into UI component schemas.
 * Handles the polymorphic nature of UIComponent and UIAction types.
 */
class LLMResponseParser {

    private val gson: Gson by lazy {
        GsonBuilder()
            .registerTypeAdapter(UIComponent::class.java, UIComponentDeserializer())
            .registerTypeAdapter(UIAction::class.java, UIActionDeserializer())
            .create()
    }

    /**
     * Parse a complete LLM UI response
     */
    fun parseResponse(json: String): LLMUIResponse? {
        return try {
            gson.fromJson(json, LLMUIResponse::class.java)
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Parse a screen specification
     */
    fun parseScreen(json: String): LLMScreen? {
        return try {
            gson.fromJson(json, LLMScreen::class.java)
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Parse a list of components
     */
    fun parseComponents(json: String): List<UIComponent>? {
        return try {
            val type = object : TypeToken<List<UIComponent>>() {}.type
            gson.fromJson(json, type)
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Parse a single component
     */
    fun parseComponent(json: String): UIComponent? {
        return try {
            gson.fromJson(json, UIComponent::class.java)
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Serialize a component to JSON
     */
    fun serializeComponent(component: UIComponent): String {
        return gson.toJson(component)
    }

    /**
     * Serialize a screen to JSON
     */
    fun serializeScreen(screen: LLMScreen): String {
        return gson.toJson(screen)
    }
}

/**
 * Custom deserializer for UIComponent sealed class
 */
class UIComponentDeserializer : JsonDeserializer<UIComponent> {
    override fun deserialize(
        json: JsonElement,
        typeOfT: Type,
        context: JsonDeserializationContext
    ): UIComponent {
        val jsonObject = json.asJsonObject
        val type = jsonObject.get("type")?.asString ?: "text"

        return when (type.lowercase()) {
            "text" -> context.deserialize(json, TextComponent::class.java)
            "button" -> context.deserialize(json, ButtonComponent::class.java)
            "input" -> context.deserialize(json, InputComponent::class.java)
            "image" -> context.deserialize(json, ImageComponent::class.java)
            "card" -> context.deserialize(json, CardComponent::class.java)
            "list" -> context.deserialize(json, ListComponent::class.java)
            "selection", "checkbox", "radio", "switch" -> {
                val component = context.deserialize<SelectionComponent>(json, SelectionComponent::class.java)
                when (type.lowercase()) {
                    "checkbox" -> component.copy(selectionType = SelectionType.CHECKBOX)
                    "radio" -> component.copy(selectionType = SelectionType.RADIO)
                    "switch" -> component.copy(selectionType = SelectionType.SWITCH)
                    else -> component
                }
            }
            "dropdown", "select" -> context.deserialize(json, DropdownComponent::class.java)
            "progress" -> context.deserialize(json, ProgressComponent::class.java)
            "chip" -> context.deserialize(json, ChipComponent::class.java)
            "divider" -> context.deserialize(json, DividerComponent::class.java)
            "spacer" -> context.deserialize(json, SpacerComponent::class.java)
            "container", "column", "row", "stack", "grid" -> {
                val component = context.deserialize<ContainerComponent>(json, ContainerComponent::class.java)
                val layoutType = when (type.lowercase()) {
                    "column" -> LayoutType.COLUMN
                    "row" -> LayoutType.ROW
                    "stack" -> LayoutType.STACK
                    "grid" -> LayoutType.GRID
                    else -> component.layout.type
                }
                component.copy(layout = component.layout.copy(type = layoutType))
            }
            "form" -> context.deserialize(json, FormComponent::class.java)
            "markdown" -> context.deserialize(json, MarkdownComponent::class.java)
            "code", "codeblock" -> context.deserialize(json, CodeBlockComponent::class.java)
            "chart" -> context.deserialize(json, ChartComponent::class.java)
            "table" -> context.deserialize(json, TableComponent::class.java)
            else -> {
                // Default to text component
                TextComponent(
                    text = jsonObject.get("text")?.asString ?: json.toString()
                )
            }
        }
    }
}

/**
 * Custom deserializer for UIAction sealed class
 */
class UIActionDeserializer : JsonDeserializer<UIAction> {
    override fun deserialize(
        json: JsonElement,
        typeOfT: Type,
        context: JsonDeserializationContext
    ): UIAction {
        val jsonObject = json.asJsonObject
        val type = jsonObject.get("type")?.asString ?: "send_message"

        return when (type.lowercase()) {
            "navigate" -> context.deserialize(json, NavigateAction::class.java)
            "send_message", "message" -> context.deserialize(json, SendMessageAction::class.java)
            "call_tool", "tool" -> context.deserialize(json, CallToolAction::class.java)
            "update_state", "update" -> context.deserialize(json, UpdateStateAction::class.java)
            "submit_form", "submit" -> context.deserialize(json, SubmitFormAction::class.java)
            "open_url", "url" -> context.deserialize(json, OpenUrlAction::class.java)
            "show_dialog", "dialog" -> context.deserialize(json, ShowDialogAction::class.java)
            "dismiss_dialog" -> context.deserialize(json, DismissDialogAction::class.java)
            "show_snackbar", "snackbar", "toast" -> context.deserialize(json, ShowSnackbarAction::class.java)
            "copy", "clipboard" -> context.deserialize(json, CopyToClipboardAction::class.java)
            else -> context.deserialize(json, CustomAction::class.java)
        }
    }
}

/**
 * Builder helpers for creating UI components programmatically
 */
object UIComponentBuilder {

    fun text(
        text: String,
        textType: TextType = TextType.BODY,
        style: ComponentStyle? = null
    ) = TextComponent(text = text, textType = textType, style = style)

    fun heading(text: String, level: Int = 1) = TextComponent(
        text = text,
        textType = when (level) {
            1 -> TextType.HEADING1
            2 -> TextType.HEADING2
            else -> TextType.HEADING3
        }
    )

    fun button(
        text: String,
        action: UIAction,
        buttonType: ButtonType = ButtonType.FILLED,
        icon: String? = null
    ) = ButtonComponent(
        text = text,
        action = action,
        buttonType = buttonType,
        icon = icon?.let { IconSpec(name = it) }
    )

    fun input(
        label: String,
        id: String? = null,
        placeholder: String? = null,
        inputType: InputType = InputType.TEXT,
        required: Boolean = false
    ) = InputComponent(
        id = id ?: label.lowercase().replace(" ", "_"),
        label = label,
        placeholder = placeholder,
        inputType = inputType,
        validation = if (required) ValidationRule(required = true) else null
    )

    fun card(vararg content: UIComponent) = CardComponent(
        content = content.toList()
    )

    fun column(
        vararg children: UIComponent,
        spacing: Int = 8
    ) = ContainerComponent(
        children = children.toList(),
        layout = LayoutSpec(type = LayoutType.COLUMN, spacing = spacing)
    )

    fun row(
        vararg children: UIComponent,
        spacing: Int = 8
    ) = ContainerComponent(
        children = children.toList(),
        layout = LayoutSpec(type = LayoutType.ROW, spacing = spacing)
    )

    fun form(
        vararg fields: UIComponent,
        submitLabel: String = "Submit",
        onSubmit: UIAction
    ) = FormComponent(
        fields = fields.toList(),
        submitButton = ButtonComponent(
            text = submitLabel,
            action = onSubmit
        ),
        onSubmit = onSubmit
    )
}

/**
 * DSL for building UI screens
 */
class ScreenBuilder {
    private var title: String? = null
    private val components = mutableListOf<UIComponent>()
    private var appBar: AppBarSpec? = null
    private var fab: FloatingActionButtonSpec? = null
    private var bottomBar: BottomBarSpec? = null

    fun title(title: String) {
        this.title = title
    }

    fun appBar(builder: AppBarBuilder.() -> Unit) {
        appBar = AppBarBuilder().apply(builder).build()
    }

    fun component(component: UIComponent) {
        components.add(component)
    }

    fun text(text: String, textType: TextType = TextType.BODY) {
        components.add(TextComponent(text = text, textType = textType))
    }

    fun heading(text: String, level: Int = 1) {
        components.add(UIComponentBuilder.heading(text, level))
    }

    fun button(text: String, action: UIAction, buttonType: ButtonType = ButtonType.FILLED) {
        components.add(UIComponentBuilder.button(text, action, buttonType))
    }

    fun card(builder: CardBuilder.() -> Unit) {
        components.add(CardBuilder().apply(builder).build())
    }

    fun fab(icon: String, onClick: UIAction, text: String? = null) {
        fab = FloatingActionButtonSpec(
            icon = IconSpec(name = icon),
            onClick = onClick,
            text = text,
            extended = text != null
        )
    }

    fun build() = LLMScreen(
        title = title,
        components = components,
        appBar = appBar,
        floatingActionButton = fab,
        bottomBar = bottomBar
    )
}

class AppBarBuilder {
    var title: String? = null
    var subtitle: String? = null
    private val actions = mutableListOf<AppBarAction>()

    fun action(icon: String, onClick: UIAction, contentDescription: String? = null) {
        actions.add(AppBarAction(
            icon = IconSpec(name = icon),
            onClick = onClick,
            contentDescription = contentDescription
        ))
    }

    fun build() = AppBarSpec(
        title = title,
        subtitle = subtitle,
        actions = actions
    )
}

class CardBuilder {
    private val content = mutableListOf<UIComponent>()
    var onClick: UIAction? = null

    fun text(text: String, textType: TextType = TextType.BODY) {
        content.add(TextComponent(text = text, textType = textType))
    }

    fun button(text: String, action: UIAction, buttonType: ButtonType = ButtonType.FILLED) {
        content.add(UIComponentBuilder.button(text, action, buttonType))
    }

    fun component(component: UIComponent) {
        content.add(component)
    }

    fun build() = CardComponent(content = content, onClick = onClick)
}

fun screen(builder: ScreenBuilder.() -> Unit): LLMScreen {
    return ScreenBuilder().apply(builder).build()
}
