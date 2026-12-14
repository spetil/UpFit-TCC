package com.example.upfit.ui.screens.perfil

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.upfit.ui.data.repository.PerfilUsuarioDto
import com.example.upfit.ui.data.repository.SupabaseRepository
import com.example.upfit.ui.screens.home.HomeTab
import com.example.upfit.ui.screens.home.TabScaffold
import com.example.upfit.ui.theme.ThemeController
import kotlinx.coroutines.launch

@Composable
fun PerfilScreen(
    onTabSelected: (HomeTab) -> Unit = {},
    onSairClick: () -> Unit = {}
) {
    val scope = rememberCoroutineScope()
    var perfil by remember { mutableStateOf(PerfilUsuarioDto(id = "")) }
    var email by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(true) }

    var showDialogPerfil by remember { mutableStateOf(false) }
    var showDialogNotificacoes by remember { mutableStateOf(false) }
    var showDialogPreferencias by remember { mutableStateOf(false) }
    var showDialogSair by remember { mutableStateOf(false) }

    val carregarPerfil = {
        scope.launch {
            isLoading = true
            email = SupabaseRepository.obterEmailUsuario()
            val p = SupabaseRepository.obterPerfil()
            if (p.id.isNotBlank()) {
                perfil = p
                ThemeController.temaAtual = p.tema
            }
            isLoading = false
        }
    }

    LaunchedEffect(Unit) { carregarPerfil() }

    TabScaffold(
        selectedTab = HomeTab.PERFIL,
        onTabSelected = onTabSelected,
        horizontalPadding = 0.dp
    ) {
        Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 24.dp)) {
            Text(
                "Meu Perfil",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        if (isLoading) {
            Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier.size(100.dp).clip(CircleShape).background(Color(0xFFEDE7FB)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = null,
                        modifier = Modifier.size(50.dp),
                        tint = Color(0xFF7B3FF2)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(text = perfil.nome, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(text = email, style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
            }

            Column(modifier = Modifier.padding(horizontal = 24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                MenuOptionCard(
                    icon = Icons.Default.Person,
                    title = "Editar Perfil",
                    subtitle = "Nome, E-mail, Senha",
                    onClick = { showDialogPerfil = true }
                )
                MenuOptionCard(
                    icon = Icons.Default.Notifications,
                    title = "Notificações",
                    subtitle = "Sons e alertas",
                    onClick = { showDialogNotificacoes = true }
                )
                MenuOptionCard(
                    icon = Icons.Default.Palette,
                    title = "Preferências",
                    subtitle = "Tema (Claro/Escuro)",
                    onClick = { showDialogPreferencias = true }
                )
                MenuOptionCard(
                    icon = Icons.AutoMirrored.Filled.Logout,
                    title = "Sair",
                    subtitle = "Terminar sessão",
                    isDestructive = true,
                    onClick = { showDialogSair = true }
                )
            }
        }
        Spacer(modifier = Modifier.height(40.dp))
    }

    if (showDialogPerfil) {
        var nomeInput by remember { mutableStateOf(perfil.nome) }
        var senhaInput by remember { mutableStateOf("") }
        var salvando by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showDialogPerfil = false },
            title = { Text("Editar Perfil") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = nomeInput,
                        onValueChange = { nomeInput = it },
                        label = { Text("Nome de exibição") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = email,
                        onValueChange = {},
                        label = { Text("E-mail") },
                        enabled = false,
                        readOnly = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = senhaInput,
                        onValueChange = { senhaInput = it },
                        label = { Text("Nova Senha (Opcional)") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        "Preencha a senha apenas se quiser alterá-la.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }
            },
            confirmButton = {
                Button(enabled = !salvando && nomeInput.isNotBlank(), onClick = {
                    scope.launch {
                        salvando = true
                        val pAtualizado = perfil.copy(nome = nomeInput.trim())
                        SupabaseRepository.atualizarPerfil(pAtualizado)
                        if (senhaInput.isNotBlank()) SupabaseRepository.atualizarSenha(senhaInput)
                        perfil = pAtualizado
                        salvando = false
                        showDialogPerfil = false
                    }
                }) { Text(if (salvando) "A salvar..." else "Salvar") }
            },
            dismissButton = { TextButton(onClick = { showDialogPerfil = false }) { Text("Cancelar") } }
        )
    }

    if (showDialogNotificacoes) {
        var som by remember { mutableStateOf(perfil.notificacoesSom) }
        var vibracao by remember { mutableStateOf(perfil.notificacoesVibracao) }

        AlertDialog(
            onDismissRequest = { showDialogNotificacoes = false },
            title = { Text("Notificações") },
            text = {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Emitir Som", style = MaterialTheme.typography.bodyLarge)
                        Switch(checked = som, onCheckedChange = { som = it })
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Vibrar", style = MaterialTheme.typography.bodyLarge)
                        Switch(checked = vibracao, onCheckedChange = { vibracao = it })
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    scope.launch {
                        val p = perfil.copy(notificacoesSom = som, notificacoesVibracao = vibracao)
                        SupabaseRepository.atualizarPerfil(p)
                        perfil = p
                        showDialogNotificacoes = false
                    }
                }) { Text("Salvar") }
            },
            dismissButton = { TextButton(onClick = { showDialogNotificacoes = false }) { Text("Cancelar") } }
        )
    }

    if (showDialogPreferencias) {
        var tema by remember { mutableStateOf(perfil.tema) }
        val temas = listOf(
            "SISTEMA" to "Predefinição do Sistema",
            "CLARO" to "Tema Claro",
            "ESCURO" to "Tema Escuro"
        )

        AlertDialog(
            onDismissRequest = { showDialogPreferencias = false },
            title = { Text("Aparência") },
            text = {
                Column {
                    temas.forEach { (codigo, label) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { tema = codigo }
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = tema == codigo, onClick = null)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(label, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    scope.launch {
                        val p = perfil.copy(tema = tema)
                        SupabaseRepository.atualizarPerfil(p)
                        ThemeController.temaAtual = tema
                        perfil = p
                        showDialogPreferencias = false
                    }
                }) { Text("Salvar") }
            },
            dismissButton = { TextButton(onClick = { showDialogPreferencias = false }) { Text("Cancelar") } }
        )
    }

    if (showDialogSair) {
        AlertDialog(
            onDismissRequest = { showDialogSair = false },
            title = { Text("Terminar Sessão") },
            text = { Text("Tens a certeza que desejas sair da tua conta? Serás redirecionado para o ecrã de login.") },
            confirmButton = {
                Button(colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF4B4B)), onClick = {
                    scope.launch {
                        SupabaseRepository.sairDaConta()
                        ThemeController.temaAtual = "SISTEMA"
                        showDialogSair = false
                        onSairClick()
                    }
                }) { Text("Sair", color = Color.White) }
            },
            dismissButton = { TextButton(onClick = { showDialogSair = false }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun MenuOptionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    isDestructive: Boolean = false,
    onClick: () -> Unit
) {
    ElevatedCard(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(if (isDestructive) Color(0xFFFFEBEE) else Color(0xFFF3F0FA)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = if (isDestructive) Color(0xFFFF4B4B) else Color(0xFF7B3FF2)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isDestructive) Color(0xFFFF4B4B) else MaterialTheme.colorScheme.onSurface
                )
                Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = Color.Gray)
        }
    }
}