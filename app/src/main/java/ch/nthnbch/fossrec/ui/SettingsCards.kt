package ch.nthnbch.fossrec.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ch.nthnbch.fossrec.ui.theme.Dimens

// The settings page of the Dominium apps: titled cards of rows, the same as in Picturium.

private val CARD = RoundedCornerShape(Dimens.radiusCard)
private val ROW = Modifier.fillMaxWidth().heightIn(min = Dimens.f55).padding(horizontal = Dimens.f21, vertical = Dimens.f8)

/** A titled card holding related settings. */
@Composable
internal fun SettingsGroup(title: String, content: @Composable ColumnScope.() -> Unit) {
    Text(
        title, Modifier.padding(start = Dimens.f21, top = Dimens.f34, bottom = Dimens.f8).semantics { heading() },
        style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.sp),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Column(
        Modifier.fillMaxWidth().clip(CARD).background(MaterialTheme.colorScheme.surfaceContainer)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CARD).padding(vertical = Dimens.f8),
        content = content,
    )
}

/** Free content, aligned with the rows. */
@Composable
internal fun SettingsInfo(content: @Composable ColumnScope.() -> Unit) =
    Column(Modifier.fillMaxWidth().padding(horizontal = Dimens.f21, vertical = Dimens.f8), content = content)

@Composable
internal fun SettingsInfo(title: String, sub: String? = null) = SettingsInfo {
    Text(title, style = MaterialTheme.typography.bodyLarge)
    if (sub != null) SettingsNote(sub)
}

@Composable
internal fun SettingsNote(text: String, error: Boolean = false) = Text(
    text, style = MaterialTheme.typography.bodySmall,
    color = if (error) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSurfaceVariant,
)

/** One choice among a few. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun <T> SettingsChips(options: List<Pair<T, String>>, selected: T, onSelect: (T) -> Unit) =
    FlowRow(Modifier.fillMaxWidth().padding(horizontal = Dimens.f21), horizontalArrangement = Arrangement.spacedBy(Dimens.f8)) {
        val colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer, selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
        )
        val style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp, fontWeight = FontWeight.Medium)
        options.forEach { (value, label) -> FilterChip(value == selected, { onSelect(value) }, { Text(label, style = style) }, colors = colors) }
    }

@Composable
internal fun SettingsToggle(title: String, sub: String?, checked: Boolean, enabled: Boolean = true, error: Boolean = false, onChange: (Boolean) -> Unit) {
    // The whole row is the switch: a bigger target, and one single item for a screen reader.
    Row(Modifier.toggleable(checked, enabled = enabled, role = Role.Switch, onValueChange = onChange).then(ROW), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f).padding(end = Dimens.f13)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            if (sub != null) SettingsNote(sub, error)
        }
        Switch(checked, null, enabled = enabled)
    }
}

@Composable
internal fun SettingsNav(title: String, sub: String? = null, arrow: Boolean = true, danger: Boolean = false, onClick: () -> Unit) {
    Row(Modifier.clickable(role = Role.Button, onClick = onClick).then(ROW), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = if (danger) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSurface)
            if (sub != null) SettingsNote(sub)
        }
        if (arrow) Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
