// O que faz: Atividade principal do Organizaí que gerencia o fluxo de autenticação e navegação raiz.
// Por que existe: Define o ponto de entrada do app e controla se o usuário está na tela de login ou no container principal.
// O que quebra se sumir: O aplicativo perde o ponto de entrada principal e a inicialização de dados.

package com.fogueteiras.organizai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fogueteiras.organizai.data.User
import com.fogueteiras.organizai.data.local.AppDatabase
import com.fogueteiras.organizai.data.repository.AdminSeed
import com.fogueteiras.organizai.data.repository.LocalAuthDataSource
import com.fogueteiras.organizai.ui.LoginScreen
import com.fogueteiras.organizai.ui.LoginViewModel
import com.fogueteiras.organizai.ui.MainContainerScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val database = AppDatabase.getDatabase(this)
        val organizaiDao = database.organizaiDao()
        val userDao = database.userDao()
        val authDataSource = LocalAuthDataSource(userDao)
        val adminSeed = AdminSeed(userDao)

        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Color(0xFF4CAF50), // Verde Organizaí
                    onPrimary = Color.White,
                    surface = Color.White,
                    background = Color(0xFFF8F9FA)
                )
            ) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    var loggedInUser by remember { mutableStateOf<User?>(null) }
                    val taskViewModel: TaskViewModel = viewModel(
                        factory = TaskViewModelFactory(organizaiDao)
                    )
                    val loginViewModel = remember { LoginViewModel(authDataSource, adminSeed) }

                    if (loggedInUser == null) {
                        LoginScreen(
                            viewModel = loginViewModel,
                            onLoginSuccess = { user ->
                                loggedInUser = user
                            },
                            onNavigateToRegister = {
                                // Futuro fluxo de cadastro se necessário
                            }
                        )
                    } else {
                        MainContainerScreen(
                            viewModel = taskViewModel,
                            currentUser = loggedInUser,
                            onLogout = {
                                loggedInUser = null
                                loginViewModel.resetState()
                            }
                        )
                    }
                }
            }
        }
    }
}
