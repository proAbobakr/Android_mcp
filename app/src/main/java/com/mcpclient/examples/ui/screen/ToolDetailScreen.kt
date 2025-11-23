package com.mcpclient.examples.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.mcpclient.examples.domain.model.Tool
import com.mcpclient.examples.domain.model.ToolParameter
import com.mcpclient.examples.domain.model.ToolResult

/**
 * Tool Detail Screen
 *
 * Demonstrates:
 * - Dynamic form generation based on tool schema
 * - Form state management
 * - Different input types (text, number, dropdown)
 * - Execution result display
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ToolDetailScreen(
    tool: Tool,
    result: ToolResult?,
    isExecuting: Boolean,
    onExecute: (Map<String, Any>) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Form state - store parameter values
    var parameterValues by remember {
        mutableStateOf(
            tool.inputSchema?.parameters?.associate { param ->
                param.name to (param.default?.toString() ?: "")
            } ?: emptyMap()
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(tool.name) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    // Convert string values to appropriate types
                    val arguments = parameterValues.mapValues { (_, value) ->
                        value as Any
                    }
                    onExecute(arguments)
                },
                icon = {
                    if (isExecuting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                    }
                },
                text = { Text(if (isExecuting) "Executing..." else "Execute") },
                expanded = !isExecuting
            )
        }
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Tool Description
            if (tool.description.isNotBlank()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Text(
                        text = tool.description,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(16.dp)
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))
            }

            // Parameters Section
            if (tool.inputSchema?.parameters?.isNotEmpty() == true) {
                Text(
                    text = "Parameters",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(12.dp))

                tool.inputSchema.parameters.forEach { param ->
                    ParameterInput(
                        parameter = param,
                        value = parameterValues[param.name] ?: "",
                        onValueChange = { newValue ->
                            parameterValues = parameterValues + (param.name to newValue)
                        }
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }
            } else {
                Text(
                    text = "This tool doesn't require any parameters",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Result Section
            if (result != null) {
                Spacer(modifier = Modifier.height(24.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(16.dp))
                ResultSection(result = result)
            }

            // Extra padding for FAB
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

/**
 * Dynamic Parameter Input based on parameter type
 */
@Composable
private fun ParameterInput(
    parameter: ToolParameter,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        // Label with required indicator
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = parameter.name,
                style = MaterialTheme.typography.labelLarge
            )
            if (parameter.isRequired) {
                Text(
                    text = " *",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Description if available
        parameter.description?.let { description ->
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        // Input field based on parameter type
        when {
            parameter.hasEnumConstraint() -> {
                // Dropdown for enum values
                EnumDropdown(
                    options = parameter.enumValues!!,
                    selected = value,
                    onSelect = onValueChange
                )
            }
            parameter.type == "boolean" -> {
                // Switch for boolean
                BooleanSwitch(
                    checked = value.toBooleanStrictOrNull() ?: false,
                    onCheckedChange = { onValueChange(it.toString()) }
                )
            }
            parameter.type == "number" || parameter.type == "integer" -> {
                // Number input
                OutlinedTextField(
                    value = value,
                    onValueChange = onValueChange,
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    placeholder = { Text("Enter ${parameter.type}") }
                )
            }
            else -> {
                // Default text input
                OutlinedTextField(
                    value = value,
                    onValueChange = onValueChange,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = parameter.type != "string",
                    minLines = if (parameter.type == "string") 2 else 1,
                    placeholder = { Text("Enter value") }
                )
            }
        }
    }
}

/**
 * Dropdown for enum parameters
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EnumDropdown(
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = selected,
            onValueChange = {},
            readOnly = true,
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(),
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) }
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

/**
 * Boolean Switch input
 */
@Composable
private fun BooleanSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = if (checked) "True" else "False",
            style = MaterialTheme.typography.bodyMedium
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

/**
 * Result Section displaying execution output
 */
@Composable
private fun ResultSection(
    result: ToolResult,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Result",
                style = MaterialTheme.typography.titleMedium
            )
            if (result.isError) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(
                        text = "Error",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = if (result.isError)
                    MaterialTheme.colorScheme.errorContainer
                else
                    MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                result.getTextContent().forEach { text ->
                    Text(
                        text = text,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}
