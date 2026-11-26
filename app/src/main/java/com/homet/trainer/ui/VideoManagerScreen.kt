package com.homet.trainer.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.homet.trainer.data.VideoNaming
import com.homet.trainer.data.VideoSource
import com.homet.trainer.ui.theme.Mint
import com.homet.trainer.ui.theme.Surface1
import com.homet.trainer.ui.theme.Surface2
import com.homet.trainer.ui.theme.TextMuted
import com.homet.trainer.ui.theme.WarnAmber
import com.homet.trainer.ui.theme.accentColor
import java.io.File

/**
 * 영상 관리: 폰의 .mp4 를 골라 `{캐릭터}_{운동}.mp4` 로 복사하거나,
 * 이미 규칙에 맞는 파일은 이름만 보고 자동 매칭한다.
 */
@Composable
fun VideoManagerScreen(
    refreshToken: Int,
    onBack: () -> Unit,
    onChanged: () -> Unit
) {
    val context = LocalContext.current
    val store = remember { CustomVideoStore(context) }
    var localToken by remember { mutableIntStateOf(0) }
    var characterId by remember { mutableStateOf(TrainerCharacters.mint.id) }
    val character: TrainerCharacter = TrainerCharacters.byId(characterId)

    var message by remember { mutableStateOf<String?>(null) }
    var pendingExercise by remember { mutableStateOf<Exercise?>(null) }
    var pendingAssignFile by remember { mutableStateOf<File?>(null) }
    var pendingDelete by remember { mutableStateOf<File?>(null) }

    val characters = remember { TrainerCharacters.all }
    val exercises = remember { ExerciseCatalog.all }
    val exerciseIds = remember { exercises.map { it.id }.toSet() }
    val characterIds = remember { characters.map { it.id }.toSet() }

    // 운동별 영상 1개 고르기.
    val pickSingle = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        val exercise = pendingExercise
        pendingExercise = null
        if (uri == null || exercise == null) return@rememberLauncherForActivityResult
        val target = store.fileFor(character.id, exercise.id)
        val result = runCatching { store.importFromUri(uri, target) }
        message = result.fold(
            onSuccess = { "✅ ${exercise.name} 영상 연결 완료 (${target.name})" },
            onFailure = { "⚠️ 가져오지 못했어요: ${it.message}" }
        )
        localToken++
        onChanged()
    }

    // 여러 개 한 번에 가져오기(파일 이름 규칙으로 자동 매칭).
    val pickMany = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        if (uris.isEmpty()) return@rememberLauncherForActivityResult
        var matched = 0
        var unmatched = 0
        var failed = 0
        uris.forEach { uri ->
            val display = VideoNaming.displayName(context, uri) ?: "video.mp4"
            val parsed = VideoNaming.parse(display, characterIds, exerciseIds)
            val target = if (parsed != null) {
                store.fileFor(parsed.first, parsed.second)
            } else {
                File(store.directory, VideoNaming.sanitizeForTarget(display) + VideoNaming.EXTENSION)
            }
            val ok = runCatching { store.importFromUri(uri, target) }.isSuccess
            when {
                !ok -> failed++
                parsed != null -> matched++
                else -> unmatched++
            }
        }
        message = buildString {
            append("가져오기: 자동 매칭 ${matched}개")
            if (unmatched > 0) append(" · 이름 확인 필요 ${unmatched}개")
            if (failed > 0) append(" · 실패 ${failed}개")
        }
        localToken++
        onChanged()
    }

    val files = remember(localToken, refreshToken) { store.all() }
    val customNames = remember(localToken) { store.nameSet() }
    val unmatchedFiles = files.filter { file ->
        VideoNaming.parse(file.name, characterIds, exerciseIds) == null
    }

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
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
                            text = "보관함 ${files.size}개 · filesDir/custom_videos",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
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
                    colors = ButtonDefaults.buttonColors(containerColor = Mint, contentColor = Color(0xFF06231C))
                ) {
                    Text("📥 폰에서 영상 여러 개 가져오기", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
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
                            TextButton(onClick = {
                                pendingExercise = exercise
                                pickSingle.launch(arrayOf("video/mp4", "video/*"))
                            }) { Text("선택", color = Mint) }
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
}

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
