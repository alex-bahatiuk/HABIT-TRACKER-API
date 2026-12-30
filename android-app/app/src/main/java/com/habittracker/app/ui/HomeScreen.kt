package com.habittracker.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.habittracker.app.R
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.ui.platform.LocalContext
import com.habittracker.app.viewmodel.HabitViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.habittracker.app.utils.TokenManager
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Person
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Slider

@Composable
fun HomeScreen(onLogout: () -> Unit){
    val context = LocalContext.current
    val viewModel: HabitViewModel = viewModel()
    val habits = viewModel.habits
    val token = TokenManager.getToken(context)
    val completedHabits = remember {
    mutableStateListOf<Int>()
    }
    LaunchedEffect(token) {
        if (token != null) {
            viewModel.loadHabits(token)
        }
    }
    LaunchedEffect(habits, token) {
    if (token != null) {
        val day = java.time.LocalDate.now().toString()

        habits.forEach { habit ->
            viewModel.getTodayStatus(
                token = token,
                habitId = habit.id,
                day = day
            ) { isCompleted ->
                if (isCompleted && habit.id !in completedHabits) {
                    completedHabits.add(habit.id)
                }
            }
            viewModel.loadHabitStats(
                token = token,
                habitId = habit.id
            )
        }
    }
}

    var showAddDialog by remember {
    mutableStateOf(false)
    }

    var selectedTab by remember {
        mutableStateOf("home")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        if (selectedTab == "home") {

            Text(
                text = stringResource(R.string.home_greeting),
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = stringResource(R.string.home_today),
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            HorizontalDivider()

            Spacer(modifier = Modifier.height(16.dp))

            habits.forEach { habit ->

                Row(
                    modifier = Modifier.fillMaxWidth().navigationBarsPadding(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = habit.id in completedHabits,
                        onCheckedChange = { checked ->
                            if (checked) {
                                completedHabits.add(habit.id)
                                if (token != null) {
                                    val day = java.time.LocalDate.now().toString()
                                    viewModel.checkHabit(
                                        token = token,
                                        habitId = habit.id,
                                        day = day
                                    )
                                }
                            } else {
                                completedHabits.remove(habit.id)
                                if (token != null) {
                                    val day = java.time.LocalDate.now().toString()

                                    viewModel.uncheckHabit(
                                        token = token,
                                        habitId = habit.id,
                                        day = day
                                    )
                                }
                            }
                        }
                    )

                    Text(
                        text = habit.name,
                        fontSize = 18.sp,
                        modifier = Modifier.weight(1f)
                    )

                    IconButton(
                        onClick = {
                            if (token != null) {
                                viewModel.deleteHabit(
                                    token = token,
                                    habitId = habit.id
                                )
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete habit"
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    showAddDialog = true
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(R.string.home_add_habit)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = stringResource(R.string.home_today_progress),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "${completedHabits.size} / ${habits.size}",
                fontSize = 24.sp
            )
        }

        if (selectedTab == "stats" && token != null) {
            Box(modifier = Modifier.weight(1f)) {
                StatsScreen(
                    token = token,
                    viewModel = viewModel
                )
            }
        }

        if (selectedTab == "profile") {
            Box(modifier = Modifier.weight(1f)) {
                ProfileScreen(
                    habitsCount = habits.size,
                    onLogout = { TokenManager.clearToken(context)
                        onLogout( )}
                )
            }
        }

        if (selectedTab == "home") {
            Spacer(modifier = Modifier.weight(1f))
        }
            HorizontalDivider()

            Spacer(modifier = Modifier.height(16.dp))

        NavigationBar {
            NavigationBarItem(
                selected = selectedTab == "home",
                onClick = { selectedTab = "home" },
                icon = {
                    Icon(Icons.Default.Home, null)
                },
                label = {
                    Text(stringResource(R.string.home_tab_home), fontSize = 8.sp)
                }
            )

            NavigationBarItem(
                selected = selectedTab == "stats",
                onClick = { selectedTab = "stats" },
                icon = {
                    Icon(Icons.Default.List, null)
                },
                label = {
                    Text(stringResource(R.string.home_tab_stats), fontSize = 8.sp)
                }
            )

            NavigationBarItem(
                selected = false,
                onClick = { showAddDialog = true },
                icon = {
                    Icon(Icons.Default.Add, null)
                },
                label = {
                    Text(stringResource(R.string.home_tab_add), fontSize = 8.sp)
                }
            )

            NavigationBarItem(
                selected = selectedTab == "profile",
                onClick = { selectedTab = "profile" },
                icon = {
                    Icon(Icons.Default.Person, null)
                },
                label = {
                    Text(stringResource(R.string.home_tab_profile), fontSize = 8.sp)
                }
            )
        }
            if (showAddDialog) {

                var habitName by remember {
                    mutableStateOf("")
                }
                var targetPerWeek by remember {
                    mutableStateOf(7)
                }

                AlertDialog(
                    onDismissRequest = {
                        showAddDialog = false
                    },

                    title = {
                        Text(stringResource(R.string.dialog_add_habit))
                    },

                    text = {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedTextField(
                                value = habitName,
                                onValueChange = {
                                    habitName = it
                                },
                                label = {
                                    Text(stringResource(R.string.dialog_habit_name))
                                },
                                singleLine = true
                            )

                            Text(
                                stringResource(
                                    R.string.dialog_weekly_target,
                                    targetPerWeek
                                )
                            )

                            Slider(
                                value = targetPerWeek.toFloat(),
                                onValueChange = {
                                    targetPerWeek = it.toInt()
                                },
                                valueRange = 1f..7f,
                                steps = 5
                            )
                        }
                    },

                    confirmButton = {
                        TextButton(
                            onClick = {
                                val name = habitName.trim()

                                if (name.isNotEmpty()) {
                                    val token = TokenManager.getToken(context)
                                    if (token != null) {
                                        viewModel.createHabit(token = token, name = name, targetPerWeek =  targetPerWeek)
                                    }
                                    showAddDialog = false
                                }
                            }
                        ) {
                            Text(stringResource(R.string.dialog_add))
                        }
                    },

                    dismissButton = {
                        TextButton(
                            onClick = {
                                showAddDialog = false
                            }
                        ) {
                            Text(stringResource(R.string.dialog_cancel))
                        }
                    }
                )
            }
        }
    }








