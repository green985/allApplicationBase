package com.oyetech.kmpfeatures.diary

import allapplicationbase.kmpfeatures.generated.resources.Res
import allapplicationbase.kmpfeatures.generated.resources.diary_area_emoji
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.oyetech.kmpmodels.stringKeys.StringKeys
import com.oyetech.kmpmodels.ui.event.DiaryAction
import com.oyetech.kmpmodels.ui.state.DiaryAreaUiState
import com.oyetech.kmpmodels.ui.state.DiaryUiState
import com.oyetech.kmpmodels.ui.state.OperationState
import com.oyetech.viewmodule.AppColors
import com.oyetech.viewmodule.ViewModuleTheme
import org.jetbrains.compose.resources.Font
import org.koin.compose.koinInject
import org.koin.core.parameter.parametersOf

@Composable
fun DiaryScreenSetup() {
    val operatorScope = rememberCoroutineScope()
    val operator = koinInject<DiaryOperator>(
        parameters = { parametersOf(operatorScope) },
    )
    val uiState by operator.state.collectAsState()

    DiaryScreen(
        uiState = uiState,
        onAction = operator::dispatch,
    )
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun DiaryScreen(
    uiState: DiaryUiState,
    onAction: (DiaryAction) -> Unit,
) {
    val areaEmojiFont = FontFamily(Font(Res.font.diary_area_emoji))
    val areaMenuSpacing = with(LocalDensity.current) { 8.dp.roundToPx() }
    var areaMenuOffset by remember { mutableStateOf(IntOffset.Zero) }

    Scaffold { contentPadding ->
        if (uiState.isReminderListVisible) {
            DiaryReminderList(uiState, onAction, Modifier.padding(contentPadding))
            return@Scaffold
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(contentPadding)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (uiState.isBulkEntryAvailable) {
                Button(onClick = { onAction(DiaryAction.RemindersOpened) }) {
                    BadgedBox(badge = { uiState.reminderCountLabel?.let { Badge { Text(it) } } }) {
                        Text(StringKeys.diaryReminders)
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Button(
                    enabled = uiState.canGoPrevious,
                    onClick = { onAction(DiaryAction.PreviousDayClicked) },
                ) {
                    Text(StringKeys.yesterday)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text(
                            text = uiState.selectedDateLabel,
                            style = MaterialTheme.typography.titleLarge,
                            color = AppColors.textPrimary,
                        )
                        Text(
                            text = uiState.selectedWeekdayLabel,
                            style = MaterialTheme.typography.titleMedium,
                            color = AppColors.textPrimary,
                        )
                        Text(
                            text = if (uiState.isTodaySelected) StringKeys.today else StringKeys.selectedDay,
                            style = MaterialTheme.typography.titleMedium,
                            color = AppColors.textSecondary,
                        )
                    }
                    TooltipBox(
                        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(
                            TooltipAnchorPosition.Above,
                        ),
                        tooltip = { PlainTooltip { Text(StringKeys.returnToToday) } },
                        state = rememberTooltipState(),
                    ) {
                        IconButton(
                            enabled = uiState.canGoPrevious,
                            onClick = { onAction(DiaryAction.TodayClicked) },
                        ) {
                            val iconColor = AppColors.textPrimary
                            Icon(
                                imageVector = remember(iconColor) {
                                    ImageVector.Builder(
                                        name = "Home",
                                        defaultWidth = 24.dp,
                                        defaultHeight = 24.dp,
                                        viewportWidth = 24f,
                                        viewportHeight = 24f,
                                    ).apply {
                                        path(fill = SolidColor(iconColor)) {
                                            moveTo(12f, 3f)
                                            lineTo(2f, 12f)
                                            lineTo(5f, 12f)
                                            lineTo(5f, 21f)
                                            lineTo(10f, 21f)
                                            lineTo(10f, 15f)
                                            lineTo(14f, 15f)
                                            lineTo(14f, 21f)
                                            lineTo(19f, 21f)
                                            lineTo(19f, 12f)
                                            lineTo(22f, 12f)
                                            close()
                                        }
                                    }.build()
                                },
                                contentDescription = StringKeys.returnToToday,
                            )
                        }
                    }
                }
                Button(
                    enabled = uiState.canGoNext,
                    onClick = { onAction(DiaryAction.NextDayClicked) },
                ) {
                    Text(StringKeys.tomorrow)
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    Box {
                        Button(
                            modifier = Modifier.onSizeChanged {
                                areaMenuOffset = IntOffset(it.width + areaMenuSpacing, 0)
                            },
                            onClick = { onAction(DiaryAction.AreaMenuClicked) },
                        ) {
                            BadgedBox(
                                badge = { uiState.dayEntryCountLabel?.let { Badge { Text(it) } } },
                            ) {
                                Text(StringKeys.areas)
                            }
                        }
                        if (uiState.isAreaMenuVisible) {
                            Popup(
                                alignment = Alignment.TopStart,
                                offset = areaMenuOffset,
                                onDismissRequest = { onAction(DiaryAction.AreaMenuDismissed) },
                                properties = PopupProperties(focusable = true),
                            ) {
                                Surface(
                                    shape = MaterialTheme.shapes.large,
                                    shadowElevation = 6.dp,
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .horizontalScroll(rememberScrollState())
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        uiState.areaOptions.forEach { area ->
                                            TextButton(
                                                enabled = uiState.canGoPrevious,
                                                onClick = {
                                                    onAction(DiaryAction.AreaFilterSelected(area.area))
                                                },
                                            ) {
                                                Column(
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                                ) {
                                                    BadgedBox(
                                                        badge = {
                                                            area.dayEntryCountLabel?.let {
                                                                Badge {
                                                                    Text(
                                                                        it
                                                                    )
                                                                }
                                                            }
                                                        },
                                                    ) {
                                                        Text(
                                                            text = area.emoji,
                                                            fontFamily = areaEmojiFont,
                                                            style = MaterialTheme.typography.titleLarge,
                                                        )
                                                    }
                                                    Text(area.label, maxLines = 1, softWrap = false)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                FloatingActionButton(
                    onClick = { onAction(DiaryAction.AddEntryClicked) },
                ) {
                    Text(StringKeys.addEntry)
                }
                Box(modifier = Modifier.weight(1f)) {
                    if (uiState.isHtmlExportAvailable) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp)
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (uiState.isDailyContentVisible) {
                                Button(onClick = { onAction(DiaryAction.ExportDiaryHtmlClicked) }) {
                                    Text(
                                        text = StringKeys.downloadDiaryHtml,
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                }
                            }
                            Button(
                                enabled = uiState.canExportArchive,
                                onClick = { onAction(DiaryAction.ExportDiaryArchiveClicked) },
                            ) {
                                Text(
                                    text = StringKeys.downloadDiaryArchive,
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            }
                            Button(
                                enabled = uiState.canExportArchive,
                                onClick = { onAction(DiaryAction.ExportDiaryWeeklyClicked) },
                            ) {
                                Text(StringKeys.downloadDiaryWeekly, maxLines = 1, softWrap = false)
                            }
                        }
                    }
                }
            }
            if (uiState.isBulkEntryAvailable) {
                Button(onClick = { onAction(DiaryAction.BulkEntryClicked) }) {
                    Text(StringKeys.bulkEntryTitle)
                }
            }
            if (uiState.isDailyContentVisible) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        modifier = Modifier.weight(1f),
                        value = uiState.dayQuote,
                        onValueChange = { onAction(DiaryAction.QuoteChanged(it)) },
                        label = { Text(StringKeys.todaysQuote) },
                        placeholder = { Text(StringKeys.writeTodaysQuote) },
                        singleLine = true,
                    )
                    TextButton(onClick = { onAction(DiaryAction.DailyThoughtsToggled) }) {
                        Text(if (uiState.isDailyThoughtsExpanded) StringKeys.hideDailyThoughts else StringKeys.showDailyThoughts)
                    }
                }
                if (uiState.isDailyThoughtsExpanded) {
                    OutlinedTextField(
                        modifier = Modifier.fillMaxWidth(),
                        value = uiState.dailyThoughts,
                        onValueChange = { onAction(DiaryAction.DailyThoughtsChanged(it)) },
                        label = { Text(StringKeys.dailyThoughts) },
                        placeholder = { Text(StringKeys.dailyThoughtsPlaceholder) },
                        minLines = 3,
                        maxLines = 8,
                        isError = uiState.dailyThoughtsError != null,
                        supportingText = { uiState.dailyThoughtsError?.let { Text(it) } },
                    )
                }
            } else {
                Text(
                    text = uiState.areaFilterLabel,
                    style = MaterialTheme.typography.titleMedium,
                    color = AppColors.textPrimary,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    FilterChip(
                        selected = uiState.isAllDatesSelected,
                        onClick = { onAction(DiaryAction.ListAllDatesClicked) },
                        label = { Text(StringKeys.allDates) },
                    )
                    FilterChip(
                        selected = uiState.isWeeklyDateFilterSelected,
                        onClick = { onAction(DiaryAction.ListWeeklyClicked) },
                        label = { Text(StringKeys.lastSevenDays) },
                    )
                    FilterChip(
                        selected = uiState.isMonthlyDateFilterSelected,
                        onClick = { onAction(DiaryAction.ListMonthlyClicked) },
                        label = { Text(StringKeys.lastThirtyDays) },
                    )
                    FilterChip(
                        selected = uiState.isCustomDateFilterSelected,
                        onClick = { onAction(DiaryAction.ListCustomDateRangeClicked) },
                        label = { Text(StringKeys.customDateRange) },
                    )
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    FilterChip(
                        selected = uiState.isAllListTagsSelected,
                        onClick = { onAction(DiaryAction.ListTagFilterSelected(null)) },
                        label = { Text(StringKeys.allTags) },
                    )
                    uiState.listTagOptions.forEach { tag ->
                        FilterChip(
                            selected = tag.isSelected,
                            onClick = { onAction(DiaryAction.ListTagFilterSelected(tag.id)) },
                            label = { Text(tag.displayLabel) },
                        )
                    }
                }
                when (val operation = uiState.listTagsOperation) {
                    OperationState.Idle -> Unit
                    OperationState.Loading -> Unit
                    is OperationState.Error -> {
                        Text(operation.error.message, color = AppColors.textSecondary)
                        TextButton(
                            onClick = { onAction(DiaryAction.RetryListTagsLoadClicked) },
                        ) {
                            Text(StringKeys.retry)
                        }
                    }
                }
            }
            when (val operation = uiState.entriesOperation) {
                OperationState.Idle -> Unit
                OperationState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator()
                    }
                }

                is OperationState.Error -> {
                    Text(
                        text = operation.error.message,
                        color = AppColors.textSecondary,
                    )
                    Button(
                        onClick = { onAction(DiaryAction.RetryEntriesLoadClicked) },
                    ) {
                        Text(StringKeys.retry)
                    }
                }
            }
            if (uiState.isDaySummaryVisible) {
                DiaryAreaSummary(
                    title = StringKeys.weeklyAreaEntryCounts,
                    areas = uiState.weeklyAreas,
                    totalLabel = uiState.weeklyTotalLabel,
                    expanded = uiState.isWeeklySummaryExpanded,
                    onToggle = { onAction(DiaryAction.WeeklySummaryToggled) },
                )
                DiaryAreaSummary(
                    StringKeys.dailyAreaEntryCounts,
                    uiState.areaOptions,
                    uiState.dailyTotalLabel
                )
            }
            if (uiState.isAreaEntriesEmpty) {
                Text(uiState.areaEntriesEmptyMessage, color = AppColors.textSecondary)
            }
            uiState.entryItems.forEach { entry ->
                DiaryEntryCard(
                    entry = entry,
                    onClick = { onAction(DiaryAction.EntryEditClicked(entry.id)) },
                    onDelete = { onAction(DiaryAction.EntryDeleteClicked(entry.id)) },
                    onStart = { onAction(DiaryAction.StartEntryTimerClicked(entry.id)) },
                    onCancel = { onAction(DiaryAction.CancelEntryTimerClicked(entry.id)) },
                    onComplete = { onAction(DiaryAction.EntryCompletedClicked(entry.id)) },
                    onAddReminder = if (uiState.isBulkEntryAvailable) {
                        { onAction(DiaryAction.AddReminderClicked(entry.id)) }
                    } else null,
                    isAddReminderEnabled = !uiState.isReminderChanging && !entry.isTimerRunning,
                )
            }

            Button(onClick = { onAction(DiaryAction.BackClicked) }) {
                Text(StringKeys.back)
            }
        }
    }
    val weeklyDatePickerInitialMillis = uiState.weeklyDatePickerInitialMillis
    if (uiState.isDateRangeDialogVisible && uiState.isWeeklyExportDateRange && weeklyDatePickerInitialMillis != null) {
        val pickerState =
            rememberDatePickerState(initialSelectedDateMillis = weeklyDatePickerInitialMillis)
        DatePickerDialog(
            onDismissRequest = { onAction(DiaryAction.WeeklyDatePickerDismissed) },
            confirmButton = {
                TextButton(
                    enabled = pickerState.selectedDateMillis != null,
                    onClick = {
                        pickerState.selectedDateMillis?.let {
                            onAction(
                                DiaryAction.WeeklyDatePickerConfirmed(
                                    it
                                )
                            )
                        }
                    },
                ) {
                    Text(StringKeys.diaryWeeklySelectDate)
                }
            },
            dismissButton = {
                TextButton(onClick = { onAction(DiaryAction.WeeklyDatePickerDismissed) }) {
                    Text(StringKeys.cancelDateRange)
                }
            },
        ) {
            DatePicker(
                state = pickerState,
                modifier = Modifier.verticalScroll(rememberScrollState()),
                title = {
                    Text(
                        if (uiState.isPickingWeeklyStartDate) StringKeys.rangeStartDate else StringKeys.rangeEndDate,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
                        style = MaterialTheme.typography.labelLarge,
                    )
                },
                showModeToggle = false,
            )
        }
    } else if (uiState.isDateRangeDialogVisible) {
        AlertDialog(
            onDismissRequest = { onAction(DiaryAction.ListDateRangeDismissed) },
            title = {
                Text(if (uiState.isWeeklyExportDateRange) StringKeys.diaryWeeklyReport else StringKeys.customDateRange)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (uiState.isWeeklyExportDateRange) {
                        WeeklyReportDateField(
                            StringKeys.rangeStartDate,
                            uiState.dateRangeStartInput
                        ) {
                            onAction(DiaryAction.WeeklyDatePickerOpened(isStartDate = true))
                        }
                        WeeklyReportDateField(StringKeys.rangeEndDate, uiState.dateRangeEndInput) {
                            onAction(DiaryAction.WeeklyDatePickerOpened(isStartDate = false))
                        }
                    } else {
                        OutlinedTextField(
                            modifier = Modifier.fillMaxWidth(),
                            value = uiState.dateRangeStartInput,
                            onValueChange = { onAction(DiaryAction.ListDateRangeStartChanged(it)) },
                            label = { Text(StringKeys.rangeStartDate) },
                            placeholder = { Text(StringKeys.dateInputFormat) },
                            singleLine = true,
                        )
                        OutlinedTextField(
                            modifier = Modifier.fillMaxWidth(),
                            value = uiState.dateRangeEndInput,
                            onValueChange = { onAction(DiaryAction.ListDateRangeEndChanged(it)) },
                            label = { Text(StringKeys.rangeEndDate) },
                            placeholder = { Text(StringKeys.dateInputFormat) },
                            singleLine = true,
                        )
                    }
                    uiState.dateRangeErrorMessage?.let { message ->
                        Text(message, color = AppColors.error)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { onAction(DiaryAction.ApplyListDateRangeClicked) }) {
                    Text(if (uiState.isWeeklyExportDateRange) StringKeys.diaryWeeklyDownloadConfirm else StringKeys.applyDateRange)
                }
            },
            dismissButton = {
                TextButton(onClick = { onAction(DiaryAction.ListDateRangeDismissed) }) {
                    Text(StringKeys.cancelDateRange)
                }
            },
        )
    }
    if (uiState.isEditorVisible) {
        Dialog(
            onDismissRequest = { onAction(DiaryAction.EntryDialogDismissed) },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            EntryEditor(
                uiState = uiState,
                onAction = onAction,
            )
        }
    }
}

@Composable
private fun WeeklyReportDateField(label: String, date: String, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(label, style = MaterialTheme.typography.labelMedium)
            Text(date, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@Composable
private fun DiaryReminderList(
    uiState: DiaryUiState,
    onAction: (DiaryAction) -> Unit,
    modifier: Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        TextButton(
            enabled = !uiState.isReminderChanging,
            onClick = { onAction(DiaryAction.RemindersClosed) },
        ) { Text(StringKeys.back) }
        Text(StringKeys.diaryReminders, style = MaterialTheme.typography.headlineSmall)
        when (val operation = uiState.reminderListOperation) {
            OperationState.Idle -> Unit
            OperationState.Loading -> CircularProgressIndicator()
            is OperationState.Error -> {
                Text(operation.error.message)
                TextButton(onClick = { onAction(DiaryAction.RemindersOpened) }) { Text(StringKeys.retry) }
            }
        }
        if (uiState.isReminderListEmpty) Text(StringKeys.diaryRemindersEmpty)
        uiState.reminderItems.forEach { entry ->
            DiaryEntryCard(
                entry = entry,
                onClick = { onAction(DiaryAction.EntryEditClicked(entry.id)) },
                onDelete = { onAction(DiaryAction.EntryDeleteClicked(entry.id)) },
                onStart = { onAction(DiaryAction.StartEntryTimerClicked(entry.id)) },
                onCancel = { onAction(DiaryAction.CancelEntryTimerClicked(entry.id)) },
                onComplete = { onAction(DiaryAction.EntryCompletedClicked(entry.id)) },
                onCopyReminder = { onAction(DiaryAction.CopyReminderToTodayClicked(entry.id)) },
                actionsEnabled = !uiState.isReminderChanging && uiState.entryOperation !is OperationState.Loading,
            )
        }
    }
}

@Composable
private fun DiaryAreaSummary(
    title: String,
    areas: List<DiaryAreaUiState>,
    totalLabel: String,
    expanded: Boolean = true,
    onToggle: (() -> Unit)? = null,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    title,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium
                )
                if (onToggle != null) {
                    TextButton(onClick = onToggle) {
                        Text(if (expanded) StringKeys.collapseWeeklyAreas else StringKeys.expandWeeklyAreas)
                    }
                }
            }
            if (!expanded) return@Column
            if (areas.isEmpty()) {
                CircularProgressIndicator()
                return@Column
            }
            areas.forEach { area ->
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(area.label, style = MaterialTheme.typography.bodySmall)
                        Text(
                            area.dayEntryCountLabel.orEmpty(),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    LinearProgressIndicator(
                        progress = { area.dayEntryBarFraction },
                        modifier = Modifier.fillMaxWidth().clearAndSetSemantics {},
                        gapSize = 0.dp,
                        drawStopIndicator = {},
                    )
                }
            }
            Text(StringKeys.dailyAreaWorkedDurations, style = MaterialTheme.typography.titleSmall)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                areas.forEach { area ->
                    Text(area.dayWorkedDurationLabel, style = MaterialTheme.typography.bodySmall)
                }
            }
            Text(totalLabel, style = MaterialTheme.typography.titleSmall, maxLines = 1)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DiaryScreenPreview() {
    val state = DiaryOperator.initialState()
    val entries =
        EntryDummyData().generate().map { it.copy(entryDate = state.selectedDate.toString()) }
    ViewModuleTheme {
        DiaryScreen(
            uiState = state.copy(isHtmlExportAvailable = true).withEntries(entries),
            onAction = {},
        )
    }
}
