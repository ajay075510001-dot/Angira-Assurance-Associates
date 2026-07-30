package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.AngiraViewModel
import com.example.ui.MainScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.theme.AngiraTheme

class MainActivity : ComponentActivity() {

    private val viewModel: AngiraViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            AngiraTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val user by viewModel.user.collectAsStateWithLifecycle()
                    var isLoggedIn by remember { mutableStateOf(user?.isAuthenticated ?: true) }

                    if (!isLoggedIn) {
                        AuthScreen(
                            currentUser = user,
                            onLoginSuccess = { isLoggedIn = true },
                            onSaveProfile = { name, phone, email, tier ->
                                viewModel.updateUserProfile(name, phone, email, tier)
                            }
                        )
                    } else {
                        MainScreen(viewModel = viewModel)
                    }
                }
            }
        }
    }
}
