// O que faz: Gerencia o estado e a lógica da tela de login utilizando AuthDataSource e AdminSeed.
// Por que existe: Separa a lógica de autenticação da UI, validando credenciais, status do usuário e sessão.
// O que quebra se sumir: A tela de login perde a capacidade de autenticar usuários e gerenciar o fluxo de entrada.

package com.fogueteiras.organizai.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fogueteiras.organizai.data.User
import com.fogueteiras.organizai.data.repository.AdminSeed
import com.fogueteiras.organizai.data.repository.AuthDataSource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface LoginUiState {
    data object Idle : LoginUiState
    data object Carregando : LoginUiState
    data class Sucesso(val user: User) : LoginUiState
    data class Erro(val mensagem: String) : LoginUiState
}

class LoginViewModel(
    private val authDataSource: AuthDataSource,
    private val adminSeed: AdminSeed
) : ViewModel() {

    private val _uiState = MutableStateFlow<LoginUiState>(LoginUiState.Idle)
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            adminSeed.seedAdminIfNeeded()
        }
    }

    fun login(email: String, senha: String) {
        if (email.isBlank() || senha.isBlank()) {
            _uiState.value = LoginUiState.Erro("Preencha todos os campos.")
            return
        }

        viewModelScope.launch {
            _uiState.value = LoginUiState.Carregando
            try {
                // Nota: Senha validada localmente. No futuro, substituir por Firebase Authentication.
                val user = authDataSource.login(email.trim(), senha)
                if (user != null) {
                    if (user.ativo) {
                        _uiState.value = LoginUiState.Sucesso(user)
                    } else {
                        _uiState.value = LoginUiState.Erro("Conta desativada. Contate o administrador.")
                    }
                } else {
                    _uiState.value = LoginUiState.Erro("Não foi possível carregar os dados. Tente novamente.")
                }
            } catch (e: Exception) {
                _uiState.value = LoginUiState.Erro("Não foi possível carregar os dados. Tente novamente.")
            }
        }
    }

    fun resetState() {
        _uiState.value = LoginUiState.Idle
    }
}
