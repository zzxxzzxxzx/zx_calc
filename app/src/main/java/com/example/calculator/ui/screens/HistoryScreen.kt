package com.example.calculator.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.text.format.DateUtils
import android.view.HapticFeedbackConstants
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculator.model.HistoryItem
import com.example.calculator.ui.components.AnimatedCopyButton
import com.example.calculator.ui.components.BouncyIconButton
import com.example.ui.theme.LocalCalculatorColors
import com.example.ui.theme.LocalHapticEnabled
import com.example.ui.theme.Outfit
import com.example.ui.theme.ZxMotion

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun HistoryScreen(
    historyList: List<HistoryItem>,
    searchQuery: String = "",
    onSearchQueryChange: (String) -> Unit = {},
    onSelectHistoryItem: (HistoryItem, insertResult: Boolean) -> Unit,
    onTogglePin: (String) -> Unit = {},
    onUpdateNote: (String, String) -> Unit = { _, _ -> },
    onDeleteItem: (String) -> Unit = {},
    onClearHistory: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val colors = LocalCalculatorColors.current
    val scheme = MaterialTheme.colorScheme
    val context = LocalContext.current
    val view = LocalView.current
    val hapticEnabled = LocalHapticEnabled.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    var showClearConfirmation by remember { mutableStateOf(false) }
    var editingNoteItem by remember { mutableStateOf<HistoryItem?>(null) }
    var draftNote by remember { mutableStateOf("") }
    var pinnedOnly by remember { mutableStateOf(false) }

    val pinnedCount = remember(historyList) { historyList.count { it.isPinned } }

    val filteredHistory = remember(historyList, searchQuery, pinnedOnly) {
        val q = searchQuery.trim().lowercase()
        val matched = historyList.filter { item ->
            val matchesPin = !pinnedOnly || item.isPinned
            val matchesQuery = q.isEmpty() ||
                item.expression.lowercase().contains(q) ||
                item.result.lowercase().contains(q) ||
                item.note.lowercase().contains(q)
            matchesPin && matchesQuery
        }
        matched.sortedWith(compareByDescending<HistoryItem> { it.isPinned }.thenByDescending { it.timestamp })
    }

    val copyText = { text: String ->
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("Calculator History", text))
        Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
    }

    if (showClearConfirmation) {
        AlertDialog(
            onDismissRequest = { showClearConfirmation = false },
            shape = RoundedCornerShape(28.dp),
            icon = {
                Icon(
                    imageVector = Icons.Outlined.DeleteSweep,
                    contentDescription = null,
                    tint = scheme.error
                )
            },
            title = {
                Text(
                    text = "Clear history?",
                    fontFamily = Outfit,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "All saved expressions and results will be permanently removed.",
                    fontFamily = Outfit
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onClearHistory()
                        showClearConfirmation = false
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = scheme.error)
                ) {
                    Text("Clear all", fontFamily = Outfit, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirmation = false }) {
                    Text("Cancel", fontFamily = Outfit)
                }
            },
            containerColor = scheme.surfaceContainerHigh
        )
    }

    if (editingNoteItem != null) {
        AlertDialog(
            onDismissRequest = { editingNoteItem = null },
            shape = RoundedCornerShape(28.dp),
            icon = {
                Icon(
                    imageVector = Icons.Outlined.EditNote,
                    contentDescription = null,
                    tint = scheme.primary
                )
            },
            title = {
                Text(
                    text = "Add note",
                    fontFamily = Outfit,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                OutlinedTextField(
                    value = draftNote,
                    onValueChange = { draftNote = it },
                    placeholder = { Text("e.g. Electric bill, Dinner split", fontFamily = Outfit) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        editingNoteItem?.let { onUpdateNote(it.id, draftNote) }
                        editingNoteItem = null
                    }
                ) {
                    Text("Save", fontFamily = Outfit, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingNoteItem = null }) {
                    Text("Cancel", fontFamily = Outfit)
                }
            },
            containerColor = scheme.surfaceContainerHigh
        )
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection)
            .testTag("history_screen"),
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = colors.background,
        topBar = {
            LargeTopAppBar(
                title = {
                    Column {
                        Text(
                            text = "History",
                            fontFamily = Outfit,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                navigationIcon = {
                    BouncyIconButton(
                        onClick = onBack,
                        containerColor = scheme.surfaceContainerHigh,
                        contentColor = scheme.onSurface,
                        size = 40.dp,
                        testTag = "btn_back_history",
                        modifier = Modifier.padding(start = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                },
                actions = {
                    if (historyList.isNotEmpty()) {
                        FilledTonalButton(
                            onClick = { showClearConfirmation = true },
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = scheme.errorContainer.copy(alpha = 0.8f),
                                contentColor = scheme.onErrorContainer
                            ),
                            shape = CircleShape,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                            modifier = Modifier
                                .padding(end = 12.dp)
                                .height(36.dp)
                                .testTag("btn_clear_history_prompt")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteSweep,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                            Text(
                                text = "Clear",
                                fontFamily = Outfit,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                        }
                    }
                },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.largeTopAppBarColors(
                    containerColor = colors.background,
                    scrolledContainerColor = scheme.surfaceContainerLow,
                    titleContentColor = scheme.onSurface
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (historyList.isNotEmpty()) {
                // Pill search bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = {
                        Text(
                            text = "Search formula, result, or note…",
                            fontFamily = Outfit,
                            fontSize = 14.sp
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = null,
                            tint = scheme.onSurfaceVariant
                        )
                    },
                    trailingIcon = {
                        AnimatedVisibility(
                            visible = searchQuery.isNotEmpty(),
                            enter = scaleIn(ZxMotion.bouncySpring()) + fadeIn(),
                            exit = scaleOut() + fadeOut()
                        ) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(
                                    imageVector = Icons.Outlined.Close,
                                    contentDescription = "Clear search"
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(28.dp),
                    modifier = Modifier
                        .widthIn(max = 620.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .testTag("history_search_field")
                )

                // All / Pinned FilterChips
                Row(
                    modifier = Modifier
                        .widthIn(max = 620.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = !pinnedOnly,
                        onClick = { pinnedOnly = false },
                        label = {
                            Text("All (${historyList.size})", fontFamily = Outfit, fontWeight = FontWeight.Medium)
                        },
                        leadingIcon = if (!pinnedOnly) {
                            { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        } else null,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = scheme.primaryContainer,
                            selectedLabelColor = scheme.onPrimaryContainer,
                            selectedLeadingIconColor = scheme.onPrimaryContainer
                        ),
                        shape = RoundedCornerShape(14.dp)
                    )
                    FilterChip(
                        selected = pinnedOnly,
                        onClick = { pinnedOnly = true },
                        label = {
                            Text("Pinned ($pinnedCount)", fontFamily = Outfit, fontWeight = FontWeight.Medium)
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = if (pinnedOnly) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = scheme.tertiaryContainer,
                            selectedLabelColor = scheme.onTertiaryContainer,
                            selectedLeadingIconColor = scheme.onTertiaryContainer
                        ),
                        shape = RoundedCornerShape(14.dp)
                    )
                }
            }

            if (filteredHistory.isEmpty()) {
                val infiniteBreath = rememberInfiniteTransition(label = "empty_breath")
                val breathScale by infiniteBreath.animateFloat(
                    initialValue = 0.95f,
                    targetValue = 1.05f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(durationMillis = 1900),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "empty_scale"
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = scheme.primaryContainer.copy(alpha = 0.7f),
                            modifier = Modifier
                                .size(84.dp)
                                .graphicsLayer {
                                    scaleX = breathScale
                                    scaleY = breathScale
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (pinnedOnly) Icons.Outlined.PushPin else Icons.Outlined.History,
                                    contentDescription = null,
                                    tint = scheme.onPrimaryContainer,
                                    modifier = Modifier.size(38.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(18.dp))
                        Text(
                            text = when {
                                pinnedOnly -> "No pinned calculations"
                                searchQuery.isNotEmpty() -> "No matching calculations"
                                else -> "No calculations yet"
                            },
                            color = scheme.onSurface,
                            fontFamily = Outfit,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = when {
                                pinnedOnly -> "Pin your important formulas to keep them right at your fingertips."
                                searchQuery.isNotEmpty() -> "Try a different keyword or clear the search."
                                else -> "Completed calculations appear here so you can pin, note, swipe to delete, or reuse them."
                            },
                            color = scheme.onSurfaceVariant,
                            fontFamily = Outfit,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .widthIn(max = 620.dp)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredHistory, key = { it.id }) { item ->
                        val dismissState = rememberSwipeToDismissBoxState(
                            confirmValueChange = { value ->
                                if (value == SwipeToDismissBoxValue.EndToStart) {
                                    if (hapticEnabled) {
                                        view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                                    }
                                    onDeleteItem(item.id)
                                    true
                                } else {
                                    false
                                }
                            }
                        )

                        SwipeToDismissBox(
                            state = dismissState,
                            enableDismissFromStartToEnd = false,
                            modifier = Modifier.animateItem(
                                fadeInSpec = tween(220),
                                placementSpec = ZxMotion.offsetSpring,
                                fadeOutSpec = tween(180)
                            ),
                            backgroundContent = {
                                val crossed = dismissState.targetValue == SwipeToDismissBoxValue.EndToStart
                                val bgColor by animateColorAsState(
                                    targetValue = if (crossed) scheme.errorContainer else scheme.surfaceContainerHigh,
                                    animationSpec = ZxMotion.colorSpring,
                                    label = "swipe_delete_bg"
                                )
                                val iconScale by animateFloatAsState(
                                    targetValue = if (crossed) 1.25f else 0.85f,
                                    animationSpec = ZxMotion.bouncySpring(),
                                    label = "swipe_delete_scale"
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(22.dp))
                                        .background(bgColor)
                                        .padding(horizontal = 24.dp),
                                    contentAlignment = Alignment.CenterEnd
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.DeleteOutline,
                                        contentDescription = "Delete",
                                        tint = if (crossed) scheme.onErrorContainer else scheme.onSurfaceVariant,
                                        modifier = Modifier.scale(iconScale)
                                    )
                                }
                            }
                        ) {
                            HistoryCardEntry(
                                item = item,
                                onUseResult = { onSelectHistoryItem(item, true) },
                                onUseFormula = { onSelectHistoryItem(item, false) },
                                onCopy = { copyText("${item.expression} = ${item.result}") },
                                onTogglePin = { onTogglePin(item.id) },
                                onEditNote = {
                                    draftNote = item.note
                                    editingNoteItem = item
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryCardEntry(
    item: HistoryItem,
    onUseResult: () -> Unit,
    onUseFormula: () -> Unit,
    onCopy: () -> Unit,
    onTogglePin: () -> Unit,
    onEditNote: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val relativeTime = DateUtils.getRelativeTimeSpanString(
        item.timestamp,
        System.currentTimeMillis(),
        DateUtils.MINUTE_IN_MILLIS
    ).toString()

    val pinRotation by animateFloatAsState(
        targetValue = if (item.isPinned) 0f else 42f,
        animationSpec = ZxMotion.bouncySpring(),
        label = "pin_rotation"
    )
    val pinScale by animateFloatAsState(
        targetValue = if (item.isPinned) 1.15f else 1f,
        animationSpec = ZxMotion.bouncySpring(),
        label = "pin_scale"
    )
    val cardBg by animateColorAsState(
        targetValue = if (item.isPinned) scheme.surfaceContainerHigh else scheme.surfaceContainerLow,
        animationSpec = ZxMotion.colorSpring,
        label = "history_card_bg"
    )

    ElevatedCard(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = cardBg),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = if (item.isPinned) 2.dp else 0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("history_item_${item.id}")
    ) {
        Surface(
            color = cardBg,
            shape = RoundedCornerShape(22.dp),
            border = if (item.isPinned) BorderStroke(1.dp, scheme.tertiary.copy(alpha = 0.45f)) else null,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Header: pinned badge + relative time + action buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AnimatedVisibility(
                            visible = item.isPinned,
                            enter = scaleIn(ZxMotion.bouncySpring()) + fadeIn(),
                            exit = scaleOut() + fadeOut()
                        ) {
                            Surface(
                                color = scheme.tertiaryContainer,
                                shape = CircleShape
                            ) {
                                Text(
                                    text = "PINNED",
                                    color = scheme.onTertiaryContainer,
                                    fontFamily = Outfit,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = relativeTime,
                            color = scheme.onSurfaceVariant,
                            fontFamily = Outfit,
                            fontSize = 12.sp
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(
                            onClick = onTogglePin,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = if (item.isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                                contentDescription = "Pin calculation",
                                tint = if (item.isPinned) scheme.tertiary else scheme.onSurfaceVariant,
                                modifier = Modifier
                                    .size(18.dp)
                                    .rotate(pinRotation)
                                    .scale(pinScale)
                            )
                        }
                        IconButton(
                            onClick = onEditNote,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.EditNote,
                                contentDescription = "Edit note",
                                tint = if (item.note.isNotEmpty()) scheme.primary else scheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        AnimatedCopyButton(
                            onCopy = onCopy,
                            contentDescription = "Copy calculation",
                            size = 32.dp,
                            iconSize = 16.dp,
                            containerColor = scheme.surfaceContainerHighest.copy(alpha = 0.65f),
                            contentColor = scheme.onSurfaceVariant,
                            testTag = "btn_copy_history_${item.id}"
                        )
                    }
                }

                // Optional Note
                if (item.note.isNotEmpty()) {
                    Text(
                        text = item.note,
                        color = scheme.primary,
                        fontFamily = Outfit,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                // Expression & Result
                Text(
                    text = item.expression,
                    color = scheme.onSurfaceVariant,
                    fontFamily = Outfit,
                    fontSize = 16.sp,
                    style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum")
                )
                Text(
                    text = "= ${item.result}",
                    color = scheme.primary,
                    fontFamily = Outfit,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.headlineMedium.copy(fontFeatureSettings = "tnum")
                )

                // Quick Reuse Buttons
                Row(
                    modifier = Modifier.padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilledTonalButton(
                        onClick = onUseResult,
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Text("Use result", fontFamily = Outfit, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                    OutlinedButton(
                        onClick = onUseFormula,
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Text("Formula", fontFamily = Outfit, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }
}
