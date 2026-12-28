package com.mindful.budgetwidget.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.mindful.budgetwidget.MainActivity
import com.mindful.budgetwidget.data.BudgetRepository
import com.mindful.budgetwidget.data.BudgetSnapshot

class MindfulBudgetWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = MindfulBudgetWidget()
}

class ToggleDiscreetAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val repo = BudgetRepository(context)
        repo.toggleDiscreetMode()
        MindfulBudgetWidget().updateAll(context)
    }
}

class MindfulBudgetWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = BudgetRepository(context).getSnapshot()
        provideContent {
            WidgetContent(snapshot)
        }
    }

    @Composable
    private fun WidgetContent(snapshot: BudgetSnapshot) {
        val cardBg = Color(0xE60B0E14)
        val tileBg = Color(0xFF151B26)
        val emerald = Color(0xFF34D399)
        val rose = Color(0xFFFB7185)
        val amber = Color(0xFFFBBF24)
        val sky = Color(0xFF38BDF8)
        val muted = Color(0xFF94A3B8)
        val white = Color(0xFFFFFFFF)

        val statusColor = when {
            snapshot.budgetRemaining < 0.0 -> rose
            snapshot.budgetPercentLeft <= 20 -> amber
            else -> emerald
        }

        Box(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(cardBg)
                .cornerRadius(22.dp)
                .clickable(actionStartActivity<MainActivity>())
                .padding(14.dp)
        ) {
            Column(modifier = GlanceModifier.fillMaxSize()) {
                // Header Row
                Row(
                    modifier = GlanceModifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "MINDFUL CHECK-IN",
                        style = TextStyle(
                            color = ColorProvider(emerald),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = GlanceModifier.defaultWeight())
                    Text(
                        text = snapshot.statusLabel,
                        style = TextStyle(
                            color = ColorProvider(statusColor),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = GlanceModifier.width(10.dp))
                    Text(
                        text = if (snapshot.discreetMode) "SHOW" else "HIDE",
                        modifier = GlanceModifier
                            .background(Color(0xFF1F2937))
                            .cornerRadius(8.dp)
                            .clickable(actionRunCallback<ToggleDiscreetAction>())
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                        style = TextStyle(
                            color = ColorProvider(white),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }

                Spacer(modifier = GlanceModifier.height(8.dp))

                // Safe to Spend Today Hero
                Column(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .background(tileBg)
                        .cornerRadius(14.dp)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "SAFE TO SPEND TODAY",
                        style = TextStyle(
                            color = ColorProvider(muted),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Medium
                        )
                    )
                    Text(
                        text = snapshot.formatMoney(snapshot.dailySafeToSpend),
                        style = TextStyle(
                            color = ColorProvider(white),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }

                Spacer(modifier = GlanceModifier.height(8.dp))

                // Budget Left & Total Debt Side-by-Side
                Row(modifier = GlanceModifier.fillMaxWidth()) {
                    Column(
                        modifier = GlanceModifier
                            .defaultWeight()
                            .background(tileBg)
                            .cornerRadius(14.dp)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = "Budget Left",
                            style = TextStyle(color = ColorProvider(muted), fontSize = 10.sp)
                        )
                        Text(
                            text = snapshot.formatMoney(snapshot.budgetRemaining),
                            style = TextStyle(
                                color = ColorProvider(if (snapshot.budgetRemaining < 0) rose else emerald),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = "${snapshot.budgetPercentLeft}% left",
                            style = TextStyle(color = ColorProvider(muted), fontSize = 9.sp)
                        )
                    }

                    Spacer(modifier = GlanceModifier.width(8.dp))

                    Column(
                        modifier = GlanceModifier
                            .defaultWeight()
                            .background(tileBg)
                            .cornerRadius(14.dp)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = "Total Debt",
                            style = TextStyle(color = ColorProvider(muted), fontSize = 10.sp)
                        )
                        Text(
                            text = snapshot.formatMoney(snapshot.totalDebt),
                            style = TextStyle(
                                color = ColorProvider(rose),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = "${snapshot.debtPaidPercent}% paid off",
                            style = TextStyle(color = ColorProvider(sky), fontSize = 9.sp)
                        )
                    }
                }

                if (snapshot.mantra.isNotBlank()) {
                    Spacer(modifier = GlanceModifier.height(6.dp))
                    Text(
                        text = ""${snapshot.mantra}"",
                        style = TextStyle(color = ColorProvider(muted), fontSize = 10.sp)
                    )
                }
            }
        }
    }
}
