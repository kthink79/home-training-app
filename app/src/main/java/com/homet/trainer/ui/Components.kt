package com.homet.trainer.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import com.homet.trainer.ui.theme.Surface2
import com.homet.trainer.ui.theme.TextMuted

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
