package com.labassist.virtuallab

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton

class LandingActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_landing)

        Log.d("NAV_DEBUG", "LandingActivity onCreate")

        val app = application as LabGuideApp
        val btnAction = findViewById<MaterialButton>(R.id.btn_primary_action)
        val layoutContent = findViewById<View>(R.id.layout_content)
        val layoutActions = findViewById<View>(R.id.layout_actions)

        // Smart Logic: Detect if user has any progress
        val anyCompleted = app.experiments.any { app.isCompleted(it.id) }
        btnAction.text = if (anyCompleted || app.lastExperimentId != null) {
            "Continue Learning"
        } else {
            "Start Learning"
        }

        // Navigation with Diagnostic Logic
        btnAction.setOnClickListener {
            Log.d("NAV_DEBUG", "Primary Button Clicked")
            try {
                val intent = Intent(this@LandingActivity, ExperimentsListActivity::class.java)
                startActivity(intent)
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
                // finish() // Keep finish commented out for debug as per previous task
            } catch (e: Exception) {
                Log.e("NAV_DEBUG", "Navigation failed: ${e.message}", e)
                Toast.makeText(this, "Check connection or Logcat", Toast.LENGTH_SHORT).show()
            }
        }

        // Apply Premium Entry Animations
        layoutContent.alpha = 0f
        layoutContent.animate().alpha(1f).setDuration(800).start()
        
        layoutActions.alpha = 0f
        layoutActions.translationY = 50f
        layoutActions.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(800)
            .setStartDelay(200)
            .start()
    }
}
