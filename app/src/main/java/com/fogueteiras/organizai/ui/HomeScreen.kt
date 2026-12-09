// O que faz: Exibe a tela principal/painel do Organizaí com suporte completo a criação e edição de tarefas, data/hora e alarme.
// Por que existe: Permite ao estudante gerenciar, criar e editar tarefas com campos de data, hora e descrição formatada.
// O que quebra se sumir: A interface principal, o diálogo de criação e o fluxo de edição de tarefas deixam de funcionar.

package com.fogueteiras.organizai.ui

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationCompat
import com.fogueteiras.organizai.R
import com.fogueteiras.organizai.TaskViewModel
import com.fogueteiras.organizai.data.Task
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(viewModel: TaskViewModel, onOpenDrawer: () -> Unit = {}) {
    val estado by viewModel.estado.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var taskToEdit by remember { mutableStateOf<Task?>(null) }
    var selectedTaskForDetails by remember { mutableStateOf<Task?>(null) }

    if (selectedTaskForDetails != null) {
        TaskDetailScreen(
            task = selectedTaskForDetails!!,
            viewModel = viewModel,
            onBack = { selectedTaskForDetails = null },
            onEdit = { task ->
                selectedTaskForDetails = null
                taskToEdit = task
                showAddDialog = true
            }
        )
        return
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(R.string.app_name), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onOpenDrawer) {
                        Icon(Icons.Default.Menu, contentDescription = "Menu")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    taskToEdit = null
                    showAddDialog = true
                },
                shape = RoundedCornerShape(20.dp),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Adicionar Tarefa")
            }
        }
    ) { innerPadding ->
        if (showAddDialog) {
            AddTaskDialog(
                taskToEdit = taskToEdit,
                onDismiss = {
                    showAddDialog = false
                    taskToEdit = null
                },
                onConfirm = { title, description, subject, dueDateStr, color ->
                    if (taskToEdit != null) {
                        val updated = taskToEdit!!.copy(
                            title = title,
                            description = description,
                            subject = subject,
                            dueDate = parseDateToMillis(dueDateStr),
                            colorHex = color.toArgb()
                        )
                        viewModel.updateTask(updated)
                    } else {
                        viewModel.addTask(title, description, subject, dueDateStr, color)
                    }
                    showAddDialog = false
                    taskToEdit = null
                }
            )
        }

        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            when (val atual = estado) {
                is UiState.Carregando -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                is UiState.Vazio -> {
                    MensagemCentral(
                        texto = stringResource(R.string.lista_vazia),
                        rotuloBotao = stringResource(R.string.adicionar_primeiro),
                        aoClicar = { showAddDialog = true }
                    )
                }

                is UiState.Erro -> {
                    MensagemCentral(
                        texto = atual.mensagem,
                        rotuloBotao = stringResource(R.string.tentar_novamente),
                        aoClicar = { viewModel.carregar() }
                    )
                }

                is UiState.Sucesso -> {
                    val tasks = atual.itens
                    val completedCount = tasks.count { it.isCompleted }
                    val progress = if (tasks.isNotEmpty()) completedCount.toFloat() / tasks.size else 0f

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        // Banner Interativo de Estudos
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                        ) {
                            Row(
                                modifier = Modifier.padding(20.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("🎯 Foco nos Estudos!", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Organize suas tarefas e defina alarmes para nunca perder um prazo importante.", fontSize = 13.sp, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f))
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Icon(
                                    imageVector = Icons.Default.NotificationsActive,
                                    contentDescription = null,
                                    modifier = Modifier.size(40.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Card de Progresso Moderno
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Text(stringResource(R.string.progresso_hoje), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondaryContainer)
                                Spacer(modifier = Modifier.height(10.dp))
                                LinearProgressIndicator(
                                    progress = progress,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(5.dp)),
                                    color = MaterialTheme.colorScheme.primary,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = String.format(java.util.Locale.getDefault(), "%d%% das tarefas concluídas", (progress * 100).toInt()),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Text(stringResource(R.string.proximas_tarefas), fontSize = 20.sp, fontWeight = FontWeight.Bold)

                        Spacer(modifier = Modifier.height(12.dp))

                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(tasks) { task ->
                                HomeTaskItem(
                                    task = task,
                                    onToggle = { viewModel.toggleTaskCompletion(task) },
                                    onClick = { selectedTaskForDetails = task }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MensagemCentral(
    texto: String,
    rotuloBotao: String,
    aoClicar: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = texto,
            textAlign = TextAlign.Center,
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = aoClicar,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.height(48.dp)
        ) {
            Text(rotuloBotao, fontWeight = FontWeight.Bold)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskDialog(
    taskToEdit: Task? = null,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String, Color) -> Unit
) {
    var title by remember { mutableStateOf(taskToEdit?.title ?: "") }
    var description by remember { mutableStateOf(taskToEdit?.description ?: "") }
    var selectedSubject by remember { mutableStateOf(taskToEdit?.subject ?: "Matemática") }
    
    val initialDateStr = remember {
        if (taskToEdit != null) {
            try {
                val formatter = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
                formatter.format(Date(taskToEdit.dueDate))
            } catch (_: Exception) {
                "2026-10-15 14:00"
            }
        } else {
            "2026-10-15 14:00"
        }
    }
    var dueDate by remember { mutableStateOf(initialDateStr) }

    val subjectsList = listOf("Matemática", "Português", "História", "Geografia", "Física", "Química", "Biologia", "Inglês")
    val colors = listOf(Color(0xFF4CAF50), Color(0xFFFFD54F), Color(0xFF64B5F6), Color(0xFFFF8A65))

    val initialColor = remember {
        if (taskToEdit != null) Color(taskToEdit.colorHex) else colors[0]
    }
    var selectedColor by remember { mutableStateOf(initialColor) }
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = { Text(if (taskToEdit != null) "Editar Tarefa" else "Nova Tarefa & Alarme", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 500.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Título da Tarefa") },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = dueDate,
                    onValueChange = { dueDate = it },
                    label = { Text("Data e Hora do Alarme (AAAA-MM-DD HH:MM)") },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Descrição (*negrito*, _itálico_, -sublinhado-)") },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp),
                    maxLines = Int.MAX_VALUE
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Formatar:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    FilledTonalIconButton(
                        onClick = { description += "*texto*" },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Text("B", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }

                    FilledTonalIconButton(
                        onClick = { description += "_texto_" },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Text("I", fontStyle = FontStyle.Italic, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }

                    FilledTonalIconButton(
                        onClick = { description += "-texto-" },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Text("U", textDecoration = TextDecoration.Underline, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Text("Selecione a Matéria:", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)

                androidx.compose.foundation.lazy.LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(subjectsList.size) { index ->
                        val subj = subjectsList[index]
                        FilterChip(
                            selected = selectedSubject == subj,
                            onClick = { selectedSubject = subj },
                            label = { Text(subj) }
                        )
                    }
                }

                Text("Cor do Marcador:", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    colors.forEach { color ->
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(color)
                                .clickable { selectedColor = color }
                                .let {
                                    if (selectedColor == color) it.background(Color.Black.copy(alpha = 0.25f), CircleShape) else it
                                }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        showTaskNotification(context, title, dueDate)
                        onConfirm(title, description, selectedSubject, dueDate, selectedColor)
                    }
                },
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(if (taskToEdit != null) "Salvar Alterações" else "Adicionar & Agendar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

fun parseDateToMillis(dateStr: String): Long {
    return try {
        val formatter = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        val date = formatter.parse(dateStr.trim())
        date?.time ?: System.currentTimeMillis()
    } catch (_: Exception) {
        System.currentTimeMillis()
    }
}

fun parseWhatsAppStyle(text: String): AnnotatedString {
    return buildAnnotatedString {
        var currentIndex = 0
        val regex = "(\\*[^\\*]+\\*)|(_[^_]+_)|(-[^-]+-)".toRegex()
        val matches = regex.findAll(text)
        for (match in matches) {
            val range = match.range
            if (range.first > currentIndex) {
                append(text.substring(currentIndex, range.first))
            }
            val matchedText = match.value
            val innerText = matchedText.substring(1, matchedText.length - 1)
            pushStyle(
                when {
                    matchedText.startsWith("*") -> SpanStyle(fontWeight = FontWeight.Bold)
                    matchedText.startsWith("_") -> SpanStyle(fontStyle = FontStyle.Italic)
                    matchedText.startsWith("-") -> SpanStyle(textDecoration = TextDecoration.Underline)
                    else -> SpanStyle()
                }
            )
            append(innerText)
            pop()
            currentIndex = range.last + 1
        }
        if (currentIndex < text.length) {
            append(text.substring(currentIndex))
        }
    }
}

@SuppressLint("MissingPermission")
fun showTaskNotification(context: android.content.Context, taskTitle: String, dueDate: String) {
    try {
        val notificationManager = context.getSystemService(android.content.Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
        val channelId = "organizai_alarms"
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            val channel = android.app.NotificationChannel(channelId, "Alarme de Tarefas", android.app.NotificationManager.IMPORTANCE_HIGH)
            notificationManager.createNotificationChannel(channel)
        }
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("⏰ Alarme Agendado!")
            .setContentText("Tarefa '$taskTitle' definida para $dueDate.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()
        notificationManager.notify((System.currentTimeMillis() % Int.MAX_VALUE).toInt(), notification)
    } catch (_: Exception) {}
}

@Composable
fun HomeTaskItem(task: Task, onToggle: () -> Unit, onClick: () -> Unit = {}) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (task.isPinned) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f) else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (task.isPinned) 4.dp else 2.dp),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(Color(task.colorHex))
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (task.isPinned) {
                            Text("📌 ", fontSize = 12.sp)
                        }
                        Text(
                            text = task.title,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp,
                            textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                            color = if (task.isCompleted) Color.Gray else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(task.subject, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (task.description.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = parseWhatsAppStyle(task.description),
                            fontSize = 12.sp,
                            color = Color.Gray,
                            maxLines = 2
                        )
                    }
                }
            }
            Checkbox(
                checked = task.isCompleted,
                onCheckedChange = { _ -> onToggle() }
            )
        }
    }
}
