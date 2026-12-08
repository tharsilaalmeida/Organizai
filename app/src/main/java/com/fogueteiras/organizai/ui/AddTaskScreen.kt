package com.fogueteiras.organizai.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import androidx.compose.material.icons.filled.ArrowDropDown
import com.fogueteiras.organizai.TaskViewModel
import com.fogueteiras.organizai.data.Subject
import com.fogueteiras.organizai.data.local.OrganizaiDao
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskScreen(viewModel: TaskViewModel, onNavigateBack: () -> Unit) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedSubject by remember { mutableStateOf<Subject?>(null) }
    var expanded by remember { mutableStateOf(false) }
    
    val subjects by viewModel.subjects.collectAsState()
    val datePickerState = rememberDatePickerState()
    var showDatePicker by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nova Tarefa", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Voltar")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "O que você vai estudar?",
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.primary
            )

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Título da tarefa") },
                placeholder = { Text("Ex: Revisar Biologia") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // Seletor de Matérias (Correção da observação)
            Box {
                OutlinedTextField(
                    value = selectedSubject?.name ?: "",
                    onValueChange = {},
                    label = { Text("Matéria") },
                    readOnly = true,
                    modifier = Modifier.fillMaxWidth(),
                    trailingIcon = {
                        IconButton(onClick = { expanded = true }) {
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                        }
                    }
                )
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    subjects.forEach { subject ->
                        DropdownMenuItem(
                            text = { Text(subject.name) },
                            onClick = {
                                selectedSubject = subject
                                expanded = false
                            }
                        )
                    }
                    if (subjects.isEmpty()) {
                        DropdownMenuItem(
                            text = { Text("Nenhuma matéria cadastrada") },
                            onClick = { expanded = false }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Descrição (opcional)") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )

            OutlinedTextField(
                value = if (datePickerState.selectedDateMillis != null) {
                    val cal = Calendar.getInstance()
                    cal.timeInMillis = datePickerState.selectedDateMillis!!
                    "${cal.get(Calendar.DAY_OF_MONTH)}/${cal.get(Calendar.MONTH) + 1}/${cal.get(Calendar.YEAR)}"
                } else "Selecionar data",
                onValueChange = {},
                label = { Text("Data de entrega") },
                modifier = Modifier.fillMaxWidth(),
                trailingIcon = {
                    IconButton(onClick = { showDatePicker = true }) {
                        Icon(Icons.Default.DateRange, contentDescription = "Selecionar Data")
                    }
                },
                readOnly = true
            )

            if (showDatePicker) {
                DatePickerDialog(
                    onDismissRequest = { showDatePicker = false },
                    confirmButton = {
                        TextButton(onClick = { showDatePicker = false }) {
                            Text("OK")
                        }
                    }
                ) {
                    DatePicker(state = datePickerState)
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    if (title.isNotBlank() && selectedSubject != null && datePickerState.selectedDateMillis != null) {
                        viewModel.addTask(
                            title = title,
                            description = description,
                            subject = selectedSubject!!.name,
                            color = Color(selectedSubject!!.colorHex),
                            dueDate = datePickerState.selectedDateMillis!!
                        )
                        onNavigateBack()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = MaterialTheme.shapes.medium
            ) {
                Text("Criar Tarefa", fontSize = 16.sp)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AddTaskScreenPreview() {
    val mockDao = object : OrganizaiDao {
        override fun getAllTasks() = MutableStateFlow(emptyList<com.fogueteiras.organizai.data.Task>()).asStateFlow()
        override suspend fun insertTask(task: com.fogueteiras.organizai.data.Task) {}
        override suspend fun deleteTask(task: com.fogueteiras.organizai.data.Task) {}
        override suspend fun updateTask(task: com.fogueteiras.organizai.data.Task) {}
        override suspend fun updateTaskStatus(taskId: Int, isCompleted: Boolean) {}
        override fun getAllSubjects() = MutableStateFlow(listOf(Subject("Matemática", 0xFF64B5F6.toInt()))).asStateFlow()
        override suspend fun insertSubject(subject: Subject) {}
        override suspend fun deleteSubject(subject: Subject) {}
        override fun getSubjectByName(name: String) = MutableStateFlow<Subject?>(null).asStateFlow()
    }
    val mockViewModel = TaskViewModel(mockDao)
    MaterialTheme {
        AddTaskScreen(viewModel = mockViewModel, onNavigateBack = {})
    }
}
