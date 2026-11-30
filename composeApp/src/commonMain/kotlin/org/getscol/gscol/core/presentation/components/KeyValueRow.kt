package org.getscol.gscol.core.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.getscol.gscol.theme.appColors

@Composable
fun KeyValueRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: Color? = null,
) {
    val colors = appColors()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
    ) {
        // The row splits by weight, so neither side can push the other off screen:
        // the label keeps its natural width (fill = false) up to its share, and the
        // value gets the larger share and wraps onto extra lines when it is long.
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = colors.customSecondaryText,
            modifier = Modifier.weight(1f, fill = false),
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = valueColor ?: colors.customPrimaryText,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1.8f),
        )
    }
}

@Composable
fun KeyValueColumn(
    items: List<Pair<String, String>>,
    modifier: Modifier = Modifier,
    valueColor: ((Int) -> androidx.compose.ui.graphics.Color?)? = null,
) {
    Column(modifier = modifier) {
        items.forEachIndexed { index, (label, value) ->
            KeyValueRow(
                label = label,
                value = value,
                valueColor = valueColor?.invoke(index),
            )
        }
    }
}
