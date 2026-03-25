package com.labassist.virtuallab

data class Experiment(
    val id: String,
    val title: String,
    val category: String,
    val iconResId: Int,
    val color: Int,
    val steps: List<ExperimentStep>
) {
    val stepCount: Int
        get() = steps.size
}
