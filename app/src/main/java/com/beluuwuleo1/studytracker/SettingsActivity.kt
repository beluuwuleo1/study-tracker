package com.beluuwuleo1.studytracker

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView

class SettingsActivity : Activity() {
    private var appWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        appWidgetId = intent.getIntExtra(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        )
        setResult(RESULT_CANCELED)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 32, 24, 24)
            setBackgroundColor(0xFF000000.toInt())
        }

        fun label(value: String) {
            root.addView(TextView(this).apply {
                text = value
                textSize = 16f
                setTextColor(0xFFFFFFFF.toInt())
                setPadding(0, 12, 0, 4)
            })
        }

        fun field(period: String, title: String, default: Int): EditText {
            label(title)
            val input = EditText(this).apply {
                setText(TrackerData.goal(this@SettingsActivity, period, default).toString())
                setTextColor(0xFFFFFFFF.toInt())
                setHintTextColor(0xFF888888.toInt())
                hint = "XP goal"
                inputType = android.text.InputType.TYPE_CLASS_NUMBER
            }
            root.addView(input)
            return input
        }

        label("STUDY TRACKER  •  GOALS")
        val weeklyInput = field("week", "Weekly", 500)
        val monthlyInput = field("month", "Monthly", 2000)
        val yearlyInput = field("year", "Yearly", 25000)

        root.addView(Button(this).apply {
            text = "SAVE GOALS & ADD WIDGET"
            setOnClickListener {
                TrackerData.setGoal(this@SettingsActivity, "week", weeklyInput.text.toString().toIntOrNull() ?: 500)
                TrackerData.setGoal(this@SettingsActivity, "month", monthlyInput.text.toString().toIntOrNull() ?: 2000)
                TrackerData.setGoal(this@SettingsActivity, "year", yearlyInput.text.toString().toIntOrNull() ?: 25000)

                if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                    val result = Intent().putExtra(
                        AppWidgetManager.EXTRA_APPWIDGET_ID,
                        appWidgetId
                    )
                    setResult(RESULT_OK, result)
                }
                finish()
            }
        })

        setContentView(root)
    }
}
