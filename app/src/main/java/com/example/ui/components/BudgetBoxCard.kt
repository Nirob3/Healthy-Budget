package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.SubdirectoryArrowRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ExpenseEntity
import com.example.ui.BudgetCategory
import com.example.ui.theme.KidsGreen
import com.example.ui.theme.KidsPink
import java.time.YearMonth

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

private fun getSpentForSubCategory(subCat: BudgetCategory, expenses: List<ExpenseEntity>): Double {
    return expenses.filter { exp ->
        val tags = exp.getTagsList()
        tags.contains("cat_${subCat.id}") || tags.contains(subCat.id) || tags.contains(subCat.name)
    }.sumOf { it.amount }
}

private fun getSpentForMainCategory(
    mainCat: BudgetCategory,
    allCategories: List<BudgetCategory>,
    expenses: List<ExpenseEntity>
): Double {
    val subCategories = allCategories.filter { it.parentId == mainCat.id }
    val childIds = subCategories.map { "cat_${it.id}" }.toSet() + subCategories.map { it.id }.toSet()
    val childNames = subCategories.map { it.name }.toSet()

    return expenses.filter { exp ->
        val tags = exp.getTagsList()
        val matchesMain = tags.contains("cat_${mainCat.id}") ||
                tags.contains(mainCat.id) ||
                tags.contains(mainCat.name)
        val matchesSub = childIds.any { id -> tags.contains(id) } ||
                childNames.any { name -> tags.contains(name) }
        matchesMain && !matchesSub
    }.sumOf { it.amount }
}

private fun getTodaySpentForMainCategory(
    mainCat: BudgetCategory,
    allCategories: List<BudgetCategory>,
    expenses: List<ExpenseEntity>
): Double {
    val today = LocalDate.now()
    val subCategories = allCategories.filter { it.parentId == mainCat.id }
    val childIds = subCategories.map { "cat_${it.id}" }.toSet() + subCategories.map { it.id }.toSet()
    val childNames = subCategories.map { it.name }.toSet()

    return expenses.filter { exp ->
        val expDate = try {
            Instant.ofEpochMilli(exp.dateMillis)
                .atZone(ZoneId.systemDefault())
                .toLocalDate()
        } catch (e: Exception) {
            null
        }
        if (expDate != today) return@filter false

        val tags = exp.getTagsList()
        val matchesMain = tags.contains("cat_${mainCat.id}") ||
                tags.contains(mainCat.id) ||
                tags.contains(mainCat.name)
        val matchesSub = childIds.any { id -> tags.contains(id) } ||
                childNames.any { name -> tags.contains(name) }
        matchesMain && !matchesSub
    }.sumOf { it.amount }
}

@Composable
fun BudgetBoxCard(
    boxTitle: String,
    monthlyBudget: Double,
    totalSpent: Double,
    todaySpent: Double,
    overflowFromPreviousDays: Double = 0.0,
    budgetCategories: List<BudgetCategory>,
    monthlyExpenses: List<ExpenseEntity> = emptyList(),
    selectedCategoryId: String = "1",
    onSelectCategory: (String) -> Unit = {},
    selectedYearMonth: YearMonth,
    onEditBudgetClick: () -> Unit,
    onUpdateBoxTitle: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val mainCategories = remember(budgetCategories) {
        budgetCategories.filter { !it.isSubcategory }
    }

    val sortedMainCategories = remember(mainCategories, budgetCategories, monthlyExpenses) {
        val (exhausted, active) = mainCategories.partition { mainCat ->
            val catSpent = getSpentForMainCategory(mainCat, budgetCategories, monthlyExpenses)
            mainCat.amount > 0 && catSpent >= mainCat.amount
        }
        active + exhausted
    }

    val initialPage = remember(sortedMainCategories, selectedCategoryId) {
        val index = sortedMainCategories.indexOfFirst { it.id == selectedCategoryId }
        if (index >= 0) index else 0
    }

    val pageCount = sortedMainCategories.size + 1
    val pagerState = rememberPagerState(
        initialPage = initialPage.coerceIn(0, (pageCount - 1).coerceAtLeast(0)),
        pageCount = { pageCount }
    )

    // Synchronize category filter when user swipes pages and page settles
    LaunchedEffect(pagerState, sortedMainCategories) {
        snapshotFlow { pagerState.settledPage }.collect { settled ->
            if (settled < sortedMainCategories.size) {
                val cat = sortedMainCategories[settled]
                if (cat.id != selectedCategoryId) {
                    onSelectCategory(cat.id)
                }
            }
        }
    }

    // Sync pager scroll if selected category changes externally
    LaunchedEffect(selectedCategoryId, sortedMainCategories) {
        val index = sortedMainCategories.indexOfFirst { it.id == selectedCategoryId }
        if (index >= 0 && index != pagerState.settledPage && index < pagerState.pageCount && !pagerState.isScrollInProgress) {
            pagerState.animateScrollToPage(index)
        }
    }

    val lengthOfMonth = selectedYearMonth.lengthOfMonth()

    Column(modifier = modifier.fillMaxWidth()) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxWidth()
        ) { page ->
            if (page < sortedMainCategories.size) {
                val cat = sortedMainCategories[page]
                val catSpent = remember(cat, budgetCategories, monthlyExpenses) {
                    getSpentForMainCategory(cat, budgetCategories, monthlyExpenses)
                }
                val catTodaySpent = remember(cat, budgetCategories, monthlyExpenses) {
                    getTodaySpentForMainCategory(cat, budgetCategories, monthlyExpenses)
                }
                val currentDisplayBudget = cat.amount
                val isExhausted = currentDisplayBudget > 0 && catSpent >= currentDisplayBudget
                val rawDailyBudget = if (lengthOfMonth > 0) currentDisplayBudget / lengthOfMonth else 0.0
                val effectiveTodaySpent = catTodaySpent + overflowFromPreviousDays
                val remainingBudget = (currentDisplayBudget - catSpent).coerceAtLeast(0.0)
                val dailyUsagePercentage = if (rawDailyBudget > 0) (effectiveTodaySpent / rawDailyBudget).coerceIn(0.0, 1.0).toFloat() else 1f
                val allSubCategories = remember(budgetCategories, cat) { budgetCategories.filter { it.parentId == cat.id } }
                val visibleSubCategories = remember(allSubCategories, monthlyExpenses) {
                    val today = LocalDate.now()
                    allSubCategories.filter { sub ->
                        val subExpenses = monthlyExpenses.filter { exp ->
                            val tags = exp.getTagsList()
                            tags.contains("cat_${sub.id}") || tags.contains(sub.id) || tags.contains(sub.name)
                        }
                        val subSpent = subExpenses.sumOf { it.amount }
                        val subBudget = sub.amount
                        val isExhausted = subBudget > 0 && subSpent >= subBudget

                        if (!isExhausted) {
                            true
                        } else {
                            val latestExpenseDate = subExpenses.mapNotNull { exp ->
                                try {
                                    Instant.ofEpochMilli(exp.dateMillis)
                                        .atZone(ZoneId.systemDefault())
                                        .toLocalDate()
                                } catch (e: Exception) {
                                    null
                                }
                            }.maxOrNull()

                            if (latestExpenseDate != null && today.isAfter(latestExpenseDate)) {
                                false
                            } else {
                                true
                            }
                        }
                    }
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("budget_box_card_$page"),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                        ) {
                            // Header Row with Editable Title
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(vertical = 2.dp)
                                ) {
                                    Icon(
                                        imageVector = if (cat.isSubcategory) Icons.Default.SubdirectoryArrowRight else Icons.Default.Savings,
                                        contentDescription = "Piggy Bank",
                                        tint = if (cat.isSubcategory) parseColorSafely(cat.colorHex ?: "#4CAF50") else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier
                                            .size(20.dp)
                                            .padding(end = 4.dp)
                                    )
                                    Text(
                                        text = if (cat.isSubcategory) "${cat.name} 🏷️" else cat.name,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                IconButton(
                                    onClick = onEditBudgetClick,
                                    modifier = Modifier
                                        .size(32.dp)
                                        .testTag("edit_budget_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Edit Budget",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Main Stats Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = "মোট বাজেট",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.Gray
                                    )
                                    Text(
                                        text = "৳ ${currentDisplayBudget.toInt()}",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp
                                        ),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }

                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "দৈনিক খরচ",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = Color(0xFFE53935)
                                    )
                                    Text(
                                        text = "৳ ${catTodaySpent.toInt()}",
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontWeight = FontWeight.Black,
                                            fontSize = 18.sp
                                        ),
                                        color = Color(0xFFE53935)
                                    )
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "অবশিষ্ট বাজেট",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.Gray
                                    )
                                    Text(
                                        text = "৳ ${remainingBudget.toInt()}",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp
                                        ),
                                        color = if (remainingBudget <= 0) Color(0xFFE53935) else KidsGreen
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Progress Bar Section: Main budget on left, sub-budgets on right if present
                            if (visibleSubCategories.isEmpty()) {
                                Column {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "আজকের বাজেট লিমিট:",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "৳ ${effectiveTodaySpent.toInt()} / ৳ ${rawDailyBudget.toInt()}",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp
                                            ),
                                            color = Color(0xFFE53935)
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))

                                    LinearProgressIndicator(
                                        progress = { dailyUsagePercentage },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(10.dp)
                                            .clip(RoundedCornerShape(5.dp)),
                                        color = Color(0xFFE53935),
                                        trackColor = Color.Black.copy(alpha = 0.08f)
                                    )
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Main Budget Bar
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "আজকের বাজেট:",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 10.5.sp
                                                ),
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "৳${effectiveTodaySpent.toInt()}/৳${rawDailyBudget.toInt()}",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 10.5.sp
                                                ),
                                                color = Color(0xFFE53935)
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(3.dp))

                                        LinearProgressIndicator(
                                            progress = { dailyUsagePercentage },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(9.dp)
                                                .clip(RoundedCornerShape(4.5.dp)),
                                            color = Color(0xFFE53935),
                                            trackColor = Color.Black.copy(alpha = 0.08f)
                                        )
                                    }

                                    // Sub-budget Bar(s) on the Right
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        visibleSubCategories.forEach { sub ->
                                            val subSpent = remember(sub, monthlyExpenses) {
                                                getSpentForSubCategory(sub, monthlyExpenses)
                                            }
                                            val subBudget = sub.amount
                                            val subProgress = if (subBudget > 0) (subSpent / subBudget).coerceIn(0.0, 1.0).toFloat() else 0f
                                            val barColor = parseColorSafely(sub.colorHex ?: "#4CAF50")

                                            Column {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text(
                                                        text = "↳ ${sub.name}",
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 10.5.sp
                                                        ),
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                        maxLines = 1
                                                    )
                                                    Text(
                                                        text = "৳${subSpent.toInt()}/৳${subBudget.toInt()}",
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 10.5.sp
                                                        ),
                                                        color = barColor
                                                    )
                                                }

                                                Spacer(modifier = Modifier.height(2.dp))

                                                LinearProgressIndicator(
                                                    progress = { subProgress },
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(8.dp)
                                                        .clip(RoundedCornerShape(4.dp)),
                                                    color = barColor,
                                                    trackColor = barColor.copy(alpha = 0.18f)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Overflow deduction notice if any
                            if (overflowFromPreviousDays > 0) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(0xFFE53935).copy(alpha = 0.12f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "⚠️ আগের দিনের অতিরিক্ত ৳ ${overflowFromPreviousDays.toInt()} আগেই আজকের বাজেটে খরচ হিসেবে ধরা হয়েছে",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp
                                        ),
                                        color = Color(0xFFD32F2F),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }

                        // Watermark Overlay when budget is finished/exhausted
                        if (isExhausted) {
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .background(Color.Red.copy(alpha = 0.08f))
                                    .clip(RoundedCornerShape(18.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Surface(
                                    color = Color.Red.copy(alpha = 0.22f),
                                    shape = RoundedCornerShape(12.dp),
                                    border = androidx.compose.foundation.BorderStroke(2.dp, Color(0xFFD32F2F).copy(alpha = 0.6f)),
                                    modifier = Modifier.padding(12.dp)
                                ) {
                                    Text(
                                        text = "🚫 বাজেট শেষ 🚫",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Black,
                                            fontSize = 18.sp,
                                            letterSpacing = 1.sp
                                        ),
                                        color = Color(0xFFD32F2F),
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                // Last Page: Empty Card with "tap to add"
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .clickable { onEditBudgetClick() }
                        .testTag("add_budget_empty_card"),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                            .border(
                                width = 1.5.dp,
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                                shape = RoundedCornerShape(18.dp)
                            )
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Tap to add",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = "tap to add",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                ),
                                color = MaterialTheme.colorScheme.primary
                            )

                            Spacer(modifier = Modifier.height(2.dp))

                            Text(
                                text = "নতুন বাজেট বা ক্যাটাগরি যোগ করতে এখানে ট্যাপ করুন 🎯",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                color = Color.Gray
                            )
                        }
                    }
                }
            }
        }

        // Pager Indicator Dots
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            repeat(pageCount) { index ->
                val color = if (pagerState.currentPage == index) MaterialTheme.colorScheme.primary else Color.LightGray
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .size(if (pagerState.currentPage == index) 8.dp else 6.dp)
                        .clip(CircleShape)
                        .background(color)
                )
            }
        }
    }
}
