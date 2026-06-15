package com.jcube.mymoodz.ui.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jcube.mymoodz.model.Influence

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InfluenceSelector(
    selectedIds: Set<String>,
    onToggle: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
    ) {
        Influence.ALL.forEach { influence ->
            val isSelected = influence.id in selectedIds
            val bgColor by animateColorAsState(
                targetValue = if (isSelected) Color(0xFF5C6BC0).copy(alpha = 0.2f)
                              else Color.Gray.copy(alpha = 0.1f),
                label = "influenceBg"
            )
            val borderColor by animateColorAsState(
                targetValue = if (isSelected) Color(0xFF5C6BC0) else Color.Transparent,
                label = "influenceBorder"
            )

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(bgColor)
                    .then(
                        if (isSelected) Modifier.background(
                            Color.Transparent,
                            RoundedCornerShape(20.dp)
                        ).clip(RoundedCornerShape(20.dp)).background(bgColor)
                        else Modifier
                    )
                    .clickable { onToggle(influence.id) }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
            ) {
                Text(text = influence.emoji, fontSize = 16.sp)
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = influence.label,
                    fontSize = 13.sp,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (isSelected) Color(0xFF5C6BC0) else Color.Gray
                )
            }
        }
    }
}
