package com.labassist.virtuallab

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.Button
import android.widget.TextView
import android.widget.ViewFlipper
import androidx.activity.addCallback
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar

class ExperimentActivity : AppCompatActivity() {

    private lateinit var viewFlipper: ViewFlipper
    private lateinit var btnPrevious: Button
    private lateinit var btnNext: Button
    private lateinit var tvStepCounter: TextView
    private var experiment: Experiment? = null
    private var currentStep = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_experiment)

        // Restore state if available
        if (savedInstanceState != null) {
            currentStep = savedInstanceState.getInt("current_step", 0)
        }

        // Get experiment data with safety checks
        val app = application as LabGuideApp
        val expId = intent.getStringExtra("experiment_id")
        val experimentData = app.experiments.find { it.id == expId }
        
        if (experimentData == null) {
            finish()
            return
        }
        
        this.experiment = experimentData
        app.lastExperimentId = experimentData.id

        // Setup toolbar
        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        toolbar.title = experimentData.title
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { 
            onBackPressedDispatcher.onBackPressed()
        }

        // Register back press callback
        onBackPressedDispatcher.addCallback(this) {
            handleBackPress()
        }

        // Bind views
        viewFlipper = findViewById(R.id.view_flipper)
        btnPrevious = findViewById(R.id.btn_previous)
        btnNext = findViewById(R.id.btn_next)
        tvStepCounter = findViewById(R.id.tv_step_counter)

        // Populate steps
        populateSteps(experimentData.steps)

        // Set initial state
        viewFlipper.displayedChild = currentStep
        updateUI()

        // Entry Animations
        viewFlipper.startAnimation(AnimationUtils.loadAnimation(this, R.anim.fade_in_up))
        tvStepCounter.startAnimation(AnimationUtils.loadAnimation(this, R.anim.fade_in_up))

        // Navigation button listeners
        btnNext.setOnClickListener {
            val exp = experiment ?: return@setOnClickListener
            if (currentStep < exp.stepCount - 1) {
                viewFlipper.inAnimation = AnimationUtils.loadAnimation(this, R.anim.slide_in_right)
                viewFlipper.outAnimation = AnimationUtils.loadAnimation(this, R.anim.slide_out_left)
                currentStep++
                viewFlipper.showNext()
                updateUI()
            } else {
                onExperimentCompleted()
            }
        }

        btnPrevious.setOnClickListener {
            if (currentStep > 0) {
                viewFlipper.inAnimation = AnimationUtils.loadAnimation(this, R.anim.slide_in_left)
                viewFlipper.outAnimation = AnimationUtils.loadAnimation(this, R.anim.slide_out_right)
                currentStep--
                viewFlipper.showPrevious()
                updateUI()
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt("current_step", currentStep)
    }

    private fun populateSteps(steps: List<ExperimentStep>) {
        val inflater = LayoutInflater.from(this@ExperimentActivity)
        for (step in steps) {
            // Inflate step view from XML (Core Requirement Fix)
            val stepView = inflater.inflate(R.layout.item_step, viewFlipper, false)
            
            val tvStepNumber = stepView.findViewById<TextView>(R.id.tv_step_number)
            val tvInstruction = stepView.findViewById<TextView>(R.id.tv_step_instruction)
            val diagramView = stepView.findViewById<CanvasDiagramView>(R.id.canvas_diagram)

            tvStepNumber.text = step.stepNumber.toString()
            tvInstruction.text = step.instruction
            diagramView.setDiagram(step.diagramType, step.stepNumber)

            viewFlipper.addView(stepView)
        }
    }

    private fun updateUI() {
        val exp = experiment ?: return
        val totalSteps = exp.stepCount

        // Update step counter text
        tvStepCounter.text = getString(R.string.step_format, currentStep + 1, totalSteps)

        // Previous button visibility (Modern UI: Fade or hide)
        btnPrevious.visibility = if (currentStep == 0) View.INVISIBLE else View.VISIBLE

        // Next button text
        if (currentStep == totalSteps - 1) {
            btnNext.setText(R.string.btn_finish)
        } else {
            btnNext.setText(R.string.btn_next)
        }
    }

    private fun onExperimentCompleted() {
        val exp = experiment ?: return
        // Mark experiment as completed in Application context
        val app = application as LabGuideApp
        app.setCompleted(exp.id)

        // Launch Completion Activity
        val intent = Intent(this, CompletionActivity::class.java)
        intent.putExtra("experiment_name", exp.title)
        startActivity(intent)
        finish()
    }

    private fun handleBackPress() {
        // Exit Confirmation Dialog (UX Improvement)
        if (currentStep > 0) {
            AlertDialog.Builder(this@ExperimentActivity)
                .setTitle("Exit Experiment?")
                .setMessage("Your progress in this session will be lost.")
                .setPositiveButton("Exit") { _, _ -> 
                    finish() 
                }
                .setNegativeButton("Stay", null)
                .show()
        } else {
            finish()
        }
    }
}
