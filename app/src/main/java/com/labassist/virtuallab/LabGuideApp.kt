package com.labassist.virtuallab

import android.app.Application

class LabGuideApp : Application() {

    val experiments: MutableList<Experiment> = mutableListOf()
    private val completionMap: MutableMap<String, Boolean> = mutableMapOf()
    var lastExperimentId: String? = null

    override fun onCreate() {
        super.onCreate()
        initExperiments()
    }

    private fun initExperiments() {
        // 1. Series Circuit (5 steps)
        val circuitSteps = listOf(
            ExperimentStep(1, getString(R.string.sc_step1), "series_circuit"),
            ExperimentStep(2, getString(R.string.sc_step2), "series_circuit"),
            ExperimentStep(3, getString(R.string.sc_step3), "series_circuit"),
            ExperimentStep(4, getString(R.string.sc_step4), "series_circuit"),
            ExperimentStep(5, getString(R.string.sc_step5), "series_circuit")
        )
        experiments.add(
            Experiment(
                "series_circuit",
                getString(R.string.exp_series_circuit),
                "Electronics",
                R.drawable.ic_circuit,
                resources.getColor(R.color.circuit, theme),
                circuitSteps
            )
        )
        completionMap["series_circuit"] = false

        // 2. Acid-Base Titration (6 steps)
        val titrationSteps = listOf(
            ExperimentStep(1, getString(R.string.ab_step1), "titration"),
            ExperimentStep(2, getString(R.string.ab_step2), "titration"),
            ExperimentStep(3, getString(R.string.ab_step3), "titration"),
            ExperimentStep(4, getString(R.string.ab_step4), "titration"),
            ExperimentStep(5, getString(R.string.ab_step5), "titration"),
            ExperimentStep(6, getString(R.string.ab_step6), "titration")
        )
        experiments.add(
            Experiment(
                "titration",
                getString(R.string.exp_acid_base_titration),
                "Chemistry",
                R.drawable.ic_chemistry,
                resources.getColor(R.color.chemistry, theme),
                titrationSteps
            )
        )
        completionMap["titration"] = false

        // 3. Pendulum Motion (5 steps)
        val pendulumSteps = listOf(
            ExperimentStep(1, getString(R.string.pm_step1), "pendulum"),
            ExperimentStep(2, getString(R.string.pm_step2), "pendulum"),
            ExperimentStep(3, getString(R.string.pm_step3), "pendulum"),
            ExperimentStep(4, getString(R.string.pm_step4), "pendulum"),
            ExperimentStep(5, getString(R.string.pm_step5), "pendulum")
        )
        experiments.add(
            Experiment(
                "pendulum",
                getString(R.string.exp_pendulum_motion),
                "Physics",
                R.drawable.ic_pendulum,
                resources.getColor(R.color.physics, theme),
                pendulumSteps
            )
        )
        completionMap["pendulum"] = false

        // 4. Ohm's Law (5 steps)
        val ohmsSteps = listOf(
            ExperimentStep(1, getString(R.string.ol_step1), "ohms_law"),
            ExperimentStep(2, getString(R.string.ol_step2), "ohms_law"),
            ExperimentStep(3, getString(R.string.ol_step3), "ohms_law"),
            ExperimentStep(4, getString(R.string.ol_step4), "ohms_law"),
            ExperimentStep(5, getString(R.string.ol_step5), "ohms_law")
        )
        experiments.add(
            Experiment(
                "ohms_law",
                getString(R.string.exp_ohms_law),
                "Physics",
                R.drawable.ic_ohms_law,
                resources.getColor(R.color.physics, theme),
                ohmsSteps
            )
        )
        completionMap["ohms_law"] = false
    }

    fun isCompleted(experimentId: String): Boolean {
        return completionMap[experimentId] == true
    }

    fun setCompleted(experimentId: String) {
        completionMap[experimentId] = true
    }
}
