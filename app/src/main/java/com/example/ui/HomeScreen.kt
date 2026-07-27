package com.example.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import com.example.R
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.AddExpenseDialog
import com.example.ui.components.BudgetBoxCard
import com.example.ui.components.CalendarView
import com.example.ui.components.ExpenseItemCard
import com.example.ui.components.QuickCalculatorSheet
import com.example.ui.components.SetBudgetDialog
import com.example.ui.components.convertToBengaliDigits
import com.example.ui.components.getBengaliMonthName
import com.example.data.ExpenseEntity
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: KidsExpenseViewModel,
    modifier: Modifier = Modifier
) {
    val selectedYearMonth by viewModel.selectedYearMonth.collectAsStateWithLifecycle()
    val selectedDate by viewModel.selectedDate.collectAsStateWithLifecycle()
    val calendarDays by viewModel.calendarDays.collectAsStateWithLifecycle()
    val monthlyBudget by viewModel.monthlyBudgetAmount.collectAsStateWithLifecycle()
    val totalSpent by viewModel.totalMonthlySpent.collectAsStateWithLifecycle()
    val todaySpent by viewModel.todaySpent.collectAsStateWithLifecycle()
    val overflowFromPreviousDays by viewModel.overflowFromPreviousDays.collectAsStateWithLifecycle()
    val availableTags by viewModel.allAvailableTags.collectAsStateWithLifecycle()
    val filteredExpenses by viewModel.filteredExpenses.collectAsStateWithLifecycle()
    val calculatorState by viewModel.calculatorState.collectAsStateWithLifecycle()
    val budgetCategories by viewModel.budgetCategories.collectAsStateWithLifecycle()
    val selectedCategoryId by viewModel.selectedCategoryId.collectAsStateWithLifecycle()
    val boxTitle by viewModel.boxTitle.collectAsStateWithLifecycle()
    val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()
    val monthlyExpenses by viewModel.monthlyExpenses.collectAsStateWithLifecycle()

    var showAddDialog by remember { mutableStateOf(false) }
    var showBudgetDialog by remember { mutableStateOf(false) }
    var showCalculatorSheet by remember { mutableStateOf(false) }
    var showDeleteAllDialog by remember { mutableStateOf(false) }
    var editingExpense by remember { mutableStateOf<ExpenseEntity?>(null) }
    var initialAmountForDialog by remember { mutableStateOf("") }
    var calculatorTarget by remember { mutableStateOf("EXPENSE") }
    var calculatedBudgetAmount by remember { mutableStateOf<Double?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.padding(end = 10.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.app_logo_icon_1785059078890),
                                contentDescription = "App Logo",
                                modifier = Modifier
                                    .padding(4.dp)
                                    .size(32.dp)
                                    .clip(CircleShape)
                            )
                        }
                        Column {
                            Text(
                                text = "healthy budget",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "স্মার্ট ও হেলদি খরচের খাতা 🌱",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                },
                actions = {
                    Button(
                        onClick = { showDeleteAllDialog = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        modifier = Modifier
                            .padding(end = 6.dp)
                            .testTag("delete_values_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteForever,
                            contentDescription = "Delete Values",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "delete values",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }

                    IconButton(
                        onClick = { viewModel.toggleDarkMode() },
                        modifier = Modifier.testTag("theme_toggle_button")
                    ) {
                        Icon(
                            imageVector = if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = "Toggle Theme",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    initialAmountForDialog = ""
                    showAddDialog = true
                },
                icon = { Icon(Icons.Default.Add, contentDescription = "Add") },
                text = {
                    Text(
                        text = "খরচ যোগ করো",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.testTag("add_expense_fab")
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("home_screen_lazy_column"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Budget Box Card (Swipeable Pager with editable title)
            item {
                BudgetBoxCard(
                    boxTitle = boxTitle,
                    monthlyBudget = monthlyBudget,
                    totalSpent = totalSpent,
                    todaySpent = todaySpent,
                    overflowFromPreviousDays = overflowFromPreviousDays,
                    budgetCategories = budgetCategories,
                    monthlyExpenses = monthlyExpenses,
                    selectedCategoryId = selectedCategoryId,
                    onSelectCategory = { catId -> viewModel.selectCategory(catId) },
                    selectedYearMonth = selectedYearMonth,
                    onEditBudgetClick = { showBudgetDialog = true },
                    onUpdateBoxTitle = { newTitle -> viewModel.updateBoxTitle(newTitle) }
                )
            }

            // Calendar View
            item {
                CalendarView(
                    selectedYearMonth = selectedYearMonth,
                    calendarDays = calendarDays,
                    onPrevMonth = { viewModel.previousMonth() },
                    onNextMonth = { viewModel.nextMonth() },
                    onDateClick = { date -> viewModel.selectDate(date) }
                )
            }

            // Expenses List Header
            item {
                val dateTitle = selectedDate?.let {
                    "${convertToBengaliDigits(it.dayOfMonth.toString())} ${getBengaliMonthName(it.monthValue)}-এর খরচ"
                } ?: "সকল খরচ"

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$dateTitle 📝",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    if (selectedDate != null) {
                        Surface(
                            onClick = { viewModel.selectDate(null) },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = "সব দেখাও 🔍",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // Expenses Items
            if (filteredExpenses.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "আজকে কোনো খরচ করা হয়নি! 🎉",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "নতুন খরচ যোগ করতে নিচের '+ খরচ যোগ করো' বাটনে চাপ দাও",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray
                            )
                        }
                    }
                }
            } else {
                items(filteredExpenses, key = { it.id }) { expense ->
                    ExpenseItemCard(
                        expense = expense,
                        onEditClick = { editingExpense = expense },
                        onDeleteClick = { viewModel.deleteExpense(expense) }
                    )
                }
            }
        }
    }

    // Dialogs & BottomSheets
    if (showAddDialog) {
        AddExpenseDialog(
            initialAmount = initialAmountForDialog,
            selectedDate = selectedDate ?: LocalDate.now(),
            budgetCategories = budgetCategories,
            initialCategoryId = if (selectedCategoryId != "all") selectedCategoryId else null,
            onOpenCalculator = { currentAmt ->
                viewModel.setCalculatorInitialValue(currentAmt)
                calculatorTarget = "EXPENSE"
                showCalculatorSheet = true
            },
            onSaveExpense = { amount, note, date, tags ->
                viewModel.addExpense(amount, note, date, tags)
            },
            onDismissRequest = {
                showAddDialog = false
                initialAmountForDialog = ""
            }
        )
    }

    if (editingExpense != null) {
        val expenseToEdit = editingExpense!!
        val expDate = Instant.ofEpochMilli(expenseToEdit.dateMillis)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
        val initAmtStr = if (expenseToEdit.amount % 1.0 == 0.0) {
            expenseToEdit.amount.toInt().toString()
        } else {
            expenseToEdit.amount.toString()
        }

        AddExpenseDialog(
            initialAmount = if (initialAmountForDialog.isNotEmpty()) initialAmountForDialog else initAmtStr,
            initialNote = expenseToEdit.note,
            selectedDate = expDate,
            isEditing = true,
            budgetCategories = budgetCategories,
            initialCategoryId = if (selectedCategoryId != "all") selectedCategoryId else null,
            onOpenCalculator = { currentAmt ->
                viewModel.setCalculatorInitialValue(currentAmt)
                calculatorTarget = "EXPENSE"
                showCalculatorSheet = true
            },
            onSaveExpense = { amount, note, date, tags ->
                viewModel.updateExpense(expenseToEdit, amount, note, date)
            },
            onDismissRequest = {
                editingExpense = null
                initialAmountForDialog = ""
            }
        )
    }

    if (showBudgetDialog) {
        SetBudgetDialog(
            budgetCategories = budgetCategories,
            onAddCategory = { name, amount, parentId, colorHex -> viewModel.addBudgetCategory(name, amount, parentId, colorHex) },
            onEditCategory = { id, name, amount, parentId, colorHex -> viewModel.updateBudgetCategory(id, name, amount, parentId, colorHex) },
            onRemoveCategory = { id -> viewModel.removeBudgetCategory(id) },
            onMoveCategoryUp = { id -> viewModel.moveBudgetCategoryUp(id) },
            onMoveCategoryDown = { id -> viewModel.moveBudgetCategoryDown(id) },
            onOpenCalculatorForNew = { currentAmt ->
                viewModel.setCalculatorInitialValue(currentAmt)
                calculatorTarget = "BUDGET_NEW"
                showCalculatorSheet = true
            },
            onOpenCalculatorForEdit = { currentAmt ->
                viewModel.setCalculatorInitialValue(currentAmt)
                calculatorTarget = "BUDGET_EDIT"
                showCalculatorSheet = true
            },
            calculatedBudgetAmount = calculatedBudgetAmount,
            budgetCalcTarget = if (calculatorTarget.startsWith("BUDGET_")) calculatorTarget.removePrefix("BUDGET_").lowercase() else null,
            onDismissRequest = {
                showBudgetDialog = false
                calculatedBudgetAmount = null
            }
        )
    }

    if (showCalculatorSheet) {
        QuickCalculatorSheet(
            calculatorState = calculatorState,
            onInputToken = { token -> viewModel.onCalculatorInput(token) },
            onUseValue = { calcResult ->
                showCalculatorSheet = false
                if (calculatorTarget == "EXPENSE") {
                    initialAmountForDialog = calcResult
                    showAddDialog = true
                } else {
                    calculatedBudgetAmount = calcResult.toDoubleOrNull()
                    showBudgetDialog = true
                }
            },
            onDismissRequest = { showCalculatorSheet = false }
        )
    }

    if (showDeleteAllDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteAllDialog = false },
            title = {
                Text(
                    text = "সব ট্রানজ্যাকশন মুছে ফেলতে চান? ⚠️",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Text(
                    text = "এটি আপনার সংরক্ষিত সকল ট্রানজ্যাকশন ডাটা মুছে ফেলবে। এই কাজটি আর ফিরিয়ে আনা সম্ভব নয়।",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteAllExpenses()
                        showDeleteAllDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("মুছে ফেলুন (Delete)")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAllDialog = false }) {
                    Text("বাতিল")
                }
            }
        )
    }
}
