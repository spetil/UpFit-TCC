package com.example.upfit.ui.screens.diario

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.upfit.ui.components.ScreenHeader
import com.example.upfit.ui.components.TextoCinza
import com.example.upfit.ui.data.repository.ConquistaUsuarioDto
import com.example.upfit.ui.data.repository.SupabaseRepository
import com.example.upfit.ui.screens.desafios.conquistasDef
import kotlinx.coroutines.launch

@Composable
fun ConquistasScreen(onBackClick: () -> Unit = {}) {
    val scope = rememberCoroutineScope()
    var conquistasUsuario by remember { mutableStateOf<List<ConquistaUsuarioDto>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    val matrizCinza = remember { ColorMatrix().apply { setToSaturation(0f) } }

    LaunchedEffect(Unit) {
        scope.launch {
            conquistasUsuario = SupabaseRepository.buscarConquistasUsuario()
            isLoading = false
        }
    }

    val mapaDesbloqueadas = remember(conquistasUsuario) {
        conquistasUsuario.associateBy { it.badgeId }
    }

    val conquistasOrdenadas = remember(mapaDesbloqueadas) {
        conquistasDef.sortedWith(
            compareByDescending<com.example.upfit.ui.screens.desafios.ConquistaDef> {
                mapaDesbloqueadas.containsKey(it.id)
            }.thenByDescending {
                mapaDesbloqueadas[it.id]?.dataDesbloqueio ?: ""
            }
        )
    }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 24.dp)
    ) {
        ScreenHeader(titulo = "Conquistas", onBack = onBackClick)

        Text(
            text = "${mapaDesbloqueadas.size} de ${conquistasDef.size} conquistas desbloqueadas",
            color = TextoCinza,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)
        )

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(conquistasOrdenadas, key = { it.id }) { detalhes ->
                    val registroUsuario = mapaDesbloqueadas[detalhes.id]
                    val desbloqueada = registroUsuario != null

                    ElevatedCard(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.elevatedCardColors(
                            containerColor = if (desbloqueada) {
                                MaterialTheme.colorScheme.surface
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            }
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(id = detalhes.iconRes),
                                contentDescription = detalhes.nome,
                                contentScale = ContentScale.Fit,
                                alpha = if (desbloqueada) 1f else 0.4f,
                                colorFilter = if (desbloqueada) null else ColorFilter.colorMatrix(matrizCinza),
                                modifier = Modifier.size(56.dp)
                            )

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = detalhes.nome,
                                    fontWeight = FontWeight.Bold,
                                    color = if (desbloqueada) {
                                        MaterialTheme.colorScheme.onSurface
                                    } else {
                                        TextoCinza
                                    }
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = detalhes.descricao,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextoCinza
                                )
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Text(
                                text = if (desbloqueada) registroUsuario.dataDesbloqueio else "Bloqueada",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (desbloqueada) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (desbloqueada) MaterialTheme.colorScheme.primary else TextoCinza
                            )
                        }
                    }
                }
            }
        }
    }
}