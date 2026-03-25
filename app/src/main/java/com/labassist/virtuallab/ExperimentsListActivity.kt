package com.labassist.virtuallab

import android.content.Intent
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class ExperimentsListActivity : AppCompatActivity() {

    private var adapter: ExperimentAdapter? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        android.util.Log.d("NAV_DEBUG", "ExperimentsListActivity onCreate started")
        setContentView(R.layout.activity_experiments_list)

        // Setup RecyclerView
        val recyclerView = findViewById<RecyclerView>(R.id.recycler_experiments)
        recyclerView.layoutManager = LinearLayoutManager(this)

        val app = (this.application as LabGuideApp)
        adapter = ExperimentAdapter(this@ExperimentsListActivity, app.experiments)
        recyclerView.adapter = adapter

        // Setup Landing Animations (Hero Entry)
        val hero = findViewById<View>(R.id.layout_header)
        val tvTitle = findViewById<TextView>(R.id.tv_title)
        val tvSubtitle = findViewById<TextView>(R.id.tv_subtitle)

        hero.startAnimation(AnimationUtils.loadAnimation(this, R.anim.hero_entry))
        tvTitle.startAnimation(AnimationUtils.loadAnimation(this, R.anim.hero_entry))
        tvSubtitle.startAnimation(AnimationUtils.loadAnimation(this, R.anim.hero_entry))

        setupHighlightCard()
    }

    private fun setupHighlightCard() {
        val app = (this.application as LabGuideApp)
        val highlightCard = findViewById<CardView>(R.id.card_highlight)
        val tvHighlightTitle = findViewById<TextView>(R.id.tv_highlight_title)
        val tvHighlightLabel = findViewById<TextView>(R.id.tv_highlight_label)

        val lastExpId = app.lastExperimentId
        val lastExp = app.experiments.find { it.id == lastExpId }

        if (lastExp != null) {
            tvHighlightLabel.text = "CONTINUE EXPERIMENT"
            tvHighlightTitle.text = lastExp.title
        } else {
            tvHighlightLabel.text = "GETTING STARTED"
            tvHighlightTitle.text = "Start your first lab"
        }

        highlightCard.setOnClickListener {
            val targetExp = lastExp ?: app.experiments.firstOrNull()
            targetExp?.let { exp ->
                val intent = Intent(this, ExperimentActivity::class.java).apply {
                    putExtra("experiment_id", exp.id)
                }
                startActivity(intent)
            }
        }

        // Add press animation
        setupTouchHighlight(highlightCard)

        // Delayed entry for highlight card
        highlightCard.visibility = View.INVISIBLE
        highlightCard.postDelayed({
            highlightCard.visibility = View.VISIBLE
            highlightCard.startAnimation(AnimationUtils.loadAnimation(this, R.anim.card_entry))
        }, 300)
    }

    private fun setupTouchHighlight(view: View) {
        view.setOnTouchListener { v, event ->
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

    override fun onResume() {
        super.onResume()
        setupHighlightCard()
        adapter?.notifyDataSetChanged()
    }
}
