package com.hazards.xunan.ui

import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.hazards.xunan.BuildConfig
import com.hazards.xunan.XunanApplication
import com.hazards.xunan.data.auth.AuthRepository
import com.hazards.xunan.ui.components.DonutChart
import com.hazards.xunan.ui.components.FeatureTile
import com.hazards.xunan.ui.components.RankingRow
import com.hazards.xunan.ui.components.SectionTitle
import com.hazards.xunan.ui.components.StatCard
import com.hazards.xunan.ui.components.XunanTextField
import com.hazards.xunan.ui.components.homeSharedBounds
import com.hazards.xunan.ui.home.HomeUiState
import com.hazards.xunan.ui.home.HomeViewModel
import com.hazards.xunan.ui.hazard.HazardDetailScreen
import com.hazards.xunan.ui.hazard.HazardListScreen
import com.hazards.xunan.ui.hazard.HazardReportScreen
import com.hazards.xunan.ui.inspection.ChecklistScreen
import com.hazards.xunan.ui.inspection.InspectionResultScreen
import com.hazards.xunan.ui.inspection.RoomListScreen
import com.hazards.xunan.ui.login.LoginViewModel
import kotlinx.coroutines.launch
import java.time.LocalDate

private object Routes {
    const val LOGIN = "login"
    const val MAIN = "main"
    const val SCAN = "scan"
    const val CHECKLIST = "checklist/{roomId}"
    const val HAZARDS = "hazards"
    const val HAZARD_NEW = "hazard_new"
    const val HAZARD_DETAIL = "hazard_detail/{id}"
    const val RESULT = "result/{recordNo}/{score}"
    const val DASHBOARD = "dashboard"
    const val WEEKLY = "weekly"

    fun checklist(roomId: String) = "checklist/$roomId"
    fun hazardDetail(id: String) = "hazard_detail/$id"
    fun result(recordNo: String, score: Double?) = "result/$recordNo/${score ?: "none"}"
}

private data class Feature(val label: String, val route: String, val icon: ImageVector)

private val features = listOf(
    Feature("扫码登记", Routes.SCAN, Icons.Filled.Search),
    Feature("隐患上报", Routes.HAZARD_NEW, Icons.Filled.Add),
    Feature("隐患列表", Routes.HAZARDS, Icons.Filled.Notifications),
    Feature("数据看板", Routes.DASHBOARD, Icons.Filled.Build),
    Feature("周报", Routes.WEEKLY, Icons.Filled.DateRange),
)

private fun titleOf(route: String?): String = when {
    route == Routes.LOGIN -> "登录"
    route == Routes.MAIN -> "巡安工作台"
    route == Routes.SCAN -> "扫码登记"
    route?.startsWith("checklist/") == true -> "检查表"
    route == Routes.HAZARD_NEW -> "隐患上报"
    route == Routes.HAZARDS -> "隐患列表"
    route?.startsWith("hazard_detail/") == true -> "隐患详情"
    route?.startsWith("result/") == true -> "提交结果"
    route == Routes.DASHBOARD -> "数据看板"
    route == Routes.WEEKLY -> "安全周报"
    else -> "巡安"
}

private val navEnter: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
    fadeIn(tween(220)) + slideInHorizontally(tween(220)) { it / 12 }
}
private val navExit: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
    fadeOut(tween(220)) + slideOutHorizontally(tween(220)) { -it / 12 }
}
private val navPopEnter: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
    fadeIn(tween(220)) + slideInHorizontally(tween(220)) { -it / 12 }
}
private val navPopExit: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
    fadeOut(tween(220)) + slideOutHorizontally(tween(220)) { it / 12 }
}

private fun NavGraphBuilder.animatedComposable(
    route: String,
    content: @Composable AnimatedContentScope.(NavBackStackEntry) -> Unit,
) {
    composable(
        route = route,
        enterTransition = navEnter,
        exitTransition = navExit,
        popEnterTransition = navPopEnter,
        popExitTransition = navPopExit,
        content = content,
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
@Composable
fun XunanApp() {
    val container = (LocalContext.current.applicationContext as XunanApplication).container
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val session by container.authRepository.session.collectAsState()
    val startDestination = if (BuildConfig.DEMO_MODE || session != null) Routes.MAIN else Routes.LOGIN
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val notify: (String) -> Unit = { message -> scope.launch { snackbarHostState.showSnackbar(message) } }

    LaunchedEffect(session) {
        val route = navController.currentDestination?.route
        if (!BuildConfig.DEMO_MODE && session == null && route != null && route != Routes.LOGIN) {
            navController.navigate(Routes.LOGIN) {
                popUpTo(navController.graph.id) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(titleOf(currentRoute)) },
                navigationIcon = {
                    if (currentRoute != Routes.MAIN && currentRoute != startDestination) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                        }
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        SharedTransitionLayout(modifier = Modifier.padding(padding)) {
        NavHost(
            navController = navController,
            startDestination = startDestination,
        ) {
            animatedComposable(Routes.LOGIN) {
                LoginScreen(
                    repository = container.authRepository,
                    onEnter = {
                        navController.navigate(Routes.MAIN) {
                            popUpTo(Routes.LOGIN) { inclusive = true }
                        }
                    },
                )
            }
            animatedComposable(Routes.MAIN) {
                val viewModel: HomeViewModel = viewModel { HomeViewModel(container.repository, container.syncQueue) }
                val state by viewModel.state.collectAsState()
                MainScreen(
                    state = state,
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedVisibilityScope = this@animatedComposable,
                    onNavigate = { route -> navController.navigate(route) },
                    onLogout = container.authRepository::logout,
                )
            }
            animatedComposable(Routes.SCAN) {
                RoomListScreen(
                    repository = container.repository,
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedVisibilityScope = this@animatedComposable,
                    homeSharedKey = "home_feature_${Routes.SCAN}",
                    onRoom = { roomId -> navController.navigate(Routes.checklist(roomId)) },
                )
            }
            animatedComposable(Routes.CHECKLIST) { entry ->
                val roomId = entry.arguments?.getString("roomId").orEmpty()
                ChecklistScreen(
                    repository = container.repository,
                    uploader = container.imageUploader,
                    userId = session?.user?.id.orEmpty(),
                    roomId = roomId,
                    onSubmitted = { result ->
                        navController.navigate(Routes.result(result.recordNo, result.score)) {
                            popUpTo(Routes.CHECKLIST) { inclusive = true }
                        }
                    },
                )
            }
            animatedComposable(Routes.HAZARDS) {
                HazardListScreen(
                    repository = container.repository,
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedVisibilityScope = this@animatedComposable,
                    homeSharedKey = "home_feature_${Routes.HAZARDS}",
                    onHazard = { id -> navController.navigate(Routes.hazardDetail(id)) },
                )
            }
            animatedComposable(Routes.HAZARD_NEW) {
                HazardReportScreen(
                    repository = container.repository,
                    uploader = container.imageUploader,
                    userId = session?.user?.id.orEmpty(),
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedVisibilityScope = this@animatedComposable,
                    homeSharedKey = "home_feature_${Routes.HAZARD_NEW}",
                    onCreated = { hazard -> navController.navigate(Routes.hazardDetail(hazard.id)) },
                )
            }
            animatedComposable(Routes.HAZARD_DETAIL) { entry ->
                HazardDetailScreen(
                    repository = container.repository,
                    userId = session?.user?.id.orEmpty(),
                    hazardId = entry.arguments?.getString("id").orEmpty(),
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedVisibilityScope = this@animatedComposable,
                )
            }
            animatedComposable(Routes.RESULT) { entry ->
                InspectionResultScreen(
                    recordNo = entry.arguments?.getString("recordNo").orEmpty(),
                    score = entry.arguments?.getString("score")?.toDoubleOrNull(),
                    onHome = { navController.navigate(Routes.MAIN) { popUpTo(Routes.MAIN) } },
                    onHazards = { navController.navigate(Routes.HAZARDS) },
                )
            }
            animatedComposable(Routes.DASHBOARD) {
                val viewModel: HomeViewModel = viewModel { HomeViewModel(container.repository, container.syncQueue) }
                val state by viewModel.state.collectAsState()
                DashboardScreen(
                    state,
                    this@SharedTransitionLayout,
                    this@animatedComposable,
                    "home_feature_${Routes.DASHBOARD}",
                    viewModel::load,
                )
            }
            animatedComposable(Routes.WEEKLY) {
                val viewModel: HomeViewModel = viewModel { HomeViewModel(container.repository, container.syncQueue) }
                val state by viewModel.state.collectAsState()
                WeeklyScreen(
                    state,
                    this@SharedTransitionLayout,
                    this@animatedComposable,
                    "home_feature_${Routes.WEEKLY}",
                    notify,
                )
            }
        }
        }
    }
}

@Composable
private fun LoginScreen(repository: AuthRepository, onEnter: () -> Unit) {
    val viewModel: LoginViewModel = viewModel { LoginViewModel(repository) }
    val state by viewModel.state.collectAsState()
    var name by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(state.loggedIn) {
        if (state.loggedIn) onEnter()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("登录巡安", style = MaterialTheme.typography.headlineSmall)
        XunanTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("账号") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth(),
        )
        XunanTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("密码") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
            modifier = Modifier.fillMaxWidth(),
        )
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(
            onClick = { viewModel.login(name.trim(), password) },
            enabled = !state.loading && name.isNotBlank() && password.isNotBlank(),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(if (state.loading) "登录中…" else "登录")
        }
    }
}

@Composable
private fun ReminderCard(
    label: String,
    value: String,
    onClick: () -> Unit,
    alert: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Row(
            modifier = Modifier.padding(14.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge,
                    color = if (alert) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                )
            }
            if (alert) {
                Box(
                    Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.error),
                )
            }
        }
    }
}

@Composable
private fun MainScreen(
    state: HomeUiState,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedContentScope,
    onNavigate: (String) -> Unit,
    onLogout: () -> Unit,
) {
    val overview = state.overview
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.padding(18.dp).fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Filled.Home,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(32.dp),
                )
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = "巡安工作台",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    Text(
                        text = LocalDate.now().toString(),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
            }
        }

        SectionTitle("待办提醒")
        if (state.loading && overview == null) {
            CircularProgressIndicator()
        }
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ReminderCard(
                label = "今日待巡检",
                value = "${state.rooms.size} 间实训室",
                onClick = { onNavigate(Routes.SCAN) },
                modifier = Modifier.weight(1f),
            )
            ReminderCard(
                label = "今日待整改",
                value = "${overview?.pendingCount ?: "—"} 项",
                onClick = { onNavigate(Routes.HAZARDS) },
                modifier = Modifier.weight(1f),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ReminderCard(
                label = "逾期红点",
                value = "${overview?.overdueCount ?: "—"} 项",
                onClick = { onNavigate(Routes.DASHBOARD) },
                alert = (overview?.overdueCount ?: 0) > 0,
                modifier = Modifier.weight(1f),
            )
        }

        SectionTitle("功能项")
        features.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { item ->
                    FeatureTile(
                        icon = item.icon,
                        label = item.label,
                        sharedTransitionScope = sharedTransitionScope,
                        animatedVisibilityScope = animatedVisibilityScope,
                        sharedKey = "home_feature_${item.route}",
                        onClick = { onNavigate(item.route) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        if (!BuildConfig.DEMO_MODE) {
            TextButton(onClick = onLogout, modifier = Modifier.fillMaxWidth()) {
                Text("退出登录")
            }
        }
    }
}

@Composable
private fun DashboardScreen(
    state: HomeUiState,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedContentScope,
    homeSharedKey: String,
    refresh: () -> Unit,
) {
    val overview = state.overview
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (BuildConfig.DEMO_MODE) {
            Text("演示数据模式", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.tertiary)
        }
        if (state.loading && overview == null) CircularProgressIndicator()
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        SectionTitle("核心指标")
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard(
                label = "待整改",
                value = "${overview?.pendingCount ?: "—"}",
                unit = "项",
                tint = MaterialTheme.colorScheme.tertiary,
                modifier = homeSharedBounds(
                    sharedTransitionScope,
                    animatedVisibilityScope,
                    homeSharedKey,
                    Modifier.weight(1f),
                ),
            )
            StatCard(
                label = "逾期",
                value = "${overview?.overdueCount ?: "—"}",
                unit = "项",
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.weight(1f),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard(
                label = "已闭环",
                value = "${overview?.closedCount ?: "—"}",
                unit = "项",
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.weight(1f),
            )
            StatCard(
                label = "整改率",
                value = "${((overview?.closureRate ?: 0.0) * 100).toInt()}%",
                modifier = Modifier.weight(1f),
            )
        }

        SectionTitle("整改概览")
        Card(
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.padding(16.dp).fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DonutChart(
                    rate = overview?.closureRate ?: 0.0,
                    centerLabel = "${((overview?.closureRate ?: 0.0) * 100).toInt()}%",
                )
                Spacer(Modifier.width(20.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    LegendItem("待整改", MaterialTheme.colorScheme.tertiary, "${overview?.pendingCount ?: "—"}")
                    LegendItem("逾期", MaterialTheme.colorScheme.error, "${overview?.overdueCount ?: "—"}")
                    LegendItem("已闭环", MaterialTheme.colorScheme.secondary, "${overview?.closedCount ?: "—"}")
                    Text(
                        text = "待同步 ${state.pendingCount} 条",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        SectionTitle("实训室隐患排行")
        Card(
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                val ranking = overview?.roomRanking.orEmpty()
                if (ranking.isEmpty()) {
                    Text("暂无排行数据", style = MaterialTheme.typography.bodyMedium)
                } else {
                    val max = ranking.maxOf { it.hazardCount }
                    ranking.forEachIndexed { index, item ->
                        RankingRow(index + 1, item.name, item.hazardCount, max)
                    }
                }
            }
        }

        SectionTitle("逾期提醒")
        Card(
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(
                containerColor = if ((overview?.overdueCount ?: 0) > 0)
                    MaterialTheme.colorScheme.errorContainer
                else MaterialTheme.colorScheme.surfaceVariant,
            ),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = if ((overview?.overdueCount ?: 0) > 0)
                    "有 ${overview?.overdueCount} 项隐患已逾期，请尽快处理"
                else "暂无逾期隐患",
                style = MaterialTheme.typography.bodyMedium,
                color = if ((overview?.overdueCount ?: 0) > 0)
                    MaterialTheme.colorScheme.onErrorContainer
                else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(16.dp),
            )
        }

        OutlinedButton(onClick = refresh, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Filled.Refresh, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("刷新")
        }
    }
}

@Composable
private fun LegendItem(label: String, color: androidx.compose.ui.graphics.Color, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(12.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(8.dp))
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
private fun WeeklyScreen(
    state: HomeUiState,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedContentScope,
    homeSharedKey: String,
    onMessage: (String) -> Unit,
) {
    val overview = state.overview
    val start = LocalDate.now().minusDays(6).toString()
    val end = LocalDate.now().toString()
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
            modifier = homeSharedBounds(
                sharedTransitionScope,
                animatedVisibilityScope,
                homeSharedKey,
                Modifier.fillMaxWidth(),
            ),
        ) {
            Column(Modifier.padding(18.dp)) {
                Text(
                    text = "本周安全周报",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
                Text(
                    text = "$start 至 $end",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
            }
        }

        if (state.loading && overview == null) CircularProgressIndicator()
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard(
                label = "隐患总数",
                value = "${overview?.totalCount ?: "—"}",
                unit = "项",
                modifier = Modifier.weight(1f),
            )
            StatCard(
                label = "已闭环",
                value = "${overview?.closedCount ?: "—"}",
                unit = "项",
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.weight(1f),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard(
                label = "闭环率",
                value = "${((overview?.closureRate ?: 0.0) * 100).toInt()}%",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f),
            )
            StatCard(
                label = "逾期",
                value = "${overview?.overdueCount ?: "—"}",
                unit = "项",
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.weight(1f),
            )
        }

        SectionTitle("新增 / 闭环趋势")
        Card(
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                val trend = overview?.trend.orEmpty()
                if (trend.isEmpty()) {
                    Text("暂无趋势数据", style = MaterialTheme.typography.bodyMedium)
                } else {
                    val max = trend.maxOf { it.created + it.closed }.coerceAtLeast(1)
                    trend.forEach { item ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = item.day.takeLast(5),
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.width(46.dp),
                            )
                            Box(
                                Modifier
                                    .weight(1f)
                                    .height(12.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(MaterialTheme.colorScheme.surface),
                            ) {
                                Row(Modifier.fillMaxSize()) {
                                    Box(
                                        Modifier
                                            .weight((item.created.toFloat() / max).coerceAtLeast(0.01f))
                                            .fillMaxHeight()
                                            .background(MaterialTheme.colorScheme.tertiary),
                                    )
                                    Box(
                                        Modifier
                                            .weight((item.closed.toFloat() / max).coerceAtLeast(0.01f))
                                            .fillMaxHeight()
                                            .background(MaterialTheme.colorScheme.primary),
                                    )
                                }
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "${item.created}/${item.closed}",
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }
                    }
                    Text(
                        text = "左：新增　右：闭环",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        SectionTitle("隐患排行")
        Card(
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                val ranking = overview?.roomRanking.orEmpty()
                if (ranking.isEmpty()) {
                    Text("暂无排行数据", style = MaterialTheme.typography.bodyMedium)
                } else {
                    val max = ranking.maxOf { it.hazardCount }
                    ranking.forEachIndexed { index, item ->
                        RankingRow(index + 1, item.name, item.hazardCount, max)
                    }
                }
            }
        }

        Button(
            onClick = { onMessage("分享图生成功能待接入") },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("生成分享图")
        }
    }
}
