package com.bukukas.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.bukukas.app.data.Transaction
import java.time.LocalDate

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun TxnFormDialog(
    transaction: Transaction?,
    initialAmount: String? = null,
    initialDesc: String? = null,
    onDismiss: () -> Unit,
    onSave: (String, String, Double, String, String, String) -> Unit
) {
    var type by remember { mutableStateOf(transaction?.type ?: "expense") }
    var amount by remember { mutableStateOf(initialAmount ?: transaction?.amount?.toString() ?: "") }
    var category by remember { mutableStateOf(transaction?.category ?: "Food") }
    var date by remember { mutableStateOf(transaction?.date ?: LocalDate.now().toString()) }
    var desc by remember { mutableStateOf(initialDesc ?: transaction?.description ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (transaction != null) "Edit" else "Add Transaction") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = type == "expense", onClick = { type = "expense" }, label = { Text("Expense") })
                    FilterChip(selected = type == "income", onClick = { type = "income" }, label = { Text("Income") })
                }
                OutlinedTextField(value = amount, onValueChange = { amount = it }, label = { Text("Amount") })
                OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") })
                OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("Date") })
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") })
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onSave(
                    transaction?.id ?: "txn-${System.currentTimeMillis()}-${(1000..9999).random()}",
                    type, amount.toDoubleOrNull() ?: 0.0, category, date, desc
                )
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}