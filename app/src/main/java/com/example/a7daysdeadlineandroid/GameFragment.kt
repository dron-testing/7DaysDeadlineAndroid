package com.example.a7daysdeadlineandroid

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.a7daysdeadlineandroid.databinding.FragmentGameBinding
import androidx.navigation.fragment.findNavController

class GameFragment : Fragment(R.layout.fragment_game) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val binding = FragmentGameBinding.bind(view)
        val game = ViewModelProvider(requireActivity())[GameViewModel::class.java]

        fun render() {
            val stats = game.stats
            val pendingEvent = game.pendingEvent
            val finished = stats.status != null

            binding.dayText.text = "День ${stats.currentDay} из 7"
            binding.statsText.text = "Бюджет: ${stats.budget}\n" +
                    "Боевой дух: ${stats.morale}\n" +
                    "Готовность: ${stats.readiness}%"

            binding.readinessProgress.progress = stats.readiness.coerceIn(0, 100)

            binding.hireButton.text =
                "Нанять (${stats.cntDevelopers}/2) · −25 бюджета, +4 духа"
            binding.developButton.text =
                "Разработка · −2 духа, +${16 + 2 * stats.cntDevelopers} готовности"
            binding.templateButton.text =
                "Купить шаблон (${stats.cntTemplate}/2) · −30 бюджета, +20 готовности"

            binding.hireButton.isEnabled = game.canChoose(GameAction.HIRE)
            binding.developButton.isEnabled = game.canChoose(GameAction.DEVELOP)
            binding.templateButton.isEnabled = game.canChoose(GameAction.BUY_TEMPLATE)

            binding.messageText.text = if (finished) stats.isEnd() else pendingEvent.orEmpty()
            binding.messageText.visibility =
                if (finished || pendingEvent != null) View.VISIBLE else View.GONE

            val commitVisibility = if (pendingEvent != null) View.VISIBLE else View.GONE
            binding.commitInput.visibility = commitVisibility
            binding.finishDayButton.visibility = commitVisibility
        }

        binding.hireButton.setOnClickListener {
            game.choose(GameAction.HIRE)
            render()
        }

        binding.developButton.setOnClickListener {
            game.choose(GameAction.DEVELOP)
            render()
        }

        binding.templateButton.setOnClickListener {
            game.choose(GameAction.BUY_TEMPLATE)
            render()
        }

        binding.finishDayButton.setOnClickListener {
            game.finishDay(binding.commitInput.text.toString())
            binding.commitInput.text.clear()

            if (game.stats.status != null) {
                findNavController().navigate(R.id.action_game_to_result)
            } else {
                render()
            }
        }

        render()
    }
}