@file:OptIn(ExperimentalSharedTransitionApi::class)

package com.hazards.xunan.ui.hazard

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hazards.xunan.data.model.HazardDto
import com.hazards.xunan.data.remote.ImageUploader
import com.hazards.xunan.data.repository.XunanRepository
import com.hazards.xunan.ui.components.PhotoWall
import com.hazards.xunan.ui.components.PhotoWallPicker
import com.hazards.xunan.ui.components.SectionTitle
import com.hazards.xunan.ui.components.StatusTimeline
import com.hazards.xunan.ui.components.XunanTextField
import com.hazards.xunan.ui.components.homeSharedBounds
import com.hazards.xunan.ui.theme.StatusClosed
import com.hazards.xunan.ui.theme.StatusOverdue
import com.hazards.xunan.ui.theme.StatusPending
import java.time.LocalDate

@Composable
fun HazardListScreen(
    repository: XunanRepository,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    homeSharedKey: String,
    onHazard: (String) -> Unit,
) {
    val viewModel: HazardListViewModel = viewModel { HazardListViewModel(repository) }
    val state by viewModel.state.collectAsState()
    var filter by rememberSaveable { mutableStateOf("全部") }
    val filters = listOf("全部", "待整改", "整改中", "待验收", "已闭环")
    val shown = if (filter == "全部") state.hazards else state.hazards.filter { it.status == filter }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (state.loading) CircularProgressIndicator()
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Card(
            modifier = homeSharedBounds(
                sharedTransitionScope,
                animatedVisibilityScope,
                homeSharedKey,
                Modifier.fillMaxWidth(),
            ),
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        ) {
            LazyRow(
                modifier = Modifier.padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(filters) { value ->
                    FilterChip(selected = filter == value, onClick = { filter = value }, label = { Text(value) }, shape = MaterialTheme.shapes.small)
                }
            }
        }
        if (shown.isEmpty() && !state.loading) {
            Text("暂无隐患记录", style = MaterialTheme.typography.bodyMedium)
        }
        shown.forEach { hazard ->
            with(sharedTransitionScope) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .sharedBounds(
                            sharedContentState = rememberSharedContentState(key = "hazard_${hazard.id}"),
                            animatedVisibilityScope = animatedVisibilityScope,
                            enter = fadeIn(tween(220)),
                            exit = fadeOut(tween(220)),
                            resizeMode = SharedTransitionScope.ResizeMode.scaleToBounds(),
                        ),
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                ) {
                Column(
                    modifier = Modifier.padding(14.dp).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(hazard.hazardNo, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        StatusBadge(hazard.status, hazard.overdue)
                    }
                    Text(
                        text = "${hazard.roomName ?: hazard.roomId} · ${hazard.description}",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("等级 ${hazard.escalatedLevel}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("期限 ${hazard.dueAt.take(10)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    OutlinedButton(
                        onClick = { onHazard(hazard.id) },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("查看详情")
                    }
                }
            }
            }
        }
        Button(onClick = viewModel::load, modifier = Modifier.fillMaxWidth()) { Text("刷新") }
    }
}

@Composable
private fun StatusBadge(status: String, overdue: Boolean) {
    val color = if (overdue) StatusOverdue else statusColor(status)
    Row(
        modifier = Modifier
            .clip(MaterialTheme.shapes.small)
            .background(color.copy(alpha = 0.15f))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Spacer(Modifier.width(6.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(6.dp))
        Text(text = if (overdue) "逾期" else status, style = MaterialTheme.typography.labelSmall, color = color)
    }
}

@Composable
fun HazardReportScreen(
    repository: XunanRepository,
    uploader: ImageUploader,
    userId: String,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    homeSharedKey: String,
    onCreated: (HazardDto) -> Unit,
) {
    val viewModel: HazardReportViewModel = viewModel { HazardReportViewModel(repository, userId) }
    val state by viewModel.state.collectAsState()
    var roomId by rememberSaveable { mutableStateOf("") }
    var assigneeId by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var level by rememberSaveable { mutableStateOf("一般") }
    var photoKeys by rememberSaveable { mutableStateOf<List<String>>(emptyList()) }
    var dueDate by rememberSaveable { mutableStateOf(LocalDate.now().plusDays(7).toString()) }

    LaunchedEffect(state.result) { state.result?.let(onCreated) }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (state.loading) CircularProgressIndicator()
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        SectionTitle("所属实训室")
        Card(
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = homeSharedBounds(
                sharedTransitionScope,
                animatedVisibilityScope,
                homeSharedKey,
                Modifier.fillMaxWidth(),
            ),
        ) {
            LazyRow(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(state.rooms, key = { it.id }) { room ->
                    FilterChip(selected = roomId == room.id, onClick = { roomId = room.id }, label = { Text(room.name) }, shape = MaterialTheme.shapes.small)
                }
            }
        }

        SectionTitle("隐患描述")
        XunanTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("描述隐患情况") },
            minLines = 3,
            modifier = Modifier.fillMaxWidth(),
        )

        SectionTitle("隐患等级")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("一般", "较大", "重大").forEach { value ->
                FilterChip(selected = level == value, onClick = { level = value }, label = { Text(value) }, shape = MaterialTheme.shapes.small)
            }
        }

        SectionTitle("整改责任人")
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(state.users, key = { it.id }) { user ->
                FilterChip(selected = assigneeId == user.id, onClick = { assigneeId = user.id }, label = { Text(user.name) }, shape = MaterialTheme.shapes.small)
            }
        }

        SectionTitle("整改期限")
        XunanTextField(
            value = dueDate,
            onValueChange = { dueDate = it },
            label = { Text("整改期限（YYYY-MM-DD）") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        SectionTitle("现场照片")
        PhotoWallPicker(
            uploader = uploader,
            keys = photoKeys,
            onKeysChange = { photoKeys = it },
            enabled = !state.submitting,
        )

        Button(
            onClick = { viewModel.submit(roomId, description, level, photoKeys, assigneeId, dueDate) },
            enabled = !state.loading && !state.submitting,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(if (state.submitting) "提交中…" else "提交隐患")
        }
    }
}

@Composable
fun HazardDetailScreen(
    repository: XunanRepository,
    userId: String,
    hazardId: String,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
) {
    val viewModel: HazardDetailViewModel = viewModel { HazardDetailViewModel(repository, userId) }
    val state by viewModel.state.collectAsState()
    var note by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(hazardId) { viewModel.load(hazardId) }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (state.updating) CircularProgressIndicator()
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        val hazard = state.hazard

        with(sharedTransitionScope) {
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier
                    .fillMaxWidth()
                    .sharedBounds(
                        sharedContentState = rememberSharedContentState(key = "hazard_$hazardId"),
                        animatedVisibilityScope = animatedVisibilityScope,
                        enter = fadeIn(tween(220)),
                        exit = fadeOut(tween(220)),
                        resizeMode = SharedTransitionScope.ResizeMode.scaleToBounds(),
                    ),
            ) {
                if (hazard == null) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 180.dp)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        CircularProgressIndicator()
                        Text("正在加载隐患详情…")
                    }
                } else {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(hazard.hazardNo, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                            StatusBadge(hazard.status, hazard.overdue)
                        }
                        Text("${hazard.roomName ?: hazard.roomId}", style = MaterialTheme.typography.bodyMedium)
                        Text(hazard.description, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = "等级 ${hazard.escalatedLevel}　整改期限 ${hazard.dueAt.take(10)}",
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }
            }
        }

        if (hazard == null) return@Column

        if (hazard.overdue) {
            Card(
                shape = MaterialTheme.shapes.small,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "该隐患已逾期，请尽快处理",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(14.dp),
                )
            }
        }

        SectionTitle("现场照片（占位）")
        Card(
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            PhotoWall(keys = hazard.photoKeys, onAdd = {}, enabled = false, showAdd = false, modifier = Modifier.padding(14.dp))
        }

        SectionTitle("状态时间轴")
        Card(
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            StatusTimeline(hazard.statusHistory, modifier = Modifier.padding(14.dp))
        }

        if (hazard.status != "已闭环") {
            SectionTitle("处理操作")
            XunanTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("处理备注") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth(),
            )
            Button(
                onClick = { viewModel.updateStatus(note) },
                enabled = !state.updating,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("流转到${nextStatusLabel(hazard.status)}")
            }
        }
    }
}

@Composable
private fun statusColor(status: String): Color = when (status) {
    "待整改" -> StatusPending
    "已闭环" -> StatusClosed
    else -> MaterialTheme.colorScheme.primary
}

private fun nextStatusLabel(status: String): String = when (status) {
    "待整改" -> "整改中"
    "整改中" -> "待验收"
    "待验收" -> "已闭环"
    else -> status
}
