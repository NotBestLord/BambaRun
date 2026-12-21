package com.notlord.bambarun.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.notlord.bambarun.R
import com.notlord.bambarun.model.Score

class ScoreAdapter(
    private val scores: List<Score>,
        private val onClick: (Score) -> Unit
) : RecyclerView.Adapter<ScoreAdapter.ScoreViewHolder>() {

    class ScoreViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val label: TextView = view.findViewById(R.id.score_LBL)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ScoreViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.score_item, parent, false)
        return ScoreViewHolder(view)
    }

    override fun onBindViewHolder(holder: ScoreViewHolder, position: Int) {
        val s = scores[position]
        holder.label.text = "${position + 1}. ${s.name} · ${s.score}"
        holder.itemView.setOnClickListener { onClick(s) }
    }

    override fun getItemCount() = scores.size
}