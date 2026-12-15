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

@Composable
fun ProfileScreen(
    habitsCount: Int,
    onLogout: () -> Unit
){
val context = LocalContext.current
var email by remember { mutableStateOf("") }

LaunchedEffect(Unit) {
    val token = TokenManager.getToken(context)

    if (!token.isNullOrBlank()) {
        try {
            val user = ApiClient.authApi.getMe("Bearer $token")
            email = user.email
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
            text = "Профиль",
            style = MaterialTheme.typography.headlineMedium
        )

        HorizontalDivider()

        Text(
            text = email,
            style = MaterialTheme.typography.titleMedium
        )

        Text(
            text = "Количество привычек: $habitsCount",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Выйти из аккаунта")
        }
    }
}

