package com.mcpclient.examples.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mcpclient.examples.domain.model.Tool
import com.mcpclient.examples.ui.viewmodel.ToolListUiState

/**
 * Tool List Screen Composable
 *
 * This screen demonstrates:
 * - State hoisting pattern
 * - Event callbacks for user actions
 * - Handling different UI states (loading, error, success)
 * - Search functionality
 * - Pull-to-refresh pattern
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ToolListScreen(
    uiState: ToolListUiState,
    onToolClick: (Tool) -> Unit,
    onRefresh: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Available Tools") },
                actions = {
                    IconButton(onClick = onRefresh) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Search Bar
            SearchBar(
                query = searchQuery,
                onQueryChange = { query ->
                    searchQuery = query
                    onSearchQueryChange(query)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )

            // Content based on state
            Box(modifier = Modifier.fillMaxSize()) {
                when {
                    uiState.isLoading -> {
                        LoadingIndicator()
                    }
                    uiState.error != null -> {
                        ErrorMessage(
                            message = uiState.error,
                            onRetry = onRefresh
                        )
                    }
                    uiState.tools.isEmpty() -> {
                        EmptyState(message = "No tools available")
                    }
                    else -> {
                        ToolList(
                            tools = uiState.tools,
                            onToolClick = onToolClick
                        )
                    }
                }
            }
        }
    }
}

/**
 * Search Bar Component
 */
@Composable
private fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier,
        placeholder = { Text("Search tools...") },
        leadingIcon = {
            Icon(Icons.Default.Search, contentDescription = null)
        },
        singleLine = true,
        shape = MaterialTheme.shapes.medium
    )
}

/**
 * Tool List using LazyColumn for efficient scrolling
 */
@Composable
private fun ToolList(
    tools: List<Tool>,
    onToolClick: (Tool) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(
            items = tools,
            key = { it.name } // Stable keys for better performance
        ) { tool ->
            ToolCard(
                tool = tool,
                onClick = { onToolClick(tool) }
            )
        }
    }
}

/**
 * Individual Tool Card
 *
 * Demonstrates:
 * - Card with elevation and shape
 * - Row layout with icon
 * - Text overflow handling
 */
@Composable
fun ToolCard(
    tool: Tool,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = tool.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (tool.description.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = tool.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                // Show parameter info
                if (tool.requiresParameters()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${tool.inputSchema?.parameters?.size ?: 0} parameters",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = "Execute",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 8.dp)
            )
        }
    }
}

/**
 * Loading Indicator - Centered CircularProgressIndicator
 */
@Composable
private fun LoadingIndicator() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}

/**
 * Error Message with Retry Button
 */
@Composable
private fun ErrorMessage(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.error
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onRetry) {
            Text("Retry")
        }
    }
}

/**
 * Empty State Message
 */
@Composable
private fun EmptyState(
    message: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}


// ============================================================================
// PREVIEW EXAMPLES
// ============================================================================

/*
@Preview(showBackground = true)
@Composable
private fun ToolListScreenPreview() {
    MCPClientTheme {
        ToolListScreen(
            uiState = ToolListUiState(
                tools = listOf(
                    Tool("calculator", "Perform calculations", null),
                    Tool("weather", "Get weather information", null),
                    Tool("file_reader", "Read files from disk", null)
                ),
                isLoading = false,
                error = null
            ),
            onToolClick = {},
            onRefresh = {},
            onSearchQueryChange = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ToolCardPreview() {
    MCPClientTheme {
        ToolCard(
            tool = Tool(
                name = "calculator",
                description = "Perform mathematical calculations",
                inputSchema = null
            ),
            onClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun LoadingStatePreview() {
    MCPClientTheme {
        ToolListScreen(
            uiState = ToolListUiState(isLoading = true),
            onToolClick = {},
            onRefresh = {},
            onSearchQueryChange = {}
        )
    }
}
*/
