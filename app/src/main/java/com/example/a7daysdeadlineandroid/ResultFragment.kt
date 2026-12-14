package com.example.a7daysdeadlineandroid

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.a7daysdeadlineandroid.databinding.FragmentResultBinding
import com.example.a7daysdeadlineandroid.databinding.ItemResultTextBinding

class ResultFragment : Fragment(R.layout.fragment_result) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val binding = FragmentResultBinding.bind(view)
        val game = ViewModelProvider(requireActivity())[GameViewModel::class.java]

        if (game.stats.status == null) {
            findNavController().popBackStack(R.id.startFragment, false)
            return
        }

        val rows = buildList {
            add(
                ResultRow(
                    title = if (game.stats.status == EndStatus.VICTORY) {
                        "Победа"
                    } else {
                        "Поражение"
                    },
                    body = "${game.stats.isEnd()}\n\nСтатистика\n${game.analyticsText()}"
                )
            )

            for (day in game.dayHistory()) {
                val gain = day.readinessGain
                val gainText = if (gain > 0) "+$gain" else gain.toString()
                val commitText = day.commit ?: "Без сообщения"

                add(
                    ResultRow(
                        title = "День ${day.day}",
                        body = "Изменение готовности: $gainText\nКоммит: $commitText"
                    )
                )
            }
        }

        binding.historyList.layoutManager = LinearLayoutManager(requireContext())
        binding.historyList.adapter = ResultAdapter(rows)

        binding.newGameButton.setOnClickListener {
            findNavController().popBackStack(R.id.startFragment, false)
        }
    }
}

private data class ResultRow(val title: String, val body: String)

private class ResultAdapter(private val rows: List<ResultRow>) :
    RecyclerView.Adapter<ResultAdapter.RowHolder>() {

    class RowHolder(val binding: ItemResultTextBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RowHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ItemResultTextBinding.inflate(inflater, parent, false)
        return RowHolder(binding)
    }

    override fun onBindViewHolder(holder: RowHolder, position: Int) {
        val row = rows[position]
        holder.binding.rowTitle.text = row.title
        holder.binding.rowBody.text = row.body
    }

    override fun getItemCount(): Int = rows.size
}