package com.mcpclient.llmui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.mcpclient.llmui.models.*
import com.mcpclient.llmui.renderer.DynamicUIRenderer

/**
 * LLM Screen Renderer
 *
 * Renders complete screens specified by LLM responses,
 * including app bars, content, FABs, and navigation elements.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LLMScreenRenderer(
    screen: LLMScreen,
    onAction: (UIAction) -> Unit,
    formState: MutableMap<String, Any> = remember { mutableStateMapOf() },
    modifier: Modifier = Modifier
) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val snackbarHostState = remember { SnackbarHostState() }

    // Handle snackbar
    screen.snackbar?.let { snackbar ->
        LaunchedEffect(snackbar) {
            val result = snackbarHostState.showSnackbar(
                message = snackbar.message,
                actionLabel = snackbar.actionLabel,
                duration = when (snackbar.duration) {
                    SnackbarDuration.SHORT -> androidx.compose.material3.SnackbarDuration.Short
                    SnackbarDuration.LONG -> androidx.compose.material3.SnackbarDuration.Long
                    SnackbarDuration.INDEFINITE -> androidx.compose.material3.SnackbarDuration.Indefinite
                }
            )
            if (result == SnackbarResult.ActionPerformed) {
                snackbar.onAction?.let { onAction(it) }
            }
        }
    }

    // Main scaffold with optional drawer
    val content = @Composable { paddingValues: PaddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Main content
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                screen.components.forEach { component ->
                    DynamicUIRenderer(
                        component = component,
                        onAction = onAction,
                        formState = formState
                    )
                }
            }

            // Dialog overlay
            screen.dialog?.let { dialog ->
                AlertDialog(
                    onDismissRequest = {
                        if (dialog.dismissible) {
                            dialog.onDismiss?.let { onAction(it) }
                        }
                    },
                    title = dialog.title?.let { { Text(it) } },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            dialog.content.forEach { component ->
                                DynamicUIRenderer(
                                    component = component,
                                    onAction = onAction,
                                    formState = formState
                                )
                            }
                        }
                    },
                    confirmButton = {
                        dialog.actions.firstOrNull()?.let { button ->
                            DynamicUIRenderer(
                                component = button,
                                onAction = onAction,
                                formState = formState
                            )
                        }
                    },
                    dismissButton = {
                        dialog.actions.getOrNull(1)?.let { button ->
                            DynamicUIRenderer(
                                component = button,
                                onAction = onAction,
                                formState = formState
                            )
                        }
                    }
                )
            }
        }
    }

    if (screen.drawer != null) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                ModalDrawerSheet {
                    DrawerContent(
                        drawer = screen.drawer,
                        onAction = onAction
                    )
                }
            }
        ) {
            MainScaffold(
                screen = screen,
                onAction = onAction,
                snackbarHostState = snackbarHostState,
                onMenuClick = { /* Toggle drawer */ },
                modifier = modifier,
                content = content
            )
        }
    } else {
        MainScaffold(
            screen = screen,
            onAction = onAction,
            snackbarHostState = snackbarHostState,
            onMenuClick = null,
            modifier = modifier,
            content = content
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainScaffold(
    screen: LLMScreen,
    onAction: (UIAction) -> Unit,
    snackbarHostState: SnackbarHostState,
    onMenuClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    content: @Composable (PaddingValues) -> Unit
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            screen.appBar?.let { appBar ->
                LLMTopAppBar(
                    appBar = appBar,
                    onAction = onAction,
                    onMenuClick = onMenuClick
                )
            }
        },
        bottomBar = {
            screen.bottomBar?.let { bottomBar ->
                LLMBottomBar(
                    bottomBar = bottomBar,
                    onAction = onAction
                )
            }
        },
        floatingActionButton = {
            screen.floatingActionButton?.let { fab ->
                LLMFloatingActionButton(
                    fab = fab,
                    onAction = onAction
                )
            }
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        content = content
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LLMTopAppBar(
    appBar: AppBarSpec,
    onAction: (UIAction) -> Unit,
    onMenuClick: (() -> Unit)?
) {
    if (appBar.elevated) {
        TopAppBar(
            title = {
                Column {
                    appBar.title?.let { Text(it) }
                    appBar.subtitle?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            navigationIcon = {
                appBar.navigationIcon?.let { icon ->
                    IconButton(onClick = {
                        appBar.onNavigationClick?.let { onAction(it) }
                    }) {
                        Icon(
                            imageVector = getIconByName(icon.name),
                            contentDescription = null
                        )
                    }
                } ?: onMenuClick?.let {
                    IconButton(onClick = it) {
                        Icon(Icons.Default.Menu, contentDescription = "Menu")
                    }
                }
            },
            actions = {
                appBar.actions.forEach { action ->
                    IconButton(onClick = { onAction(action.onClick) }) {
                        Icon(
                            imageVector = getIconByName(action.icon.name),
                            contentDescription = action.contentDescription
                        )
                    }
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        )
    } else {
        TopAppBar(
            title = {
                Column {
                    appBar.title?.let { Text(it) }
                    appBar.subtitle?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            navigationIcon = {
                appBar.navigationIcon?.let { icon ->
                    IconButton(onClick = {
                        appBar.onNavigationClick?.let { onAction(it) }
                    }) {
                        Icon(
                            imageVector = getIconByName(icon.name),
                            contentDescription = null
                        )
                    }
                } ?: onMenuClick?.let {
                    IconButton(onClick = it) {
                        Icon(Icons.Default.Menu, contentDescription = "Menu")
                    }
                }
            },
            actions = {
                appBar.actions.forEach { action ->
                    IconButton(onClick = { onAction(action.onClick) }) {
                        Icon(
                            imageVector = getIconByName(action.icon.name),
                            contentDescription = action.contentDescription
                        )
                    }
                }
            }
        )
    }
}

@Composable
private fun LLMBottomBar(
    bottomBar: BottomBarSpec,
    onAction: (UIAction) -> Unit
) {
    NavigationBar {
        bottomBar.items.forEachIndexed { index, item ->
            NavigationBarItem(
                selected = index == bottomBar.selectedIndex,
                onClick = { onAction(item.onClick) },
                icon = {
                    BadgedBox(
                        badge = {
                            item.badge?.let { badge ->
                                if (badge.show) {
                                    if (badge.count != null) {
                                        Badge { Text(badge.count.toString()) }
                                    } else {
                                        Badge()
                                    }
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = getIconByName(item.icon.name),
                            contentDescription = item.label
                        )
                    }
                },
                label = { Text(item.label) }
            )
        }
    }
}

@Composable
private fun LLMFloatingActionButton(
    fab: FloatingActionButtonSpec,
    onAction: (UIAction) -> Unit
) {
    if (fab.extended && fab.text != null) {
        ExtendedFloatingActionButton(
            onClick = { onAction(fab.onClick) },
            icon = {
                Icon(
                    imageVector = getIconByName(fab.icon.name),
                    contentDescription = null
                )
            },
            text = { Text(fab.text) }
        )
    } else {
        FloatingActionButton(onClick = { onAction(fab.onClick) }) {
            Icon(
                imageVector = getIconByName(fab.icon.name),
                contentDescription = fab.text
            )
        }
    }
}

@Composable
private fun DrawerContent(
    drawer: DrawerSpec,
    onAction: (UIAction) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        // Header
        drawer.header?.let { header ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column {
                    header.title?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                    header.subtitle?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            HorizontalDivider()
        }

        // Items
        drawer.items.forEach { item ->
            NavigationDrawerItem(
                icon = item.icon?.let {
                    { Icon(getIconByName(it.name), contentDescription = null) }
                },
                label = { Text(item.label) },
                selected = item.id == drawer.selectedItemId,
                onClick = { onAction(item.onClick) },
                modifier = Modifier.padding(horizontal = 12.dp)
            )
            if (item.dividerAfter) {
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            }
        }
    }
}

// Icon mapping helper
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
        "settings" -> Icons.Default.Settings
        "share" -> Icons.Default.Share
        "star" -> Icons.Default.Star
        "refresh" -> Icons.Default.Refresh
        else -> Icons.Default.Circle
    }
}
