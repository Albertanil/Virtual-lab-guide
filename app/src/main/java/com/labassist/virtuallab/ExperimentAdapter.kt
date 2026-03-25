package com.labassist.virtuallab

import android.content.Intent
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ExperimentAdapter(
    private val context: android.content.Context,
    private val experiments: List<Experiment>
) : RecyclerView.Adapter<ExperimentAdapter.ViewHolder>() {

    private val app: LabGuideApp = context.applicationContext as LabGuideApp

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_experiment, parent, false)
        return ViewHolder(view)
    }

    private var lastPosition = -1

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val experiment = experiments[position]

        holder.tvTitle.text = experiment.title
        // Map step count to the category/subtitle field for the light theme
        holder.tvStepCount.text = context.getString(R.string.steps_format, experiment.stepCount)
        
        holder.imgIcon.setImageResource(experiment.iconResId)
        holder.imgIcon.setColorFilter(app.resources.getColor(R.color.primary, context.theme))

        // Show/hide completion badge using the new img_status ID
        holder.imgStatus.visibility = if (app.isCompleted(experiment.id)) {
            View.VISIBLE
        } else {
            View.GONE
        }

        // Staggered Entry Animation
        if (position > lastPosition) {
            val animation = AnimationUtils.loadAnimation(context, R.anim.card_entry)
            animation.startOffset = (position * 100).toLong() // 100ms stagger
            holder.itemView.startAnimation(animation)
            lastPosition = position
        }

        // Click to open experiment
        holder.itemView.setOnClickListener {
            val intent = Intent(context, ExperimentActivity::class.java)
            intent.putExtra("experiment_id", experiment.id)
            context.startActivity(intent)
        }

        // Add press animation
        holder.itemView.setOnTouchListener { v, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    v.animate().scaleX(0.96f).scaleY(0.96f).setDuration(100).start()
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    v.animate().scaleX(1f).scaleY(1f).setDuration(150).start()
                }
            }
            false
        }
    }

    override fun getItemCount(): Int = experiments.size

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imgIcon: ImageView = itemView.findViewById(R.id.img_experiment_icon)
        val tvTitle: TextView = itemView.findViewById(R.id.tv_experiment_title)
        val tvStepCount: TextView = itemView.findViewById(R.id.tv_experiment_category)
        val imgStatus: ImageView = itemView.findViewById(R.id.img_status)
    }
}
