package com.habittracker.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.habittracker.app.viewmodel.HabitViewModel

@Composable
fun StatsScreen(
    token: String,
    viewModel: HabitViewModel
) {
    val habits = viewModel.habits
    val habitStats = viewModel.habitStats

    LaunchedEffect(token, habits) {
        habits.forEach { habit ->
            viewModel.loadHabitStats(token, habit.id)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Статистика",
                style = MaterialTheme.typography.headlineMedium
            )
        }

        items(habits) { habit ->
            val stats = habitStats[habit.id]

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = habit.name,
                        style = MaterialTheme.typography.titleLarge
                    )

                    if (stats != null) {
                        Text("Серия: ${stats.streak}")
                        Text("Выполнено за неделю: ${stats.checked_this_week}")
                        Text("Выполнено за последние дни: ${stats.checked_last_days}")
                        Text("Пропущено: ${stats.skipped_last_days}")
                    } else {
                        Text("Загрузка статистики...")
                    }
                }
            }
        }
    }
}

