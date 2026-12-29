package com.beluuwuleo1.studytracker

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import java.time.LocalDate
import java.time.temporal.WeekFields
import java.util.Locale

object TrackerData {
    private val tasks = listOf("Morning study", "Afternoon study", "Review difficult topics", "Evening study", "Prepare for tomorrow")
    private fun prefs(c: Context) = c.getSharedPreferences("tracker", Context.MODE_PRIVATE)
    private fun today() = LocalDate.now().toString()
    fun complete(c: Context, index: Int) {
        val p = prefs(c); val key = "done_${today()}_$index"
        if (p.getBoolean(key, false)) return
        p.edit().putBoolean(key, true).putInt("total", p.getInt("total", 0) + 20)
            .putInt("xp_${today()}", p.getInt("xp_${today()}", 0) + 20).apply()
    }
    fun done(c: Context, i: Int) = prefs(c).getBoolean("done_${today()}_$i", false)
    fun taskName(i: Int) = tasks[i]
    fun total(c: Context) = prefs(c).getInt("total", 0)
    fun goal(c: Context, period: String, default: Int) = prefs(c).getInt("goal_$period", default)
    fun setGoal(c: Context, period: String, value: Int) { prefs(c).edit().putInt("goal_$period", value.coerceAtLeast(1)).apply() }
    fun periodXp(c: Context, period: String): Int {
        val now = LocalDate.now()
        val start = when(period) {
            "week" -> now.with(WeekFields.of(Locale.getDefault()).dayOfWeek(), 1)
            "month" -> now.withDayOfMonth(1)
            else -> now.withDayOfYear(1)
        }
        var sum = 0; var d = start
        while (!d.isAfter(now)) { sum += prefs(c).getInt("xp_$d", 0); d = d.plusDays(1) }
        return sum
    }
    fun refresh(c: Context) {
        val mgr = AppWidgetManager.getInstance(c)
        val ids = mgr.getAppWidgetIds(android.content.ComponentName(c, StudyWidget::class.java))
        StudyWidget().onUpdate(c, mgr, ids)
    }
}

class StudyWidget : AppWidgetProvider() {
    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == "com.beluuwuleo1.studytracker.COMPLETE_TASK") {
            TrackerData.complete(context, intent.getIntExtra("index", 0))
            TrackerData.refresh(context)
        }
    }
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { id ->
            val v = RemoteViews(context.packageName, R.layout.widget_study)
            val week = TrackerData.periodXp(context, "week"); val month = TrackerData.periodXp(context, "month"); val year = TrackerData.periodXp(context, "year")
            val wg = TrackerData.goal(context, "week", 500); val mg = TrackerData.goal(context, "month", 2000); val yg = TrackerData.goal(context, "year", 25000)
            v.setTextViewText(R.id.lifetime, "${TrackerData.total(context)} LIFETIME XP")
            v.setTextViewText(R.id.goals, "WEEK $week/$wg  •  MONTH $month/$mg  •  YEAR $year/$yg")
            v.setProgressBar(R.id.progress, 100, (month * 100 / mg).coerceIn(0,100), false)
            val viewIds = intArrayOf(R.id.task1,R.id.task2,R.id.task3,R.id.task4,R.id.task5)
            viewIds.forEachIndexed { i, viewId ->
                val checked = TrackerData.done(context, i)
                v.setTextViewText(viewId, (if (checked) "✓  " else "□  ") + TrackerData.taskName(i) + if (checked) "  (+20 XP)" else "  (+20 XP)")
                val action = Intent(context, StudyWidget::class.java).setAction("com.beluuwuleo1.studytracker.COMPLETE_TASK").putExtra("index", i)
                v.setOnClickPendingIntent(viewId, PendingIntent.getBroadcast(context, id * 10 + i, action, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE))
            }
            manager.updateAppWidget(id, v)
        }
    }
}
