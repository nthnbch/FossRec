package ch.nthnbch.fossrec.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import ch.nthnbch.fossrec.R
import ch.nthnbch.fossrec.ui.theme.Dimens
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

private class ReleaseNotes(val version: String, val date: LocalDate, val notes: Int)

/** Newest first. The notes are string arrays, so each language carries its own text. */
private val RELEASES = listOf(
    ReleaseNotes("3.12", LocalDate.of(2026, 12, 30), R.array.changelog_3_12),
    ReleaseNotes("3.11", LocalDate.of(2026, 12, 30), R.array.changelog_3_11),
    ReleaseNotes("3.10", LocalDate.of(2026, 12, 30), R.array.changelog_3_10),
    ReleaseNotes("3.9", LocalDate.of(2026, 12, 29), R.array.changelog_3_9),
    ReleaseNotes("3.7", LocalDate.of(2026, 12, 28), R.array.changelog_3_7),
    ReleaseNotes("3.6", LocalDate.of(2026, 12, 28), R.array.changelog_3_6),
    ReleaseNotes("3.5", LocalDate.of(2026, 12, 2), R.array.changelog_3_5),
    ReleaseNotes("3.4", LocalDate.of(2026, 12, 2), R.array.changelog_3_4),
    ReleaseNotes("3.3", LocalDate.of(2026, 11, 17), R.array.changelog_3_3),
    ReleaseNotes("3.2", LocalDate.of(2026, 11, 2), R.array.changelog_3_2),
)

/** The release notes of every version, shown inside the app (no internet needed). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChangelogScreen(versionName: String, onClose: () -> Unit) {
    BackHandler(onBack = onClose)
    val dateFormat = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(R.string.settings_changelog),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onClose, modifier = Modifier.size(Dimens.iconTarget)) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                },
                colors = androidx.compose.material3.TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.s5, vertical = Dimens.s3),
            verticalArrangement = Arrangement.spacedBy(Dimens.s4)
        ) {
            for (release in RELEASES) {
                val current = release.version == versionName
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (current) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                    )
                ) {
                    Column(Modifier.padding(Dimens.s5), verticalArrangement = Arrangement.spacedBy(Dimens.s3)) {
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                release.version + if (current) " · " + stringResource(R.string.changelog_current) else "",
                                style = MaterialTheme.typography.titleLarge,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                release.date.format(dateFormat),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        for (note in stringArrayResource(release.notes)) {
                            Row {
                                Text("•", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(Dimens.s3))
                                Text(note, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}
