package dev.novanest.android_edge_agent.ui.component

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.novanest.android_edge_agent.R

@Composable
fun ToolCallChip(
    toolName: String,
    resultSummary: String,
    isSuccess: Boolean,
    modifier: Modifier = Modifier,
) {
    val containerColor = if (isSuccess) {
        MaterialTheme.colorScheme.secondaryContainer
    } else {
        MaterialTheme.colorScheme.errorContainer
    }
    AssistChip(
        onClick = {},
        label = {
            Text(
                text = "$toolName: ${resultSummary.take(40)}…",
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Build,
                contentDescription = stringResource(R.string.tool_call_icon_desc),
                modifier = Modifier.size(AssistChipDefaults.IconSize),
            )
        },
        colors = AssistChipDefaults.assistChipColors(containerColor = containerColor),
        modifier = modifier.padding(horizontal = 4.dp),
    )
}
