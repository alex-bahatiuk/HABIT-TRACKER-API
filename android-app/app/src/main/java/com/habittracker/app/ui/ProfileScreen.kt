package com.habittracker.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.habittracker.app.api.ApiClient
import com.habittracker.app.utils.TokenManager
import kotlinx.coroutines.CancellationException
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.habittracker.app.R

@Composable
fun ProfileScreen(
    habitsCount: Int,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    var email by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        val token = TokenManager.getToken(context)

        if (!token.isNullOrBlank()) {
            try {
                val user = ApiClient.authApi.getMe("Bearer $token")
                email = user.email
                name = user.name.orEmpty()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                email = "—"
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(R.string.profile_title),
            style = MaterialTheme.typography.headlineMedium
        )

        HorizontalDivider()

        Box(
            modifier = Modifier
                .size(96.dp)
                .background(
                    color = Color(0xFFDCEFE1),
                    shape = CircleShape
                )
                .align(Alignment.CenterHorizontally),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = name.firstOrNull()?.uppercase()
                    ?: email.firstOrNull()?.uppercase()
                    ?: "?",
                style = MaterialTheme.typography.headlineLarge,
                color = Color(0xFF287B46)
            )
        }
        if (name.isNotBlank()) {
            Text(
                text = name,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }

        Text(
            text = email,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Text(
            text = stringResource(R.string.profile_habits_count, habitsCount),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.profile_logout))
        }
    }
}

