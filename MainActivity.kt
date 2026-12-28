package com.mindful.budgetwidget

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.appwidget.updateAll
import com.mindful.budgetwidget.data.BudgetRepository
import com.mindful.budgetwidget.data.BudgetSnapshot
import com.mindful.budgetwidget.widget.MindfulBudgetWidget
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repository = BudgetRepository(applicationContext)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Color(0xFF34D399),
                    secondary = Color(0xFF38BDF8),
                    background = Color(0xFF090B10),
                    surface = Color(0xFF131722)
                )
            ) {
                MindfulBudgetScreen(repository = repository)
            }
        }
    }
}

@Composable
fun MindfulBudgetScreen(repository: BudgetRepository) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snapshot by repository.snapshotFlow.collectAsState(initial = BudgetSnapshot())

    var budgetInput by remember { mutableStateOf("") }
    var spentInput by remember { mutableStateOf("") }
    var debtInput by remember { mutableStateOf("") }
    var originalDebtInput by remember { mutableStateOf("") }
    var daysLeftInput by remember { mutableStateOf("") }
    var mantraInput by remember { mutableStateOf("") }
    var quickExpenseInput by remember { mutableStateOf("") }
    var quickPaymentInput by remember { mutableStateOf("") }
    var statusMessage by remember { mutableStateOf("") }

    LaunchedEffect(snapshot) {
        budgetInput = snapshot.monthlyBudget.toLong().toString()
        spentInput = snapshot.totalSpent.toLong().toString()
        debtInput = snapshot.totalDebt.toLong().toString()
        originalDebtInput = snapshot.originalDebt.toLong().toString()
        daysLeftInput = snapshot.daysLeftInCycle.toString()
        mantraInput = snapshot.mantra
    }

    fun refreshWidget(msg: String) {
        scope.launch {
            MindfulBudgetWidget().updateAll(context)
            statusMessage = msg
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF090B10))
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Mindful Budget Widget",
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Changes sync live to your lockscreen and home screen widget.",
            color = Color(0xFF94A3B8),
            fontSize = 13.sp
        )

        // Summary Card
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF131722)),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Safe to Spend Today", color = Color(0xFF94A3B8), fontSize = 12.sp)
                Text(
                    text = snapshot.formatMoney(snapshot.dailySafeToSpend, respectDiscreet = false),
                    color = Color(0xFF34D399),
                    fontSize = 30.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        "Budget left: ${snapshot.formatMoney(snapshot.budgetRemaining, respectDiscreet = false)}",
                        color = Color.White,
                        fontSize = 13.sp
                    )
                    Text(
                        "Debt: ${snapshot.formatMoney(snapshot.totalDebt, respectDiscreet = false)}",
                        color = Color(0xFFFB7185),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Quick Actions Card
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF131722)),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Quick Log", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = quickExpenseInput,
                        onValueChange = { quickExpenseInput = it },
                        label = { Text("Add Expense (${snapshot.currencySymbol})") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    Button(
                        onClick = {
                            val amt = quickExpenseInput.toDoubleOrNull() ?: 0.0
                            if (amt > 0.0) {
                                scope.launch {
                                    repository.addExpense(amt)
                                    quickExpenseInput = ""
                                    refreshWidget("Expense added & widget updated.")
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF34D399))
                    ) {
                        Text("Log", color = Color(0xFF04130D), fontWeight = FontWeight.Bold)
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = quickPaymentInput,
                        onValueChange = { quickPaymentInput = it },
                        label = { Text("Pay Debt (${snapshot.currencySymbol})") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    Button(
                        onClick = {
                            val amt = quickPaymentInput.toDoubleOrNull() ?: 0.0
                            if (amt > 0.0) {
                                scope.launch {
                                    repository.payDebt(amt)
                                    quickPaymentInput = ""
                                    refreshWidget("Debt payment applied & widget updated.")
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF38BDF8))
                    ) {
                        Text("Pay", color = Color(0xFF04130D), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Settings & Figures Card
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF131722)),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Budget & Debt Figures", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)

                OutlinedTextField(
                    value = budgetInput,
                    onValueChange = { budgetInput = it },
                    label = { Text("Monthly Budget (${snapshot.currencySymbol})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = spentInput,
                    onValueChange = { spentInput = it },
                    label = { Text("Spent So Far (${snapshot.currencySymbol})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = debtInput,
                    onValueChange = { debtInput = it },
                    label = { Text("Current Total Debt (${snapshot.currencySymbol})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = originalDebtInput,
                    onValueChange = { originalDebtInput = it },
                    label = { Text("Starting Total Debt (${snapshot.currencySymbol})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = daysLeftInput,
                    onValueChange = { daysLeftInput = it },
                    label = { Text("Days Left in Cycle (1-31)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = mantraInput,
                    onValueChange = { mantraInput = it },
                    label = { Text("Lockscreen Reminder Line") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Discreet Mode on Widget", color = Color.White, fontSize = 14.sp)
                    Switch(
                        checked = snapshot.discreetMode,
                        onCheckedChange = { checked ->
                            scope.launch {
                                repository.saveSnapshot(snapshot.copy(discreetMode = checked))
                                refreshWidget("Discreet mode updated.")
                            }
                        }
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = {
                            scope.launch {
                                repository.saveSnapshot(
                                    snapshot.copy(
                                        monthlyBudget = budgetInput.toDoubleOrNull() ?: snapshot.monthlyBudget,
                                        totalSpent = spentInput.toDoubleOrNull() ?: snapshot.totalSpent,
                                        totalDebt = debtInput.toDoubleOrNull() ?: snapshot.totalDebt,
                                        originalDebt = originalDebtInput.toDoubleOrNull() ?: snapshot.originalDebt,
                                        daysLeftInCycle = daysLeftInput.toIntOrNull() ?: snapshot.daysLeftInCycle,
                                        mantra = mantraInput
                                    )
                                )
                                refreshWidget("Saved & synced to widget!")
                            }
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF34D399))
                    ) {
                        Text("Save & Sync Widget", color = Color(0xFF04130D), fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = { refreshWidget("Widget refreshed.") }
                    ) {
                        Text("Refresh")
                    }
                }

                if (statusMessage.isNotBlank()) {
                    Text(statusMessage, color = Color(0xFF34D399), fontSize = 12.sp)
                }
            }
        }
    }
}
