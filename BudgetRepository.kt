package com.mindful.budgetwidget.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.text.NumberFormat
import java.time.LocalDate
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToLong

val Context.budgetDataStore: DataStore<Preferences> by preferencesDataStore(name = "mindful_budget_prefs")

data class BudgetSnapshot(
    val currencySymbol: String = "₱",
    val monthlyBudget: Double = 25000.0,
    val totalSpent: Double = 17000.0,
    val totalDebt: Double = 82500.0,
    val originalDebt: Double = 141000.0,
    val daysLeftInCycle: Int = defaultDaysLeft(),
    val discreetMode: Boolean = false,
    val mantra: String = "Pause before tapping pay."
) {
    val budgetRemaining: Double
        get() = monthlyBudget - totalSpent

    val budgetPercentLeft: Int
        get() = if (monthlyBudget <= 0.0) 0
        else ((budgetRemaining / monthlyBudget) * 100.0).toInt().coerceIn(0, 100)

    val dailySafeToSpend: Double
        get() = if (budgetRemaining <= 0.0) 0.0
        else budgetRemaining / max(1, daysLeftInCycle)

    val debtPaidPercent: Int
        get() {
            val base = max(originalDebt, totalDebt)
            if (base <= 0.0) return 100
            return (((base - totalDebt) / base) * 100.0).toInt().coerceIn(0, 100)
        }

    val statusLabel: String
        get() = when {
            monthlyBudget > 0.0 && budgetRemaining < 0.0 -> "Over Budget"
            monthlyBudget > 0.0 && budgetPercentLeft <= 20 -> "Spend Carefully"
            else -> "On Track"
        }

    fun formatMoney(amount: Double, respectDiscreet: Boolean = true): String {
        if (respectDiscreet && discreetMode) {
            return "$currencySymbol ••••"
        }
        val rounded = amount.roundToLong()
        val sign = if (rounded < 0L) "-" else ""
        val formatted = NumberFormat.getNumberInstance(Locale.US).format(kotlin.math.abs(rounded))
        return "$sign$currencySymbol$formatted"
    }

    companion object {
        fun defaultDaysLeft(): Int {
            val today = LocalDate.now()
            return max(1, today.lengthOfMonth() - today.dayOfMonth + 1)
        }
    }
}

class BudgetRepository(private val context: Context) {

    private object Keys {
        val CURRENCY = stringPreferencesKey("currency_symbol")
        val MONTHLY_BUDGET = doublePreferencesKey("monthly_budget")
        val TOTAL_SPENT = doublePreferencesKey("total_spent")
        val TOTAL_DEBT = doublePreferencesKey("total_debt")
        val ORIGINAL_DEBT = doublePreferencesKey("original_debt")
        val DAYS_LEFT = intPreferencesKey("days_left")
        val DISCREET_MODE = booleanPreferencesKey("discreet_mode")
        val MANTRA = stringPreferencesKey("mantra")
    }

    val snapshotFlow: Flow<BudgetSnapshot> = context.budgetDataStore.data.map { prefs ->
        BudgetSnapshot(
            currencySymbol = prefs[Keys.CURRENCY] ?: "₱",
            monthlyBudget = prefs[Keys.MONTHLY_BUDGET] ?: 25000.0,
            totalSpent = prefs[Keys.TOTAL_SPENT] ?: 17000.0,
            totalDebt = prefs[Keys.TOTAL_DEBT] ?: 82500.0,
            originalDebt = prefs[Keys.ORIGINAL_DEBT] ?: 141000.0,
            daysLeftInCycle = prefs[Keys.DAYS_LEFT] ?: BudgetSnapshot.defaultDaysLeft(),
            discreetMode = prefs[Keys.DISCREET_MODE] ?: false,
            mantra = prefs[Keys.MANTRA] ?: "Pause before tapping pay."
        )
    }

    suspend fun getSnapshot(): BudgetSnapshot = snapshotFlow.first()

    suspend fun saveSnapshot(snapshot: BudgetSnapshot) {
        context.budgetDataStore.edit { prefs ->
            prefs[Keys.CURRENCY] = snapshot.currencySymbol
            prefs[Keys.MONTHLY_BUDGET] = max(0.0, snapshot.monthlyBudget)
            prefs[Keys.TOTAL_SPENT] = max(0.0, snapshot.totalSpent)
            prefs[Keys.TOTAL_DEBT] = max(0.0, snapshot.totalDebt)
            prefs[Keys.ORIGINAL_DEBT] = max(snapshot.totalDebt, snapshot.originalDebt)
            prefs[Keys.DAYS_LEFT] = snapshot.daysLeftInCycle.coerceIn(1, 31)
            prefs[Keys.DISCREET_MODE] = snapshot.discreetMode
            prefs[Keys.MANTRA] = snapshot.mantra.trim()
        }
    }

    suspend fun addExpense(amount: Double) {
        if (amount <= 0.0) return
        context.budgetDataStore.edit { prefs ->
            val current = prefs[Keys.TOTAL_SPENT] ?: 17000.0
            prefs[Keys.TOTAL_SPENT] = current + amount
        }
    }

    suspend fun payDebt(amount: Double) {
        if (amount <= 0.0) return
        context.budgetDataStore.edit { prefs ->
            val current = prefs[Keys.TOTAL_DEBT] ?: 82500.0
            prefs[Keys.TOTAL_DEBT] = max(0.0, current - amount)
        }
    }

    suspend fun toggleDiscreetMode() {
        context.budgetDataStore.edit { prefs ->
            val current = prefs[Keys.DISCREET_MODE] ?: false
            prefs[Keys.DISCREET_MODE] = !current
        }
    }
}
