package com.habittracker.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.habittracker.app.viewmodel.HabitViewModel
import androidx.compose.ui.res.stringResource
import com.habittracker.app.R
import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.font.FontWeight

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
                text = stringResource(R.string.stats_title),
                style = MaterialTheme.typography.headlineMedium
            )
        }

        items(habits) { habit ->
            val stats = habitStats[habit.id]

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 3.dp
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = habit.name,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    HorizontalDivider()

                    if (stats != null) {
                        val weeklyTarget = habit.target_per_week
                        val weeklyProgress = weeklyTarget
                            ?.takeIf { it > 0 }
                            ?.let {
                                (stats.checked_this_week.toFloat() / it)
                                    .coerceIn(0f, 1f)
                            }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = "🔥 " + stringResource(R.string.stats_streak_label),
                                    style = MaterialTheme.typography.bodySmall
                                )

                                Text(
                                    text = stats.streak.toString(),
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = Color(0xFF287B46)
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text =  "✓ " +  stringResource(R.string.stats_weekly_label),
                                    style = MaterialTheme.typography.bodySmall
                                )

                                Text(
                                    text = habit.target_per_week?.let {
                                        "${stats.checked_this_week}/$it"
                                    } ?: stats.checked_this_week.toString(),
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }


                        }
                        if (weeklyProgress != null) {
                            Text(
                                text = "${(weeklyProgress * 100).toInt()}%",
                                modifier = Modifier.fillMaxWidth(),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF287B46)
                            )
                            LinearProgressIndicator(
                                progress = { weeklyProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp),
                                color = Color(0xFF287B46),
                                trackColor = Color(0xFFDCEFE1)
                            )
                        }
                        Text(stringResource(R.string.stats_recent, stats.checked_last_days))
                        Text(stringResource(R.string.stats_skipped, stats.skipped_last_days))
                    } else {
                        Text(stringResource(R.string.stats_loading))
                    }
                }
            }
        }
    }
}

