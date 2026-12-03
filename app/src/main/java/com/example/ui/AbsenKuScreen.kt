package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ListAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.EventBusy
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.AttendanceDateUtils
import com.example.data.AttendanceRecord
import com.example.ui.theme.Blue400
import com.example.ui.theme.Emerald400
import com.example.ui.theme.Emerald500
import com.example.ui.theme.PitchBlack
import com.example.ui.theme.Rose500
import com.example.ui.theme.Rose600
import com.example.ui.theme.ShojiSurface
import com.example.ui.theme.ShojiSurfaceElevated
import com.example.ui.theme.ShojiWoodBorder
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate300
import com.example.ui.theme.Slate400
import kotlinx.coroutines.delay

private enum class ActiveModal {
    NONE,
    EDIT_NAME,
    CANCEL_TODAY,
    CLEAR_HISTORY
}

@Composable
fun AbsenKuScreen(
    viewModel: AbsenKuViewModel,
    modifier: Modifier = Modifier
) {
    val currentTimeMillis by viewModel.currentTimeMillis.collectAsStateWithLifecycle()
    val displayName by viewModel.displayNameState.collectAsStateWithLifecycle()
    val recordsState by viewModel.recordsState.collectAsStateWithLifecycle()
    val isMutating by viewModel.isMutating.collectAsStateWithLifecycle()

    var activeModal by remember { mutableStateOf(ActiveModal.NONE) }
    var activeToast by remember { mutableStateOf<ToastFeedback?>(null) }

    LaunchedEffect(viewModel) {
        viewModel.toastEvent.collect { feedback ->
            activeToast = feedback
        }
    }

    LaunchedEffect(activeToast) {
        if (activeToast != null) {
            delay(3200L)
            activeToast = null
        }
    }

    val calendar = remember(currentTimeMillis) {
        AttendanceDateUtils.calendarFromMillis(currentTimeMillis)
    }
    val timeFormatted = remember(currentTimeMillis) {
        AttendanceDateUtils.formatTime(calendar)
    }
    val dateFormatted = remember(currentTimeMillis) {
        AttendanceDateUtils.formatDateIndonesian(calendar)
    }
    val todayKey = remember(currentTimeMillis) {
        AttendanceDateUtils.getTodayKey(calendar)
    }
    val currentMonthKey = remember(currentTimeMillis) {
        AttendanceDateUtils.getMonthKey(calendar)
    }
    val timezoneBadge = remember { AttendanceDateUtils.getTimezoneBadge() }

    val records = (recordsState as? UiState.Success<List<AttendanceRecord>>)?.data.orEmpty()
    val todayRecord = remember(records, todayKey) {
        records.firstOrNull { it.dateKey == todayKey }
    }
    val monthlyCount = remember(records, currentMonthKey) {
        records.count { it.monthKey == currentMonthKey }
    }
    val totalCount = records.size

    val statusBarInsets = WindowInsets.statusBars.asPaddingValues()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PitchBlack)
    ) {
        // Full-bleed peeking characters wallpaper anchored to bottom-end
        Image(
            painter = painterResource(id = R.drawable.bg_demon_slayer_theme),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = Alignment.BottomEnd,
            modifier = Modifier.fillMaxSize()
        )

        // Subtle left/top scrim so UI text stays legible while peeking characters on the right stay vivid
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.horizontalGradient(
                        0.0f to PitchBlack.copy(alpha = 0.65f),
                        0.55f to PitchBlack.copy(alpha = 0.28f),
                        1.0f to Color.Transparent
                    )
                )
        )

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWideScreen = maxWidth >= 720.dp

            if (isWideScreen) {
                // Expanded / Tablet Canonical Two-Pane Layout
                Column(modifier = Modifier.fillMaxSize()) {
                    AttendanceHeroHeader(
                        displayName = displayName,
                        timeFormatted = timeFormatted,
                        dateFormatted = dateFormatted,
                        timezoneBadge = timezoneBadge,
                        onEditNameClick = { activeModal = ActiveModal.EDIT_NAME },
                        topContentPadding = statusBarInsets
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 1120.dp)
                            .align(Alignment.CenterHorizontally)
                            .navigationBarsPadding()
                            .padding(24.dp),
                        horizontalArrangement = Arrangement.spacedBy(24.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(18.dp)
                        ) {
                            TodayAttendanceCard(
                                todayRecord = todayRecord,
                                timezoneBadge = timezoneBadge,
                                isMutating = isMutating,
                                onCheckInClick = {
                                    if (todayRecord == null) {
                                        viewModel.checkInToday()
                                    } else {
                                        activeModal = ActiveModal.CANCEL_TODAY
                                    }
                                }
                            )
                            StatsSummaryRow(
                                monthlyCount = monthlyCount,
                                totalCount = totalCount
                            )
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        ) {
                            HistoryHeaderRow(
                                hasRecords = records.isNotEmpty(),
                                onClearClick = { activeModal = ActiveModal.CLEAR_HISTORY }
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            HistoryContentList(
                                recordsState = recordsState,
                                todayKey = todayKey,
                                timezoneBadge = timezoneBadge,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            } else {
                // Mobile-First Compact Layout
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .navigationBarsPadding(),
                    contentPadding = PaddingValues(bottom = 84.dp)
                ) {
                    item(key = "hero_header") {
                        AttendanceHeroHeader(
                            displayName = displayName,
                            timeFormatted = timeFormatted,
                            dateFormatted = dateFormatted,
                            timezoneBadge = timezoneBadge,
                            onEditNameClick = { activeModal = ActiveModal.EDIT_NAME },
                            topContentPadding = statusBarInsets
                        )
                    }

                    item(key = "today_card") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp)
                                .padding(top = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            TodayAttendanceCard(
                                todayRecord = todayRecord,
                                timezoneBadge = timezoneBadge,
                                isMutating = isMutating,
                                onCheckInClick = {
                                    if (todayRecord == null) {
                                        viewModel.checkInToday()
                                    } else {
                                        activeModal = ActiveModal.CANCEL_TODAY
                                    }
                                },
                                modifier = Modifier.widthIn(max = 600.dp)
                            )
                        }
                    }

                    item(key = "stats_row") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp)
                                .padding(top = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            StatsSummaryRow(
                                monthlyCount = monthlyCount,
                                totalCount = totalCount,
                                modifier = Modifier.widthIn(max = 600.dp)
                            )
                        }
                    }

                    item(key = "history_header") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp)
                                .padding(top = 18.dp, bottom = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            HistoryHeaderRow(
                                hasRecords = records.isNotEmpty(),
                                onClearClick = { activeModal = ActiveModal.CLEAR_HISTORY },
                                modifier = Modifier.widthIn(max = 600.dp)
                            )
                        }
                    }

                    when (val state = recordsState) {
                        UiState.Loading -> {
                            item(key = "history_loading") {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(32.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(color = Emerald500)
                                }
                            }
                        }

                        is UiState.Error -> {
                            item(key = "history_error") {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 20.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    HistoryErrorCard(
                                        message = state.message,
                                        modifier = Modifier.widthIn(max = 600.dp)
                                    )
                                }
                            }
                        }

                        is UiState.Success -> {
                            if (state.data.isEmpty()) {
                                item(key = "history_empty") {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 20.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        EmptyHistoryCard(
                                            modifier = Modifier.widthIn(max = 600.dp)
                                        )
                                    }
                                }
                            } else {
                                items(
                                    items = state.data,
                                    key = { it.dateKey }
                                ) { record ->
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 20.dp, vertical = 5.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        AttendanceHistoryItem(
                                            record = record,
                                            isToday = record.dateKey == todayKey,
                                            timezoneBadge = timezoneBadge,
                                            modifier = Modifier.widthIn(max = 600.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Floating Toast Notification Banner
        AnimatedVisibility(
            visible = activeToast != null,
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            activeToast?.let { toast ->
                val icon = when (toast.kind) {
                    ToastKind.SUCCESS -> Icons.Rounded.CheckCircle
                    ToastKind.INFO -> Icons.Rounded.Info
                    ToastKind.ERROR -> Icons.Rounded.ErrorOutline
                }
                val iconTint = when (toast.kind) {
                    ToastKind.SUCCESS -> Emerald400
                    ToastKind.INFO -> Blue400
                    ToastKind.ERROR -> Rose500
                }
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = ShojiSurface.copy(alpha = 0.95f),
                    border = BorderStroke(1.dp, ShojiWoodBorder),
                    shadowElevation = 8.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = iconTint,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = toast.message,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }

    // Active Modals
    when (activeModal) {
        ActiveModal.NONE -> Unit
        ActiveModal.EDIT_NAME -> {
            EditNameDialog(
                currentName = displayName,
                onDismiss = { activeModal = ActiveModal.NONE },
                onConfirm = { newName ->
                    activeModal = ActiveModal.NONE
                    viewModel.updateDisplayName(newName)
                }
            )
        }

        ActiveModal.CANCEL_TODAY -> {
            ConfirmActionDialog(
                icon = Icons.Rounded.Refresh,
                iconTint = Rose500,
                iconBg = Rose500.copy(alpha = 0.18f),
                title = stringResource(R.string.modal_cancel_title),
                description = stringResource(R.string.modal_cancel_description),
                confirmText = stringResource(R.string.modal_cancel_confirm),
                confirmColor = Rose600,
                onDismiss = { activeModal = ActiveModal.NONE },
                onConfirm = {
                    activeModal = ActiveModal.NONE
                    viewModel.cancelTodayCheckIn(todayKey)
                }
            )
        }

        ActiveModal.CLEAR_HISTORY -> {
            ConfirmActionDialog(
                icon = Icons.Rounded.DeleteOutline,
                iconTint = Rose500,
                iconBg = Rose500.copy(alpha = 0.18f),
                title = stringResource(R.string.modal_clear_title),
                description = stringResource(R.string.modal_clear_description),
                confirmText = stringResource(R.string.modal_clear_confirm),
                confirmColor = Rose600,
                onDismiss = { activeModal = ActiveModal.NONE },
                onConfirm = {
                    activeModal = ActiveModal.NONE
                    viewModel.clearHistory()
                }
            )
        }
    }
}

@Composable
private fun HistoryHeaderRow(
    hasRecords: Boolean,
    onClearClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = PitchBlack.copy(alpha = 0.50f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ListAlt,
                    contentDescription = null,
                    tint = Slate300,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.history_section_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = Slate100
                )
            }

            if (hasRecords) {
                TextButton(
                    onClick = onClearClick,
                    colors = ButtonDefaults.textButtonColors(contentColor = Rose500),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("clear_history_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.action_clear_history),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun HistoryContentList(
    recordsState: UiState<List<AttendanceRecord>>,
    todayKey: String,
    timezoneBadge: String,
    modifier: Modifier = Modifier
) {
    when (recordsState) {
        UiState.Loading -> {
            Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Emerald500)
            }
        }

        is UiState.Error -> {
            HistoryErrorCard(message = recordsState.message, modifier = modifier)
        }

        is UiState.Success -> {
            if (recordsState.data.isEmpty()) {
                EmptyHistoryCard(modifier = modifier)
            } else {
                LazyColumn(
                    modifier = modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(
                        items = recordsState.data,
                        key = { it.dateKey }
                    ) { record ->
                        AttendanceHistoryItem(
                            record = record,
                            isToday = record.dateKey == todayKey,
                            timezoneBadge = timezoneBadge
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyHistoryCard(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = ShojiSurface.copy(alpha = 0.72f)
        ),
        border = BorderStroke(1.dp, ShojiWoodBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                modifier = Modifier.size(50.dp),
                shape = RoundedCornerShape(16.dp),
                color = ShojiSurfaceElevated
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.EventBusy,
                        contentDescription = null,
                        tint = Slate300,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.history_empty_title),
                style = MaterialTheme.typography.titleSmall,
                color = Slate100,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.history_empty_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = Slate400,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun HistoryErrorCard(
    message: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = ShojiSurface.copy(alpha = 0.85f)
        ),
        border = BorderStroke(1.dp, Rose500.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = null,
                tint = Rose500,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = Slate100
            )
        }
    }
}
