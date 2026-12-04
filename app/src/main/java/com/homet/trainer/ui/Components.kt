package com.homet.trainer.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.homet.trainer.ui.theme.Mint
import com.homet.trainer.ui.theme.Surface1
import com.homet.trainer.ui.theme.Surface2
import com.homet.trainer.ui.theme.TextMuted

/** 캐릭터 선택 칩(루틴 시작·설정에서 사용). */
@Composable
fun CharacterChip(
    character: com.homet.trainer.data.TrainerCharacter,
    selected: Boolean,
    onClick: () -> Unit
) {
    val accent = com.homet.trainer.ui.theme.accentColor(character.accent)
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = if (selected) accent.copy(alpha = 0.18f) else Surface2,
        modifier = Modifier.width(116.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(character.emoji, fontSize = 24.sp)
            Spacer(Modifier.height(6.dp))
            Text(
                text = character.name,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            Text(
                text = character.specialty,
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted,
                maxLines = 2
            )
        }
    }
}

/** 루틴 편집용 작은 - 값 + 조절기. */
@Composable
fun MiniStepper(
    label: String,
    value: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    minusEnabled: Boolean = true,
    plusEnabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted,
            modifier = Modifier.weight(1f)
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                onClick = onMinus,
                enabled = minusEnabled,
                shape = CircleShape,
                color = Surface2,
                modifier = Modifier.size(34.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("−", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                }
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(64.dp)
            )
            Surface(
                onClick = onPlus,
                enabled = plusEnabled,
                shape = CircleShape,
                color = Surface2,
                modifier = Modifier.size(34.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("+", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    }
}

/** 작은 배지. */
@Composable
fun Pill(
    text: String,
    color: Color = Mint,
    filled: Boolean = false,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(
                color = if (filled) color else color.copy(alpha = 0.14f),
                shape = RoundedCornerShape(50)
            )
            .then(
                if (filled) Modifier else Modifier.border(1.dp, color.copy(alpha = 0.35f), RoundedCornerShape(50))
            )
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(
            text = text,
            color = if (filled) Color(0xFF06231C) else color,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

/** -  값  + 형태의 큰 스텝 조절기. */
@Composable
fun BigStepper(
    label: String,
    value: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    minusEnabled: Boolean = true,
    plusEnabled: Boolean = true,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            StepButton(enabled = minusEnabled, onClick = onMinus) {
                Text(
                    text = "−",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (minusEnabled) MaterialTheme.colorScheme.onSurface else TextMuted
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                color = valueColor,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(96.dp)
            )
            StepButton(enabled = plusEnabled, onClick = onPlus) {
                Text(
                    text = "+",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (plusEnabled) MaterialTheme.colorScheme.onSurface else TextMuted
                )
            }
        }
    }
}

@Composable
private fun StepButton(enabled: Boolean, onClick: () -> Unit, content: @Composable () -> Unit) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        color = Surface2,
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.size(52.dp)
    ) {
        Box(contentAlignment = Alignment.Center) { content() }
    }
}

/** 숫자 강조 타일. */
@Composable
fun StatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    accent: Color = Mint
) {
    Column(
        modifier = modifier
            .background(Surface2, RoundedCornerShape(20.dp))
            .padding(vertical = 16.dp, horizontal = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, style = MaterialTheme.typography.headlineMedium, color = accent)
        Spacer(Modifier.height(4.dp))
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier
    )
}

/**
 * 각 탭 위쪽의 큰 제목 + 한 줄 설명 + 오른쪽 설정 버튼.
 * 네 탭이 같은 위치·같은 크기의 설정 입구를 갖도록 한 곳에서 그린다.
 */
@Composable
fun TabHeader(
    title: String,
    subtitle: String,
    onOpenSettings: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted
            )
        }
        if (onOpenSettings != null) {
            Spacer(Modifier.width(12.dp))
            Surface(
                onClick = onOpenSettings,
                shape = CircleShape,
                color = Surface1,
                modifier = Modifier.size(52.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("⚙️", fontSize = 23.sp)
                }
            }
        }
    }
}
