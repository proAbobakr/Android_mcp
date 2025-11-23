package com.mcpclient.examples.data.mapper

import com.mcpclient.examples.data.entity.ToolEntity
import com.mcpclient.examples.data.entity.ToolExecutionEntity
import com.mcpclient.examples.domain.model.Tool
import com.mcpclient.examples.domain.model.ToolInputSchema
import com.mcpclient.examples.domain.model.ToolParameter
import com.mcpclient.examples.domain.model.ToolResult
import com.mcpclient.examples.domain.model.ContentItem

/**
 * Mapper for converting between Data layer entities and Domain models.
 *
 * Mappers provide clean separation between layers:
 * - Data layer uses entities (database/network models)
 * - Domain layer uses domain models (business logic)
 * - UI layer uses UI models or domain models
 *
 * Benefits:
 * - Changes to API/DB don't affect domain/UI
 * - Each layer can evolve independently
 * - Clear data transformation logic
 */
class ToolMapper {

    /**
     * Convert ToolEntity (data layer) to Tool (domain model)
     */
    fun toDomain(entity: ToolEntity): Tool {
        return Tool(
            name = entity.name,
            description = entity.description ?: "",
            inputSchema = parseInputSchema(entity.inputSchema)
        )
    }

    /**
     * Convert Tool (domain model) to ToolEntity (data layer)
     */
    fun toEntity(domain: Tool): ToolEntity {
        return ToolEntity(
            name = domain.name,
            description = domain.description,
            inputSchema = domain.inputSchema?.let { schema ->
                buildInputSchemaMap(schema)
            }
        )
    }

    /**
     * Convert ToolExecutionEntity to ToolResult
     */
    fun toToolResult(entity: ToolExecutionEntity): ToolResult {
        return ToolResult(
            toolName = entity.toolName,
            content = entity.content.map { parseContentItem(it) },
            isError = entity.isError,
            executedAt = entity.timestamp
        )
    }

    /**
     * Parse input schema from raw map to domain model
     */
    @Suppress("UNCHECKED_CAST")
    private fun parseInputSchema(schemaMap: Map<String, Any>?): ToolInputSchema? {
        if (schemaMap == null) return null

        val properties = schemaMap["properties"] as? Map<String, Map<String, Any>> ?: emptyMap()
        val required = schemaMap["required"] as? List<String> ?: emptyList()

        val parameters = properties.map { (name, props) ->
            ToolParameter(
                name = name,
                type = props["type"]?.toString() ?: "string",
                description = props["description"]?.toString(),
                isRequired = required.contains(name),
                enumValues = (props["enum"] as? List<*>)?.mapNotNull { it?.toString() },
                default = props["default"]
            )
        }

        return ToolInputSchema(
            type = schemaMap["type"]?.toString() ?: "object",
            parameters = parameters,
            required = required
        )
    }

    /**
     * Build input schema map from domain model
     */
    private fun buildInputSchemaMap(schema: ToolInputSchema): Map<String, Any> {
        val properties = mutableMapOf<String, Map<String, Any>>()

        schema.parameters.forEach { param ->
            val propMap = mutableMapOf<String, Any>(
                "type" to param.type
            )
            param.description?.let { propMap["description"] = it }
            param.enumValues?.let { propMap["enum"] = it }
            param.default?.let { propMap["default"] = it }

            properties[param.name] = propMap
        }

        return mapOf(
            "type" to schema.type,
            "properties" to properties,
            "required" to schema.required
        )
    }

    /**
     * Parse content item from raw map
     */
    private fun parseContentItem(map: Map<String, Any>): ContentItem {
        val type = map["type"]?.toString() ?: "text"

        return when (type) {
            "text" -> ContentItem.Text(
                text = map["text"]?.toString() ?: ""
            )
            "image" -> ContentItem.Image(
                url = (map["data"] ?: map["url"])?.toString() ?: "",
                mimeType = map["mimeType"]?.toString()
            )
            "resource" -> ContentItem.Resource(
                uri = (map["resource"] as? Map<*, *>)?.get("uri")?.toString() ?: "",
                text = (map["resource"] as? Map<*, *>)?.get("text")?.toString()
            )
            else -> ContentItem.Text(text = map.toString())
        }
    }
}


// ============================================================================
// EXTENSION FUNCTIONS ALTERNATIVE (Kotlin idiomatic approach)
// ============================================================================

/**
 * Extension function to convert entity to domain model.
 * Alternative to using a Mapper class.
 */
fun ToolEntity.toDomainModel(): Tool {
    return Tool(
        name = this.name,
        description = this.description ?: "",
        inputSchema = null // Simplified for example
    )
}

/**
 * Extension function to convert list of entities
 */
fun List<ToolEntity>.toDomainModels(): List<Tool> {
    return this.map { it.toDomainModel() }
}

/**
 * Extension function to convert domain model to entity
 */
fun Tool.toEntity(): ToolEntity {
    return ToolEntity(
        name = this.name,
        description = this.description,
        inputSchema = null // Simplified for example
    )
}
