package com.labassist.virtuallab

import android.content.Intent
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import android.view.animation.Animation
import android.view.animation.AnimationUtils
import android.view.animation.OvershootInterpolator
import android.view.animation.ScaleAnimation
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

import androidx.activity.addCallback

class CompletionActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_completion)

        // Register back press callback
        onBackPressedDispatcher.addCallback(this) {
            navigateToList()
        }

        // Get experiment name
        val experimentName = intent.getStringExtra("experiment_name") ?: "Experiment"

        // Bind views
        val cardCertificate = findViewById<CardView>(R.id.card_certificate)
        val imgCheckmark = findViewById<ImageView>(R.id.img_checkmark)
        val tvExperimentName = findViewById<TextView>(R.id.tv_experiment_name)
        val tvStudentName = findViewById<TextView>(R.id.tv_student_name)
        val tvCompletionDate = findViewById<TextView>(R.id.tv_completion_date)
        val btnShare = findViewById<Button>(R.id.btn_share)
        val btnBack = findViewById<Button>(R.id.btn_back)

        // Set data
        tvExperimentName.text = experimentName
        tvStudentName.text = getString(R.string.student_name)

        val today = SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault()).format(Date())
        tvCompletionDate.text = getString(R.string.completion_date_format, today)

        // Modern Entry Animation for Card
        val scaleAnim = ScaleAnimation(
            0.6f, 1f,
            0.6f, 1f,
            Animation.RELATIVE_TO_SELF, 0.5f,
            Animation.RELATIVE_TO_SELF, 0.5f
        ).apply {
            duration = 500
            interpolator = OvershootInterpolator(1.2f)
            fillAfter = true
        }
        cardCertificate.startAnimation(scaleAnim)

        // Delayed "Pop" Animation for Checkmark
        val popAnim = AnimationUtils.loadAnimation(this, R.anim.pop_in)
        popAnim.startOffset = 400
        imgCheckmark.startAnimation(popAnim)

        // Share button
        btnShare.setOnClickListener {
            val shareMsg = getString(R.string.share_message, experimentName)
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, shareMsg)
            }
            startActivity(Intent.createChooser(shareIntent, getString(R.string.share_chooser_title)))
        }

        // Back button
        btnBack.setOnClickListener { navigateToList() }

        // Touch animations
        setupTouch(btnShare)
        setupTouch(btnBack)
    }

    private fun setupTouch(v: View) {
        v.setOnTouchListener { view, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    view.startAnimation(AnimationUtils.loadAnimation(this, R.anim.touch_scale_down))
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    view.startAnimation(AnimationUtils.loadAnimation(this, R.anim.touch_scale_up))
                }
            }
            false
        }
    }

    private fun navigateToList() {
        val intent = Intent(this@CompletionActivity, ExperimentsListActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        startActivity(intent)
        finish()
    }
}
