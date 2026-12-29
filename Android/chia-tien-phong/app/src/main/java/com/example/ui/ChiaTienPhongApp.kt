package com.example.ui

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.domain.ExpenseSplitter
import com.example.domain.Member
import com.example.domain.MoneyFormatter
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.screens.ExpenseEditorDialog
import com.example.ui.screens.ExpensesScreen
import com.example.ui.screens.MemberNameDialog
import com.example.ui.screens.MembersScreen
import com.example.ui.screens.ResultsScreen

private data class NavDestination(
    val tab: AppTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

private val NAV_DESTINATIONS = listOf(
    NavDestination(
        tab = AppTab.EXPENSES,
        labelRes = R.string.nav_expenses,
        selectedIcon = Icons.Rounded.ReceiptLong,
        unselectedIcon = Icons.Outlined.ReceiptLong,
        testTag = "nav_expenses",
    ),
    NavDestination(
        tab = AppTab.MEMBERS,
        labelRes = R.string.nav_members,
        selectedIcon = Icons.Rounded.Group,
        unselectedIcon = Icons.Outlined.Group,
        testTag = "nav_members",
    ),
    NavDestination(
        tab = AppTab.RESULTS,
        labelRes = R.string.nav_results,
        selectedIcon = Icons.Rounded.Analytics,
        unselectedIcon = Icons.Outlined.Analytics,
        testTag = "nav_results",
    ),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChiaTienPhongApp(
    viewModel: AppViewModel,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val blockedDeleteMember by viewModel.blockedDeleteMember.collectAsStateWithLifecycle()

    var currentTab by rememberSaveable { mutableStateOf(AppTab.EXPENSES) }
    var editingExpenseForm by remember { mutableStateOf<ExpenseFormState?>(null) }
    var showAddMemberDialog by remember { mutableStateOf(false) }
    var renamingMember by remember { mutableStateOf<Member?>(null) }
    var showNeedMembersDialog by remember { mutableStateOf(false) }
    var showNewMonthConfirm by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val newMonthDoneMessage = stringResource(R.string.results_new_month_done)
    val shareSubject = stringResource(R.string.results_share_subject)
    val shareChooserTitle = stringResource(R.string.results_share_chooser_title)

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    // Quay về tab Khoản chi khi nhấn Back ở các tab phụ.
    BackHandler(enabled = currentTab != AppTab.EXPENSES) {
        currentTab = AppTab.EXPENSES
    }

    val openAddExpenseFlow = {
        if (uiState.members.size < 2) {
            showNeedMembersDialog = true
        } else {
            editingExpenseForm = viewModel.createNewExpenseFormState()
        }
    }

    val shareResults = {
        val shareText = ExpenseSplitter.buildShareText(
            settlement = uiState.settlement,
            expenseCount = uiState.expenses.size,
            dateLabel = MoneyFormatter.formatDate(MoneyFormatter.todayEpochDay()),
        )
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, shareSubject)
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        val chooser = Intent.createChooser(sendIntent, shareChooserTitle)
        context.startActivity(chooser)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                val title = when (currentTab) {
                    AppTab.EXPENSES -> stringResource(R.string.app_name)
                    AppTab.MEMBERS -> stringResource(R.string.members_title)
                    AppTab.RESULTS -> stringResource(R.string.results_title)
                }
                TopAppBar(
                    title = {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        titleContentColor = MaterialTheme.colorScheme.onBackground,
                    ),
                    actions = {
                        if (currentTab == AppTab.EXPENSES && uiState.expenses.isNotEmpty()) {
                            IconButton(
                                onClick = { showNewMonthConfirm = true },
                                modifier = Modifier.testTag("top_new_month_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.RestartAlt,
                                    contentDescription = stringResource(R.string.results_new_month_cd),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    },
                )
            },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar {
                        NAV_DESTINATIONS.forEach { dest ->
                            val selected = currentTab == dest.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = dest.tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes),
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag(dest.testTag),
                            )
                        }
                    }
                }
            },
            floatingActionButton = {
                when (currentTab) {
                    AppTab.EXPENSES -> {
                        FloatingActionButton(
                            onClick = openAddExpenseFlow,
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.testTag("fab_add_expense"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = stringResource(R.string.expenses_add_cd),
                            )
                        }
                    }
                    AppTab.MEMBERS -> {
                        FloatingActionButton(
                            onClick = { showAddMemberDialog = true },
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.testTag("fab_add_member"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.PersonAdd,
                                contentDescription = stringResource(R.string.members_add_cd),
                            )
                        }
                    }
                    AppTab.RESULTS -> Unit
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useNavRail) {
                    NavigationRail(modifier = Modifier.fillMaxHeight()) {
                        NAV_DESTINATIONS.forEach { dest ->
                            val selected = currentTab == dest.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = dest.tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes),
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag(dest.testTag),
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    AnimatedContent(
                        targetState = currentTab,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "tab_content",
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 680.dp),
                    ) { tab ->
                        when (tab) {
                            AppTab.EXPENSES -> ExpensesScreen(
                                uiState = uiState,
                                onExpenseClick = { expense ->
                                    editingExpenseForm = viewModel.createEditExpenseFormState(expense)
                                },
                                onGoToMembers = {
                                    currentTab = AppTab.MEMBERS
                                    showAddMemberDialog = true
                                },
                                onAddExpenseClick = openAddExpenseFlow,
                            )

                            AppTab.MEMBERS -> MembersScreen(
                                uiState = uiState,
                                blockedDeleteMember = blockedDeleteMember,
                                onDismissBlockedDelete = viewModel::dismissBlockedDeleteDialog,
                                onAddMemberClick = { showAddMemberDialog = true },
                                onRenameMember = { member -> renamingMember = member },
                                onDeleteMemberConfirmed = { member ->
                                    viewModel.requestDeleteMember(member)
                                },
                            )

                            AppTab.RESULTS -> ResultsScreen(
                                uiState = uiState,
                                onShareClick = shareResults,
                                onStartNewMonthClick = { showNewMonthConfirm = true },
                            )
                        }
                    }
                }
            }
        }
    }

    // Form thêm / sửa khoản chi
    editingExpenseForm?.let { formState ->
        ExpenseEditorDialog(
            initialForm = formState,
            members = uiState.members,
            onSave = { submittedForm, onValidationFailed ->
                viewModel.saveExpense(
                    form = submittedForm,
                    onValidationFailed = onValidationFailed,
                    onSaved = { editingExpenseForm = null },
                )
            },
            onDelete = { expenseId ->
                viewModel.deleteExpense(expenseId) {
                    editingExpenseForm = null
                }
            },
            onDismiss = { editingExpenseForm = null },
        )
    }

    // Dialog thêm thành viên
    if (showAddMemberDialog) {
        MemberNameDialog(
            title = stringResource(R.string.members_add_title),
            initialName = "",
            confirmText = stringResource(R.string.action_add),
            onValidateAndSave = { name ->
                viewModel.addMember(name) { showAddMemberDialog = false }
            },
            onDismiss = { showAddMemberDialog = false },
        )
    }

    // Dialog đổi tên thành viên
    renamingMember?.let { member ->
        MemberNameDialog(
            title = stringResource(R.string.members_rename_title),
            initialName = member.name,
            confirmText = stringResource(R.string.action_save),
            onValidateAndSave = { newName ->
                viewModel.renameMember(member.id, newName) { renamingMember = null }
            },
            onDismiss = { renamingMember = null },
        )
    }

    // Hướng dẫn thêm thành viên khi chưa đủ 2 người
    if (showNeedMembersDialog) {
        AlertDialog(
            onDismissRequest = { showNeedMembersDialog = false },
            title = {
                Text(
                    text = stringResource(R.string.expenses_need_members_title),
                    style = MaterialTheme.typography.titleLarge,
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.expenses_need_members_message),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showNeedMembersDialog = false
                        currentTab = AppTab.MEMBERS
                    },
                    modifier = Modifier.testTag("need_members_go_button"),
                ) {
                    Text(stringResource(R.string.action_go_to_members))
                }
            },
            dismissButton = {
                TextButton(onClick = { showNeedMembersDialog = false }) {
                    Text(stringResource(R.string.action_close))
                }
            },
        )
    }

    // Xác nhận bắt đầu tháng mới
    if (showNewMonthConfirm) {
        ConfirmActionDialog(
            title = stringResource(R.string.results_new_month_title),
            message = stringResource(R.string.results_new_month_message, uiState.expenses.size),
            confirmText = stringResource(R.string.action_confirm),
            dismissText = stringResource(R.string.action_cancel),
            isDestructive = true,
            confirmTestTag = "confirm_new_month_button",
            onConfirm = {
                showNewMonthConfirm = false
                viewModel.startNewMonth(newMonthDoneMessage)
            },
            onDismiss = { showNewMonthConfirm = false },
        )
    }
}
