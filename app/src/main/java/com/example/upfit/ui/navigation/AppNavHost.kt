package com.example.upfit.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.upfit.ui.data.api.SupabaseClient
import com.example.upfit.ui.data.repository.AuthRepository
import com.example.upfit.ui.data.repository.PerfilUsuarioDto
import com.example.upfit.ui.data.repository.SupabaseRepository
import com.example.upfit.ui.screens.auth.CadastroScreen
import com.example.upfit.ui.screens.auth.ForgotPasswordScreen
import com.example.upfit.ui.screens.auth.LoginScreen
import com.example.upfit.ui.screens.busca.BuscaAlimentoScreen
import com.example.upfit.ui.screens.desafios.DesafiosScreen
import com.example.upfit.ui.screens.diario.ConquistasScreen
import com.example.upfit.ui.screens.diario.DiarioViewModel
import com.example.upfit.ui.screens.diario.ExerciciosScreen
import com.example.upfit.ui.screens.diario.MedicacaoFormScreen
import com.example.upfit.ui.screens.diario.MissoesConcluidasScreen
import com.example.upfit.ui.screens.diario.SonoScreen
import com.example.upfit.ui.screens.diario.alarme.AlarmesScreen
import com.example.upfit.ui.screens.diario.doencas.DoencasScreen
import com.example.upfit.ui.screens.diario.medidas.MedidaDetalheScreen
import com.example.upfit.ui.screens.diario.medidas.MedidasScreen
import com.example.upfit.ui.screens.diario.remedios.MedicacaoScreen
import com.example.upfit.ui.screens.home.DiarioScreen
import com.example.upfit.ui.screens.home.HomeScreen
import com.example.upfit.ui.screens.home.HomeTab
import com.example.upfit.ui.screens.home.MetasScreen
import com.example.upfit.ui.screens.nutricao.NutricaoScreen
import com.example.upfit.ui.screens.nutricao.NutricaoViewModel
import com.example.upfit.ui.screens.onboarding.OnboardingContaCriadaScreen
import com.example.upfit.ui.screens.onboarding.OnboardingCriarContaScreen
import com.example.upfit.ui.screens.onboarding.OnboardingMetaSemanalScreen
import com.example.upfit.ui.screens.onboarding.OnboardingObjetivosScreen
import com.example.upfit.ui.screens.onboarding.OnboardingPerfilScreen
import com.example.upfit.ui.screens.onboarding.OnboardingViewModel
import com.example.upfit.ui.screens.perfil.PerfilScreen
import com.example.upfit.ui.screens.welcome.WelcomeScreen
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.launch
import java.net.URLDecoder
import java.net.URLEncoder

@Composable
fun AppNavHost(
    navController: NavHostController = rememberNavController()
) {
    val sessionStatus by SupabaseClient.client.auth.sessionStatus.collectAsState()
    val scope = rememberCoroutineScope()
    val onboardingViewModel: OnboardingViewModel = viewModel()
    val diarioViewModel: DiarioViewModel = viewModel()

    var initialRoute by remember { mutableStateOf<String?>(null) }

    // 1. Decide a rota inicial apenas quando o Supabase termina de ler a sessão salva
    LaunchedEffect(sessionStatus) {
        when (sessionStatus) {
            is SessionStatus.Initializing -> Unit
            is SessionStatus.NotAuthenticated -> {
                if (initialRoute == null) {
                    initialRoute = Routes.Welcome.route
                }
            }
            is SessionStatus.Authenticated -> {
                val perfil = SupabaseRepository.obterPerfil()
                val perfilCompleto = perfil.idade != null || perfil.pesoAtualKg != null

                if (initialRoute == null) {
                    // Abertura do app já logado (Auto-Login)
                    if (perfilCompleto) {
                        initialRoute = Routes.Home.route
                    } else {
                        onboardingViewModel.email = SupabaseRepository.obterEmailUsuario()
                        initialRoute = Routes.OnboardingPerfil.route
                    }
                } else {
                    // Acabou de logar (via Google ou Email) com o app já aberto
                    val rotaAtual = navController.currentBackStackEntry?.destination?.route
                    val estaNoFluxoDeAuth = rotaAtual in listOf(
                        Routes.Welcome.route,
                        Routes.Login.route,
                        Routes.Cadastro.route
                    )

                    if (estaNoFluxoDeAuth) {
                        if (perfilCompleto) {
                            navController.navigate(Routes.Home.route) {
                                popUpTo(0) { inclusive = true }
                            }
                        } else {
                            onboardingViewModel.email = SupabaseRepository.obterEmailUsuario()
                            navController.navigate(Routes.OnboardingPerfil.route) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    }
                }
            }
            else -> {
                if (initialRoute == null) initialRoute = Routes.Welcome.route
            }
        }
    }

    // Enquanto o Supabase verifica o token local, mostra loading para não piscar a WelcomeScreen
    val startDest = initialRoute
    if (startDest == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(Routes.Home.route) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun onTabSelected(tab: HomeTab) {
        val route = when (tab) {
            HomeTab.PAINEL -> Routes.Home.route
            HomeTab.METAS -> Routes.Metas.route
            HomeTab.DESAFIOS -> Routes.Desafios.route
            HomeTab.DIARIO -> Routes.Diario.route
            HomeTab.PERFIL -> Routes.Perfil.route
        }
        navigateToTab(route)
    }

    NavHost(
        navController = navController,
        startDestination = startDest
    ) {
        composable(Routes.Welcome.route) {
            WelcomeScreen(
                onRegisterClick = { navController.navigate(Routes.Cadastro.route) },
                onLoginClick = { navController.navigate(Routes.Login.route) }
            )
        }

        composable(Routes.Login.route) {
            LoginScreen(
                onBackClick = { navController.popBackStack() },
                onLoginClick = { email, senha, _ ->
                    if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) return@LoginScreen
                    scope.launch {
                        AuthRepository.login(email, senha)
                    }
                },
                onForgotPasswordClick = { navController.navigate(Routes.ForgotPassword.route) },
                onGoogleLoginClick = { scope.launch { AuthRepository.loginComGoogle(navController.context) } },
                onNavigateToCadastro = {
                    navController.navigate(Routes.Cadastro.route) {
                        popUpTo(Routes.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.Cadastro.route) {
            CadastroScreen(
                onBackClick = { navController.popBackStack() },
                onNextClick = { email, senha ->
                    onboardingViewModel.email = email
                    onboardingViewModel.senha = senha
                    navController.navigate(Routes.OnboardingPerfil.route)
                },
                onGoogleClick = { scope.launch { AuthRepository.loginComGoogle(navController.context) } }
            )
        }

        composable(Routes.ForgotPassword.route) {
            ForgotPasswordScreen(onBackClick = { navController.popBackStack() }, onSendClick = { _ -> })
        }

        composable(Routes.OnboardingPerfil.route) {
            OnboardingPerfilScreen(
                viewModel = onboardingViewModel,
                onBackClick = {
                    if (navController.previousBackStackEntry != null) navController.popBackStack()
                },
                onNextClick = { navController.navigate(Routes.OnboardingObjetivos.route) }
            )
        }

        composable(Routes.OnboardingObjetivos.route) {
            OnboardingObjetivosScreen(
                viewModel = onboardingViewModel,
                onBackClick = { navController.popBackStack() },
                onNextClick = { navController.navigate(Routes.OnboardingMetaSemanal.route) }
            )
        }

        composable(Routes.OnboardingMetaSemanal.route) {
            OnboardingMetaSemanalScreen(
                viewModel = onboardingViewModel,
                onBackClick = { navController.popBackStack() },
                onNextClick = {
                    // Se já está logado via Google, pula a criação de e-mail/senha
                    if (SupabaseRepository.isUsuarioLogado()) {
                        navController.navigate(Routes.OnboardingContaCriada.route)
                    } else {
                        navController.navigate(Routes.OnboardingCriarConta.route)
                    }
                }
            )
        }

        composable(Routes.OnboardingCriarConta.route) {
            OnboardingCriarContaScreen(
                viewModel = onboardingViewModel,
                onBackClick = { navController.popBackStack() },
                onNextClick = {
                    val emailDigitado = onboardingViewModel.email.trim()
                    val senhaDigitada = onboardingViewModel.senha.trim()

                    if (!android.util.Patterns.EMAIL_ADDRESS.matcher(emailDigitado).matches()) return@OnboardingCriarContaScreen
                    if (senhaDigitada.length < 6) return@OnboardingCriarContaScreen

                    scope.launch {
                        val sucesso = AuthRepository.cadastrar(email = emailDigitado, senha = senhaDigitada)
                        if (sucesso) {
                            navController.navigate(Routes.OnboardingContaCriada.route) {
                                popUpTo(Routes.OnboardingCriarConta.route) { inclusive = true }
                            }
                        }
                    }
                }
            )
        }

        composable(Routes.OnboardingContaCriada.route) {
            OnboardingContaCriadaScreen(
                viewModel = onboardingViewModel,
                onIniciarClick = {
                    scope.launch {
                        val uid = SupabaseClient.client.auth.currentUserOrNull()?.id ?: return@launch
                        val novoPerfil = PerfilUsuarioDto(
                            id = uid,
                            nome = onboardingViewModel.nome.trim().ifBlank { "Usuário" },
                            idade = onboardingViewModel.idade.toIntOrNull(),
                            alturaCm = onboardingViewModel.altura.toFloatOrNull(),
                            pesoAtualKg = onboardingViewModel.peso.toFloatOrNull(),
                            pesoAlvoKg = onboardingViewModel.pesoAlvo.toFloatOrNull(),
                            sexo = onboardingViewModel.sexo?.name
                        )

                        SupabaseRepository.atualizarPerfil(novoPerfil)

                        if (novoPerfil.pesoAtualKg != null) {
                            SupabaseRepository.salvarMedida(
                                nome = "Peso",
                                valor = novoPerfil.pesoAtualKg,
                                unidade = "kg",
                                grupo = "Geral"
                            )
                        }

                        navController.navigate(Routes.Home.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                }
            )
        }

        composable(Routes.Home.route) {
            HomeScreen(
                onAvatarClick = { onTabSelected(HomeTab.PERFIL) },
                onCaloriasClick = { navigateToTab(Routes.Metas.route) },
                onPesoClick = { navController.navigate(Routes.Medidas.route) },
                onSearchFoodClick = { navController.navigate(Routes.BuscaAlimento.route) },
                onTabSelected = ::onTabSelected
            )
        }

        composable(Routes.Doencas.route) { DoencasScreen(onBackClick = { navController.popBackStack() }) }

        composable(Routes.Metas.route) {
            MetasScreen(
                onTabSelected = ::onTabSelected,
                onSearchFoodClick = { navController.navigate(Routes.BuscaAlimento.route) },
                onAdicionarAlimento = { refeicao ->
                    val encoded = URLEncoder.encode(refeicao, "UTF-8")
                    navController.navigate("${Routes.BuscaAlimento.route}?refeicao=$encoded&editar=false")
                },
                onEditarRefeicao = { refeicao ->
                    val encoded = URLEncoder.encode(refeicao, "UTF-8")
                    navController.navigate("${Routes.BuscaAlimento.route}?refeicao=$encoded&editar=true")
                },
                onLimparRefeicao = { _ -> },
                onNutricaoClick = { navController.navigate(Routes.Nutricao.route) }
            )
        }

        composable(Routes.Desafios.route) { DesafiosScreen(vm = diarioViewModel, onBackClick = { navController.popBackStack() }) }
        composable(Routes.Alarmes.route) { AlarmesScreen(onBackClick = { navController.popBackStack() }) }

        composable(Routes.Medicacao.route) {
            MedicacaoScreen(
                onBackClick = { navController.popBackStack() },
                onNovo = { navController.navigate(Routes.MedicacaoForm.route) },
                onEditar = { id -> navController.navigate("${Routes.MedicacaoForm.route}?id=$id") }
            )
        }

        composable(Routes.Nutricao.route) {
            val nutricaoViewModel: NutricaoViewModel = viewModel()
            val uiState by nutricaoViewModel.uiState.collectAsState()
            NutricaoScreen(
                uiState = uiState,
                onBackClick = { navController.popBackStack() },
                onMetaChange = { novaMeta -> nutricaoViewModel.atualizarMetaCalorias(novaMeta) }
            )
        }

        composable(
            route = "${Routes.MedicacaoForm.route}?id={id}",
            arguments = listOf(navArgument("id") { type = NavType.StringType; nullable = true; defaultValue = null })
        ) { backStackEntry ->
            MedicacaoFormScreen(medicamentoId = backStackEntry.arguments?.getString("id"), onBackClick = { navController.popBackStack() })
        }

        composable(Routes.Sono.route) { SonoScreen(onBackClick = { navController.popBackStack() }) }
        composable(Routes.Exercicios.route) { ExerciciosScreen(onBackClick = { navController.popBackStack() }) }
        composable(Routes.MissoesConcluidas.route) { MissoesConcluidasScreen(onBackClick = { navController.popBackStack() }) }
        composable(Routes.Conquistas.route) { ConquistasScreen(onBackClick = { navController.popBackStack() }) }

        composable(Routes.Medidas.route) {
            MedidasScreen(
                onBackClick = { navController.popBackStack() },
                onMedidaClick = { medida -> navController.navigate("${Routes.MedidaDetalhe.route}/${medida.id}") }
            )
        }

        composable(
            route = "${Routes.MedidaDetalhe.route}/{medidaId}",
            arguments = listOf(navArgument("medidaId") { type = NavType.StringType })
        ) { backStackEntry ->
            val medidaId = backStackEntry.arguments?.getString("medidaId") ?: ""
            MedidaDetalheScreen(medidaId = medidaId, valorMeta = if (medidaId == "peso") 82.6f else null, onBackClick = { navController.popBackStack() })
        }

        composable(
            route = "${Routes.BuscaAlimento.route}?refeicao={refeicao}&editar={editar}",
            arguments = listOf(
                navArgument("refeicao") { type = NavType.StringType; nullable = true; defaultValue = null },
                navArgument("editar") { type = NavType.BoolType; defaultValue = false }
            )
        ) { backStackEntry ->
            val refeicao = backStackEntry.arguments?.getString("refeicao")?.let { URLDecoder.decode(it, "UTF-8") }
            val editar = backStackEntry.arguments?.getBoolean("editar") ?: false
            BuscaAlimentoScreen(
                refeicao = refeicao,
                modoEdicao = editar,
                onBackClick = { navController.popBackStack() },
                onAlimentoSalvo = { navController.popBackStack() }
            )
        }

        composable(Routes.Diario.route) {
            DiarioScreen(
                onTabSelected = ::onTabSelected,
                onDoencasClick = { navController.navigate(Routes.Doencas.route) },
                onAtalhoClick = { atalho ->
                    val rota = when (atalho) {
                        "Medidas" -> Routes.Medidas.route
                        "Alarme" -> Routes.Alarmes.route
                        "Medicação" -> Routes.Medicacao.route
                        "Sono" -> Routes.Sono.route
                        "Exercício" -> Routes.Exercicios.route
                        "Missões" -> Routes.MissoesConcluidas.route
                        "Conquistas" -> Routes.Conquistas.route
                        else -> null
                    }
                    if (rota != null) navController.navigate(rota)
                }
            )
        }

        composable(Routes.Perfil.route) {
            PerfilScreen(
                onTabSelected = ::onTabSelected,
                onSairClick = {
                    navController.navigate(Routes.Welcome.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}