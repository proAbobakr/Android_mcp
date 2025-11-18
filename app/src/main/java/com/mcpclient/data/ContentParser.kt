package com.mcpclient.data

import com.google.gson.Gson
import com.google.gson.JsonParser
import com.mcpclient.models.*

object ContentParser {
    private val gson = Gson()

    fun parseContent(data: Any?): List<ContentItem> {
        return when (data) {
            is String -> parseStringContent(data)
            is Map<*, *> -> parseMapContent(data)
            is List<*> -> parseListContent(data)
            else -> listOf(
                ContentItem.TextContent(
                    id = System.currentTimeMillis().toString(),
                    text = data.toString()
                )
            )
        }
    }

    private fun parseStringContent(text: String): List<ContentItem> {
        // Try to detect if it's JSON
        return try {
            val jsonElement = JsonParser.parseString(text)
            if (jsonElement.isJsonObject || jsonElement.isJsonArray) {
                parseContent(gson.fromJson(text, Any::class.java))
            } else {
                listOf(createTextContent(text))
            }
        } catch (e: Exception) {
            // Not JSON, treat as plain text
            listOf(createTextContent(text))
        }
    }

    private fun parseMapContent(map: Map<*, *>): List<ContentItem> {
        val id = System.currentTimeMillis().toString()

        // Check for specific content types
        when {
            map.containsKey("type") -> {
                val type = map["type"] as? String
                return when (type) {
                    "image" -> listOf(parseImageContent(id, map))
                    "video" -> listOf(parseVideoContent(id, map))
                    "chart" -> listOf(parseChartContent(id, map))
                    "table" -> listOf(parseTableContent(id, map))
                    "code" -> listOf(parseCodeContent(id, map))
                    "link" -> listOf(parseLinkContent(id, map))
                    "list" -> listOf(parseListContentItem(id, map))
                    else -> listOf(createTextContent(gson.toJson(map)))
                }
            }
            // Check for chart-like data
            map.containsKey("labels") && map.containsKey("datasets") -> {
                return listOf(parseChartContent(id, map))
            }
            // Check for table-like data
            map.containsKey("headers") && map.containsKey("rows") -> {
                return listOf(parseTableContent(id, map))
            }
            // Check for image URL
            map.containsKey("imageUrl") || map.containsKey("image") -> {
                return listOf(parseImageContent(id, map))
            }
            // Default: convert to formatted text
            else -> {
                return listOf(createTextContent(formatMapAsText(map)))
            }
        }
    }

    private fun parseListContent(list: List<*>): List<ContentItem> {
        // Check if all items are similar types
        val firstItem = list.firstOrNull()

        return when {
            firstItem is Map<*, *> -> {
                // If it's a list of objects, parse each one
                list.mapIndexed { index, item ->
                    parseMapContent(item as Map<*, *>)
                }.flatten()
            }
            firstItem is String -> {
                // List of strings
                listOf(
                    ContentItem.ListContent(
                        id = System.currentTimeMillis().toString(),
                        items = list.filterIsInstance<String>(),
                        ordered = false
                    )
                )
            }
            else -> {
                // Mixed types, convert each to string
                listOf(
                    ContentItem.ListContent(
                        id = System.currentTimeMillis().toString(),
                        items = list.map { it.toString() },
                        ordered = false
                    )
                )
            }
        }
    }

    private fun parseImageContent(id: String, map: Map<*, *>): ContentItem.ImageContent {
        val url = (map["url"] ?: map["imageUrl"] ?: map["image"] ?: map["src"]) as? String ?: ""
        return ContentItem.ImageContent(
            id = id,
            url = url,
            caption = map["caption"] as? String ?: map["title"] as? String,
            width = (map["width"] as? Number)?.toInt(),
            height = (map["height"] as? Number)?.toInt()
        )
    }

    private fun parseVideoContent(id: String, map: Map<*, *>): ContentItem.VideoContent {
        val url = (map["url"] ?: map["videoUrl"] ?: map["src"]) as? String ?: ""
        return ContentItem.VideoContent(
            id = id,
            url = url,
            caption = map["caption"] as? String ?: map["title"] as? String,
            thumbnailUrl = map["thumbnail"] as? String
        )
    }

    private fun parseChartContent(id: String, map: Map<*, *>): ContentItem.ChartContent {
        val chartTypeStr = (map["chartType"] as? String)?.uppercase() ?: "BAR"
        val chartType = try {
            ChartType.valueOf(chartTypeStr)
        } catch (e: Exception) {
            ChartType.BAR
        }

        val labels = (map["labels"] as? List<*>)?.map { it.toString() } ?: emptyList()
        val datasetsMap = map["datasets"] as? List<*> ?: emptyList()

        val datasets = datasetsMap.mapNotNull { datasetItem ->
            val datasetMap = datasetItem as? Map<*, *> ?: return@mapNotNull null
            val values = (datasetMap["values"] as? List<*>)?.mapNotNull {
                (it as? Number)?.toFloat()
            } ?: emptyList()

            Dataset(
                label = datasetMap["label"] as? String ?: "",
                values = values,
                color = datasetMap["color"] as? String
            )
        }

        return ContentItem.ChartContent(
            id = id,
            chartType = chartType,
            data = ChartData(labels = labels, datasets = datasets),
            title = map["title"] as? String
        )
    }

    private fun parseTableContent(id: String, map: Map<*, *>): ContentItem.TableContent {
        val headers = (map["headers"] as? List<*>)?.map { it.toString() } ?: emptyList()
        val rowsList = map["rows"] as? List<*> ?: emptyList()

        val rows = rowsList.map { row ->
            (row as? List<*>)?.map { it.toString() } ?: emptyList()
        }

        return ContentItem.TableContent(
            id = id,
            headers = headers,
            rows = rows,
            title = map["title"] as? String
        )
    }

    private fun parseCodeContent(id: String, map: Map<*, *>): ContentItem.CodeContent {
        val code = (map["code"] ?: map["content"]) as? String ?: ""
        return ContentItem.CodeContent(
            id = id,
            code = code,
            language = map["language"] as? String
        )
    }

    private fun parseLinkContent(id: String, map: Map<*, *>): ContentItem.LinkContent {
        val url = (map["url"] ?: map["href"]) as? String ?: ""
        return ContentItem.LinkContent(
            id = id,
            url = url,
            title = (map["title"] ?: map["text"]) as? String ?: url,
            description = map["description"] as? String
        )
    }

    private fun parseListContentItem(id: String, map: Map<*, *>): ContentItem.ListContent {
        val items = (map["items"] as? List<*>)?.map { it.toString() } ?: emptyList()
        return ContentItem.ListContent(
            id = id,
            items = items,
            title = map["title"] as? String,
            ordered = map["ordered"] as? Boolean ?: false
        )
    }

    private fun createTextContent(text: String): ContentItem.TextContent {
        return ContentItem.TextContent(
            id = System.currentTimeMillis().toString(),
            text = text
        )
    }

    private fun formatMapAsText(map: Map<*, *>): String {
        return map.entries.joinToString("\n") { (key, value) ->
            "$key: ${formatValue(value)}"
        }
    }

    private fun formatValue(value: Any?): String {
        return when (value) {
            is Map<*, *> -> formatMapAsText(value)
            is List<*> -> value.joinToString(", ") { formatValue(it) }
            else -> value.toString()
        }
    }
}
