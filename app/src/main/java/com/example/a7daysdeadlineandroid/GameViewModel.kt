package com.example.a7daysdeadlineandroid

import androidx.lifecycle.ViewModel

enum class GameAction {
    HIRE, DEVELOP, BUY_TEMPLATE
}

class GameViewModel : ViewModel() {

    var stats = GameStats()
        private set

    var pendingEvent: String? = null
        private set

    private var events = createEvents()
    private val history = mutableListOf<DayResult>()

    fun dayHistory(): List<DayResult> {
        return history.toList()
    }

    fun analyticsText(): String {
        val bestDay = history.maxByOrNull { it.readinessGain }
        val worstDay = history.minByOrNull { it.readinessGain }
        val negativeDays = history.filter { it.readinessGain < 0 }
        val commitCount = history.count { it.commit != null }

        return buildString {
            appendLine("Остаток бюджета: ${stats.budget}")
            appendLine("Расход с учётом поступлений: ${100 - stats.budget}")
            appendLine("Итоговая готовность: ${stats.readiness}%")

            bestDay?.let {
                appendLine("Лучший день: ${it.day} (изменение: ${it.readinessGain})")
            }
            worstDay?.let {
                appendLine("Худший день: ${it.day} (изменение: ${it.readinessGain})")
            }

            if (negativeDays.isEmpty()) {
                appendLine("Откатов готовности не было")
            } else {
                appendLine("Дни с откатом: ${negativeDays.joinToString { it.day.toString() }}")
            }

            append("Оставлено коммитов: $commitCount из ${history.size}")
        }
    }
    fun startNewGame() {
        stats = GameStats()
        events = createEvents()
        history.clear()
        pendingEvent = null
    }

    fun canChoose(action: GameAction): Boolean {
        if (pendingEvent != null || stats.status != null) return false

        return when (action) {
            GameAction.HIRE -> stats.cntDevelopers < 2
            GameAction.DEVELOP -> true
            GameAction.BUY_TEMPLATE -> stats.cntTemplate < 2
        }
    }

    fun choose(action: GameAction) {
        if (!canChoose(action)) return

        stats.resetDailyGain()

        when (action) {
            GameAction.HIRE -> {
                stats.hireDeveloper()
                stats.changeBudget(-25)
                stats.changeMorale(4)
                stats.resetConsecutiveDays()
            }

            GameAction.DEVELOP -> {
                stats.incrementConsecutiveDays()
                stats.changeMorale(-2)
                stats.changeReadiness(16 + 2 * stats.cntDevelopers)
            }

            GameAction.BUY_TEMPLATE -> {
                stats.buyTemplate()
                stats.changeBudget(-30)
                stats.changeReadiness(20)
                stats.resetConsecutiveDays()
            }
        }

        val event = events.removeAt(events.indices.random())
        pendingEvent = event.applyEvent(stats)
    }

    fun finishDay(commitText: String) {
        if (pendingEvent == null || stats.status != null) return

        history.add(
            DayResult(
                day = stats.currentDay,
                readinessGain = stats.todayReadinessGain,
                commit = commitText.ifBlank { null }
            )
        )

        stats.changeStatus()
        pendingEvent = null

        if (stats.status == null) {
            stats.nextDay()
        }
    }
}