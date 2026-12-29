package com.beluuwuleo1.studytracker

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView

class SettingsActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(24,32,24,24); setBackgroundColor(0xFF000000.toInt()) }
        fun label(s: String) { root.addView(TextView(this).apply { text=s; textSize=16f; setTextColor(0xFFFFFFFF.toInt()); setPadding(0,12,0,4) }) }
        fun field(period: String, title: String, default: Int) {
            label(title)
            val input = EditText(this).apply { setText(TrackerData.goal(this@SettingsActivity, period, default).toString()); setTextColor(0xFFFFFFFF.toInt()); setHintTextColor(0xFF888888.toInt()); hint="XP goal"; inputType=android.text.InputType.TYPE_CLASS_NUMBER }
            root.addView(input)
            root.addView(Button(this).apply { text="Save $title goal"; setOnClickListener { TrackerData.setGoal(this@SettingsActivity, period, input.text.toString().toIntOrNull() ?: default); TrackerData.refresh(this@SettingsActivity); finish() } })
        }
        label("STUDY TRACKER  •  GOALS")
        field("week", "Weekly", 500); field("month", "Monthly", 2000); field("year", "Yearly", 25000)
        setContentView(root)
    }
}
