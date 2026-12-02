package com.nutritrack.app.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Alignment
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
import com.nutritrack.app.MainActivity
import com.nutritrack.app.NutriTrackApplication
import java.time.LocalDate
import kotlin.math.roundToInt

class NutriTrackWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val app = context.applicationContext as? NutriTrackApplication
        val repo = app?.repository
        val todayIso = LocalDate.now().toString()

        val mealsToday = repo?.loggedMeals?.value?.filter { it.dateIso == todayIso }.orEmpty()
        val goals = repo?.goals?.value
        val consumedKcal = mealsToday.sumOf { it.totalCalories }
        val targetKcal = goals?.dailyCalorieTarget ?: 2000
        val remainingKcal = (targetKcal - consumedKcal).coerceAtLeast(0)
        val proteinG = mealsToday.sumOf { it.totalProteinGrams }.roundToInt()
        val carbsG = mealsToday.sumOf { it.totalCarbsGrams }.roundToInt()
        val fatG = mealsToday.sumOf { it.totalFatGrams }.roundToInt()
        val waterMl = repo?.waterByDateMl?.value?.get(todayIso) ?: 0
        val waterTargetMl = goals?.waterTargetMl ?: 2500

        provideContent {
            NutriTrackWidgetContent(
                consumedKcal = consumedKcal,
                targetKcal = targetKcal,
                remainingKcal = remainingKcal,
                proteinG = proteinG,
                carbsG = carbsG,
                fatG = fatG,
                waterMl = waterMl,
                waterTargetMl = waterTargetMl
            )
        }
    }
}

@Composable
private fun NutriTrackWidgetContent(
    consumedKcal: Int,
    targetKcal: Int,
    remainingKcal: Int,
    proteinG: Int,
    carbsG: Int,
    fatG: Int,
    waterMl: Int,
    waterTargetMl: Int
) {
    val bg = ColorProvider(Color(0xFF0E1B16))
    val accent = ColorProvider(Color(0xFF68DBA9))
    val white = ColorProvider(Color(0xFFFFFFFF))
    val muted = ColorProvider(Color(0xFFB4C7BE))
    val chipBg = ColorProvider(Color(0xFF172C24))

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(bg)
            .cornerRadius(20.dp)
            .padding(14.dp)
            .clickable(actionStartActivity<MainActivity>()),
        verticalAlignment = Alignment.Vertical.CenterVertically
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.Vertical.CenterVertically
        ) {
            Column(modifier = GlanceModifier.defaultWeight()) {
                Text(
                    text = "NutriTrack • Today",
                    style = TextStyle(color = accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = GlanceModifier.height(2.dp))
                Text(
                    text = "$remainingKcal kcal left",
                    style = TextStyle(color = white, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "$consumedKcal / $targetKcal kcal eaten",
                    style = TextStyle(color = muted, fontSize = 11.sp)
                )
            }
            Column(
                modifier = GlanceModifier
                    .background(chipBg)
                    .cornerRadius(12.dp)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.Horizontal.CenterHorizontally
            ) {
                Text(
                    text = "💧 ${waterMl}ml",
                    style = TextStyle(color = ColorProvider(Color(0xFF7DD3FC)), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "/ ${waterTargetMl}ml",
                    style = TextStyle(color = muted, fontSize = 10.sp)
                )
            }
        }

        Spacer(modifier = GlanceModifier.height(10.dp))

        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.Vertical.CenterVertically
        ) {
            MacroWidgetChip("Protein", "${proteinG}g", Color(0xFFFFB95F), chipBg, GlanceModifier.defaultWeight())
            Spacer(modifier = GlanceModifier.width(6.dp))
            MacroWidgetChip("Carbs", "${carbsG}g", Color(0xFF93C5FD), chipBg, GlanceModifier.defaultWeight())
            Spacer(modifier = GlanceModifier.width(6.dp))
            MacroWidgetChip("Fat", "${fatG}g", Color(0xFFFCA5A5), chipBg, GlanceModifier.defaultWeight())
        }
    }
}

@Composable
private fun MacroWidgetChip(
    label: String,
    value: String,
    color: Color,
    bg: ColorProvider,
    modifier: GlanceModifier
) {
    Column(
        modifier = modifier
            .background(bg)
            .cornerRadius(10.dp)
            .padding(horizontal = 8.dp, vertical = 5.dp),
        horizontalAlignment = Alignment.Horizontal.CenterHorizontally
    ) {
        Text(text = label, style = TextStyle(color = ColorProvider(Color(0xFFB4C7BE)), fontSize = 10.sp))
        Text(text = value, style = TextStyle(color = ColorProvider(color), fontSize = 12.sp, fontWeight = FontWeight.Bold))
    }
}

class NutriTrackWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = NutriTrackWidget()
}

object NutriTrackWidgetUpdater {
    suspend fun updateAllWidgets(context: Context) {
        try {
            NutriTrackWidget().updateAll(context)
        } catch (_: Exception) {
            // Widget update is best-effort
        }
    }
}
