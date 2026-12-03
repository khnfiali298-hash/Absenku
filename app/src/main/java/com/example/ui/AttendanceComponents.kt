package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AttendanceRecord
import com.example.ui.theme.Amber300
import com.example.ui.theme.Amber500
import com.example.ui.theme.Blue400
import com.example.ui.theme.Emerald300
import com.example.ui.theme.Emerald400
import com.example.ui.theme.Emerald500
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Emerald700
import com.example.ui.theme.PitchBlack
import com.example.ui.theme.RibbonPink
import com.example.ui.theme.ShojiSurface
import com.example.ui.theme.ShojiSurfaceElevated
import com.example.ui.theme.ShojiWoodBorder
import com.example.ui.theme.ShojiWoodMuted
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate300
import com.example.ui.theme.Slate400

@Composable
fun AttendanceHeroHeader(
    displayName: String,
    timeFormatted: String,
    dateFormatted: String,
    timezoneBadge: String,
    onEditNameClick: () -> Unit,
    modifier: Modifier = Modifier,
    topContentPadding: PaddingValues = PaddingValues(0.dp)
) {
    val initial = remember(displayName) {
        displayName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "K"
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        PitchBlack.copy(alpha = 0.85f),
                        PitchBlack.copy(alpha = 0.45f),
                        Color.Transparent
                    )
                )
            )
            .padding(topContentPadding)
            .padding(horizontal = 22.dp, vertical = 18.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Top Row: Avatar, User Name + Edit Pencil, AbsenKilat Tag
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier.size(44.dp),
                        shape = CircleShape,
                        color = ShojiSurface.copy(alpha = 0.86f),
                        border = BorderStroke(1.5.dp, RibbonPink.copy(alpha = 0.65f))
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = initial,
                                style = MaterialTheme.typography.titleLarge,
                                color = RibbonPink
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.welcome_greeting),
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate400
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = displayName,
                                style = MaterialTheme.typography.titleMedium,
                                color = Slate100,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            IconButton(
                                onClick = onEditNameClick,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("edit_name_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = stringResource(R.string.edit_name_content_description),
                                    tint = Slate300,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                Surface(
                    color = ShojiSurface.copy(alpha = 0.78f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, ShojiWoodBorder)
                ) {
                    Text(
                        text = stringResource(R.string.brand_tagline),
                        style = MaterialTheme.typography.labelSmall,
                        color = Emerald300,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Real-Time Digital Clock & Indonesian Date floating over dark upper backdrop
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = timeFormatted,
                        style = MaterialTheme.typography.displayLarge,
                        color = Color.White,
                        modifier = Modifier.testTag("live_clock_text")
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = timezoneBadge,
                        style = MaterialTheme.typography.labelLarge,
                        color = Emerald400,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = dateFormatted,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Slate200,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.testTag("live_date_text")
                )
            }
        }
    }
}

@Composable
fun TodayAttendanceCard(
    todayRecord: AttendanceRecord?,
    timezoneBadge: String,
    isMutating: Boolean,
    onCheckInClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isCheckedIn = todayRecord != null

    val cardBgColor by animateColorAsState(
        targetValue = if (isCheckedIn) {
            ShojiSurface.copy(alpha = 0.80f)
        } else {
            ShojiSurface.copy(alpha = 0.76f)
        },
        animationSpec = tween(300),
        label = "cardBgColor"
    )

    val cardBorderColor by animateColorAsState(
        targetValue = if (isCheckedIn) {
            Emerald500.copy(alpha = 0.75f)
        } else {
            ShojiWoodBorder
        },
        animationSpec = tween(300),
        label = "cardBorderColor"
    )

    val buttonScale by animateFloatAsState(
        targetValue = 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "buttonScale"
    )

    val checkBoxColor by animateColorAsState(
        targetValue = if (isCheckedIn) Emerald500 else PitchBlack.copy(alpha = 0.65f),
        animationSpec = tween(250),
        label = "checkBoxColor"
    )

    val checkBoxBorder by animateColorAsState(
        targetValue = if (isCheckedIn) Emerald400 else ShojiWoodBorder,
        animationSpec = tween(250),
        label = "checkBoxBorder"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 0.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    val statusText = if (isCheckedIn) {
        stringResource(R.string.status_checked_in)
    } else {
        stringResource(R.string.status_not_checked_in)
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = cardBgColor),
        border = BorderStroke(1.5.dp, cardBorderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Status Pill Badge
            Surface(
                shape = RoundedCornerShape(50),
                color = if (isCheckedIn) {
                    Emerald500.copy(alpha = 0.20f)
                } else {
                    Amber500.copy(alpha = 0.18f)
                },
                border = BorderStroke(
                    1.dp,
                    if (isCheckedIn) Emerald400.copy(alpha = 0.4f) else Amber500.copy(alpha = 0.4f)
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (isCheckedIn) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = Emerald400,
                            modifier = Modifier.size(14.dp)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .alpha(pulseAlpha)
                                .clip(CircleShape)
                                .background(Amber500)
                        )
                    }
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isCheckedIn) Emerald300 else Amber300
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Large Interactive Checkbox Card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .scale(buttonScale)
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(
                        enabled = !isMutating,
                        role = Role.Checkbox,
                        onClick = onCheckInClick
                    )
                    .minimumInteractiveComponentSize()
                    .semantics {
                        stateDescription = statusText
                        contentDescription = statusText
                    }
                    .testTag("check_in_button"),
                shape = RoundedCornerShape(18.dp),
                color = ShojiSurfaceElevated.copy(alpha = 0.88f),
                border = BorderStroke(
                    width = 1.5.dp,
                    color = if (isCheckedIn) Emerald500 else ShojiWoodBorder
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            modifier = Modifier.size(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            color = checkBoxColor,
                            border = BorderStroke(2.dp, checkBoxBorder)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = if (isCheckedIn) PitchBlack else Color.Transparent,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column {
                            Text(
                                text = if (isCheckedIn) {
                                    stringResource(R.string.action_checked_in_title)
                                } else {
                                    stringResource(R.string.action_check_in_title)
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = if (isCheckedIn) Emerald300 else Slate100
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (isCheckedIn) {
                                    stringResource(R.string.action_checked_in_subtitle)
                                } else {
                                    stringResource(R.string.action_check_in_subtitle)
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate400
                            )
                        }
                    }

                    Icon(
                        imageVector = if (isCheckedIn) Icons.Rounded.Close else Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = if (isCheckedIn) Emerald400 else Slate400,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            // Recorded Time Info Row
            AnimatedVisibility(
                visible = todayRecord != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                todayRecord?.let { record ->
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Spacer(modifier = Modifier.height(14.dp))
                        HorizontalDivider(color = Emerald500.copy(alpha = 0.25f))
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    tint = Emerald400,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.recorded_time_label),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Emerald300
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Emerald500.copy(alpha = 0.20f),
                                border = BorderStroke(1.dp, Emerald400.copy(alpha = 0.35f))
                            ) {
                                Text(
                                    text = "${record.timeFormatted} $timezoneBadge",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Emerald300,
                                    modifier = Modifier
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                        .testTag("recorded_time_text")
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatsSummaryRow(
    monthlyCount: Int,
    totalCount: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        StatSummaryCard(
            icon = Icons.Rounded.CalendarMonth,
            iconBg = Emerald500.copy(alpha = 0.18f),
            iconTint = Emerald400,
            title = stringResource(R.string.stat_monthly_title),
            count = monthlyCount,
            unit = stringResource(R.string.stat_monthly_unit),
            modifier = Modifier
                .weight(1f)
                .testTag("monthly_stat_card")
        )
        StatSummaryCard(
            icon = Icons.Rounded.History,
            iconBg = Blue400.copy(alpha = 0.18f),
            iconTint = Blue400,
            title = stringResource(R.string.stat_total_title),
            count = totalCount,
            unit = stringResource(R.string.stat_total_unit),
            modifier = Modifier
                .weight(1f)
                .testTag("total_stat_card")
        )
    }
}

@Composable
private fun StatSummaryCard(
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    title: String,
    count: Int,
    unit: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = ShojiSurface.copy(alpha = 0.76f)
        ),
        border = BorderStroke(1.dp, ShojiWoodBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(40.dp),
                shape = RoundedCornerShape(12.dp),
                color = iconBg
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    color = Slate400,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = count.toString(),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Slate100
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = unit,
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate400,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun AttendanceHistoryItem(
    record: AttendanceRecord,
    isToday: Boolean,
    timezoneBadge: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("history_item_${record.dateKey}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isToday) {
                Emerald700.copy(alpha = 0.24f)
            } else {
                ShojiSurface.copy(alpha = 0.74f)
            }
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (isToday) Emerald500.copy(alpha = 0.55f) else ShojiWoodMuted
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.size(36.dp),
                    shape = CircleShape,
                    color = Emerald500.copy(alpha = 0.20f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = Emerald400,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = record.dateFormatted,
                        style = MaterialTheme.typography.titleSmall,
                        color = Slate100,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isToday) {
                            Emerald500.copy(alpha = 0.22f)
                        } else {
                            ShojiSurfaceElevated
                        }
                    ) {
                        Text(
                            text = if (isToday) {
                                stringResource(R.string.history_today_badge)
                            } else {
                                stringResource(R.string.history_recorded_badge)
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isToday) Emerald300 else Slate300,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = PitchBlack.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, ShojiWoodBorder)
            ) {
                Text(
                    text = "${record.timeFormatted} $timezoneBadge",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = Slate100,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
fun EditNameDialog(
    currentName: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var nameInput by remember(currentName) { mutableStateOf(currentName) }
    val trimmed = nameInput.trim()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ShojiSurface,
        icon = {
            Surface(
                modifier = Modifier.size(44.dp),
                shape = CircleShape,
                color = Emerald500.copy(alpha = 0.2f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = null,
                        tint = Emerald400
                    )
                }
            }
        },
        title = {
            Text(
                text = stringResource(R.string.modal_edit_name_title),
                style = MaterialTheme.typography.titleLarge,
                color = Slate100
            )
        },
        text = {
            Column {
                Text(
                    text = stringResource(R.string.modal_edit_name_description),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Slate300
                )
                Spacer(modifier = Modifier.height(14.dp))
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { if (it.length <= 30) nameInput = it },
                    label = { Text(stringResource(R.string.modal_edit_name_label)) },
                    placeholder = { Text(stringResource(R.string.modal_edit_name_placeholder)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            if (trimmed.isNotEmpty()) {
                                onConfirm(trimmed)
                            }
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_name_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (trimmed.isNotEmpty()) onConfirm(trimmed) },
                enabled = trimmed.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Emerald600,
                    contentColor = Color.White
                ),
                modifier = Modifier.testTag("confirm_edit_name_button")
            ) {
                Text(stringResource(R.string.modal_edit_name_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.modal_cancel_button))
            }
        }
    )
}

@Composable
fun ConfirmActionDialog(
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    title: String,
    description: String,
    confirmText: String,
    confirmColor: Color,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ShojiSurface,
        icon = {
            Surface(
                modifier = Modifier.size(44.dp),
                shape = CircleShape,
                color = iconBg
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint
                    )
                }
            }
        },
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = Slate100
            )
        },
        text = {
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = Slate300
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = confirmColor,
                    contentColor = Color.White
                ),
                modifier = Modifier.testTag("modal_confirm_button")
            ) {
                Text(confirmText)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("modal_dismiss_button")
            ) {
                Text(stringResource(R.string.modal_cancel_button))
            }
        }
    )
}
