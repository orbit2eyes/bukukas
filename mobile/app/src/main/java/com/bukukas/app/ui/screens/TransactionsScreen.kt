package com.bukukas.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bukukas.app.data.DbHelper
import com.bukukas.app.data.Transaction
import java.text.NumberFormat
import java.util.Locale

@Composable
fun TransactionsScreen(
    db: DbHelper,
    onScan: ((ScanResult) -> Unit) -> Unit
) {
    val fmt = NumberFormat.getInstance(Locale("id", "ID"))

    fun load(): List<Transaction> = db.getAll()

    var transactions by remember { mutableStateOf(load()) }
    var showForm by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Transaction?>(null) }

    // Pre-filled values from camera scan
    var scanAmount by remember { mutableStateOf("") }
    var scanDesc by remember { mutableStateOf("") }

    fun refresh() { transactions = load() }

    val totalIncome = with(transactions) { filter { it.type == "income" }.sumOf { it.amount } }
    val totalExpense = with(transactions) { filter { it.type == "expense" }.sumOf { it.amount } }
    val netTotal = totalIncome - totalExpense

    Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SummaryCard("Income", "Rp${fmt.format(totalIncome)}", Color(0xFF16a34a), Modifier.weight(1f))
            SummaryCard("Expense", "Rp${fmt.format(totalExpense)}", Color(0xFFdc2626), Modifier.weight(1f))
            SummaryCard("Net", "Rp${fmt.format(netTotal)}",
                if (netTotal >= 0) Color(0xFF16a34a) else Color(0xFFdc2626), Modifier.weight(1f))
        }

        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            Button(onClick = { editing = null; showForm = true }, modifier = Modifier.weight(1f)) {
                Text("+ Add")
            }
            OutlinedButton(onClick = {
                editing = null
                onScan { result ->
                    scanAmount = result.likelyAmount?.toLong()?.toString() ?: ""
                    val meaningfulLines = result.lines.filter { line ->
                        !line.any { it.isDigit() } && line.length > 3 && line.length < 50
                    }
                    scanDesc = if (meaningfulLines.isNotEmpty()) meaningfulLines.first() else ""
                    showForm = true
                }
            }) {
                Text("Scan")
            }
        }

        Spacer(Modifier.height(8.dp))
        val items = transactions
        if (items.isEmpty()) {
            Text("No transactions yet", modifier = Modifier.padding(16.dp), color = Color.Gray)
        } else {
            LazyColumn {
                items(items) { txn ->
                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(txn.date, fontSize = 12.sp, color = Color.Gray)
                                Text(txn.category, fontWeight = FontWeight.SemiBold)
                                if (txn.description.isNotEmpty()) {
                                    Text(txn.description, fontSize = 12.sp, color = Color(0xFF999999))
                                }
                            }
                            Text("Rp${fmt.format(txn.amount)}", fontWeight = FontWeight.Bold,
                                color = if (txn.type == "income") Color(0xFF16a34a) else Color(0xFFdc2626))
                            TextButton(onClick = { editing = txn; showForm = true }) { Text("Edit") }
                            TextButton(onClick = { db.delete(txn.id); refresh() }) { Text("Del", color = Color.Red) }
                        }
                    }
                }
            }
        }
    }

    if (showForm) {
        TxnFormDialog(
            transaction = editing,
            initialAmount = if (scanAmount.isNotEmpty()) scanAmount else null,
            initialDesc = if (scanDesc.isNotEmpty()) scanDesc else null,
            onDismiss = {
                showForm = false; editing = null
                scanAmount = ""; scanDesc = ""
            },
            onSave = { id, type, amount, category, date, desc ->
                val t = Transaction(id, type, amount, category, date, description = desc)
                if (editing != null) db.update(t) else db.insert(t)
                showForm = false; editing = null; refresh()
                scanAmount = ""; scanDesc = ""
            }
        )
    }
}