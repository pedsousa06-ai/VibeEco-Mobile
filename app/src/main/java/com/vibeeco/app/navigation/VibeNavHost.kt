package com.vibeeco.app.navigation

import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.composables.icons.lucide.BookOpen
import com.composables.icons.lucide.House
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Target
import com.composables.icons.lucide.Trophy
import com.composables.icons.lucide.User
import com.composables.icons.lucide.Users
import com.vibeeco.app.data.AppViewModel
import com.vibeeco.app.data.Challenge
import com.vibeeco.app.data.DesafiosViewModel
import com.vibeeco.app.data.LoginResult
import com.vibeeco.app.data.MissoesViewModel
import com.vibeeco.app.data.Session
import com.vibeeco.app.ui.auth.*
import com.vibeeco.app.ui.challenges.DesafioDetalheScreen
import com.vibeeco.app.ui.challenges.DesafiosScreen
import com.vibeeco.app.ui.community.FeedScreen
import com.vibeeco.app.ui.community.PostDetalheScreen
import com.vibeeco.app.ui.components.ConfirmarAbandonoDialog
import com.vibeeco.app.ui.home.HomeRoute
import com.vibeeco.app.ui.learn.ArticleDetailScreen
import com.vibeeco.app.ui.learn.ConteudoViewModel
import com.vibeeco.app.ui.learn.LearnScreen
import com.vibeeco.app.ui.missions.MissaoDetalheScreen
import com.vibeeco.app.ui.missions.MissoesScreen
import com.vibeeco.app.ui.profile.ConfiguracoesScreen
import com.vibeeco.app.ui.profile.carregarMissoesDoPerfil
import com.vibeeco.app.ui.profile.carregarPerfilDaApi
import com.vibeeco.app.ui.profile.carregarConfiguracoes
import com.vibeeco.app.ui.profile.carregarHistorico
import com.vibeeco.app.ui.profile.carregarNotificacoes
import com.vibeeco.app.ui.profile.salvarConfiguracoesAoMudar
import com.vibeeco.app.ui.profile.HistoricoScreen
import com.vibeeco.app.ui.profile.NotificacoesScreen
import com.vibeeco.app.ui.profile.PerfilDados
import com.vibeeco.app.ui.profile.PerfilStore
import com.vibeeco.app.ui.profile.ProfileScreen
import com.vibeeco.app.ui.profile.TipoAtividade
import com.vibeeco.app.ui.ranking.RankingScreen
import com.vibeeco.app.ui.recompensas.Recompensa
import com.vibeeco.app.ui.recompensas.RecompensasScreen
import com.vibeeco.app.ui.recompensas.Resgate
import com.vibeeco.app.ui.recompensas.ResultadoResgate
import com.vibeeco.app.ui.recompensas.TemaRecompensa
import kotlinx.coroutines.delay

object Routes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val LOGIN = "login"
    const val FORGOT = "forgot"
    const val VERIFY = "verify/{email}"
    const val RESET = "reset"
    const val FIRST_ACCESS = "first_access"
    const val CHANGE_PASSWORD = "change_password"
    const val HOME = "home"
    const val CHALLENGES = "challenges"
    const val DESAFIO = "desafio/{id}"
    const val RANKING = "ranking"
    const val RECOMPENSAS = "recompensas"
    const val LEARN = "learn"
    const val ARTICLE = "article/{id}"
    const val PROFILE = "profile"
    const val COMMUNITY = "community"
    const val POST_DETALHE = "post/{id}"
    const val CONFIGURACOES = "configuracoes"
    const val HISTORICO = "historico"
    const val NOTIFICACOES = "notificacoes"
    const val MISSOES = "missoes"
    const val MISSAO_DETALHE = "missao/{id}"

    fun verify(email: String) = "verify/${Uri.encode(email)}"
    fun article(id: String) = "article/$id"
    fun desafio(id: String) = "desafio/$id"
    fun missao(id: String) = "missao/$id"
    fun post(id: String) = "post/${Uri.encode(id)}"
}

private data class Tab(
    val route: String,
    val label: String,
    val icon: ImageVector
)

private val tabs = listOf(
    Tab(Routes.HOME, "Início", Lucide.House),
    Tab(Routes.CHALLENGES, "Desafios", Lucide.Target),
    Tab(Routes.RANKING, "Ranking", Lucide.Trophy),
    Tab(Routes.COMMUNITY, "Feed", Lucide.Users),
    Tab(Routes.LEARN, "Aprender", Lucide.BookOpen),
    Tab(Routes.PROFILE, "Perfil", Lucide.User),
)

private val catalogoRecompensas = listOf(
    Recompensa("r1", "Muda de árvore nativa", "Físico", 120, 1, emoji = "🌱"),
    Recompensa("r2", "Ecobag VibeEco", "Físico", 300, 3, estoque = 5, emoji = "👜", tema = TemaRecompensa.Laranja),
    Recompensa("r3", "Curso de compostagem", "Digital", 500, 8, emoji = "📚", tema = TemaRecompensa.Azul),
    Recompensa("r4", "Garrafa reutilizável", "Físico", 250, 2, estoque = 0, emoji = "🥤", tema = TemaRecompensa.Terra),
)

private const val ALFABETO_CODIGO = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
private fun gerarCodigoResgate(): String = "VIBE-" + (1..6).map { ALFABETO_CODIGO.random() }.joinToString("")

private fun NavHostController.goToTab(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

private fun NavHostController.goToLogin() {
    navigate(Routes.LOGIN) {
        popUpTo(graph.findStartDestination().id) { inclusive = true }
    }
}

private fun NavHostController.irParaTipo(tipo: TipoAtividade) {
    when (tipo) {
        TipoAtividade.Missao -> goToTab(Routes.MISSOES)
        TipoAtividade.Desafio -> goToTab(Routes.CHALLENGES)
        TipoAtividade.Conteudo -> goToTab(Routes.LEARN)
        TipoAtividade.Conquista -> goToTab(Routes.PROFILE)
        TipoAtividade.Recompensa -> goToTab(Routes.RANKING)
    }
}

@Composable
fun VibeNavHost() {
    val vm: AppViewModel = viewModel()
    val desafiosVm: DesafiosViewModel = viewModel()
    val missoesVm: MissoesViewModel = viewModel()
    val conteudoVm: ConteudoViewModel = viewModel()

    val nav = rememberNavController()
    val context = LocalContext.current
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route

    var desafioParaAbandonar by remember { mutableStateOf<String?>(null) }

    fun toast(msg: String) { Toast.makeText(context, msg, Toast.LENGTH_SHORT).show() }

    // a API recusou o token (vencido/inválido): volta para o login
    if (Session.expirada) {
        LaunchedEffect(Unit) {
            vm.logout()
            Session.expirada = false
            toast("Sua sessão expirou. Entre novamente.")
            nav.goToLogin()
        }
    }

    val onToggleChallenge: (Challenge) -> Unit = { c ->
        if (vm.toggleChallenge(c)) { toast("+${c.points} pontos!") }
    }

    val colorScheme = MaterialTheme.colorScheme

    Scaffold(
        containerColor = colorScheme.background,
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            if (tabs.any { it.route == route }) {
                NavigationBar(containerColor = Color.White, tonalElevation = 0.dp, modifier = Modifier.navigationBarsPadding()) {
                    tabs.forEach { tab ->
                        val selecionado = route == tab.route
                        NavigationBarItem(
                            selected = selecionado,
                            onClick = { if (!selecionado) nav.goToTab(tab.route) },
                            icon = { Icon(tab.icon, tab.label, modifier = Modifier.size(22.dp)) },
                            label = { Text(tab.label, fontSize = 10.5.sp, fontWeight = if (selecionado) FontWeight.Bold else FontWeight.Normal) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color(0xFF0F6B34), selectedTextColor = Color(0xFF0F6B34),
                                indicatorColor = Color(0xFFDCFCE7), unselectedIconColor = Color(0xFF8A9A90), unselectedTextColor = Color(0xFF8A9A90)
                            ),
                        )
                    }
                }
            }
        },
    ) { inner ->
        NavHost(navController = nav, startDestination = Routes.SPLASH, modifier = Modifier.padding(inner)) {
            composable(Routes.SPLASH) {
                SplashScreen(onFinished = {
                    val u = vm.user
                    val dest = when {
                        !vm.onboardingSeen -> Routes.ONBOARDING
                        u != null && !u.mustChangePassword -> Routes.HOME
                        else -> Routes.LOGIN
                    }
                    nav.navigate(dest) { popUpTo(Routes.SPLASH) { inclusive = true } }
                })
            }
            composable(Routes.ONBOARDING) {
                OnboardingScreen(onFinish = {
                    vm.finishOnboarding()
                    nav.navigate(Routes.LOGIN) { popUpTo(Routes.ONBOARDING) { inclusive = true } }
                })
            }
            composable(Routes.LOGIN) {
                LoginScreen(
                    onLogin = { id, password, remember ->
                        when (val result = vm.login(id, password, remember)) {
                            LoginResult.Success -> { nav.navigate(Routes.HOME) { popUpTo(Routes.LOGIN) { inclusive = true } }; null }
                            LoginResult.FirstAccess -> { nav.navigate(Routes.FIRST_ACCESS); null }
                            is LoginResult.Error -> result.message
                        }
                    },
                    onForgotPassword = { nav.navigate(Routes.FORGOT) },
                    onFirstAccess = { nav.navigate(Routes.FIRST_ACCESS) },
                )
            }
            composable(Routes.FORGOT) {
                ForgotPasswordScreen(
                    onSendLink = { email -> vm.startRecovery(email) },
                    onContinueToCode = { email -> nav.navigate(Routes.verify(email)) },
                    onBackToLogin = { nav.popBackStack(Routes.LOGIN, false) },
                )
            }
            composable(Routes.VERIFY, arguments = listOf(navArgument("email") { type = NavType.StringType })) { backStackEntry ->
                VerifyCodeScreen(
                    email = backStackEntry.arguments?.getString("email").orEmpty(),
                    demoCode = vm.pendingCode,
                    onVerify = { _, code -> vm.verifyCode(code) },
                    onResend = { _ -> vm.resendCode() },
                    onVerified = { nav.navigate(Routes.RESET) { popUpTo(Routes.FORGOT) { inclusive = true } } },
                    onBack = { nav.popBackStack() },
                )
            }
            composable(Routes.RESET) {
                NewPasswordScreen(
                    mode = PasswordMode.Reset,
                    onSave = { _, new -> vm.resetPassword(new) },
                    onSaved = { toast("Senha redefinida!"); nav.goToLogin() },
                )
            }
            composable(Routes.FIRST_ACCESS) {
                FirstAccessScreen(
                    initialEmail = vm.user?.email.orEmpty(),
                    onVerifyUser = { id -> vm.verifyFirstAccessUser(id) },
                    onComplete = { id, current, new -> vm.completeFirstAccess(id, current, new) },
                    onSuccess = { toast("Senha criada!"); nav.navigate(Routes.HOME) { popUpTo(nav.graph.findStartDestination().id) { inclusive = true } } },
                    onBackToLogin = { nav.popBackStack(Routes.LOGIN, false) },
                )
            }
            composable(Routes.CHANGE_PASSWORD) {
                NewPasswordScreen(
                    mode = PasswordMode.Change,
                    onSave = { current, new -> vm.changePassword(current, new) },
                    onSaved = { toast("Senha alterada!"); nav.popBackStack() },
                    onBack = { nav.popBackStack() },
                )
            }
            composable(Routes.HOME) {
                HomeRoute(
                    userId = Session.userId, onToggleChallenge = onToggleChallenge,
                    onSeeAllChallenges = { nav.goToTab(Routes.CHALLENGES) },
                    onSeeAllMissions = { nav.navigate(Routes.MISSOES) },
                    onOpenMission = { id -> nav.navigate(Routes.missao(id)) },
                    onOpenProfile = { nav.goToTab(Routes.PROFILE) },
                    onOpenLearn = { nav.goToTab(Routes.LEARN) },
                    onOpenNotifications = { nav.navigate(Routes.NOTIFICACOES) }
                )
            }
            composable(Routes.CHALLENGES) {
                // atualiza a lista (participantes, prazo, situação) toda vez que a aba é aberta
                LaunchedEffect(Unit) { desafiosVm.carregar() }
                DesafiosScreen(
                    desafios = desafiosVm.desafios,
                    carregando = desafiosVm.carregando,
                    erro = desafiosVm.erro,
                    onTentarNovamente = { desafiosVm.carregar() },
                    onOpen = { nav.navigate(Routes.desafio(it.id)) },
                    onParticipar = { d ->
                        desafiosVm.participar(d.id) { msg ->
                            if (msg == null) nav.navigate(Routes.desafio(d.id)) else toast(msg)
                        }
                    },
                    onAbandonar = { desafioParaAbandonar = it.id },
                )
            }
            composable(Routes.DESAFIO, arguments = listOf(navArgument("id") { type = NavType.StringType })) { backStackEntry ->
                val id = backStackEntry.arguments?.getString("id").orEmpty()
                val desafio = desafiosVm.buscar(id)
                if (desafio != null) {
                    DesafioDetalheScreen(
                        desafio = desafio, onBack = { nav.popBackStack() },
                        onParticipar = { desafiosVm.participar(id) { msg -> if (msg != null) toast(msg) } },
                        onAbandonar = { desafioParaAbandonar = id },
                        onConcluir = {
                            desafiosVm.concluir(id) { moedas, aguardando, msg ->
                                toast(msg ?: when {
                                    aguardando -> "Você fez a sua parte! A recompensa sai quando a meta do grupo for batida."
                                    moedas > 0 -> "Desafio concluído! +$moedas MC"
                                    else -> "Desafio concluído!"
                                })
                            }
                        },
                        ocupado = desafiosVm.ocupado,
                    )
                } else {
                    Box(Modifier.fillMaxSize().statusBarsPadding().padding(24.dp), contentAlignment = Alignment.Center) {
                        Text(
                            if (desafiosVm.carregando) "Carregando…" else "Desafio não encontrado.",
                            color = Color(0xFF52665A),
                        )
                    }
                }
            }
            composable(Routes.MISSOES) {
                MissoesScreen(
                    cartoes = missoesVm.cartoes,
                    onVoltar = { nav.popBackStack() },
                    onAbrirMissao = { id -> nav.navigate(Routes.missao(id)) },
                    onParticipar = { id ->
                        missoesVm.participar(id) { erro ->
                            if (erro != null) toast(erro) else {
                                toast("Você entrou na missão!")
                                nav.navigate(Routes.missao(id))
                            }
                        }
                    },
                )
            }
            composable(Routes.MISSAO_DETALHE, arguments = listOf(navArgument("id") { type = NavType.StringType })) { backStackEntry ->
                val id = backStackEntry.arguments?.getString("id").orEmpty()
                val ui = missoesVm.buscar(id)
                if (ui != null) {
                    MissaoDetalheScreen(
                        ui = ui,
                        onVoltar = { nav.popBackStack() },
                        onParticipar = {
                            missoesVm.participar(id) { erro ->
                                if (erro != null) toast(erro) else toast("Você entrou na missão!")
                            }
                        },
                        onAvancar = { etapa ->
                            val idEtapa = etapa.idEtapa ?: 0
                            if (idEtapa <= 0) { toast("Etapa inválida. Atualize a lista de missões e tente de novo."); return@MissaoDetalheScreen true }
                            missoesVm.concluirEtapa(id, idEtapa) { missaoConcluida, erro ->
                                if (erro != null) {
                                    toast(erro)
                                } else if (missaoConcluida) {
                                    toast("Missão concluída! XP e moedas creditados.")
                                } else {
                                    toast("Etapa concluída com sucesso!")
                                }
                            }
                            true
                        },
                    )
                }
            }
            composable(Routes.RANKING) {
                // ✅ CORRIGIDO: Agora o RankingScreen gerencia o ViewModel internamente
                RankingScreen(
                    onAbrirRecompensas = { nav.navigate(Routes.RECOMPENSAS) }
                )
            }
            composable(Routes.RECOMPENSAS) {
                val resgates = remember { mutableStateListOf<Resgate>() }
                val gasto = resgates.sumOf { it.preco }
                LaunchedEffect(Unit) { if (!PerfilStore.daApi) try { carregarPerfilDaApi() } catch (e: Exception) { } }
                val xp = if (PerfilStore.daApi) PerfilDados.xpTotal else vm.progress.points
                val saldo = (xp - gasto).coerceAtLeast(0)
                val nivel = if (PerfilStore.daApi) (PerfilDados.nivelNumero ?: 1) else xp / 100 + 1
                RecompensasScreen(
                    saldo = saldo, totalResgatado = gasto, nivelUsuario = nivel, recompensas = catalogoRecompensas, resgates = resgates,
                    onVoltar = { if (!nav.popBackStack(Routes.RANKING, false)) { nav.goToTab(Routes.RANKING) } },
                    onResgatar = { id ->
                        val r = catalogoRecompensas.firstOrNull { it.id == id }
                        when {
                            r == null -> ResultadoResgate.Erro("Não encontrada.")
                            saldo < r.preco -> ResultadoResgate.Erro("Saldo insuficiente.")
                            else -> {
                                val novo = Resgate(id = "res-${System.currentTimeMillis()}", nome = r.titulo, tipo = r.tipo, dataIso = java.time.LocalDate.now().toString(), preco = r.preco, codigo = gerarCodigoResgate(), emoji = r.emoji, tema = r.tema)
                                resgates.add(0, novo)
                                ResultadoResgate.Ok(novo)
                            }
                        }
                    },
                )
            }
            composable(Routes.LEARN) {
                LaunchedEffect(Unit) { conteudoVm.carregar() }
                LearnScreen(articles = conteudoVm.artigos, readIds = conteudoVm.lidos, onOpen = { nav.navigate(Routes.article(it.id)) })
            }
            composable(Routes.ARTICLE, arguments = listOf(navArgument("id") { type = NavType.StringType })) { backStackEntry ->
                val id = backStackEntry.arguments?.getString("id")
                val article = conteudoVm.artigos.firstOrNull { it.id == id }
                LaunchedEffect(id) {
                    conteudoVm.iniciarLeitura()
                    if (id != null) conteudoVm.abrir(id)
                }
                if (article != null) {
                    ArticleDetailScreen(
                        article = article, isRead = article.id in conteudoVm.lidos, onBack = { nav.popBackStack() },
                        onMarkRead = { conteudoVm.concluir(article) { r -> toast(if (r.erro != null) r.erro else "Concluído!") } },
                    )
                }
            }
            composable(Routes.COMMUNITY) {
                LaunchedEffect(Unit) { if (!PerfilStore.daApi) try { carregarPerfilDaApi() } catch (e: Exception) { } }
                val xpFeed = if (PerfilStore.daApi) PerfilDados.xpTotal else vm.progress.points
                FeedScreen(usuarioNome = vm.user?.name ?: "Visitante", usuarioNivel = if (PerfilStore.daApi) PerfilStore.perfil.nivel else "Nível ${xpFeed / 100 + 1}", onAbrirPost = { id -> nav.navigate(Routes.post(id)) })
            }
            composable(Routes.POST_DETALHE, arguments = listOf(navArgument("id") { type = NavType.StringType })) { backStackEntry ->
                val id = backStackEntry.arguments?.getString("id").orEmpty()
                PostDetalheScreen(postId = id, onVoltar = { nav.popBackStack() })
            }
            composable(Routes.PROFILE) {
                val u = vm.user
                if (u != null) {
                    val nivel = "Nível ${PerfilDados.nivelNumero ?: (vm.progress.points / 100 + 1)}"
                    LaunchedEffect(u.name, u.email, nivel) { PerfilStore.sincronizar(u.name, u.email, nivel) }
                    LaunchedEffect(Unit) {
                        try { carregarPerfilDaApi() } catch (e: Exception) { toast("Não foi possível carregar o perfil.") }
                        try { carregarMissoesDoPerfil() } catch (e: Exception) { /* missões do perfil ficam vazias */ }
                    }
                    ProfileScreen(
                        onAbrirConfiguracoes = { nav.navigate(Routes.CONFIGURACOES) }, onAbrirHistorico = { nav.navigate(Routes.HISTORICO) },
                        onAbrirNotificacoes = { nav.navigate(Routes.NOTIFICACOES) }, onAbrirMissao = { _ -> nav.goToTab(Routes.MISSOES) },
                        onAlterarSenha = { nav.navigate(Routes.CHANGE_PASSWORD) }, onSair = { vm.logout(); nav.goToLogin() },
                    )
                }
            }
            composable(Routes.CONFIGURACOES) {
                LaunchedEffect(Unit) {
                    try { carregarConfiguracoes() } catch (e: Exception) { toast("Erro ao carregar.") }
                    salvarConfiguracoesAoMudar { toast("Erro ao salvar.") }
                }
                ConfiguracoesScreen(onVoltar = { nav.popBackStack() }, onAlterarSenha = { nav.navigate(Routes.CHANGE_PASSWORD) }, onAviso = { msg -> toast(msg) }, onSair = { vm.logout(); nav.goToLogin() })
            }
            composable(Routes.HISTORICO) {
                LaunchedEffect(Unit) { try { carregarHistorico() } catch (e: Exception) { toast("Erro ao carregar.") } }
                HistoricoScreen(onVoltar = { nav.popBackStack() }, onIrPara = { tipo -> nav.irParaTipo(tipo) })
            }
            composable(Routes.NOTIFICACOES) {
                LaunchedEffect(Unit) { try { carregarNotificacoes() } catch (e: Exception) { toast("Erro ao carregar.") } }
                NotificacoesScreen(onVoltar = { nav.popBackStack() }, onIrPara = { tipo -> nav.irParaTipo(tipo) })
            }
        }
    }

    desafioParaAbandonar?.let { id ->
        ConfirmarAbandonoDialog(
            onConfirmar = {
                desafiosVm.abandonar(id) { msg -> if (msg != null) toast(msg) }
                desafioParaAbandonar = null
            },
            onCancelar = { desafioParaAbandonar = null },
        )
    }
}