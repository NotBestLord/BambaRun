package com.notlord.bambarun

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.notlord.bambarun.adapters.ScoreAdapter
import com.notlord.bambarun.interfaces.ScoreCallback
import com.notlord.bambarun.model.ScoreRepository

class ScoreListFragment : Fragment() {
    var callback: ScoreCallback? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_score_list, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val scores = ScoreRepository(requireContext()).getTop(10)
        val rv = view.findViewById<RecyclerView>(R.id.list_RV_scores)
        rv.layoutManager = LinearLayoutManager(requireContext())
        rv.adapter = ScoreAdapter(scores) { score -> callback?.onScoreClicked(score) }
    }
}