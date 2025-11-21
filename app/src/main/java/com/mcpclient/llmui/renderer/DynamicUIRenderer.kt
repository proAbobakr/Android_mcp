package com.mcpclient.llmui.renderer

import android.graphics.Color
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.mcpclient.llmui.models.*

/**
 * Dynamic UI Renderer
 *
 * Renders UI components based on LLM-specified schemas
 */

@Composable
fun DynamicUIRenderer(
    component: UIComponent,
    onAction: (UIAction) -> Unit,
    formState: MutableMap<String, Any> = remember { mutableStateMapOf() },
    modifier: Modifier = Modifier
) {
    if (!component.visible) return

    val styledModifier = modifier.applyStyle(component.style)

    when (component) {
        is TextComponent -> TextComponentRenderer(component, styledModifier)
        is ButtonComponent -> ButtonComponentRenderer(component, onAction, styledModifier)
        is InputComponent -> InputComponentRenderer(component, onAction, formState, styledModifier)
        is ImageComponent -> ImageComponentRenderer(component, onAction, styledModifier)
        is CardComponent -> CardComponentRenderer(component, onAction, formState, styledModifier)
        is ListComponent -> ListComponentRenderer(component, onAction, formState, styledModifier)
        is SelectionComponent -> SelectionComponentRenderer(component, onAction, formState, styledModifier)
        is DropdownComponent -> DropdownComponentRenderer(component, onAction, formState, styledModifier)
        is ProgressComponent -> ProgressComponentRenderer(component, styledModifier)
        is ChipComponent -> ChipComponentRenderer(component, onAction, styledModifier)
        is DividerComponent -> DividerComponentRenderer(component, styledModifier)
        is SpacerComponent -> SpacerComponentRenderer(component, styledModifier)
        is ContainerComponent -> ContainerComponentRenderer(component, onAction, formState, styledModifier)
        is FormComponent -> FormComponentRenderer(component, onAction, formState, styledModifier)
        is MarkdownComponent -> MarkdownComponentRenderer(component, styledModifier)
        is CodeBlockComponent -> CodeBlockComponentRenderer(component, onAction, styledModifier)
        is ChartComponent -> ChartComponentRenderer(component, styledModifier)
        is TableComponent -> TableComponentRenderer(component, styledModifier)
    }
}

// ==================== Component Renderers ====================

@Composable
fun TextComponentRenderer(
    component: TextComponent,
    modifier: Modifier = Modifier
) {
    val textStyle = when (component.textType) {
        TextType.TITLE -> MaterialTheme.typography.titleLarge
        TextType.SUBTITLE -> MaterialTheme.typography.titleMedium
        TextType.BODY -> MaterialTheme.typography.bodyLarge
        TextType.CAPTION -> MaterialTheme.typography.bodySmall
        TextType.LABEL -> MaterialTheme.typography.labelMedium
        TextType.HEADING1 -> MaterialTheme.typography.headlineLarge
        TextType.HEADING2 -> MaterialTheme.typography.headlineMedium
        TextType.HEADING3 -> MaterialTheme.typography.headlineSmall
        TextType.CODE -> MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace)
    }

    val content = @Composable {
        Text(
            text = component.text,
            style = textStyle,
            maxLines = component.maxLines ?: Int.MAX_VALUE,
            overflow = TextOverflow.Ellipsis,
            modifier = modifier
        )
    }

    if (component.selectable) {
        SelectionContainer { content() }
    } else {
        content()
    }
}

@Composable
fun ButtonComponentRenderer(
    component: ButtonComponent,
    onAction: (UIAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val icon: @Composable (() -> Unit)? = component.icon?.let { iconSpec ->
        @Composable {
            Icon(
                imageVector = getIconByName(iconSpec.name),
                contentDescription = null,
                modifier = Modifier.size(iconSpec.size.dp)
            )
        }
    }

    val content: @Composable RowScope.() -> Unit = {
        if (component.loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = LocalContentColor.current
            )
        } else {
            icon?.invoke()
            if (icon != null && component.text.isNotEmpty()) {
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(component.text)
        }
    }

    val onClick = { if (component.enabled && !component.loading) onAction(component.action) }

    when (component.buttonType) {
        ButtonType.FILLED -> Button(
            onClick = onClick,
            enabled = component.enabled && !component.loading,
            modifier = modifier,
            content = content
        )
        ButtonType.OUTLINED -> OutlinedButton(
            onClick = onClick,
            enabled = component.enabled && !component.loading,
            modifier = modifier,
            content = content
        )
        ButtonType.TEXT -> TextButton(
            onClick = onClick,
            enabled = component.enabled && !component.loading,
            modifier = modifier,
            content = content
        )
        ButtonType.ELEVATED -> ElevatedButton(
            onClick = onClick,
            enabled = component.enabled && !component.loading,
            modifier = modifier,
            content = content
        )
        ButtonType.TONAL -> FilledTonalButton(
            onClick = onClick,
            enabled = component.enabled && !component.loading,
            modifier = modifier,
            content = content
        )
    }
}

@Composable
fun InputComponentRenderer(
    component: InputComponent,
    onAction: (UIAction) -> Unit,
    formState: MutableMap<String, Any>,
    modifier: Modifier = Modifier
) {
    var value by remember(component.id) {
        mutableStateOf(formState[component.id]?.toString() ?: component.value)
    }
    var isError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val keyboardType = when (component.inputType) {
        InputType.TEXT -> KeyboardType.Text
        InputType.NUMBER -> KeyboardType.Number
        InputType.EMAIL -> KeyboardType.Email
        InputType.PASSWORD -> KeyboardType.Password
        InputType.PHONE -> KeyboardType.Phone
        InputType.URL -> KeyboardType.Uri
        InputType.SEARCH -> KeyboardType.Text
    }

    val visualTransformation = if (component.inputType == InputType.PASSWORD) {
        PasswordVisualTransformation()
    } else {
        VisualTransformation.None
    }

    fun validate(text: String): Boolean {
        component.validation?.let { rule ->
            if (rule.required && text.isEmpty()) {
                errorMessage = rule.errorMessage ?: "This field is required"
                return false
            }
            rule.minLength?.let { min ->
                if (text.length < min) {
                    errorMessage = rule.errorMessage ?: "Minimum $min characters required"
                    return false
                }
            }
            rule.maxLength?.let { max ->
                if (text.length > max) {
                    errorMessage = rule.errorMessage ?: "Maximum $max characters allowed"
                    return false
                }
            }
            rule.pattern?.let { pattern ->
                if (!Regex(pattern).matches(text)) {
                    errorMessage = rule.errorMessage ?: "Invalid format"
                    return false
                }
            }
        }
        errorMessage = null
        return true
    }

    if (component.multiline) {
        OutlinedTextField(
            value = value,
            onValueChange = { newValue ->
                val limitedValue = component.maxLength?.let { newValue.take(it) } ?: newValue
                value = limitedValue
                formState[component.id] = limitedValue
                isError = !validate(limitedValue)
                component.onValueChange?.let { action ->
                    onAction(UpdateStateAction(componentId = component.id, updates = mapOf("value" to limitedValue)))
                }
            },
            label = component.label?.let { { Text(it) } },
            placeholder = component.placeholder?.let { { Text(it) } },
            modifier = modifier.fillMaxWidth().heightIn(min = 100.dp),
            enabled = component.enabled,
            isError = isError,
            supportingText = errorMessage?.let { { Text(it) } },
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            visualTransformation = visualTransformation,
            minLines = 3,
            maxLines = 10
        )
    } else {
        OutlinedTextField(
            value = value,
            onValueChange = { newValue ->
                val limitedValue = component.maxLength?.let { newValue.take(it) } ?: newValue
                value = limitedValue
                formState[component.id] = limitedValue
                isError = !validate(limitedValue)
                component.onValueChange?.let { action ->
                    onAction(UpdateStateAction(componentId = component.id, updates = mapOf("value" to limitedValue)))
                }
            },
            label = component.label?.let { { Text(it) } },
            placeholder = component.placeholder?.let { { Text(it) } },
            modifier = modifier.fillMaxWidth(),
            enabled = component.enabled,
            singleLine = true,
            isError = isError,
            supportingText = errorMessage?.let { { Text(it) } },
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            visualTransformation = visualTransformation,
            leadingIcon = component.leadingIcon?.let { icon ->
                { Icon(getIconByName(icon.name), contentDescription = null) }
            },
            trailingIcon = component.trailingIcon?.let { icon ->
                { Icon(getIconByName(icon.name), contentDescription = null) }
            }
        )
    }
}

@Composable
fun ImageComponentRenderer(
    component: ImageComponent,
    onAction: (UIAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val imageModifier = modifier
        .then(
            if (component.aspectRatio != null) {
                Modifier.aspectRatio(component.aspectRatio)
            } else {
                Modifier.heightIn(max = 400.dp)
            }
        )
        .then(
            if (component.onClick != null) {
                Modifier.clickable { onAction(component.onClick) }
            } else {
                Modifier
            }
        )
        .clip(RoundedCornerShape(8.dp))

    AsyncImage(
        model = component.url,
        contentDescription = component.contentDescription,
        modifier = imageModifier
    )
}

@Composable
fun CardComponentRenderer(
    component: CardComponent,
    onAction: (UIAction) -> Unit,
    formState: MutableMap<String, Any>,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (component.onClick != null) {
                    Modifier.clickable { onAction(component.onClick!!) }
                } else Modifier
            ),
        elevation = CardDefaults.cardElevation(defaultElevation = component.elevation.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            component.content.forEach { childComponent ->
                DynamicUIRenderer(
                    component = childComponent,
                    onAction = onAction,
                    formState = formState
                )
            }
        }
    }
}

@Composable
fun ListComponentRenderer(
    component: ListComponent,
    onAction: (UIAction) -> Unit,
    formState: MutableMap<String, Any>,
    modifier: Modifier = Modifier
) {
    when (component.listType) {
        ListType.VERTICAL -> {
            LazyColumn(
                modifier = modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(if (component.dividers) 0.dp else 8.dp)
            ) {
                items(component.items) { item ->
                    ListItemRenderer(item, onAction, formState)
                    if (component.dividers) {
                        HorizontalDivider()
                    }
                }
            }
        }
        ListType.HORIZONTAL -> {
            LazyRow(
                modifier = modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(component.items) { item ->
                    ListItemRenderer(item, onAction, formState)
                }
            }
        }
        ListType.GRID -> {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(component.items) { item ->
                    ListItemRenderer(item, onAction, formState)
                }
            }
        }
    }
}

@Composable
fun ListItemRenderer(
    item: ListItem,
    onAction: (UIAction) -> Unit,
    formState: MutableMap<String, Any>
) {
    ListItem(
        headlineContent = { Text(item.title) },
        supportingContent = item.subtitle?.let { { Text(it) } },
        leadingContent = item.leadingContent?.let {
            { DynamicUIRenderer(component = it, onAction = onAction, formState = formState) }
        },
        trailingContent = item.trailingContent?.let {
            { DynamicUIRenderer(component = it, onAction = onAction, formState = formState) }
        },
        modifier = if (item.onClick != null) {
            Modifier.clickable { onAction(item.onClick) }
        } else Modifier
    )
}

@Composable
fun SelectionComponentRenderer(
    component: SelectionComponent,
    onAction: (UIAction) -> Unit,
    formState: MutableMap<String, Any>,
    modifier: Modifier = Modifier
) {
    var selected by remember(component.id) {
        mutableStateOf(formState[component.id] as? Boolean ?: component.selected)
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        when (component.selectionType) {
            SelectionType.CHECKBOX -> {
                Checkbox(
                    checked = selected,
                    onCheckedChange = { isChecked ->
                        selected = isChecked
                        formState[component.id] = isChecked
                        component.onSelectionChange?.let { onAction(it) }
                    },
                    enabled = component.enabled
                )
            }
            SelectionType.RADIO -> {
                RadioButton(
                    selected = selected,
                    onClick = {
                        selected = !selected
                        formState[component.id] = selected
                        component.onSelectionChange?.let { onAction(it) }
                    },
                    enabled = component.enabled
                )
            }
            SelectionType.SWITCH -> {
                Switch(
                    checked = selected,
                    onCheckedChange = { isChecked ->
                        selected = isChecked
                        formState[component.id] = isChecked
                        component.onSelectionChange?.let { onAction(it) }
                    },
                    enabled = component.enabled
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = component.label,
            modifier = Modifier.clickable(enabled = component.enabled) {
                selected = !selected
                formState[component.id] = selected
                component.onSelectionChange?.let { onAction(it) }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropdownComponentRenderer(
    component: DropdownComponent,
    onAction: (UIAction) -> Unit,
    formState: MutableMap<String, Any>,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    var selectedOption by remember(component.id) {
        mutableStateOf(
            component.options.find { it.value == (formState[component.id] ?: component.selectedValue) }
        )
    }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { if (component.enabled) expanded = it },
        modifier = modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = selectedOption?.label ?: component.placeholder ?: "",
            onValueChange = {},
            readOnly = true,
            label = component.label?.let { { Text(it) } },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.menuAnchor().fillMaxWidth(),
            enabled = component.enabled
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            component.options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option.label) },
                    onClick = {
                        selectedOption = option
                        formState[component.id] = option.value
                        expanded = false
                        component.onSelect?.let { onAction(it) }
                    },
                    leadingIcon = option.icon?.let {
                        { Icon(getIconByName(it.name), contentDescription = null) }
                    }
                )
            }
        }
    }
}

@Composable
fun ProgressComponentRenderer(
    component: ProgressComponent,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        when (component.progressType) {
            ProgressType.CIRCULAR -> {
                if (component.progress != null) {
                    CircularProgressIndicator(progress = { component.progress })
                } else {
                    CircularProgressIndicator()
                }
            }
            ProgressType.LINEAR -> {
                if (component.progress != null) {
                    LinearProgressIndicator(
                        progress = { component.progress },
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
            }
        }
        component.label?.let {
            Spacer(modifier = Modifier.height(8.dp))
            Text(it, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
fun ChipComponentRenderer(
    component: ChipComponent,
    onAction: (UIAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val icon: @Composable (() -> Unit)? = component.icon?.let {
        { Icon(getIconByName(it.name), contentDescription = null, modifier = Modifier.size(18.dp)) }
    }

    when (component.chipType) {
        ChipType.ASSIST -> AssistChip(
            onClick = { component.onClick?.let { onAction(it) } },
            label = { Text(component.text) },
            leadingIcon = icon,
            enabled = component.enabled,
            modifier = modifier
        )
        ChipType.FILTER -> FilterChip(
            selected = component.selected,
            onClick = { component.onClick?.let { onAction(it) } },
            label = { Text(component.text) },
            leadingIcon = icon,
            enabled = component.enabled,
            modifier = modifier
        )
        ChipType.INPUT -> InputChip(
            selected = component.selected,
            onClick = { component.onClick?.let { onAction(it) } },
            label = { Text(component.text) },
            leadingIcon = icon,
            trailingIcon = component.onDismiss?.let {
                { IconButton(onClick = { onAction(it) }) {
                    Icon(Icons.Default.Close, contentDescription = "Remove")
                }}
            },
            enabled = component.enabled,
            modifier = modifier
        )
        ChipType.SUGGESTION -> SuggestionChip(
            onClick = { component.onClick?.let { onAction(it) } },
            label = { Text(component.text) },
            icon = icon,
            enabled = component.enabled,
            modifier = modifier
        )
    }
}

@Composable
fun DividerComponentRenderer(
    component: DividerComponent,
    modifier: Modifier = Modifier
) {
    if (component.vertical) {
        VerticalDivider(modifier = modifier)
    } else {
        HorizontalDivider(modifier = modifier)
    }
}

@Composable
fun SpacerComponentRenderer(
    component: SpacerComponent,
    modifier: Modifier = Modifier
) {
    val spacerModifier = modifier
        .then(component.height?.let { Modifier.height(it.dp) } ?: Modifier)
        .then(component.width?.let { Modifier.width(it.dp) } ?: Modifier)
        .then(component.flex?.let { Modifier.weight(it) } ?: Modifier)

    Spacer(modifier = spacerModifier)
}

@Composable
fun ContainerComponentRenderer(
    component: ContainerComponent,
    onAction: (UIAction) -> Unit,
    formState: MutableMap<String, Any>,
    modifier: Modifier = Modifier
) {
    val contentModifier = if (component.layout.scrollable) {
        when (component.layout.type) {
            LayoutType.COLUMN -> modifier.verticalScroll(rememberScrollState())
            LayoutType.ROW -> modifier.horizontalScroll(rememberScrollState())
            else -> modifier
        }
    } else modifier

    val arrangement = Arrangement.spacedBy(component.layout.spacing.dp)
    val horizontalAlignment = when (component.layout.horizontalAlignment) {
        HorizontalAlignment.START -> Alignment.Start
        HorizontalAlignment.CENTER -> Alignment.CenterHorizontally
        HorizontalAlignment.END -> Alignment.End
    }
    val verticalAlignment = when (component.layout.verticalAlignment) {
        VerticalAlignment.TOP -> Alignment.Top
        VerticalAlignment.CENTER -> Alignment.CenterVertically
        VerticalAlignment.BOTTOM -> Alignment.Bottom
    }

    when (component.layout.type) {
        LayoutType.COLUMN -> {
            Column(
                modifier = contentModifier,
                verticalArrangement = arrangement,
                horizontalAlignment = horizontalAlignment
            ) {
                component.children.forEach { child ->
                    DynamicUIRenderer(component = child, onAction = onAction, formState = formState)
                }
            }
        }
        LayoutType.ROW -> {
            Row(
                modifier = contentModifier,
                horizontalArrangement = arrangement,
                verticalAlignment = verticalAlignment
            ) {
                component.children.forEach { child ->
                    DynamicUIRenderer(component = child, onAction = onAction, formState = formState)
                }
            }
        }
        LayoutType.STACK -> {
            Box(modifier = contentModifier) {
                component.children.forEach { child ->
                    DynamicUIRenderer(component = child, onAction = onAction, formState = formState)
                }
            }
        }
        LayoutType.GRID -> {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = contentModifier,
                horizontalArrangement = arrangement,
                verticalArrangement = arrangement
            ) {
                items(component.children.size) { index ->
                    DynamicUIRenderer(
                        component = component.children[index],
                        onAction = onAction,
                        formState = formState
                    )
                }
            }
        }
    }
}

@Composable
fun FormComponentRenderer(
    component: FormComponent,
    onAction: (UIAction) -> Unit,
    formState: MutableMap<String, Any>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        component.fields.forEach { field ->
            DynamicUIRenderer(
                component = field,
                onAction = onAction,
                formState = formState
            )
        }

        component.submitButton?.let { submitBtn ->
            Spacer(modifier = Modifier.height(8.dp))
            DynamicUIRenderer(
                component = submitBtn.copy(
                    action = component.onSubmit ?: submitBtn.action
                ),
                onAction = { action ->
                    // Include form data with submit action
                    val submitAction = SubmitFormAction(
                        formId = component.id,
                        targetAction = action
                    )
                    onAction(submitAction)
                },
                formState = formState
            )
        }
    }
}

@Composable
fun MarkdownComponentRenderer(
    component: MarkdownComponent,
    modifier: Modifier = Modifier
) {
    // Simple markdown rendering - in production, use a proper markdown library
    Text(
        text = component.content,
        modifier = modifier,
        style = MaterialTheme.typography.bodyLarge
    )
}

@Composable
fun CodeBlockComponentRenderer(
    component: CodeBlockComponent,
    onAction: (UIAction) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                component.language?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (component.copyable) {
                    IconButton(
                        onClick = {
                            onAction(CopyToClipboardAction(text = component.code))
                        },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            Icons.Default.ContentCopy,
                            contentDescription = "Copy code",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            HorizontalDivider()

            SelectionContainer {
                Text(
                    text = if (component.showLineNumbers) {
                        component.code.lines().mapIndexed { index, line ->
                            "${(index + 1).toString().padStart(3)} | $line"
                        }.joinToString("\n")
                    } else {
                        component.code
                    },
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(12.dp),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
fun ChartComponentRenderer(
    component: ChartComponent,
    modifier: Modifier = Modifier
) {
    // Placeholder - reuse existing chart implementation
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            component.title?.let {
                Text(it, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
            }
            Text(
                "Chart: ${component.chartType}",
                style = MaterialTheme.typography.bodyMedium
            )
            // Integration with existing chart views from ContentRenderer.kt
        }
    }
}

@Composable
fun TableComponentRenderer(
    component: TableComponent,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            component.title?.let {
                Text(it, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Header row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .padding(8.dp)
            ) {
                component.headers.forEach { header ->
                    Text(
                        text = header,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }

            // Data rows
            component.rows.forEach { row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                ) {
                    row.forEach { cell ->
                        Text(
                            text = cell,
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                HorizontalDivider()
            }
        }
    }
}

// ==================== Helper Functions ====================

private fun Modifier.applyStyle(style: ComponentStyle?): Modifier {
    if (style == null) return this

    var modifier = this

    style.padding?.let { padding ->
        modifier = when {
            padding.all != null -> modifier.padding(padding.all.dp)
            padding.horizontal != null || padding.vertical != null ->
                modifier.padding(
                    horizontal = (padding.horizontal ?: 0).dp,
                    vertical = (padding.vertical ?: 0).dp
                )
            else -> modifier.padding(
                start = (padding.start ?: 0).dp,
                end = (padding.end ?: 0).dp,
                top = (padding.top ?: 0).dp,
                bottom = (padding.bottom ?: 0).dp
            )
        }
    }

    style.backgroundColor?.let { color ->
        parseColor(color)?.let { parsedColor ->
            modifier = modifier.background(androidx.compose.ui.graphics.Color(parsedColor))
        }
    }

    style.borderRadius?.let { radius ->
        modifier = modifier.clip(RoundedCornerShape(radius.dp))
    }

    return modifier
}

private fun parseColor(colorString: String): Int? {
    return try {
        Color.parseColor(colorString)
    } catch (e: Exception) {
        null
    }
}

private fun getIconByName(name: String): ImageVector {
    return when (name.lowercase()) {
        "add", "plus" -> Icons.Default.Add
        "arrow_back", "back" -> Icons.AutoMirrored.Filled.ArrowBack
        "check", "done" -> Icons.Default.Check
        "close", "cancel" -> Icons.Default.Close
        "delete", "remove" -> Icons.Default.Delete
        "edit", "pencil" -> Icons.Default.Edit
        "favorite", "heart" -> Icons.Default.Favorite
        "home" -> Icons.Default.Home
        "info" -> Icons.Default.Info
        "menu" -> Icons.Default.Menu
        "more_vert", "more" -> Icons.Default.MoreVert
        "person", "user" -> Icons.Default.Person
        "search" -> Icons.Default.Search
        "send" -> Icons.AutoMirrored.Filled.Send
        "settings" -> Icons.Default.Settings
        "share" -> Icons.Default.Share
        "star" -> Icons.Default.Star
        "warning", "alert" -> Icons.Default.Warning
        "refresh" -> Icons.Default.Refresh
        "copy", "content_copy" -> Icons.Default.ContentCopy
        "play", "play_arrow" -> Icons.Default.PlayArrow
        "pause" -> Icons.Default.Pause
        "stop" -> Icons.Default.Stop
        "email", "mail" -> Icons.Default.Email
        "phone", "call" -> Icons.Default.Phone
        "location", "place" -> Icons.Default.Place
        "calendar", "event" -> Icons.Default.DateRange
        "time", "schedule" -> Icons.Default.Schedule
        "notification", "notifications" -> Icons.Default.Notifications
        "lock" -> Icons.Default.Lock
        "visibility", "eye" -> Icons.Default.Visibility
        "visibility_off", "eye_off" -> Icons.Default.VisibilityOff
        "download" -> Icons.Default.Download
        "upload" -> Icons.Default.Upload
        "attach", "attachment" -> Icons.Default.AttachFile
        "link" -> Icons.Default.Link
        "image", "photo" -> Icons.Default.Image
        "camera" -> Icons.Default.CameraAlt
        "video", "videocam" -> Icons.Default.Videocam
        "mic", "microphone" -> Icons.Default.Mic
        "volume_up", "speaker" -> Icons.Default.VolumeUp
        "volume_off", "mute" -> Icons.Default.VolumeOff
        else -> Icons.Default.Circle
    }
}
