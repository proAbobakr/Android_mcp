package com.mcpclient.models

// Dynamic Content Models
sealed class ContentItem {
    abstract val id: String

    data class TextContent(
        override val id: String,
        val text: String,
        val style: TextStyle = TextStyle.NORMAL
    ) : ContentItem()

    data class ImageContent(
        override val id: String,
        val url: String,
        val caption: String? = null,
        val width: Int? = null,
        val height: Int? = null
    ) : ContentItem()

    data class VideoContent(
        override val id: String,
        val url: String,
        val caption: String? = null,
        val thumbnailUrl: String? = null
    ) : ContentItem()

    data class ListContent(
        override val id: String,
        val items: List<String>,
        val title: String? = null,
        val ordered: Boolean = false
    ) : ContentItem()

    data class ChartContent(
        override val id: String,
        val chartType: ChartType,
        val data: ChartData,
        val title: String? = null
    ) : ContentItem()

    data class TableContent(
        override val id: String,
        val headers: List<String>,
        val rows: List<List<String>>,
        val title: String? = null
    ) : ContentItem()

    data class CodeContent(
        override val id: String,
        val code: String,
        val language: String? = null
    ) : ContentItem()

    data class LinkContent(
        override val id: String,
        val url: String,
        val title: String,
        val description: String? = null
    ) : ContentItem()

    data class ErrorContent(
        override val id: String,
        val message: String,
        val details: String? = null
    ) : ContentItem()
}

enum class TextStyle {
    NORMAL, BOLD, ITALIC, HEADING1, HEADING2, HEADING3
}

enum class ChartType {
    LINE, BAR, PIE, SCATTER
}

data class ChartData(
    val labels: List<String>,
    val datasets: List<Dataset>
)

data class Dataset(
    val label: String,
    val values: List<Float>,
    val color: String? = null
)

// Tool Execution Result
data class ToolExecutionResult(
    val toolName: String,
    val content: List<ContentItem>,
    val isError: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

// Resource Content
data class ResourceContent(
    val uri: String,
    val mimeType: String?,
    val text: String? = null,
    val blob: String? = null // base64 encoded
)
