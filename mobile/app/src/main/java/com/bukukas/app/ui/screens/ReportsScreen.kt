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
import java.time.LocalDate
import java.util.Locale

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun ReportsScreen(db: DbHelper) {
    val fmt = NumberFormat.getInstance(Locale("id", "ID"))
    var period by remember { mutableStateOf("monthly") }

    fun computeRange(p: String): Pair<String, String> {
        val today = LocalDate.now()
        val y = today.year
        val m = today.monthValue.toString().padStart(2, '0')
        val d = today.dayOfMonth.toString().padStart(2, '0')
        return when (p) {
            "daily" -> "$y-$m-$d" to "$y-$m-$d"
            "weekly" -> {
                val mon = today.minusDays((today.dayOfWeek.value - 1).toLong())
                mon.toString() to mon.plusDays(6).toString()
            }
            "monthly" -> {
                val last = today.withDayOfMonth(today.lengthOfMonth()).dayOfMonth.toString().padStart(2, '0')
                "$y-$m-01" to "$y-$m-$last"
            }
            else -> "$y-01-01" to "$y-12-31"
        }
    }

    val (start, end) = computeRange(period)
    var transactions by remember { mutableStateOf(db.getByDateRange(start, end)) }

    LaunchedEffect(period) {
        val (s, e) = computeRange(period)
        transactions = db.getByDateRange(s, e)
    }

    val totalIncome = with(transactions) { filter { it.type == "income" }.sumOf { it.amount } }
    val totalExpense = with(transactions) { filter { it.type == "expense" }.sumOf { it.amount } }
    val netTotal = totalIncome - totalExpense

    Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("daily", "weekly", "monthly", "yearly").forEach { p ->
                FilterChip(selected = period == p, onClick = { period = p },
                    label = { Text(p.replaceFirstChar { it.uppercase() }) })
            }
        }
        Spacer(Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SummaryCard("Income", "Rp${fmt.format(totalIncome)}", Color(0xFF16a34a), Modifier.weight(1f))
            SummaryCard("Expense", "Rp${fmt.format(totalExpense)}", Color(0xFFdc2626), Modifier.weight(1f))
            SummaryCard("Net", "Rp${fmt.format(netTotal)}",
                if (netTotal >= 0) Color(0xFF16a34a) else Color(0xFFdc2626), Modifier.weight(1f))
        }

        Spacer(Modifier.height(8.dp))
        Text("$start - $end", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)

        Spacer(Modifier.height(8.dp))
        Button(onClick = { }, modifier = Modifier.fillMaxWidth()) { Text("Export CSV") }

        Spacer(Modifier.height(8.dp))
        val items = transactions
        if (items.isEmpty()) {
            Text("No transactions this period", modifier = Modifier.padding(16.dp), color = Color.Gray)
        } else {
            LazyColumn {
                items(items) { txn ->
                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(txn.date, fontSize = 12.sp, color = Color.Gray)
                                Text(txn.category, fontWeight = FontWeight.SemiBold)
                            }
                            Text("Rp${fmt.format(txn.amount)}", fontWeight = FontWeight.Bold,
                                color = if (txn.type == "income") Color(0xFF16a34a) else Color(0xFFdc2626))
                        }
                    }
                }
            }
        }
    }
}