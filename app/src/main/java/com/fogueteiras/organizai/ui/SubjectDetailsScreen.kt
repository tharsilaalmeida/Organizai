// O que faz: Exibe os detalhes de uma matéria com atividades ativas/concluídas ou estado vazio com opção de criar atividade.
// Por que existe: Garante que clicar em qualquer matéria abra seus detalhes e permita criar atividades quando vazia.
// O que quebra se sumir: A tela de detalhes da matéria e seu estado vazio interativo deixam de funcionar.

package com.fogueteiras.organizai.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
    var showAddDialog by remember { mutableStateOf(false) }

    if (showAddDialog) {
        val subjects by viewModel.subjects.collectAsState()
        AddTaskDialog(
            subjects = subjects,
            onDismiss = { showAddDialog = false },
            onConfirm = { title, description, _, color, dueDate ->
                viewModel.addTask(title, description, subjectName, color, dueDate)
                showAddDialog = false
            }
        )
    }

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
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            if (subjectTasks.isEmpty()) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Não há nenhuma atividade anexada a essa matéria.",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        onClick = { showAddDialog = true },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("Criar atividade para esta matéria", fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (activeTasks.isNotEmpty()) {
                        item {
                            Text("Atividades Ativas (${activeTasks.size})", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                        items(activeTasks) { task ->
                            HomeTaskItem(
                                task = task,
                                onToggle = { viewModel.toggleTaskCompletion(task) }
                            )
                        }
                    }

                    if (completedTasks.isNotEmpty()) {
                        item {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Atividades Concluídas (${completedTasks.size})", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                        }
                        items(completedTasks) { task ->
                            HomeTaskItem(
                                task = task,
                                onToggle = { viewModel.toggleTaskCompletion(task) }
                            )
                        }
                    }
                }
            }
        }
    }
}
