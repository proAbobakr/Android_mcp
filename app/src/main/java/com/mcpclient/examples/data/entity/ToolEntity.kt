package com.mcpclient.examples.data.entity

/**
 * Data layer entity representing a Tool from the MCP server.
 *
 * Entities are data layer models that represent:
 * - Database tables (Room)
 * - API responses
 * - Cache structures
 *
 * They should NOT be used directly in UI/Domain layers.
 * Use Mappers to convert to Domain models.
 */
data class ToolEntity(
    val name: String,
    val description: String?,
    val inputSchema: Map<String, Any>?
)

/**
 * Entity representing a Tool execution result
 */
data class ToolExecutionEntity(
    val toolName: String,
    val content: List<Map<String, Any>>,
    val isError: Boolean,
    val timestamp: Long
)

/**
 * Entity representing an MCP Resource
 */
data class ResourceEntity(
    val uri: String,
    val name: String?,
    val description: String?,
    val mimeType: String?
)

/**
 * Entity representing Resource content
 */
data class ResourceContentEntity(
    val uri: String,
    val mimeType: String?,
    val text: String?,
    val blob: String? // Base64 encoded
)


// ============================================================================
// ROOM ENTITY EXAMPLE (with annotations)
// ============================================================================

/*
@Entity(tableName = "tools")
data class ToolEntity(
    @PrimaryKey
    val name: String,

    @ColumnInfo(name = "description")
    val description: String?,

    @ColumnInfo(name = "input_schema")
    val inputSchema: Map<String, Any>? // Needs TypeConverter
)

@Entity(tableName = "tool_executions")
data class ToolExecutionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "tool_name")
    val toolName: String,

    @ColumnInfo(name = "content")
    val content: List<Map<String, Any>>, // Needs TypeConverter

    @ColumnInfo(name = "is_error")
    val isError: Boolean,

    @ColumnInfo(name = "timestamp")
    val timestamp: Long
)
*/
