// O que faz: Tela de gerenciamento administrativo de usuários (listar, ativar/desativar, alterar tipo).
// Por que existe: Permite ao Administrador gerenciar contas e permissões do sistema Organizaí.
// O que quebra se sumir: A interface de administração de usuários deixa de existir.

package com.fogueteiras.organizai.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fogueteiras.organizai.data.TipoUsuario
import com.fogueteiras.organizai.data.User
import kotlinx.coroutines.flow.Flow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminUsersScreen(
    usuariosFlow: Flow<List<User>>,
    onToggleStatus: (User) -> Unit,
    onChangeType: (User, TipoUsuario) -> Unit,
    onBack: () -> Unit
) {
    val usuarios by usuariosFlow.collectAsState(initial = emptyList())

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Gerenciamento de Usuários", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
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
                .padding(16.dp)
        ) {
            Text(
                text = "Contas cadastradas no sistema",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (usuarios.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Nenhum usuário cadastrado.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(usuarios) { user ->
                        AdminUserCard(
                            user = user,
                            onToggleStatus = { onToggleStatus(user) },
                            onChangeType = { newType -> onChangeType(user, newType) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AdminUserCard(
    user: User,
    onToggleStatus: () -> Unit,
    onChangeType: (TipoUsuario) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (user.tipoUsuario == TipoUsuario.ADMINISTRADOR) Icons.Default.AdminPanelSettings else Icons.Default.Person,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(user.nome, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(user.email, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Switch(checked = user.ativo, onCheckedChange = { onToggleStatus() })
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Perfil: ${user.tipoUsuario}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (user.tipoUsuario == TipoUsuario.ADMINISTRADOR) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary
                )

                TextButton(onClick = {
                    val nextType = if (user.tipoUsuario == TipoUsuario.ADMINISTRADOR) TipoUsuario.COMUM else TipoUsuario.ADMINISTRADOR
                    onChangeType(nextType)
                }) {
                    Text("Tornar ${if (user.tipoUsuario == TipoUsuario.ADMINISTRADOR) "Comum" else "Admin"}")
                }
            }
        }
    }
}
