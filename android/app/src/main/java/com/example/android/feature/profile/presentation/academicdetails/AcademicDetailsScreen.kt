package com.example.android.feature.profile.presentation.academicdetails

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.android.R
import com.example.android.core.ui.components.BadgeTone
import com.example.android.core.ui.components.ErrorView
import com.example.android.core.ui.components.FormSkeleton
import com.example.android.core.ui.components.Motion
import com.example.android.core.ui.components.RoleDropdownSelector
import com.example.android.core.ui.components.SPButton
import com.example.android.core.ui.components.SPCard
import com.example.android.core.ui.components.StatefulButton
import com.example.android.core.ui.components.StatefulButtonState
import com.example.android.core.ui.components.StatusBadge
import com.example.android.core.ui.theme.SkillPilotTheme
import com.example.android.core.ui.theme.Spacing
import com.example.android.core.util.isNetworkAvailable
import com.example.android.feature.profile.presentation.components.ProfileSyncStatusBanner
import kotlinx.coroutines.launch
import kotlin.math.abs

@Composable
fun AcademicDetailsScreen(
    modifier: Modifier = Modifier,
    viewModel: AcademicDetailsViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var showUnsavedDialog by remember { mutableStateOf(false) }

    BackHandler(enabled = uiState.hasChanges) {
        showUnsavedDialog = true
    }

    AcademicDetailsScreenContent(
        uiState = uiState,
        onCollegeSelected = viewModel::onCollegeSelected,
        onDegreeSelected = viewModel::onDegreeSelected,
        onBranchSelected = viewModel::onBranchSelected,
        onSemesterSelected = viewModel::onSemesterSelected,
        onGraduationYearSelected = viewModel::onGraduationYearSelected,
        onSaveClick = {
            if (!isNetworkAvailable(context)) {
                Toast.makeText(
                    context,
                    "Your profile will be updated once you have a valid internet connection.",
                    Toast.LENGTH_LONG
                ).show()
            }
            viewModel.saveAcademicDetails(onNavigateBack)
        },
        onRetryRefresh = viewModel::retryRefresh,
        onRetrySync = viewModel::retryFailedSync,
        onCancelClick = {
            if (uiState.hasChanges) {
                showUnsavedDialog = true
            } else {
                onNavigateBack()
            }
        },
        modifier = modifier
    )

    if (showUnsavedDialog) {
        UnsavedChangesDialog(
            onDismiss = { showUnsavedDialog = false },
            onDiscard = {
                showUnsavedDialog = false
                onNavigateBack()
            }
        )
    }
}

@Composable
fun UnsavedChangesDialog(
    onDismiss: () -> Unit,
    onDiscard: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        icon = {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.errorContainer,
                modifier = Modifier.size(52.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.ErrorOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        },
        title = {
            Text(
                text = "Unsaved Changes",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        },
        text = {
            Text(
                text = "You have unsaved edits. If you leave now, your changes will be lost.",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SPButton(
                    text = "Discard Changes",
                    onClick = onDiscard,
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = Color.White,
                    modifier = Modifier.fillMaxWidth()
                )

                SPButton(
                    text = "Keep Editing",
                    onClick = onDismiss,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AcademicDetailsScreenContent(
    uiState: AcademicDetailsUiState,
    onCollegeSelected: (String) -> Unit,
    onDegreeSelected: (String) -> Unit,
    onBranchSelected: (String) -> Unit,
    onSemesterSelected: (String) -> Unit,
    onGraduationYearSelected: (String) -> Unit,
    onSaveClick: () -> Unit,
    onCancelClick: () -> Unit,
    modifier: Modifier = Modifier,
    onRetryRefresh: () -> Unit = {},
    onRetrySync: () -> Unit = {}
) {
    var showGraduationPicker by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.background,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = onCancelClick,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .size(42.dp)
                            .minimumInteractiveComponentSize()
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = stringResource(R.string.back),
                                tint = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Text(
                        text = stringResource(R.string.academic_details_item_label),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier
                            .padding(horizontal = 12.dp)
                            .semantics { heading() }
                    )

                    Spacer(modifier = Modifier.size(42.dp))
                }
            }
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(innerPadding)
                .padding(horizontal = Spacing.xl, vertical = Spacing.md)
        ) {
            if (uiState.errorMessage != null && !uiState.hasCachedData) {
                ErrorView(message = uiState.errorMessage ?: "", onRetry = onRetryRefresh)
                Spacer(modifier = Modifier.height(16.dp))
            }

            if (uiState.hasCachedData) {
                ProfileSyncStatusBanner(
                    isRefreshing = uiState.isRefreshing,
                    isStale = uiState.isStale,
                    isPendingSync = uiState.isPendingSync,
                    isSyncFailed = uiState.isSyncFailed,
                    onRetrySync = onRetrySync
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            AnimatedContent(
                targetState = uiState.isLoading,
                transitionSpec = {
                    fadeIn(animationSpec = tween(Motion.FADE_DURATION_MS)) togetherWith
                    fadeOut(animationSpec = tween(Motion.FADE_DURATION_MS))
                },
                label = "AcademicDetailsLoadingTransition"
            ) { isLoading ->
                if (isLoading) {
                    FormSkeleton(fieldCount = 5)
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        // Academic Summary Overview Card
                        SPCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Outlined.School,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(16.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = uiState.college.ifBlank { "Select College" },
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )

                                    Spacer(modifier = Modifier.height(2.dp))

                                    Text(
                                        text = "${uiState.degree} • ${uiState.branch.ifBlank { "Specialization" }}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    Spacer(modifier = Modifier.height(8.dp))

                                    StatusBadge(
                                        text = "${uiState.semester} (Grad: ${uiState.graduationYear})",
                                        tone = BadgeTone.Neutral
                                    )
                                }
                            }
                        }

                        // Academic Particulars Card
                        SPCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Text(
                                    text = "Academic Particulars",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )

                                Spacer(modifier = Modifier.height(18.dp))

                                RoleDropdownSelector(
                                    label = stringResource(R.string.college_label),
                                    selectedValue = uiState.college,
                                    options = uiState.collegeOptions,
                                    onOptionSelected = onCollegeSelected
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                RoleDropdownSelector(
                                    label = stringResource(R.string.degree_label),
                                    selectedValue = uiState.degree,
                                    options = uiState.degreeOptions,
                                    onOptionSelected = onDegreeSelected
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                RoleDropdownSelector(
                                    label = stringResource(R.string.branch_label),
                                    selectedValue = uiState.branch,
                                    options = uiState.branchOptions,
                                    onOptionSelected = onBranchSelected
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                RoleDropdownSelector(
                                    label = stringResource(R.string.graduation_semester_label),
                                    selectedValue = uiState.semester,
                                    options = uiState.semesterOptions,
                                    onOptionSelected = onSemesterSelected
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                // Expected Graduation Year (iOS-style Wheel Picker field)
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = stringResource(R.string.graduation_year_label),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Surface(
                                        onClick = { showGraduationPicker = true },
                                        shape = RoundedCornerShape(22.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(
                                            1.dp,
                                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 20.dp, vertical = 16.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.CalendarMonth,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Text(
                                                    text = uiState.graduationYear.ifEmpty { "Select Year" },
                                                    style = MaterialTheme.typography.bodyLarge,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }

                                            Icon(
                                                imageVector = Icons.Outlined.KeyboardArrowDown,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Action Buttons grouped with tight 10.dp spacing
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            val buttonState = when {
                                uiState.isSaving -> StatefulButtonState.LOADING
                                uiState.isSuccess -> StatefulButtonState.SUCCESS
                                uiState.errorMessage != null && !uiState.isSaving -> StatefulButtonState.ERROR
                                else -> StatefulButtonState.IDLE
                            }

                            StatefulButton(
                                text = stringResource(R.string.save_academic_details),
                                onClick = onSaveClick,
                                modifier = Modifier.fillMaxWidth(),
                                loadingText = "Saving Academic Details...",
                                successText = "Details Saved",
                                errorText = "Retry Save",
                                state = buttonState,
                                onErrorClick = onSaveClick,
                                enabled = !uiState.isLoading
                            )

                            // Discard Changes Button (Red border & Red text)
                            OutlinedButton(
                                onClick = onCancelClick,
                                shape = RoundedCornerShape(22.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                            ) {
                                Text(
                                    text = "Discard Changes",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }
    }

    if (showGraduationPicker) {
        GraduationYearWheelPickerDialog(
            initialValue = uiState.graduationYear,
            onDismiss = { showGraduationPicker = false },
            onConfirm = { confirmedValue ->
                onGraduationYearSelected(confirmedValue)
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GraduationYearWheelPickerDialog(
    initialValue: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val years = (2018..2048).map { it.toString() }

    val initialParts = initialValue.split(" ")
    var selectedYear by remember {
        mutableStateOf(
            initialParts.lastOrNull { it.toIntOrNull() != null } ?: "2026"
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 36.dp, top = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Expected Graduation Year",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Close",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Year wheel
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp),
                contentAlignment = Alignment.Center
            ) {
                // Exact single-item selection highlight window (48.dp height)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .height(48.dp)
                ) {}

                WheelPickerColumn(
                    items = years,
                    selectedItem = selectedYear,
                    onItemSelected = { selectedYear = it },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            SPButton(
                text = "Confirm",
                onClick = {
                    onConfirm(selectedYear)
                    onDismiss()
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun WheelPickerColumn(
    items: List<String>,
    selectedItem: String,
    onItemSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val itemHeight = 44.dp
    val visibleHeight = 220.dp
    val spacerHeight = (visibleHeight - itemHeight) / 2

    val initialIndex = remember(selectedItem) { items.indexOf(selectedItem).coerceAtLeast(0) }
    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = initialIndex
    )
    val flingBehavior = rememberSnapFlingBehavior(lazyListState = listState)
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(listState.isScrollInProgress) {
        if (!listState.isScrollInProgress) {
            val layoutInfo = listState.layoutInfo
            val visibleItems = layoutInfo.visibleItemsInfo
            val viewportCenter = layoutInfo.viewportStartOffset + (layoutInfo.viewportEndOffset - layoutInfo.viewportStartOffset) / 2
            val closestItem = visibleItems.minByOrNull { item ->
                val itemCenter = item.offset + item.size / 2
                abs(itemCenter - viewportCenter)
            }
            closestItem?.let {
                val index = it.index - 1
                if (index in items.indices) {
                    val newItem = items[index]
                    if (newItem != selectedItem) {
                        onItemSelected(newItem)
                    }
                }
            }
        }
    }

    Box(
        modifier = modifier
            .height(visibleHeight)
            .fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        LazyColumn(
            state = listState,
            flingBehavior = flingBehavior,
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item { Spacer(modifier = Modifier.height(spacerHeight)) }
            items(items) { item ->
                val isSelected = item == selectedItem
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(itemHeight)
                        .clickable {
                            onItemSelected(item)
                            val idx = items.indexOf(item)
                            coroutineScope.launch {
                                listState.animateScrollToItem(idx)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = item,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                }
            }
            item { Spacer(modifier = Modifier.height(spacerHeight)) }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun AcademicDetailsScreenPreview() {
    SkillPilotTheme {
        AcademicDetailsScreenContent(
            uiState = AcademicDetailsUiState(
                isLoading = false,
                college = "Sahyadri Institute of Technology",
                degree = "B.Tech",
                branch = "Artificial Intelligence",
                semester = "Semester 4",
                graduationYear = "2026"
            ),
            onCollegeSelected = {},
            onDegreeSelected = {},
            onBranchSelected = {},
            onSemesterSelected = {},
            onGraduationYearSelected = {},
            onSaveClick = {},
            onCancelClick = {}
        )
    }
}
