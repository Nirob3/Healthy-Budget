package com.example.data

import kotlinx.coroutines.flow.Flow

class ExpenseRepository(private val expenseDao: ExpenseDao) {
    val allExpenses: Flow<List<ExpenseEntity>> = expenseDao.getAllExpenses()

    fun getExpensesForMonthRange(startMillis: Long, endMillis: Long): Flow<List<ExpenseEntity>> {
        return expenseDao.getExpensesBetween(startMillis, endMillis)
    }

    suspend fun addExpense(expense: ExpenseEntity) {
        expenseDao.insertExpense(expense)
    }

    suspend fun updateExpense(expense: ExpenseEntity) {
        expenseDao.updateExpense(expense)
    }

    suspend fun deleteExpense(expense: ExpenseEntity) {
        expenseDao.deleteExpense(expense)
    }

    suspend fun deleteExpenseById(id: Int) {
        expenseDao.deleteExpenseById(id)
    }

    suspend fun deleteAllExpenses() {
        expenseDao.deleteAllExpenses()
    }

    fun getBudgetForMonth(monthKey: String): Flow<MonthlyBudgetEntity?> {
        return expenseDao.getBudgetForMonth(monthKey)
    }

    suspend fun setBudgetForMonth(monthKey: String, budgetAmount: Double) {
        expenseDao.setBudgetForMonth(MonthlyBudgetEntity(monthKey, budgetAmount))
    }
}
