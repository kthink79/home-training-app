package com.homet.trainer.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.homet.trainer.data.Exercise
import com.homet.trainer.data.ExerciseCatalog
import com.homet.trainer.data.MoveType
import com.homet.trainer.data.Routine
import com.homet.trainer.data.RoutineItem
import com.homet.trainer.data.RoutineStore
import com.homet.trainer.data.TrainerCharacter
import com.homet.trainer.data.TrainerCharacters
import com.homet.trainer.session.SessionConfig
import com.homet.trainer.ui.theme.Mint
import com.homet.trainer.ui.theme.Surface1
import com.homet.trainer.ui.theme.Surface2
import com.homet.trainer.ui.theme.TextMuted
import com.homet.trainer.ui.theme.WarnAmber
import com.homet.trainer.ui.theme.accentColor

/**
 * 루틴 탭: 추천 프리셋 4종 + 나만의 루틴(만들기·수정·삭제·시작).
 */
@Composable
fun RoutineScreen(
    store: RoutineStore,
    refreshKey: Int,
    contentPadding: PaddingValues,
    onStart: (Routine) -> Unit,
    onCreate: () -> Unit,
    onEdit: (Routine) -> Unit,
    onDelete: (Routine) -> Unit
) {
    val routines = remember(refreshKey) { store.all() }
    val presets = routines.filter { it.preset }
    val custom = routines.filterNot { it.preset }
    var pendingDelete by remember { mutableStateOf<Routine?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = contentPadding.calculateTopPadding() + 12.dp,
            bottom = contentPadding.calculateBottomPadding() + 20.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("루틴", style = MaterialTheme.typography.headlineLarge)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "운동을 이어서 하는 연속 코스",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted
                    )
                }
                Surface(onClick = onCreate, shape = RoundedCornerShape(50), color = Mint) {
                    Text(
                        text = "+ 만들기",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFF06231C),
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                }
            }
        }

        item {
            Surface(color = Surface2, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "운동 A → 세트 휴식 → 다음 운동 … 끊김 없이 이어지고, 끝나면 완료 운동 수·총 세트·총 횟수·운동 시간·예상 칼로리를 정리해 드려요.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }

        item { SectionLabel("추천 프리셋 ${presets.size}종") }

        items(presets, key = { it.id }) { routine ->
            RoutineCard(routine = routine, onStart = { onStart(routine) }, onEdit = null, onDelete = null)
        }

        item {
            Spacer(Modifier.height(6.dp))
            SectionLabel("나만의 루틴 ${custom.size}개")
        }

        if (custom.isEmpty()) {
            item {
                Surface(color = Surface1, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text("아직 만든 루틴이 없어요", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "운동 목록·세트 수·횟수·휴식을 조합해 나만의 코스를 만들어 보세요.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = onCreate,
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Mint, contentColor = Color(0xFF06231C))
                        ) {
                            Text("나만의 루틴 만들기", style = MaterialTheme.typography.titleSmall)
                        }
                    }
                }
            }
        }

        items(custom, key = { it.id }) { routine ->
            RoutineCard(
                routine = routine,
                onStart = { onStart(routine) },
                onEdit = { onEdit(routine) },
                onDelete = { pendingDelete = routine }
            )
        }
    }

    pendingDelete?.let { routine ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            containerColor = Surface1,
            title = { Text("루틴을 삭제할까요?", style = MaterialTheme.typography.headlineSmall) },
            text = { Text("'${routine.name}' 루틴이 사라져요. 되돌릴 수 없어요.", style = MaterialTheme.typography.bodyMedium, color = TextMuted) },
            confirmButton = {
                TextButton(onClick = {
                    onDelete(routine)
                    pendingDelete = null
                }) { Text("삭제", color = WarnAmber) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("취소", color = Mint) }
            }
        )
    }
}

@Composable
private fun RoutineCard(
    routine: Routine,
    onStart: () -> Unit,
    onEdit: (() -> Unit)?,
    onDelete: (() -> Unit)?
) {
    Surface(color = Surface1, shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (routine.preset) {
                            Pill(text = "추천", color = Mint)
                            Spacer(Modifier.width(8.dp))
                        }
                        Text(routine.name, style = MaterialTheme.typography.titleLarge)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = routine.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Pill(text = "운동 ${routine.exerciseCount}개", color = Mint)
                Pill(text = "총 ${routine.totalSets}세트", color = TextMuted)
                Pill(text = "약 ${routine.estimatedMinutes}분", color = TextMuted)
                if (routine.usesDumbbell) Pill(text = "🏋️ 아령", color = WarnAmber)
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = routine.items.mapNotNull { it.exercise?.name }.joinToString(" → "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Button(
                    onClick = onStart,
                    modifier = Modifier.weight(1f).height(50.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Mint, contentColor = Color(0xFF06231C))
                ) {
                    Text("시작", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }
                if (onEdit != null) {
                    Surface(onClick = onEdit, shape = RoundedCornerShape(16.dp), color = Surface2) {
                        Text(
                            "수정",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                        )
                    }
                }
                if (onDelete != null) {
                    Surface(onClick = onDelete, shape = RoundedCornerShape(16.dp), color = Surface2) {
                        Text(
                            "삭제",
                            style = MaterialTheme.typography.titleSmall,
                            color = WarnAmber,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                        )
                    }
                }
            }
        }
    }
}

/** 루틴을 시작할 코치를 고르는 시트. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoutineStartSheet(
    routine: Routine,
    onDismiss: () -> Unit,
    onStart: (TrainerCharacter) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var characterId by remember { mutableStateOf(TrainerCharacters.mint.id) }
    val character = TrainerCharacters.byId(characterId)
    val accent = accentColor(character.accent)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Surface1,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 4.dp)
                    .size(width = 46.dp, height = 5.dp)
                    .background(Surface2, RoundedCornerShape(50))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp)
                .padding(bottom = 18.dp)
        ) {
            Text(routine.name, style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(4.dp))
            Text(
                text = "운동 ${routine.exerciseCount}개 · 총 ${routine.totalSets}세트 · 약 ${routine.estimatedMinutes}분",
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted
            )

            Spacer(Modifier.height(14.dp))
            Surface(color = Surface2, shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(14.dp)) {
                    routine.items.forEachIndexed { index, item ->
                        val exercise = item.exercise ?: return@forEachIndexed
                        Text(
                            text = "${index + 1}. ${exercise.name} · ${item.sets}세트 · " +
                                if (exercise.moveType == MoveType.REPS) "${item.reps}회" else "${item.seconds}초",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            SectionLabel("코치 캐릭터")
            Spacer(Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(TrainerCharacters.all, key = { it.id }) { c ->
                    CharacterChip(character = c, selected = c.id == character.id, onClick = { characterId = c.id })
                }
            }

            Spacer(Modifier.height(20.dp))
            Button(
                onClick = { onStart(character) },
                modifier = Modifier.fillMaxWidth().height(62.dp),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color(0xFF06231C))
            ) {
                Text(
                    text = "${character.name}와 코스 시작",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

/** 나만의 루틴 편집 시트. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoutineEditorSheet(
    initial: Routine?,
    onDismiss: () -> Unit,
    onSave: (Routine) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf(initial?.name.orEmpty()) }
    var description by remember { mutableStateOf(initial?.description.orEmpty()) }
    var items by remember { mutableStateOf(initial?.items.orEmpty()) }
    var showPicker by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Surface1,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 4.dp)
                    .size(width = 46.dp, height = 5.dp)
                    .background(Surface2, RoundedCornerShape(50))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp)
                .padding(bottom = 18.dp)
        ) {
            Text(
                text = if (initial?.id.isNullOrBlank()) "나만의 루틴 만들기" else "루틴 수정",
                style = MaterialTheme.typography.headlineMedium
            )
            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = name,
                onValueChange = { name = it.take(24) },
                label = { Text("루틴 이름") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = description,
                onValueChange = { description = it.take(60) },
                label = { Text("설명 (선택)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(18.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                SectionLabel("운동 ${items.size}개 · 총 ${items.sumOf { it.sets }}세트")
                Spacer(Modifier.weight(1f))
                Surface(onClick = { showPicker = true }, shape = RoundedCornerShape(50), color = Mint) {
                    Text(
                        "+ 운동 추가",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFF06231C),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            if (items.isEmpty()) {
                Surface(color = Surface2, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "운동을 하나 이상 추가해 주세요.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            items.forEachIndexed { index, item ->
                val exercise = item.exercise
                Surface(
                    color = Surface2,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${index + 1}",
                                style = MaterialTheme.typography.titleSmall,
                                color = Mint,
                                modifier = Modifier.width(22.dp)
                            )
                            Text(
                                text = exercise?.name ?: item.exerciseId,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = {
                                if (index > 0) {
                                    items = items.toMutableList().apply { add(index - 1, removeAt(index)) }
                                }
                            }) { Text("↑", color = TextMuted) }
                            TextButton(onClick = {
                                if (index < items.lastIndex) {
                                    items = items.toMutableList().apply { add(index + 1, removeAt(index)) }
                                }
                            }) { Text("↓", color = TextMuted) }
                            TextButton(onClick = {
                                items = items.toMutableList().apply { removeAt(index) }
                            }) { Text("✕", color = WarnAmber) }
                        }

                        MiniStepper(
                            label = "세트 수",
                            value = "${item.sets}",
                            onMinus = {
                                items = update(items, index) {
                                    it.copy(sets = (it.sets - 1).coerceAtLeast(SessionConfig.MIN_SETS))
                                }
                            },
                            onPlus = {
                                items = update(items, index) {
                                    it.copy(sets = (it.sets + 1).coerceAtMost(SessionConfig.MAX_SETS))
                                }
                            }
                        )
                        if (exercise?.moveType != MoveType.TIME) {
                            MiniStepper(
                                label = "세트당 횟수",
                                value = "${item.reps}회",
                                onMinus = {
                                    items = update(items, index) {
                                        it.copy(reps = (it.reps - 1).coerceAtLeast(SessionConfig.MIN_REPS))
                                    }
                                },
                                onPlus = {
                                    items = update(items, index) {
                                        it.copy(reps = (it.reps + 1).coerceAtMost(SessionConfig.MAX_REPS))
                                    }
                                }
                            )
                        } else {
                            MiniStepper(
                                label = "버티기 시간",
                                value = "${item.seconds}초",
                                onMinus = {
                                    items = update(items, index) {
                                        it.copy(seconds = (it.seconds - 5).coerceAtLeast(SessionConfig.MIN_SECONDS))
                                    }
                                },
                                onPlus = {
                                    items = update(items, index) {
                                        it.copy(seconds = (it.seconds + 5).coerceAtMost(SessionConfig.MAX_SECONDS))
                                    }
                                }
                            )
                        }
                        MiniStepper(
                            label = "세트 간 휴식",
                            value = "${item.restSeconds}초",
                            onMinus = {
                                items = update(items, index) {
                                    it.copy(restSeconds = (it.restSeconds - 5).coerceAtLeast(0))
                                }
                            },
                            onPlus = {
                                items = update(items, index) {
                                    it.copy(restSeconds = (it.restSeconds + 5).coerceAtMost(SessionConfig.MAX_REST))
                                }
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            Button(
                onClick = {
                    onSave(
                        Routine(
                            id = initial?.id.orEmpty(),
                            name = name.trim(),
                            description = description.trim(),
                            items = items,
                            preset = false
                        )
                    )
                },
                enabled = name.isNotBlank() && items.isNotEmpty(),
                modifier = Modifier.fillMaxWidth().height(60.dp),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Mint, contentColor = Color(0xFF06231C))
            ) {
                Text("저장", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        }
    }

    if (showPicker) {
        ExercisePickerDialog(
            onDismiss = { showPicker = false },
            onPick = { exercise ->
                items = items + RoutineItem.of(exercise)
                showPicker = false
            }
        )
    }
}

private fun update(items: List<RoutineItem>, index: Int, transform: (RoutineItem) -> RoutineItem): List<RoutineItem> =
    items.toMutableList().apply { this[index] = transform(this[index]) }

@Composable
private fun ExercisePickerDialog(onDismiss: () -> Unit, onPick: (Exercise) -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Surface1,
        title = { Text("운동 추가", style = MaterialTheme.typography.headlineSmall) },
        text = {
            LazyColumn(modifier = Modifier.heightIn(max = 420.dp)) {
                itemsIndexed(ExerciseCatalog.all, key = { _, e -> e.id }) { _, exercise ->
                    Surface(
                        onClick = { onPick(exercise) },
                        color = Surface2,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(exercise.group.emoji, fontSize = 18.sp)
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(exercise.name, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "${exercise.targets} · ${exercise.equipment.label}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                            }
                            if (exercise.isDumbbell) Pill(text = "아령", color = WarnAmber)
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
