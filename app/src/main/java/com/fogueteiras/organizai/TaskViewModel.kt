// O que faz: Gerencia o estado e as operações de tarefas e matérias aplicando os quatro estados (Carregando, Vazio, Erro, Sucesso), edição, pin e descrição.
// Por que existe: Separa a lógica de negócios da UI e gerencia persistência de tarefas e disciplinas.
// O que quebra se sumir: A ViewModel deixa de gerenciar o fluxo de dados de tarefas e matérias.

package com.fogueteiras.organizai

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fogueteiras.organizai.data.Subject
import com.fogueteiras.organizai.data.Task
import com.fogueteiras.organizai.data.local.OrganizaiDao
import com.fogueteiras.organizai.ui.UiState
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.IOException
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class TaskViewModel(private val organizaiDao: OrganizaiDao) : ViewModel() {

    private val _estado = MutableStateFlow<UiState>(UiState.Carregando)
    val estado: StateFlow<UiState> = _estado.asStateFlow()

    val subjects: StateFlow<List<Subject>> = organizaiDao.getAllSubjects()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        carregar()
    }

    fun carregar() {
        viewModelScope.launch {
            _estado.value = UiState.Carregando
            try {
                organizaiDao.getAllTasks().collect { lista ->
                    _estado.value = if (lista.isEmpty()) {
                        UiState.Vazio
                    } else {
                        UiState.Sucesso(lista)
                    }
                }
            } catch (e: IOException) {
                _estado.value = UiState.Erro("Não foi possível carregar os dados. Tente novamente.")
            } catch (e: Exception) {
                _estado.value = UiState.Erro("Não foi possível carregar os dados. Tente novamente.")
            }
        }
    }

    fun toggleTaskCompletion(task: Task) {
        viewModelScope.launch {
            try {
                organizaiDao.updateTask(task.copy(isCompleted = !task.isCompleted))
            } catch (e: Exception) {
                _estado.value = UiState.Erro("Não foi possível carregar os dados. Tente novamente.")
            }
        }
    }

    fun togglePinTask(task: Task) {
        viewModelScope.launch {
            try {
                organizaiDao.updateTask(task.copy(isPinned = !task.isPinned))
            } catch (e: Exception) {
                _estado.value = UiState.Erro("Não foi possível carregar os dados. Tente novamente.")
            }
        }
    }

    private fun parseDateToMillis(dateStr: String): Long {
        return try {
            val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
            val dateTime = LocalDateTime.parse(dateStr.trim(), formatter)
            dateTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        } catch (e: Exception) {
            System.currentTimeMillis()
        }
    }

    fun addTask(title: String, description: String, subject: String, dueDate: Long, color: Color) {
        viewModelScope.launch {
            try {
                val newTask = Task(
                    title = title,
                    description = description,
                    subject = subject,
                    dueDate = dueDate,
                    isCompleted = false,
                    isPinned = false,
                    colorHex = color.toArgb()
                )
                organizaiDao.insertTask(newTask)
            } catch (e: Exception) {
                _estado.value = UiState.Erro("Não foi possível carregar os dados. Tente novamente.")
            }
        }
    }

    fun addTask(title: String, description: String, subject: String, dueDateStr: String, color: Color) {
        addTask(title, description, subject, parseDateToMillis(dueDateStr), color)
    }

    fun addSubject(subject: Subject) {
        viewModelScope.launch {
            try {
                organizaiDao.insertSubject(subject)
            } catch (e: Exception) {
                _estado.value = UiState.Erro("Não foi possível carregar os dados. Tente novamente.")
            }
        }
    }

    fun updateTask(task: Task) {
        viewModelScope.launch {
            try {
                organizaiDao.updateTask(task)
            } catch (e: Exception) {
                _estado.value = UiState.Erro("Não foi possível carregar os dados. Tente novamente.")
            }
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            try {
                organizaiDao.deleteTask(task)
            } catch (e: Exception) {
                _estado.value = UiState.Erro("Não foi possível carregar os dados. Tente novamente.")
            }
        }
    }
}
