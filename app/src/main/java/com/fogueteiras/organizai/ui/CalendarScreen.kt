// O que faz: Exibe o calendário acadêmico com alternância entre visualização semanal e mensal completa, com indicadores de tarefas.
// Por que existe: Permite ao estudante visualizar sua agenda mensal ou semanal de forma flexível e detalhada.
// O que quebra se sumir: A tela de calendário com alternância e marcações de tarefas deixa de existir.

package com.fogueteiras.organizai.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fogueteiras.organizai.TaskViewModel
import com.fogueteiras.organizai.data.Task
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(viewModel: TaskViewModel) {
    val estado by viewModel.estado.collectAsState()
    var selectedDate by remember { mutableStateOf(Calendar.getInstance()) }
    var isMonthView by remember { mutableStateOf(true) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Calendário de Estudos", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { /* Voltar */ }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                },
                actions = {
                    TextButton(onClick = { isMonthView = !isMonthView }) {
                        Text(if (isMonthView) "Ver Semana" else "Ver Mês", fontWeight = FontWeight.Bold)
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            when (val atual = estado) {
                is UiState.Carregando -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }

                is UiState.Vazio -> {
                    MensagemCentral(
                        texto = "Nenhuma atividade para exibir no calendário.",
                        rotuloBotao = "Atualizar",
                        aoClicar = { viewModel.carregar() }
                    )
                }

                is UiState.Erro -> {
                    MensagemCentral(
                        texto = atual.mensagem,
                        rotuloBotao = "Tentar novamente",
                        aoClicar = { viewModel.carregar() }
                    )
                }

                is UiState.Sucesso -> {
                    val tasks = atual.itens

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        // Cabeçalho de Mês e Navegação
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val monthYearFormat = SimpleDateFormat("MMMM yyyy", Locale("pt", "BR"))
                            Text(
                                text = monthYearFormat.format(selectedDate.time).replaceFirstChar { it.uppercase() },
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Row {
                                IconButton(onClick = {
                                    val newCal = selectedDate.clone() as Calendar
                                    if (isMonthView) newCal.add(Calendar.MONTH, -1) else newCal.add(Calendar.WEEK_OF_YEAR, -1)
                                    selectedDate = newCal
                                }) {
                                    Icon(Icons.Default.ChevronLeft, contentDescription = "Anterior")
                                }
                                IconButton(onClick = {
                                    val newCal = selectedDate.clone() as Calendar
                                    if (isMonthView) newCal.add(Calendar.MONTH, 1) else newCal.add(Calendar.WEEK_OF_YEAR, 1)
                                    selectedDate = newCal
                                }) {
                                    Icon(Icons.Default.ChevronRight, contentDescription = "Próximo")
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        if (isMonthView) {
                            MonthCalendarGrid(selectedDate = selectedDate, tasks = tasks, onDateSelected = { selectedDate = it })
                        } else {
                            WeekCalendarRow(selectedDate = selectedDate, tasks = tasks, onDateSelected = { selectedDate = it })
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Text(
                            text = "Atividades do Dia",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        val calTarget = Calendar.getInstance().apply { time = selectedDate.time }
                        val dailyTasks = tasks.filter { task ->
                            val taskCal = Calendar.getInstance().apply { timeInMillis = task.dueDate }
                            taskCal.get(Calendar.YEAR) == calTarget.get(Calendar.YEAR) &&
                                    taskCal.get(Calendar.DAY_OF_YEAR) == calTarget.get(Calendar.DAY_OF_YEAR)
                        }

                        if (dailyTasks.isEmpty()) {
                            Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                                Text("Nenhuma atividade para esta data.", color = Color.Gray, fontSize = 14.sp)
                            }
                        } else {
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(dailyTasks) { task ->
                                    CalendarTaskCard(task)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WeekCalendarRow(selectedDate: Calendar, tasks: List<Task>, onDateSelected: (Calendar) -> Unit) {
    val cal = selectedDate.clone() as Calendar
    cal.set(Calendar.DAY_OF_WEEK, cal.firstDayOfWeek)
    val days = (0..6).map {
        val d = cal.clone() as Calendar
        cal.add(Calendar.DAY_OF_MONTH, 1)
        d
    }

    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        items(days) { dayCal ->
            val isSelected = dayCal.get(Calendar.DAY_OF_YEAR) == selectedDate.get(Calendar.DAY_OF_YEAR) &&
                    dayCal.get(Calendar.YEAR) == selectedDate.get(Calendar.YEAR)
            val hasTasks = tasks.any {
                val tCal = Calendar.getInstance().apply { timeInMillis = it.dueDate }
                tCal.get(Calendar.YEAR) == dayCal.get(Calendar.YEAR) &&
                        tCal.get(Calendar.DAY_OF_YEAR) == dayCal.get(Calendar.DAY_OF_YEAR)
            }

            DayCell(
                dayNumber = dayCal.get(Calendar.DAY_OF_MONTH).toString(),
                dayName = SimpleDateFormat("EE", Locale("pt", "BR")).format(dayCal.time).take(3),
                isSelected = isSelected,
                hasTasks = hasTasks,
                onClick = { onDateSelected(dayCal) }
            )
        }
    }
}

@Composable
fun MonthCalendarGrid(selectedDate: Calendar, tasks: List<Task>, onDateSelected: (Calendar) -> Unit) {
    val cal = selectedDate.clone() as Calendar
    cal.set(Calendar.DAY_OF_MONTH, 1)
    val maxDays = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK) - 1

    val daysList = mutableListOf<Calendar?>()
    repeat(firstDayOfWeek) { daysList.add(null) }
    for (i in 1..maxDays) {
        val d = cal.clone() as Calendar
        d.set(Calendar.DAY_OF_MONTH, i)
        daysList.add(d)
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
            listOf("Dom", "Seg", "Ter", "Qua", "Qui", "Sex", "Sáb").forEach {
                Text(it, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.Gray)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))

        val weeks = daysList.chunked(7)
        weeks.forEach { week ->
            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceAround) {
                week.forEach { dayCal ->
                    if (dayCal == null) {
                        Spacer(modifier = Modifier.size(38.dp))
                    } else {
                        val isSelected = dayCal.get(Calendar.DAY_OF_YEAR) == selectedDate.get(Calendar.DAY_OF_YEAR) &&
                                dayCal.get(Calendar.YEAR) == selectedDate.get(Calendar.YEAR)
                        val hasTasks = tasks.any {
                            val tCal = Calendar.getInstance().apply { timeInMillis = it.dueDate }
                            tCal.get(Calendar.YEAR) == dayCal.get(Calendar.YEAR) &&
                                    tCal.get(Calendar.DAY_OF_YEAR) == dayCal.get(Calendar.DAY_OF_YEAR)
                        }

                        DayCellCompact(
                            dayNumber = dayCal.get(Calendar.DAY_OF_MONTH).toString(),
                            isSelected = isSelected,
                            hasTasks = hasTasks,
                            onClick = { onDateSelected(dayCal) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DayCell(dayNumber: String, dayName: String, isSelected: Boolean, hasTasks: Boolean, onClick: () -> Unit) {
    val bgColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    val txtColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = bgColor,
        modifier = Modifier.width(52.dp).height(72.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = dayName, fontSize = 11.sp, color = txtColor.copy(alpha = 0.8f))
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = dayNumber, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = txtColor)
            Spacer(modifier = Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(if (hasTasks) MaterialTheme.colorScheme.tertiary else Color.Transparent)
            )
        }
    }
}

@Composable
fun DayCellCompact(dayNumber: String, isSelected: Boolean, hasTasks: Boolean, onClick: () -> Unit) {
    val bgColor = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent
    val txtColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface

    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(bgColor)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = dayNumber, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = txtColor)
            Box(
                modifier = Modifier
                    .size(4.dp)
                    .clip(CircleShape)
                    .background(if (hasTasks) MaterialTheme.colorScheme.tertiary else Color.Transparent)
            )
        }
    }
}

@Composable
fun CalendarTaskCard(task: Task) {
    val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
    val timeStr = try { timeFormat.format(Date(task.dueDate)) } catch (_: Exception) { "" }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(Color(task.colorHex))
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(task.title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text("${task.subject} • $timeStr", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
