package com.example.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.ExpenseEntity
import com.example.data.ExpenseRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

data class CalendarDayState(
    val date: LocalDate,
    val isCurrentMonth: Boolean,
    val isToday: Boolean,
    val totalSpent: Double,
    val isSelected: Boolean
)

data class TagSummary(
    val tagName: String,
    val totalAmount: Double,
    val count: Int
)

data class BudgetCategory(
    val id: String,
    val name: String,
    val amount: Double
)

data class CalculatorState(
    val expression: String = "",
    val result: String = "0",
    val isError: Boolean = false
)

class KidsExpenseViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: ExpenseRepository

    init {
        val database = AppDatabase.getDatabase(application)
        repository = ExpenseRepository(database.expenseDao())
    }

    private val prefs = application.getSharedPreferences("kids_expense_prefs", Context.MODE_PRIVATE)

    // Helper functions for SharedPreferences persistence
    private fun loadBudgetCategories(): List<BudgetCategory> {
        val jsonString = prefs.getString("budget_categories_json", null)
        if (!jsonString.isNullOrBlank()) {
            try {
                val array = org.json.JSONArray(jsonString)
                val list = mutableListOf<BudgetCategory>()
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    list.add(
                        BudgetCategory(
                            id = obj.getString("id"),
                            name = obj.getString("name"),
                            amount = obj.getDouble("amount")
                        )
                    )
                }
                if (list.isNotEmpty()) return list
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        return listOf(
            BudgetCategory("1", "সাধারণ খরচ (General)", 1000.0),
            BudgetCategory("2", "টিফিন ও স্ন্যাক্স", 500.0),
            BudgetCategory("3", "বই ও পেন্সিল", 300.0)
        )
    }

    private fun saveBudgetCategories(categories: List<BudgetCategory>) {
        try {
            val array = org.json.JSONArray()
            categories.forEach { cat ->
                val obj = org.json.JSONObject()
                obj.put("id", cat.id)
                obj.put("name", cat.name)
                obj.put("amount", cat.amount)
                array.put(obj)
            }
            prefs.edit().putString("budget_categories_json", array.toString()).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun loadRemovedTags(): Set<String> {
        return prefs.getStringSet("removed_tags", emptySet()) ?: emptySet()
    }

    private fun saveRemovedTags(tags: Set<String>) {
        prefs.edit().putStringSet("removed_tags", tags).apply()
    }

    // Dark Theme state
    private val _isDarkMode = MutableStateFlow(prefs.getBoolean("is_dark_mode", false))
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    // Box Title state
    private val _boxTitle = MutableStateFlow(prefs.getString("box_title", "মাসের বাজেট বক্স 📦") ?: "মাসের বাজেট বক্স 📦")
    val boxTitle: StateFlow<String> = _boxTitle.asStateFlow()

    fun toggleDarkMode() {
        val newMode = !_isDarkMode.value
        _isDarkMode.value = newMode
        prefs.edit().putBoolean("is_dark_mode", newMode).apply()
    }

    fun updateBoxTitle(newTitle: String) {
        if (newTitle.isNotBlank()) {
            val trimmed = newTitle.trim()
            _boxTitle.value = trimmed
            prefs.edit().putString("box_title", trimmed).apply()
        }
    }

    // Selected Month & Year
    private val _selectedYearMonth = MutableStateFlow(YearMonth.now())
    val selectedYearMonth: StateFlow<YearMonth> = _selectedYearMonth.asStateFlow()

    // Selected Date in Calendar
    private val _selectedDate = MutableStateFlow<LocalDate?>(LocalDate.now())
    val selectedDate: StateFlow<LocalDate?> = _selectedDate.asStateFlow()

    // Selected Tag Filter (null means all)
    private val _selectedTagFilter = MutableStateFlow<String?>(null)
    val selectedTagFilter: StateFlow<String?> = _selectedTagFilter.asStateFlow()

    // Calculator State
    private val _calculatorState = MutableStateFlow(CalculatorState())
    val calculatorState: StateFlow<CalculatorState> = _calculatorState.asStateFlow()

    // Default predefined tag suggestions
    val defaultTagSuggestions = listOf(
        "চকলেট", "খাতা", "খেলনা", "আইসক্রিম", "টিফিন", "বই", "উপহার", "জুস", "আঁকার খাতা", "পেন্সিল"
    )

    // Removed Tags set
    private val _removedTags = MutableStateFlow<Set<String>>(loadRemovedTags())

    // Multiple Budget Categories
    private val _budgetCategories = MutableStateFlow(loadBudgetCategories())
    val budgetCategories: StateFlow<List<BudgetCategory>> = _budgetCategories.asStateFlow()

    // Selected Active Budget Category ID (Remembered state)
    private val _selectedCategoryId = MutableStateFlow(
        prefs.getString("selected_category_id", "1") ?: "1"
    )
    val selectedCategoryId: StateFlow<String> = _selectedCategoryId.asStateFlow()

    fun selectCategory(id: String) {
        _selectedCategoryId.value = id
        prefs.edit().putString("selected_category_id", id).apply()
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val monthlyExpenses: StateFlow<List<ExpenseEntity>> = _selectedYearMonth.flatMapLatest { ym ->
        val start = ym.atDay(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val end = ym.atEndOfMonth().atTime(23, 59, 59).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        repository.getExpensesForMonthRange(start, end)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Category filtered monthly expenses
    val activeCategoryExpenses: StateFlow<List<ExpenseEntity>> = combine(
        monthlyExpenses,
        _selectedCategoryId,
        _budgetCategories
    ) { expenses, catId, categories ->
        val activeCategory = categories.find { it.id == catId }
        if (catId == "all" || activeCategory == null) {
            expenses
        } else {
            expenses.filter { exp ->
                exp.getTagsList().contains(activeCategory.name) ||
                exp.getTagsList().contains("cat_${activeCategory.id}") ||
                exp.getTagsList().contains(activeCategory.id)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val monthlyBudgetAmount: StateFlow<Double> = combine(
        _selectedCategoryId,
        _budgetCategories
    ) { catId, categories ->
        val activeCategory = categories.find { it.id == catId }
        if (catId == "all" || activeCategory == null) {
            categories.sumOf { it.amount }
        } else {
            activeCategory.amount
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 5000.0)

    // Total monthly spent for active category
    val totalMonthlySpent: StateFlow<Double> = activeCategoryExpenses.combine(MutableStateFlow(0.0)) { expenses, _ ->
        expenses.sumOf { it.amount }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // Today's total spent for active category
    val todaySpent: StateFlow<Double> = activeCategoryExpenses.combine(MutableStateFlow(0.0)) { expenses, _ ->
        val today = LocalDate.now()
        expenses.filter {
            val expDate = Instant.ofEpochMilli(it.dateMillis)
                .atZone(ZoneId.systemDefault())
                .toLocalDate()
            expDate == today
        }.sumOf { it.amount }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // Past Budget Overflow for active category
    val overflowFromPreviousDays: StateFlow<Double> = combine(
        activeCategoryExpenses,
        monthlyBudgetAmount,
        _selectedYearMonth
    ) { expenses, budget, ym ->
        val today = LocalDate.now()
        if (today.month != ym.month || today.year != ym.year) return@combine 0.0

        val lengthOfMonth = ym.lengthOfMonth()
        if (lengthOfMonth <= 0 || budget <= 0) return@combine 0.0
        val dailyBudget = budget / lengthOfMonth
        val dayOfMonth = today.dayOfMonth
        if (dayOfMonth <= 1) return@combine 0.0

        // Spent prior to today in current month
        val spentBeforeToday = expenses.filter {
            val expDate = Instant.ofEpochMilli(it.dateMillis)
                .atZone(ZoneId.systemDefault())
                .toLocalDate()
            expDate.isBefore(today) && expDate.month == ym.month && expDate.year == ym.year
        }.sumOf { it.amount }

        val expectedBudgetBeforeToday = (dayOfMonth - 1) * dailyBudget
        (spentBeforeToday - expectedBudgetBeforeToday).coerceAtLeast(0.0)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // Calendar grid days (Filtered by active selected box category)
    val calendarDays: StateFlow<List<CalendarDayState>> = combine(
        _selectedYearMonth,
        activeCategoryExpenses,
        _selectedDate
    ) { ym, expenses, selected ->
        val today = LocalDate.now()
        val firstDayOfMonth = ym.atDay(1)
        val dayOfWeek = firstDayOfMonth.dayOfWeek.value % 7 // Sunday = 0 or Monday start
        val startDate = firstDayOfMonth.minusDays(dayOfWeek.toLong())

        val days = mutableListOf<CalendarDayState>()
        for (i in 0 until 42) { // 6 weeks grid
            val date = startDate.plusDays(i.toLong())
            val isCurrentMonth = date.month == ym.month
            
            // Calculate total spent for this date
            val spentForDay = expenses.filter {
                val expenseDate = Instant.ofEpochMilli(it.dateMillis)
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate()
                expenseDate == date
            }.sumOf { it.amount }

            days.add(
                CalendarDayState(
                    date = date,
                    isCurrentMonth = isCurrentMonth,
                    isToday = date == today,
                    totalSpent = spentForDay,
                    isSelected = selected == date
                )
            )
        }
        days
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // All available tags from expenses + default list excluding removed ones
    val allAvailableTags: StateFlow<List<String>> = combine(
        monthlyExpenses,
        _removedTags
    ) { expenses, removed ->
        val tagsFromExpenses = expenses.flatMap { it.getTagsList() }
        (defaultTagSuggestions + tagsFromExpenses)
            .filter { !removed.contains(it) }
            .distinct()
            .sorted()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), defaultTagSuggestions)

    fun removeTag(tag: String) {
        val updated = _removedTags.value + tag
        _removedTags.value = updated
        saveRemovedTags(updated)
        if (_selectedTagFilter.value == tag) {
            _selectedTagFilter.value = null
        }
    }

    fun moveBudgetCategoryUp(id: String) {
        val current = _budgetCategories.value.toMutableList()
        val index = current.indexOfFirst { it.id == id }
        if (index > 0) {
            val temp = current[index]
            current[index] = current[index - 1]
            current[index - 1] = temp
            _budgetCategories.value = current
            saveBudgetCategories(current)
        }
    }

    fun moveBudgetCategoryDown(id: String) {
        val current = _budgetCategories.value.toMutableList()
        val index = current.indexOfFirst { it.id == id }
        if (index >= 0 && index < current.size - 1) {
            val temp = current[index]
            current[index] = current[index + 1]
            current[index + 1] = temp
            _budgetCategories.value = current
            saveBudgetCategories(current)
        }
    }

    fun addBudgetCategory(name: String, amount: Double) {
        if (name.isBlank() || amount <= 0) return
        val newCategory = BudgetCategory(
            id = System.currentTimeMillis().toString(),
            name = name,
            amount = amount
        )
        val updated = _budgetCategories.value + newCategory
        _budgetCategories.value = updated
        saveBudgetCategories(updated)
    }

    fun updateBudgetCategory(id: String, name: String, amount: Double) {
        if (name.isBlank() || amount <= 0) return
        val updated = _budgetCategories.value.map { cat ->
            if (cat.id == id) cat.copy(name = name, amount = amount) else cat
        }
        _budgetCategories.value = updated
        saveBudgetCategories(updated)
    }

    fun removeBudgetCategory(id: String) {
        if (_budgetCategories.value.size > 1) {
            val updated = _budgetCategories.value.filter { it.id != id }
            _budgetCategories.value = updated
            saveBudgetCategories(updated)
        }
    }

    // Tag summaries for Tag Analytics
    val tagSummaries: StateFlow<List<TagSummary>> = monthlyExpenses.combine(MutableStateFlow(0.0)) { expenses, _ ->
        val map = mutableMapOf<String, Pair<Double, Int>>()
        for (expense in expenses) {
            val tags = expense.getTagsList().ifEmpty { listOf("অন্যান্য") }
            for (tag in tags) {
                val current = map.getOrDefault(tag, Pair(0.0, 0))
                map[tag] = Pair(current.first + expense.amount, current.second + 1)
            }
        }
        map.map { (tag, pair) ->
            TagSummary(tagName = tag, totalAmount = pair.first, count = pair.second)
        }.sortedByDescending { it.totalAmount }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtered expenses list based on selected date, selected tag, or active budget category
    val filteredExpenses: StateFlow<List<ExpenseEntity>> = combine(
        activeCategoryExpenses,
        _selectedDate,
        _selectedTagFilter
    ) { expenses, date, tagFilter ->
        expenses.filter { exp ->
            val matchesDate = if (date == null) true else {
                val expDate = Instant.ofEpochMilli(exp.dateMillis)
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate()
                expDate == date
            }
            val matchesTag = if (tagFilter.isNullOrBlank()) true else {
                exp.getTagsList().contains(tagFilter)
            }
            matchesDate && matchesTag
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Actions
    fun previousMonth() {
        _selectedYearMonth.value = _selectedYearMonth.value.minusMonths(1)
        _selectedDate.value = _selectedYearMonth.value.atDay(1)
    }

    fun nextMonth() {
        _selectedYearMonth.value = _selectedYearMonth.value.plusMonths(1)
        _selectedDate.value = _selectedYearMonth.value.atDay(1)
    }

    fun selectDate(date: LocalDate?) {
        _selectedDate.value = date
    }

    fun selectTagFilter(tag: String?) {
        _selectedTagFilter.value = if (_selectedTagFilter.value == tag) null else tag
    }

    fun addExpense(amount: Double, note: String, date: LocalDate, tags: List<String>) {
        viewModelScope.launch {
            val millis = date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
            val catId = _selectedCategoryId.value
            val activeCategory = _budgetCategories.value.find { it.id == catId }
            
            val finalTags = tags.toMutableList()
            if (activeCategory != null && catId != "all") {
                if (!finalTags.contains(activeCategory.name)) {
                    finalTags.add(activeCategory.name)
                }
                if (!finalTags.contains("cat_${activeCategory.id}")) {
                    finalTags.add("cat_${activeCategory.id}")
                }
            }

            val entity = ExpenseEntity(
                amount = amount,
                note = note.ifBlank { "সাধারণ খরচ" },
                dateMillis = millis,
                tagsRaw = ExpenseEntity.createTagsString(finalTags)
            )
            repository.addExpense(entity)
        }
    }

    fun updateExpense(expense: ExpenseEntity, newAmount: Double, newNote: String, newDate: LocalDate) {
        viewModelScope.launch {
            val millis = newDate.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
            val updatedEntity = expense.copy(
                amount = newAmount,
                note = newNote.ifBlank { "সাধারণ খরচ" },
                dateMillis = millis
            )
            repository.updateExpense(updatedEntity)
        }
    }

    fun deleteExpense(expense: ExpenseEntity) {
        viewModelScope.launch {
            repository.deleteExpense(expense)
        }
    }

    fun deleteAllExpenses() {
        viewModelScope.launch {
            repository.deleteAllExpenses()
        }
    }

    fun setMonthlyBudget(amount: Double) {
        viewModelScope.launch {
            val monthKey = _selectedYearMonth.value.format(DateTimeFormatter.ofPattern("yyyy-MM"))
            repository.setBudgetForMonth(monthKey, amount)
        }
    }

    // --- Calculator Engine ---
    fun onCalculatorInput(token: String) {
        val current = _calculatorState.value
        when (token) {
            "AC" -> _calculatorState.value = CalculatorState()
            "C" -> {
                if (current.expression.isNotEmpty()) {
                    val newExpr = current.expression.dropLast(1)
                    _calculatorState.value = current.copy(
                        expression = newExpr,
                        result = evaluateExpression(newExpr)
                    )
                }
            }
            "=" -> {
                val res = evaluateExpression(current.expression)
                _calculatorState.value = current.copy(
                    expression = res,
                    result = res
                )
            }
            else -> {
                val newExpr = current.expression + token
                _calculatorState.value = current.copy(
                    expression = newExpr,
                    result = evaluateExpression(newExpr)
                )
            }
        }
    }

    private fun evaluateExpression(expr: String): String {
        if (expr.isBlank()) return "0"
        try {
            // Simple arithmetic parser for +, -, *, /
            val sanitized = expr.replace("×", "*").replace("÷", "/")
            val result = simpleEval(sanitized)
            return if (result % 1.0 == 0.0) {
                result.toLong().toString()
            } else {
                String.format(Locale.US, "%.2f", result)
            }
        } catch (e: Exception) {
            return "..."
        }
    }

    private fun simpleEval(expr: String): Double {
        var cleanExpr = expr.trim()
        if (cleanExpr.isEmpty()) return 0.0
        
        // Remove trailing operator if user is typing
        if (cleanExpr.endsWith("+") || cleanExpr.endsWith("-") || cleanExpr.endsWith("*") || cleanExpr.endsWith("/")) {
            cleanExpr = cleanExpr.dropLast(1)
        }
        if (cleanExpr.isEmpty()) return 0.0

        val tokens = mutableListOf<String>()
        var numberBuffer = StringBuilder()
        for (char in cleanExpr) {
            if (char in listOf('+', '-', '*', '/')) {
                if (numberBuffer.isNotEmpty()) {
                    tokens.add(numberBuffer.toString())
                    numberBuffer = StringBuilder()
                }
                tokens.add(char.toString())
            } else {
                numberBuffer.append(char)
            }
        }
        if (numberBuffer.isNotEmpty()) {
            tokens.add(numberBuffer.toString())
        }

        if (tokens.isEmpty()) return 0.0

        // Perform * and /
        val afterMultDiv = mutableListOf<String>()
        var idx = 0
        while (idx < tokens.size) {
            val token = tokens[idx]
            if (token == "*" || token == "/") {
                if (afterMultDiv.isNotEmpty() && idx + 1 < tokens.size) {
                    val prev = afterMultDiv.removeAt(afterMultDiv.size - 1).toDoubleOrNull() ?: 0.0
                    val next = tokens[idx + 1].toDoubleOrNull() ?: 1.0
                    val res = if (token == "*") prev * next else if (next != 0.0) prev / next else 0.0
                    afterMultDiv.add(res.toString())
                    idx += 2
                    continue
                }
            }
            afterMultDiv.add(token)
            idx++
        }

        // Perform + and -
        var total = afterMultDiv.firstOrNull()?.toDoubleOrNull() ?: 0.0
        idx = 1
        while (idx < afterMultDiv.size - 1) {
            val op = afterMultDiv[idx]
            val nextVal = afterMultDiv[idx + 1].toDoubleOrNull() ?: 0.0
            if (op == "+") total += nextVal
            if (op == "-") total -= nextVal
            idx += 2
        }

        return total
    }
}
