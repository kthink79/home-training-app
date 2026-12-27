package com.homet.trainer.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.homet.trainer.data.CustomVideoStore
import com.homet.trainer.data.Exercise
import com.homet.trainer.data.ExerciseCatalog
import com.homet.trainer.data.ExerciseVideoRegistry
import com.homet.trainer.data.TrainerCharacter
import com.homet.trainer.data.TrainerCharacters
import com.homet.trainer.data.VideoImportGuard
import com.homet.trainer.data.VideoNaming
import com.homet.trainer.data.VideoSource
import com.homet.trainer.ui.theme.Mint
import com.homet.trainer.ui.theme.Surface1
import com.homet.trainer.ui.theme.Surface2
import com.homet.trainer.ui.theme.TextMuted
import com.homet.trainer.ui.theme.WarnAmber
import com.homet.trainer.ui.theme.accentColor
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * 영상 관리: 폰의 .mp4 를 골라 `{캐릭터}_{운동}.mp4` 로 복사하거나,
 * 이미 규칙에 맞는 파일은 이름만 보고 자동 매칭한다.
 *
 * 복사(최대 400MB)는 `Dispatchers.IO` 에서 돌려 화면이 얼지 않게 하고, 진행률을 보여 준다.
 * 선택한 파일의 용량은 복사 전에 먼저 확인해 400MB를 넘으면 안내하고 가져오지 않는다.
 */
@Composable
fun VideoManagerScreen(
    refreshToken: Int,
    onBack: () -> Unit,
    onChanged: () -> Unit
) {
    val context = LocalContext.current
    val store = remember { CustomVideoStore(context) }
    val scope = rememberCoroutineScope()
    var localToken by remember { mutableIntStateOf(0) }
    var characterId by remember { mutableStateOf(TrainerCharacters.selectable.first().id) }
    val character: TrainerCharacter = TrainerCharacters.byId(characterId)

    var message by remember { mutableStateOf<String?>(null) }
    var pendingExercise by remember { mutableStateOf<Exercise?>(null) }
    var pendingAssignFile by remember { mutableStateOf<File?>(null) }
    var pendingDelete by remember { mutableStateOf<File?>(null) }
    var pendingBulk by remember { mutableStateOf<BulkCleanup?>(null) }

    // 복사 진행 상태(백그라운드 스레드가 갱신해도 Compose 상태라 안전하다).
    var importingName by remember { mutableStateOf<String?>(null) }
    var importBytes by remember { mutableLongStateOf(0L) }
    var importTotalBytes by remember { mutableLongStateOf(0L) }
    var importedCount by remember { mutableIntStateOf(0) }
    var importTotalCount by remember { mutableIntStateOf(0) }
    val importing = importingName != null

    // 선택 칩은 노출 코치(민트·테오)만 보여 주되, 파일 이름 자동 매칭은 보존된 루나·루미나 영상도
    // 알아보도록 내부 전체 id 를 쓴다.
    val characters = remember { TrainerCharacters.selectable }
    val exercises = remember { ExerciseCatalog.all }
    val exerciseIds = remember { exercises.map { it.id }.toSet() }
    val characterIds = remember { TrainerCharacters.all.map { it.id }.toSet() }

    /** 용량 확인 → IO 복사 → 결과 문구. */
    fun importOne(uri: Uri, target: File, label: String, onDone: (Boolean) -> Unit) {
        val size = VideoNaming.sizeOf(context, uri)
        val check = VideoImportGuard.check(size)
        if (!check.allowed) {
            message = "⚠️ ${check.message}"
            onDone(false)
            return
        }
        VideoImportGuard.slowHint(size)?.let { message = "⏳ $it" }
        importingName = label
        importBytes = 0L
        importTotalBytes = size ?: -1L
        var lastUpdate = 0L
        scope.launch {
            val result = runCatching {
                withContext(Dispatchers.IO) {
                    store.importFromUri(uri, target) { copied ->
                        // 0.1초에 한 번만 화면 상태를 갱신한다.
                        val now = System.currentTimeMillis()
                        if (now - lastUpdate > 100L) {
                            lastUpdate = now
                            importBytes = copied
                        }
                    }
                }
            }
            importingName = null
            if (result.isFailure) {
                message = "⚠️ $label 을(를) 가져오지 못했어요: " +
                    (result.exceptionOrNull()?.message ?: "알 수 없는 오류")
            }
            onDone(result.isSuccess)
        }
    }

    // 운동별 영상 1개 고르기.
    val pickSingle = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        val exercise = pendingExercise
        pendingExercise = null
        if (uri == null || exercise == null) return@rememberLauncherForActivityResult
        val target = store.fileFor(character.id, exercise.id)
        importOne(uri, target, exercise.name) { ok ->
            if (ok) message = "✅ ${exercise.name} 영상 연결 완료 (${target.name})"
            localToken++
            onChanged()
        }
    }

    // 여러 개 한 번에 가져오기(파일 이름 규칙으로 자동 매칭).
    val pickMany = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        if (uris.isEmpty()) return@rememberLauncherForActivityResult
        var matched = 0
        var unmatched = 0
        var failed = 0
        importedCount = 0
        importTotalCount = uris.size
        fun next(index: Int) {
            if (index >= uris.size) {
                message = buildString {
                    append("가져오기: 자동 매칭 ${matched}개")
                    if (unmatched > 0) append(" · 이름 확인 필요 ${unmatched}개")
                    if (failed > 0) append(" · 실패 ${failed}개")
                }
                localToken++
                onChanged()
                return
            }
            val uri = uris[index]
            val display = VideoNaming.displayName(context, uri) ?: "video.mp4"
            val parsed = VideoNaming.parse(display, characterIds, exerciseIds)
            val target = if (parsed != null) {
                store.fileFor(parsed.first, parsed.second)
            } else {
                File(store.directory, VideoNaming.sanitizeForTarget(display) + VideoNaming.EXTENSION)
            }
            importOne(uri, target, display) { ok ->
                when {
                    !ok -> failed++
                    parsed != null -> matched++
                    else -> unmatched++
                }
                importedCount = index + 1
                next(index + 1)
            }
        }
        next(0)
    }

    val files = remember(localToken, refreshToken) { store.all() }
    val customNames = remember(localToken) { store.nameSet() }
    val unmatchedFiles = files.filter { file ->
        VideoNaming.parse(file.name, characterIds, exerciseIds) == null
    }
    val totalBytes = remember(localToken, refreshToken) { files.sumOf { it.length() } }
    val freeBytes = remember(localToken) { store.freeSpaceBytes() }

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = padding.calculateTopPadding() + 10.dp,
                bottom = padding.calculateBottomPadding() + 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(onClick = onBack, shape = CircleShape, color = Surface1, modifier = Modifier.size(48.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("‹", style = MaterialTheme.typography.headlineSmall, color = TextMuted)
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("영상 관리", style = MaterialTheme.typography.headlineSmall)
                        Text(
                            text = "보관함 ${files.size}개 · ${VideoNaming.formatBytes(totalBytes)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                }
            }

            // ── 보관함 용량·일괄 정리 ─────────────────────────────
            item {
                Surface(color = Surface1, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("보관함 용량", style = MaterialTheme.typography.titleSmall, color = Mint)
                        Spacer(Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = VideoNaming.formatBytes(totalBytes),
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "· 영상 ${files.size}개 · 한 편당 최대 ${VideoNaming.formatBytes(VideoImportGuard.MAX_BYTES)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                        if (freeBytes != null) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "기기 여유 공간 ${VideoNaming.formatBytes(freeBytes)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (freeBytes < totalBytes / 2) WarnAmber else TextMuted
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { pendingBulk = BulkCleanup.UNMATCHED },
                                modifier = Modifier.weight(1f).height(46.dp),
                                shape = RoundedCornerShape(14.dp),
                                enabled = unmatchedFiles.isNotEmpty() && !importing,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Surface2,
                                    contentColor = if (unmatchedFiles.isEmpty()) TextMuted else Mint
                                )
                            ) {
                                Text(
                                    "이름 미확인 ${unmatchedFiles.size}개 정리",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                            Button(
                                onClick = { pendingBulk = BulkCleanup.ALL },
                                modifier = Modifier.weight(1f).height(46.dp),
                                shape = RoundedCornerShape(14.dp),
                                enabled = files.isNotEmpty() && !importing,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Surface2,
                                    contentColor = if (files.isEmpty()) TextMuted else WarnAmber
                                )
                            ) {
                                Text("전체 삭제", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }

            item {
                Surface(color = Surface2, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("파일 이름 규칙", style = MaterialTheme.typography.titleSmall, color = Mint)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "{캐릭터ID}_{운동ID}.mp4  (예: mint_squat.mp4)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "이 이름이면 여러 개를 한 번에 넣어도 자동으로 연결돼요. " +
                                "Game Video Studio 의 홈트 영상도 같은 규칙으로 저장됩니다.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                }
            }

            item {
                Button(
                    onClick = { pickMany.launch(arrayOf("video/mp4", "video/*")) },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(18.dp),
                    enabled = !importing,
                    colors = ButtonDefaults.buttonColors(containerColor = Mint, contentColor = Color(0xFF06231C))
                ) {
                    Text(
                        text = if (importing) "가져오는 중…" else "📥 폰에서 영상 여러 개 가져오기",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // ── 복사 진행률 ───────────────────────────────────────
            if (importing) {
                item {
                    val label = importingName ?: ""
                    val total = importTotalBytes
                    val fraction = if (total > 0L) (importBytes.toFloat() / total).coerceIn(0f, 1f) else -1f
                    Surface(color = Surface1, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "⏳ $label 복사 중",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                if (importTotalCount > 1) {
                                    Text(
                                        text = "${importedCount + 1} / $importTotalCount",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextMuted
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            if (fraction >= 0f) {
                                LinearProgressIndicator(
                                    progress = { fraction },
                                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
                                    color = Mint,
                                    trackColor = Surface2
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "${VideoNaming.formatBytes(importBytes)} / ${VideoNaming.formatBytes(total)} " +
                                        "(${(fraction * 100).toInt()}%)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                            } else {
                                LinearProgressIndicator(
                                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
                                    color = Mint,
                                    trackColor = Surface2
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "복사한 용량 ${VideoNaming.formatBytes(importBytes)} · 화면은 그대로 쓸 수 있어요",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                            }
                        }
                    }
                }
            }

            message?.let { text ->
                item {
                    Surface(color = Surface1, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = text,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            if (unmatchedFiles.isNotEmpty()) {
                item { SectionLabel("이름 확인이 필요한 영상 ${unmatchedFiles.size}개") }
                items(unmatchedFiles, key = { it.absolutePath }) { file ->
                    Surface(color = Surface1, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(file.name, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "${store.sizeMb(file)}MB · 운동을 직접 지정해 주세요",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = WarnAmber
                                )
                            }
                            Surface(onClick = { pendingAssignFile = file }, shape = RoundedCornerShape(50), color = Surface2) {
                                Text(
                                    "운동 지정",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Mint,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }

            item {
                SectionLabel("캐릭터별 영상 연결")
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(characters, key = { it.id }) { c ->
                        val selected = c.id == characterId
                        Surface(
                            onClick = { characterId = c.id },
                            shape = RoundedCornerShape(50),
                            color = if (selected) accentColor(c.accent) else Surface2
                        ) {
                            Text(
                                text = "${c.emoji} ${c.name}",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) Color(0xFF06231C) else TextMuted,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                            )
                        }
                    }
                }
            }

            items(exercises, key = { it.id }) { exercise ->
                val custom = remember(localToken, character.id, exercise.id) {
                    customNames.contains(VideoNaming.fileName(character.id, exercise.id).substringBeforeLast('.'))
                }
                val source = remember(localToken, character.id, exercise.id) {
                    ExerciseVideoRegistry.resolveSource(context, character.id, exercise.id, customNames)
                }
                val status = when {
                    custom -> "내 영상"
                    source is VideoSource.Raw -> "앱 영상"
                    else -> "모션 가이드"
                }
                Surface(color = Surface1, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(exercise.group.emoji, fontSize = 20.sp)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(exercise.name, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "${exercise.equipment.label} · ${exercise.targets}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                        Pill(
                            text = status,
                            color = when (status) {
                                "내 영상" -> Mint
                                "앱 영상" -> WarnAmber
                                else -> TextMuted
                            }
                        )
                        Spacer(Modifier.width(8.dp))
                        if (custom) {
                            TextButton(onClick = {
                                pendingDelete = store.fileFor(character.id, exercise.id)
                            }) { Text("삭제", color = WarnAmber) }
                        } else {
                            TextButton(
                                onClick = {
                                    pendingExercise = exercise
                                    pickSingle.launch(arrayOf("video/mp4", "video/*"))
                                },
                                enabled = !importing
                            ) { Text("선택", color = if (importing) TextMuted else Mint) }
                        }
                    }
                }
            }
        }
    }

    pendingAssignFile?.let { file ->
        AssignExerciseDialog(
            fileName = file.name,
            characterName = character.name,
            onDismiss = { pendingAssignFile = null },
            onPick = { exercise ->
                val target = store.fileFor(character.id, exercise.id)
                val ok = runCatching {
                    if (target.exists()) target.delete()
                    file.renameTo(target) || file.copyTo(target, overwrite = true).exists()
                }.getOrDefault(false)
                message = if (ok) {
                    "✅ ${file.name} → ${target.name} 으로 연결했어요"
                } else {
                    "⚠️ 이름을 바꾸지 못했어요"
                }
                pendingAssignFile = null
                localToken++
                onChanged()
            }
        )
    }

    pendingDelete?.let { file ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            containerColor = Surface1,
            title = { Text("영상을 삭제할까요?", style = MaterialTheme.typography.headlineSmall) },
            text = {
                Text(
                    text = "${file.name} 을(를) 보관함에서 지워요. 모션 가이드로 대체됩니다.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    store.delete(file)
                    pendingDelete = null
                    localToken++
                    onChanged()
                }) { Text("삭제", color = WarnAmber) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("취소", color = Mint) }
            }
        )
    }

    pendingBulk?.let { action ->
        val targets = if (action == BulkCleanup.ALL) files else unmatchedFiles
        AlertDialog(
            onDismissRequest = { pendingBulk = null },
            containerColor = Surface1,
            title = {
                Text(
                    text = if (action == BulkCleanup.ALL) "보관함을 모두 비울까요?" else "이름 미확인 영상을 정리할까요?",
                    style = MaterialTheme.typography.headlineSmall
                )
            },
            text = {
                Text(
                    text = "${targets.size}개 · ${VideoNaming.formatBytes(targets.sumOf { it.length() })} 를 지워요. " +
                        "지운 영상은 모션 가이드로 대체되고, 다시 가져오면 됩니다.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val removed = store.deleteAll(targets)
                    message = "🧹 ${removed}개 영상을 지웠어요"
                    pendingBulk = null
                    localToken++
                    onChanged()
                }) { Text("정리", color = WarnAmber) }
            },
            dismissButton = {
                TextButton(onClick = { pendingBulk = null }) { Text("취소", color = Mint) }
            }
        )
    }
}

/** 일괄 정리 종류. */
private enum class BulkCleanup { UNMATCHED, ALL }

@Composable
private fun AssignExerciseDialog(
    fileName: String,
    characterName: String,
    onDismiss: () -> Unit,
    onPick: (Exercise) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Surface1,
        title = { Text("어떤 운동 영상인가요?", style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column {
                Text(
                    text = "$fileName · $characterName 코치에 연결합니다",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
                Spacer(Modifier.height(8.dp))
                LazyColumn(modifier = Modifier.height(360.dp)) {
                    items(ExerciseCatalog.all, key = { it.id }) { exercise ->
                        Surface(
                            onClick = { onPick(exercise) },
                            color = Surface2,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = exercise.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    modifier = Modifier.weight(1f)
                                )
                                if (exercise.isDumbbell) Pill(text = "아령", color = WarnAmber)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("닫기", color = Mint) }
        }
    )
}
