package ch.nthnbch.fossrec.ui

import android.content.Context
import android.content.ContextWrapper
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import ch.nthnbch.fossrec.MainViewModel
import ch.nthnbch.fossrec.R
import ch.nthnbch.fossrec.data.UpdateChecker
import ch.nthnbch.fossrec.audio.AudioRecorder
import ch.nthnbch.fossrec.data.AppLanguage
import ch.nthnbch.fossrec.data.RecorderSettings
import ch.nthnbch.fossrec.data.ThemeMode
import ch.nthnbch.fossrec.ui.theme.Dimens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: RecorderSettings,
    versionName: String,
    onChange: ((RecorderSettings) -> RecorderSettings) -> Unit,
    update: UpdateChecker.Release?,
    checking: Boolean,
    checkResult: MainViewModel.UpdateResult?,
    onCheckUpdate: () -> Unit,
    download: MainViewModel.UpdateDownload,
    onInstallUpdate: () -> Unit,
    onBack: () -> Unit
) {
    var showLegal by remember { mutableStateOf(false) }
    var showChangelog by remember { mutableStateOf(false) }
    if (showChangelog) {
        ChangelogScreen(versionName = versionName, onClose = { showChangelog = false })
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(R.string.settings),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.size(Dimens.iconTarget)) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                            modifier = Modifier.size(Dimens.icon)
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.s5),
            verticalArrangement = Arrangement.spacedBy(Dimens.s5)
        ) {
            Section(stringResource(R.string.settings_section_recording)) {
                InfoRow(Icons.Default.GraphicEq, R.string.settings_format_title, R.string.settings_format_body)
                Text(
                    stringResource(R.string.settings_split_intro),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                SplitOption(
                    icon = Icons.Default.Storage,
                    title = R.string.settings_split_size_title,
                    body = R.string.settings_split_size_body,
                    enabled = settings.splitBySize,
                    onEnabledChange = { v -> onChange { it.copy(splitBySize = v) } },
                    presets = RecorderSettings.SIZE_PRESETS_MB,
                    selected = settings.maxSizeMb,
                    unit = R.string.settings_unit_mb,
                    onSelect = { v -> onChange { it.copy(maxSizeMb = v) } },
                    footnote = stringResource(
                        R.string.settings_size_estimate, AudioRecorder.minutesForMegabytes(settings.maxSizeMb)
                    )
                )
                SplitOption(
                    icon = Icons.Default.Timer,
                    title = R.string.settings_split_duration_title,
                    body = R.string.settings_split_duration_body,
                    enabled = settings.splitByDuration,
                    onEnabledChange = { v -> onChange { it.copy(splitByDuration = v) } },
                    presets = RecorderSettings.DURATION_PRESETS_MIN,
                    selected = settings.maxDurationMinutes,
                    unit = R.string.settings_unit_min,
                    onSelect = { v -> onChange { it.copy(maxDurationMinutes = v) } }
                )
                Text(
                    stringResource(R.string.settings_split_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Section(stringResource(R.string.settings_section_security)) {
                LockOption(enabled = settings.lockEnabled, onEnabledChange = { v -> onChange { it.copy(lockEnabled = v) } })
                InfoRow(Icons.Default.WifiOff, R.string.settings_local_title, R.string.settings_local_body)
                InfoRow(Icons.Default.Storage, R.string.settings_storage_title, R.string.settings_storage_body)
                InfoRow(Icons.Default.VisibilityOff, R.string.settings_metadata_title, R.string.settings_metadata_body)
                InfoRow(Icons.Default.Key, R.string.settings_permissions_title, R.string.settings_permissions_body)
            }

            Section(stringResource(R.string.settings_section_appearance)) {
                ChoiceOption(
                    icon = Icons.Default.DarkMode,
                    title = R.string.settings_theme_title,
                    body = R.string.settings_theme_body,
                    options = listOf(
                        ThemeMode.AUTO to stringResource(R.string.theme_auto),
                        ThemeMode.LIGHT to stringResource(R.string.theme_light),
                        ThemeMode.DARK to stringResource(R.string.theme_dark)
                    ),
                    selected = settings.themeMode,
                    onSelect = { v -> onChange { it.copy(themeMode = v) } }
                )
                ChoiceOption(
                    icon = Icons.Default.Language,
                    title = R.string.settings_language_title,
                    body = R.string.settings_language_body,
                    options = listOf(
                        AppLanguage.SYSTEM to stringResource(R.string.language_system),
                        AppLanguage.ENGLISH to "English",
                        AppLanguage.FRENCH to "Français",
                        AppLanguage.GERMAN to "Deutsch",
                        AppLanguage.ITALIAN to "Italiano",
                        AppLanguage.SPANISH to "Español"
                    ),
                    selected = settings.language,
                    onSelect = { v -> onChange { it.copy(language = v) } }
                )
            }

            Section(stringResource(R.string.settings_section_tips)) {
                InfoRow(Icons.Default.Refresh, R.string.settings_refresh_title, R.string.settings_refresh_body)
                InfoRow(Icons.Default.SwipeLeft, R.string.settings_swipe_title, R.string.settings_swipe_body)
                InfoRow(Icons.Default.Widgets, R.string.settings_widget_title, R.string.settings_widget_body)
            }

            Section(stringResource(R.string.settings_section_updates)) {
                UpdateOption(
                    enabled = settings.updateCheckEnabled,
                    onEnabledChange = { v ->
                        onChange { it.copy(updateCheckEnabled = v) }
                        if (v) onCheckUpdate()
                    },
                    update = update,
                    checking = checking,
                    result = checkResult,
                    onCheck = onCheckUpdate,
                    download = download,
                    onInstall = onInstallUpdate
                )
                InfoRow(
                    Icons.Default.NewReleases, R.string.settings_changelog_title, R.string.settings_changelog_body,
                    modifier = Modifier.clickable { showChangelog = true }
                )
            }

            Section(stringResource(R.string.settings_section_legal)) {
                InfoRow(
                    Icons.Default.Gavel, R.string.settings_legal_title, R.string.settings_legal_body,
                    modifier = Modifier.clickable { showLegal = true }
                )
            }

            Section(stringResource(R.string.settings_section_about)) {
                Text(
                    stringResource(R.string.app_name) + " · " + stringResource(R.string.settings_version, versionName),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(Dimens.s6))
        }
    }

    if (showLegal) {
        AlertDialog(
            onDismissRequest = { showLegal = false },
            title = { Text(stringResource(R.string.disclaimer_heading)) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    Text(stringResource(R.string.disclaimer_body), style = MaterialTheme.typography.bodyMedium)
                }
            },
            confirmButton = {
                TextButton(onClick = { showLegal = false }) { Text(stringResource(R.string.close)) }
            }
        )
    }
}

@Composable
private fun Section(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(Dimens.s4)) {
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary
        )
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(Dimens.s5),
                verticalArrangement = Arrangement.spacedBy(Dimens.s5),
                content = content
            )
        }
    }
}

@Composable
private fun InfoRow(
    icon: ImageVector,
    title: Int,
    body: Int,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Dimens.s4)) {
        SettingIcon(icon)
        Column(verticalArrangement = Arrangement.spacedBy(Dimens.s1)) {
            Text(stringResource(title), style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SettingIcon(icon: ImageVector) {
    Icon(
        icon,
        contentDescription = null,
        modifier = Modifier.size(Dimens.icon),
        tint = MaterialTheme.colorScheme.primary
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SplitOption(
    icon: ImageVector,
    title: Int,
    body: Int,
    enabled: Boolean,
    onEnabledChange: (Boolean) -> Unit,
    presets: List<Int>,
    selected: Int,
    unit: Int,
    onSelect: (Int) -> Unit,
    footnote: String? = null
) {
    Column(verticalArrangement = Arrangement.spacedBy(Dimens.s4)) {
        Row(horizontalArrangement = Arrangement.spacedBy(Dimens.s4), verticalAlignment = Alignment.CenterVertically) {
            SettingIcon(icon)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Dimens.s1)) {
                Text(stringResource(title), style = MaterialTheme.typography.titleMedium)
                Text(
                    stringResource(body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(checked = enabled, onCheckedChange = onEnabledChange)
        }
        if (enabled) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(Dimens.s3),
                verticalArrangement = Arrangement.spacedBy(Dimens.s3),
                modifier = Modifier.padding(start = Dimens.icon + Dimens.s4)
            ) {
                presets.forEach { value ->
                    FilterChip(
                        selected = value == selected,
                        onClick = { onSelect(value) },
                        label = { Text(stringResource(unit, value), style = MaterialTheme.typography.labelLarge) },
                        modifier = Modifier.heightIn(min = Dimens.s6 + Dimens.s2)
                    )
                }
            }
            if (footnote != null) {
                Text(
                    footnote,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = Dimens.icon + Dimens.s4)
                )
            }
        }
    }
}

@Composable
private fun LockOption(enabled: Boolean, onEnabledChange: (Boolean) -> Unit) {
    val context = LocalContext.current
    val authenticators = BiometricManager.Authenticators.BIOMETRIC_STRONG or
        BiometricManager.Authenticators.DEVICE_CREDENTIAL
    val available = remember {
        BiometricManager.from(context).canAuthenticate(authenticators) == BiometricManager.BIOMETRIC_SUCCESS
    }
    val title = stringResource(R.string.lock_disable_title)
    val subtitle = stringResource(R.string.lock_disable_subtitle)

    Row(horizontalArrangement = Arrangement.spacedBy(Dimens.s4), verticalAlignment = Alignment.CenterVertically) {
        SettingIcon(Icons.Default.Fingerprint)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Dimens.s1)) {
            Text(stringResource(R.string.settings_lock_title), style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(if (available) R.string.settings_lock_body else R.string.settings_lock_unavailable),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = enabled && available,
            enabled = available,
            onCheckedChange = { wantOn ->
                val activity = context.findFragmentActivity()
                if (wantOn || activity == null) {
                    onEnabledChange(wantOn)
                } else {
                    // Turning the lock off requires proving it is you.
                    val callback = object : BiometricPrompt.AuthenticationCallback() {
                        override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                            onEnabledChange(false)
                        }
                    }
                    val info = BiometricPrompt.PromptInfo.Builder()
                        .setTitle(title)
                        .setSubtitle(subtitle)
                        .setAllowedAuthenticators(authenticators)
                        .build()
                    BiometricPrompt(activity, ContextCompat.getMainExecutor(activity), callback).authenticate(info)
                }
            }
        )
    }
}

@Composable
private fun UpdateOption(
    enabled: Boolean,
    onEnabledChange: (Boolean) -> Unit,
    update: UpdateChecker.Release?,
    checking: Boolean,
    result: MainViewModel.UpdateResult?,
    onCheck: () -> Unit,
    download: MainViewModel.UpdateDownload,
    onInstall: () -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(Dimens.s4), verticalAlignment = Alignment.CenterVertically) {
        SettingIcon(Icons.Default.SystemUpdate)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Dimens.s1)) {
            Text(stringResource(R.string.settings_update_title), style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(R.string.settings_update_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(checked = enabled, onCheckedChange = onEnabledChange)
    }
    if (enabled) {
        val status = when {
            download is MainViewModel.UpdateDownload.Downloading -> updateProgressLabel(download)
            download is MainViewModel.UpdateDownload.NeedsPermission -> stringResource(R.string.update_permission)
            download is MainViewModel.UpdateDownload.Failed -> stringResource(R.string.update_download_error)
            checking -> stringResource(R.string.update_checking)
            update != null -> stringResource(R.string.update_version_available, update.version)
            result == MainViewModel.UpdateResult.UP_TO_DATE -> stringResource(R.string.update_uptodate)
            result == MainViewModel.UpdateResult.FAILED -> stringResource(R.string.update_error)
            else -> null
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(Dimens.s3),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = Dimens.icon + Dimens.s4)
        ) {
            if (update != null) {
                Button(
                    onClick = onInstall,
                    enabled = download !is MainViewModel.UpdateDownload.Downloading
                ) { Text(stringResource(R.string.update_install)) }
            } else {
                OutlinedButton(onClick = onCheck, enabled = !checking) { Text(stringResource(R.string.update_check)) }
            }
            if (status != null) {
                Text(status, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

private tailrec fun Context.findFragmentActivity(): FragmentActivity? = when (this) {
    is FragmentActivity -> this
    is ContextWrapper -> baseContext.findFragmentActivity()
    else -> null
}

/** A setting with one choice among a few, shown as chips. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun <T> ChoiceOption(
    icon: ImageVector,
    title: Int,
    body: Int,
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(Dimens.s4)) {
        InfoRow(icon, title, body)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(Dimens.s3),
            verticalArrangement = Arrangement.spacedBy(Dimens.s3),
            modifier = Modifier.padding(start = Dimens.icon + Dimens.s4)
        ) {
            options.forEach { (value, label) ->
                FilterChip(
                    selected = value == selected,
                    onClick = { onSelect(value) },
                    label = { Text(label, style = MaterialTheme.typography.labelLarge) },
                    modifier = Modifier.heightIn(min = Dimens.s6 + Dimens.s2)
                )
            }
        }
    }
}
