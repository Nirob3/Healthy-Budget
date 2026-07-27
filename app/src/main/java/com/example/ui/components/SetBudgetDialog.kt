package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.SubdirectoryArrowRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.BudgetCategory

val AvailableSubcategoryColors = listOf(
    "#4CAF50" to "সবুজ 🟢",
    "#9C27B0" to "বেগুনি 🟣",
    "#FF9800" to "কমলা 🟠",
    "#00BCD4" to "সায়ান 🔵",
    "#E91E63" to "গোলাপী 🩷",
    "#3F51B5" to "ইন্ডিগো 🟦",
    "#FF5722" to "লাল-কমলা 🔴",
    "#009688" to "টিয়াল 🟢"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SetBudgetDialog(
    budgetCategories: List<BudgetCategory>,
    onAddCategory: (name: String, amount: Double, parentId: String?, colorHex: String?) -> Unit,
    onEditCategory: (id: String, name: String, amount: Double, parentId: String?, colorHex: String?) -> Unit,
    onRemoveCategory: (String) -> Unit,
    onMoveCategoryUp: (String) -> Unit = {},
    onMoveCategoryDown: (String) -> Unit = {},
    onOpenCalculatorForNew: (String) -> Unit = {},
    onOpenCalculatorForEdit: (String) -> Unit = {},
    calculatedBudgetAmount: Double? = null,
    budgetCalcTarget: String? = null,
    onDismissRequest: () -> Unit
) {
    var newCategoryName by remember { mutableStateOf("") }
    var newCategoryAmount by remember { mutableStateOf("") }
    var isSubcategoryAdd by remember { mutableStateOf(false) }
    var selectedParentId by remember { mutableStateOf<String?>(null) }
    var selectedColorHex by remember { mutableStateOf(AvailableSubcategoryColors.first().first) }
    var showAddForm by remember { mutableStateOf(false) }

    var editingCategoryId by remember { mutableStateOf<String?>(null) }
    var editName by remember { mutableStateOf("") }
    var editAmount by remember { mutableStateOf("") }
    var editParentId by remember { mutableStateOf<String?>(null) }
    var editColorHex by remember { mutableStateOf<String?>(null) }

    val mainCategories = budgetCategories.filter { !it.isSubcategory }
    val totalAmount = budgetCategories.sumOf { it.amount }

    androidx.compose.runtime.LaunchedEffect(calculatedBudgetAmount, budgetCalcTarget) {
        if (calculatedBudgetAmount != null) {
            val strVal = if (calculatedBudgetAmount % 1.0 == 0.0) {
                calculatedBudgetAmount.toInt().toString()
            } else {
                calculatedBudgetAmount.toString()
            }
            if (budgetCalcTarget == "new") {
                newCategoryAmount = strVal
                showAddForm = true
            } else if (budgetCalcTarget == "edit") {
                editAmount = strVal
            }
        }
    }

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .testTag("set_budget_dialog"),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Savings,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Text(
                            text = "মাল্টিপল বাজেট ম্যানেজমেন্ট 🎯",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    IconButton(
                        onClick = onDismissRequest,
                        modifier = Modifier.testTag("close_budget_dialog")
                    ) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color.Gray)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Summary banner
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "মোট কম্বাইন্ড বাজেট",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                            Text(
                                text = "৳ ${totalAmount.toInt()}",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Text(
                            text = "${budgetCategories.size}টি ক্যাটাগরি ও সাব-ক্যাটাগরি",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "বাজেট ও সাব-ক্যাটাগরি তালিকা:",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Build organized hierarchical category display list
                val flatDisplayList = remember(budgetCategories) {
                    val list = mutableListOf<BudgetCategory>()
                    mainCategories.forEach { mainCat ->
                        list.add(mainCat)
                        val subCats = budgetCategories.filter { it.parentId == mainCat.id }
                        list.addAll(subCats)
                    }
                    // Or any orphan subcategories
                    val orphans = budgetCategories.filter { it.isSubcategory && mainCategories.none { m -> m.id == it.parentId } }
                    list.addAll(orphans)
                    list
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    itemsIndexed(flatDisplayList, key = { _, cat -> cat.id }) { index, category ->
                        val isEditing = editingCategoryId == category.id
                        val isSub = category.isSubcategory
                        val parentCat = if (isSub) mainCategories.find { it.id == category.parentId } else null

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSub) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f) else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = if (isSub) 16.dp else 0.dp)
                        ) {
                            if (isEditing) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    OutlinedTextField(
                                        value = editName,
                                        onValueChange = { editName = it },
                                        label = { Text("ক্যাটাগরির নাম") },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = true
                                    )
                                    OutlinedTextField(
                                        value = editAmount,
                                        onValueChange = { editAmount = it },
                                        label = { Text("বাজেট পরিমাণ (৳)") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        trailingIcon = {
                                            IconButton(onClick = { onOpenCalculatorForEdit(editAmount) }) {
                                                Icon(
                                                    imageVector = Icons.Default.Calculate,
                                                    contentDescription = "Calculator",
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = true
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        TextButton(onClick = { editingCategoryId = null }) {
                                            Text("বাতিল")
                                        }
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Button(
                                            onClick = {
                                                val amt = editAmount.toDoubleOrNull() ?: category.amount
                                                if (editName.isNotBlank() && amt > 0) {
                                                    onEditCategory(category.id, editName, amt, editParentId, editColorHex)
                                                    editingCategoryId = null
                                                }
                                            },
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = "Save Edit",
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("সেভ")
                                        }
                                    }
                                }
                            } else {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (isSub) {
                                            val badgeColor = parseColorSafely(category.colorHex ?: "#4CAF50")
                                            Icon(
                                                imageVector = Icons.Default.SubdirectoryArrowRight,
                                                contentDescription = null,
                                                tint = badgeColor,
                                                modifier = Modifier
                                                    .size(16.dp)
                                                    .padding(end = 2.dp)
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .clip(CircleShape)
                                                    .background(badgeColor)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                        } else {
                                            Icon(
                                                imageVector = Icons.Default.Folder,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier
                                                    .size(18.dp)
                                                    .padding(end = 2.dp)
                                            )
                                        }

                                        Column {
                                            Text(
                                                text = category.name,
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    fontWeight = if (isSub) FontWeight.Medium else FontWeight.Bold,
                                                    fontSize = 13.5.sp
                                                ),
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = if (isSub) "সাব: ৳ ${category.amount.toInt()}" else "বাজেট: ৳ ${category.amount.toInt()}",
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                                color = if (isSub) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        // Reorder Up
                                        IconButton(
                                            onClick = { onMoveCategoryUp(category.id) },
                                            enabled = index > 0,
                                            modifier = Modifier.size(26.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.KeyboardArrowUp,
                                                contentDescription = "Move Up",
                                                tint = if (index > 0) MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.3f),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }

                                        // Reorder Down
                                        IconButton(
                                            onClick = { onMoveCategoryDown(category.id) },
                                            enabled = index < flatDisplayList.lastIndex,
                                            modifier = Modifier.size(26.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.KeyboardArrowDown,
                                                contentDescription = "Move Down",
                                                tint = if (index < flatDisplayList.lastIndex) MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.3f),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }

                                        // Quick add subcategory button for main categories
                                        if (!isSub) {
                                            IconButton(
                                                onClick = {
                                                    isSubcategoryAdd = true
                                                    selectedParentId = category.id
                                                    showAddForm = true
                                                },
                                                modifier = Modifier.size(26.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Add,
                                                    contentDescription = "Add Subcategory",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }

                                        IconButton(
                                            onClick = {
                                                editingCategoryId = category.id
                                                editName = category.name
                                                editAmount = category.amount.toInt().toString()
                                                editParentId = category.parentId
                                                editColorHex = category.colorHex
                                            },
                                            modifier = Modifier.size(26.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Edit,
                                                contentDescription = "Edit Category",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }

                                        IconButton(
                                            onClick = { onRemoveCategory(category.id) },
                                            modifier = Modifier.size(26.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Remove category",
                                                tint = Color.Red.copy(alpha = 0.7f),
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Form to add a new category or sub-category
                if (showAddForm) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Category Type Selector (Main vs Subcategory)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = !isSubcategoryAdd,
                                onClick = {
                                    isSubcategoryAdd = false
                                    selectedParentId = null
                                },
                                label = { Text("প্রধান ক্যাটাগরি 📌") },
                                modifier = Modifier.weight(1f)
                            )

                            FilterChip(
                                selected = isSubcategoryAdd,
                                onClick = {
                                    isSubcategoryAdd = true
                                    if (selectedParentId == null && mainCategories.isNotEmpty()) {
                                        selectedParentId = mainCategories.first().id
                                    }
                                },
                                label = { Text("সাব-ক্যাটাগরি 🏷️") },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        // If Subcategory, pick parent category
                        if (isSubcategoryAdd && mainCategories.isNotEmpty()) {
                            Text(
                                text = "অভিভাবক (Parent) ক্যাটাগরি নির্বাচন করুন:",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                            )

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                mainCategories.forEach { parent ->
                                    val isSelected = selectedParentId == parent.id
                                    Surface(
                                        onClick = { selectedParentId = parent.id },
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                        border = if (isSelected) androidx.compose.foundation.BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null
                                    ) {
                                        Text(
                                            text = parent.name,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                            ),
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }

                            // Subcategory Color Picker
                            Text(
                                text = "ক্যালেন্ডার ডিসপ্লে রং (Color Badge):",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                            )

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AvailableSubcategoryColors.forEach { (hex, label) ->
                                    val isSelected = selectedColorHex == hex
                                    val color = parseColorSafely(hex)
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(color)
                                            .border(
                                                width = if (isSelected) 2.5.dp else 0.dp,
                                                color = if (isSelected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                                shape = CircleShape
                                            )
                                            .clickable { selectedColorHex = hex },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isSelected) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = newCategoryName,
                            onValueChange = { newCategoryName = it },
                            placeholder = { Text(if (isSubcategoryAdd) "সাব-ক্যাটাগরির নাম (যেমন: বিস্কুট)" else "ক্যাটাগরির নাম (যেমন: টিফিন/বই)") },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = newCategoryAmount,
                            onValueChange = { newCategoryAmount = it },
                            placeholder = { Text("পরিমাণ ৳ (যেমন: ২০০)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            trailingIcon = {
                                IconButton(onClick = { onOpenCalculatorForNew(newCategoryAmount) }) {
                                    Icon(
                                        imageVector = Icons.Default.Calculate,
                                        contentDescription = "Calculator",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { showAddForm = false },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("বাতিল")
                            }

                            Button(
                                onClick = {
                                    val amount = newCategoryAmount.toDoubleOrNull() ?: 0.0
                                    if (newCategoryName.isNotBlank() && amount > 0) {
                                        val pId = if (isSubcategoryAdd) selectedParentId else null
                                        val hex = if (isSubcategoryAdd) selectedColorHex else null
                                        onAddCategory(newCategoryName, amount, pId, hex)
                                        newCategoryName = ""
                                        newCategoryAmount = ""
                                        showAddForm = false
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("যোগ করো ✓")
                            }
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                isSubcategoryAdd = false
                                showAddForm = true
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                modifier = Modifier
                                    .size(18.dp)
                                    .padding(end = 4.dp)
                            )
                            Text(
                                text = "প্রধান বাজেট",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp
                                )
                            )
                        }

                        Button(
                            onClick = {
                                isSubcategoryAdd = true
                                if (mainCategories.isNotEmpty()) {
                                    selectedParentId = mainCategories.first().id
                                }
                                showAddForm = true
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondary
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.SubdirectoryArrowRight,
                                contentDescription = null,
                                modifier = Modifier
                                    .size(18.dp)
                                    .padding(end = 4.dp)
                            )
                            Text(
                                text = "সাব-ক্যাটাগরি 🏷️",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = onDismissRequest,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                ) {
                    Text(
                        text = "বন্ধ করো",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}
