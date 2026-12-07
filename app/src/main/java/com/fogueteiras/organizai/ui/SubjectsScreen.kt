// O que faz: Exibe a tela de matérias e materiais de estudo em grade moderna com Material 3.
// Por que existe: Permite ao estudante visualizar e organizar todas as suas matérias escolares.
// O que quebra se sumir: A listagem visual de matérias do app deixa de existir.

package com.fogueteiras.organizai.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.toArgb
import com.fogueteiras.organizai.R
import com.fogueteiras.organizai.data.Subject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubjectsScreen() {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(R.string.materiais_titulo), fontWeight = FontWeight.Bold) }
            )
        }
    ) { innerPadding ->
        val subjects = listOf(
            Subject("Matemática", Color(0xFFE3F2FD).toArgb()),
            Subject("Português", Color(0xFFFCE4EC).toArgb()),
            Subject("História", Color(0xFFFFFDE7).toArgb()),
            Subject("Geografia", Color(0xFFE8F5E9).toArgb()),
            Subject("Física", Color(0xFFEDE7F6).toArgb()),
            Subject("Química", Color(0xFFFBE9E7).toArgb())
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(subjects) { subject ->
                SubjectCard(subject)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubjectCard(subject: Subject) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(130.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(subject.colorHex)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        onClick = { /* Navegar para detalhes */ }
    ) {
        Box(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Default.Book, contentDescription = null, modifier = Modifier.size(36.dp), tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = subject.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}
