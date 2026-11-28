package com.hazards.xunan.ui.inspection

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import com.hazards.xunan.data.model.InspectionDto
import com.hazards.xunan.data.remote.ImageUploader
import com.hazards.xunan.data.repository.XunanRepository
import com.hazards.xunan.ui.components.PhotoPicker
import com.hazards.xunan.ui.components.SectionTitle
import com.hazards.xunan.ui.components.XunanTextField
import com.hazards.xunan.ui.components.homeSharedBounds

@Composable
fun RoomListScreen(
    repository: XunanRepository,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    homeSharedKey: String,
    onRoom: (String) -> Unit,
) {
    val viewModel: RoomListViewModel = viewModel { RoomListViewModel(repository) }
    val state by viewModel.state.collectAsState()
    var code by rememberSaveable { mutableStateOf("") }
    var searchError by rememberSaveable { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Card(
            modifier = homeSharedBounds(
                sharedTransitionScope,
                animatedVisibilityScope,
                homeSharedKey,
                Modifier.fillMaxWidth().aspectRatio(4f / 3f),
            ),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1C1E)),
        ) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) {
                    val accent = Color(0xFF90CAF9)
                    val arm = 28.dp.toPx()
                    val stroke = 3.dp.toPx()
                    val inset = stroke / 2
                    val w = size.width - inset * 2
                    val h = size.height - inset * 2
                    drawLine(accent, Offset(inset, inset + arm), Offset(inset, inset), stroke)
                    drawLine(accent, Offset(inset, inset), Offset(inset + arm, inset), stroke)
                    drawLine(accent, Offset(inset + w - arm, inset), Offset(inset + w, inset), stroke)
                    drawLine(accent, Offset(inset + w, inset), Offset(inset + w, inset + arm), stroke)
                    drawLine(accent, Offset(inset, inset + h - arm), Offset(inset, inset + h), stroke)
                    drawLine(accent, Offset(inset, inset + h), Offset(inset + arm, inset + h), stroke)
                    drawLine(accent, Offset(inset + w - arm, inset + h), Offset(inset + w, inset + h), stroke)
                    drawLine(accent, Offset(inset + w, inset + h), Offset(inset + w, inset + h - arm), stroke)
                    drawLine(
                        color = accent.copy(alpha = 0.5f),
                        start = Offset(w * 0.12f, h / 2),
                        end = Offset(w * 0.88f, h / 2),
                        strokeWidth = 2.dp.toPx(),
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "将摄像头对准实训室手柄编号",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFE1E1E1),
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "相机取景框（骨架占位）",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF9E9E9E),
                    )
                }
            }
        }

        SectionTitle("手柄编号")
        if (state.loading) CircularProgressIndicator()
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        XunanTextField(
            value = code,
            onValueChange = { code = it },
            label = { Text("实训室编号") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Button(
            onClick = {
                val room = state.rooms.firstOrNull { it.code.equals(code.trim(), ignoreCase = true) }
                if (room == null) searchError = "未找到该实训室" else onRoom(room.id)
            },
            enabled = code.isNotBlank(),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("打开检查表")
        }
        searchError?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        SectionTitle("全部实训室")
        state.rooms.forEach { room ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.small,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("${room.code}　${room.name}", style = MaterialTheme.typography.bodyLarge)
                        room.location?.let {
                            Text(it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    OutlinedButton(onClick = { onRoom(room.id) }) { Text("巡检") }
                }
            }
        }
    }
}

@Composable
fun ChecklistScreen(
    repository: XunanRepository,
    uploader: ImageUploader,
    userId: String,
    roomId: String,
    onSubmitted: (InspectionDto) -> Unit,
) {
    val viewModel: ChecklistViewModel = viewModel { ChecklistViewModel(repository, userId) }
    val state by viewModel.state.collectAsState()
    val resultLabels = mapOf("normal" to "正常", "abnormal" to "异常", "na" to "不适用")

    LaunchedEffect(roomId) { viewModel.load(roomId) }
    LaunchedEffect(state.result) { state.result?.let(onSubmitted) }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (state.loading) CircularProgressIndicator()
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        state.items.forEachIndexed { index, item ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${item.item.category} · ${item.item.itemName}", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        resultLabels.forEach { (value, label) ->
                            FilterChip(
                                selected = item.result == value,
                                onClick = { viewModel.setResult(index, value) },
                                label = { Text(label) },
                                shape = MaterialTheme.shapes.small,
                            )
                        }
                    }
                    XunanTextField(
                        value = item.remark,
                        onValueChange = { viewModel.setRemark(index, it) },
                        label = { Text("备注") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (item.result == "abnormal") {
                        PhotoPicker(
                            uploader = uploader,
                            onUploaded = { viewModel.setPhoto(index, it) },
                            enabled = !state.submitting,
                        )
                    }
                }
            }
        }
        Button(
            onClick = { viewModel.submit(roomId) },
            enabled = !state.loading && !state.submitting && state.items.isNotEmpty(),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(if (state.submitting) "提交中…" else "提交巡检")
        }
    }
}

@Composable
fun InspectionResultScreen(
    recordNo: String,
    score: Double?,
    onHome: () -> Unit,
    onHazards: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Spacer(Modifier.height(24.dp))
        Icon(
            imageVector = Icons.Filled.CheckCircle,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(56.dp),
        )
        Text("巡检已提交", style = MaterialTheme.typography.headlineSmall)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row {
                    Text("巡检记录号", style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(1f))
                    Text(recordNo, style = MaterialTheme.typography.bodyMedium)
                }
                Row {
                    Text("得分", style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(1f))
                    Text(score?.toString() ?: "—", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        Button(onClick = onHome, modifier = Modifier.fillMaxWidth()) { Text("返回工作台") }
        OutlinedButton(onClick = onHazards, modifier = Modifier.fillMaxWidth()) { Text("查看隐患列表") }
    }
}
