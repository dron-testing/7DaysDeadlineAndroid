package com.example.a7daysdeadlineandroid

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.a7daysdeadlineandroid.databinding.FragmentStartBinding
import androidx.lifecycle.ViewModelProvider

class StartFragment : Fragment(R.layout.fragment_start) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val binding = FragmentStartBinding.bind(view)
        val game = ViewModelProvider(requireActivity())[GameViewModel::class.java]

        binding.startButton.setOnClickListener {
            game.startNewGame()
            findNavController().navigate(R.id.action_start_to_game)
        }
    }
}