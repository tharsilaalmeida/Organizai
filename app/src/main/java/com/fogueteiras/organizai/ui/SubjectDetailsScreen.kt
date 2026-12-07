// O que faz: Exibe os detalhes de uma matéria mostrando suas atividades ativas e concluídas.
// Por que existe: Facilita o acompanhamento do progresso e status das tarefas específicas de cada disciplina.
// O que quebra se sumir: A tela de detalhes da matéria deixa de listar as tarefas filtradas.

package com.fogueteiras.organizai.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fogueteiras.organizai.TaskViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubjectDetailsScreen(
    subjectName: String = "Matemática",
    viewModel: TaskViewModel = viewModel(),
    onBack: () -> Unit = {}
) {
    val estado by viewModel.estado.collectAsState()
    val tasks = (estado as? UiState.Sucesso)?.itens ?: emptyList()
    val subjectTasks = tasks.filter { it.subject.equals(subjectName, ignoreCase = true) }

    val activeTasks = subjectTasks.filter { !it.isCompleted }
    val completedTasks = subjectTasks.filter { it.isCompleted }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(subjectName, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            if (subjectTasks.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Nenhuma atividade cadastrada para esta matéria.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    if (activeTasks.isNotEmpty()) {
                        item {
                            Text("Atividades Ativas (${activeTasks.size})", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                        items(activeTasks) { task ->
                            HomeTaskItem(task) {
                                viewModel.toggleTaskCompletion(task)
                            }
                        }
                    }

                    if (completedTasks.isNotEmpty()) {
                        item {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Atividades Concluídas (${completedTasks.size})", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                        }
                        items(completedTasks) { task ->
                            HomeTaskItem(task) {
                                viewModel.toggleTaskCompletion(task)
                            }
                        }
                    }
                }
            }
        }
    }
}
