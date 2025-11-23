package com.mcpclient.examples.domain.model

/**
 * Domain model representing a Tool.
 *
 * Domain models are pure Kotlin classes that:
 * - Represent business concepts
 * - Are independent of frameworks (no Android dependencies)
 * - Can contain business logic methods
 * - Are used by Use Cases and UI layer
 */
data class Tool(
    val name: String,
    val description: String,
    val inputSchema: ToolInputSchema?
) {
    /**
     * Check if tool requires any parameters
     */
    fun requiresParameters(): Boolean {
        return inputSchema?.parameters?.isNotEmpty() == true
    }

    /**
     * Get list of required parameter names
     */
    fun getRequiredParameters(): List<String> {
        return inputSchema?.required ?: emptyList()
    }

    /**
     * Validate if provided arguments satisfy required parameters
     */
    fun validateArguments(arguments: Map<String, Any>): ValidationResult {
        val missingParams = getRequiredParameters().filter { !arguments.containsKey(it) }

        return if (missingParams.isEmpty()) {
            ValidationResult.Valid
        } else {
            ValidationResult.Invalid(
                "Missing required parameters: ${missingParams.joinToString(", ")}"
            )
        }
    }
}

/**
 * Tool input schema definition
 */
data class ToolInputSchema(
    val type: String,
    val parameters: List<ToolParameter>,
    val required: List<String>
)

/**
 * Individual tool parameter definition
 */
data class ToolParameter(
    val name: String,
    val type: String,
    val description: String?,
    val isRequired: Boolean,
    val enumValues: List<String>? = null,
    val default: Any? = null
) {
    /**
     * Check if parameter has enum constraints
     */
    fun hasEnumConstraint(): Boolean = !enumValues.isNullOrEmpty()

    /**
     * Validate a value against this parameter
     */
    fun validateValue(value: Any?): Boolean {
        if (value == null) return !isRequired

        return when (type) {
            "string" -> value is String
            "number", "integer" -> value is Number
            "boolean" -> value is Boolean
            "array" -> value is List<*>
            "object" -> value is Map<*, *>
            else -> true
        }
    }
}

/**
 * Validation result sealed class
 */
sealed class ValidationResult {
    data object Valid : ValidationResult()
    data class Invalid(val message: String) : ValidationResult()
}

/**
 * Tool execution result
 */
data class ToolResult(
    val toolName: String,
    val content: List<ContentItem>,
    val isError: Boolean,
    val executedAt: Long
) {
    /**
     * Check if result has any content
     */
    fun hasContent(): Boolean = content.isNotEmpty()

    /**
     * Get text content only
     */
    fun getTextContent(): List<String> {
        return content.filterIsInstance<ContentItem.Text>().map { it.text }
    }
}

/**
 * Content item sealed class for type-safe content handling
 */
sealed class ContentItem {
    data class Text(val text: String) : ContentItem()
    data class Image(val url: String, val mimeType: String?) : ContentItem()
    data class Resource(val uri: String, val text: String?) : ContentItem()
}
