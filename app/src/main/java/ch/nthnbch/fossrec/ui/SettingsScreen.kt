package ch.nthnbch.fossrec.ui

import android.content.Context
import android.content.ContextWrapper
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import ch.nthnbch.fossrec.MainViewModel
import ch.nthnbch.fossrec.R
import ch.nthnbch.fossrec.data.UpdateChecker
import ch.nthnbch.fossrec.audio.AudioRecorder
import ch.nthnbch.fossrec.data.AppLanguage
import ch.nthnbch.fossrec.data.RecorderSettings
import ch.nthnbch.fossrec.data.ThemeMode
import ch.nthnbch.fossrec.ui.theme.BrandTitle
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
                    Text(stringResource(R.string.settings), style = BrandTitle)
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
                .padding(horizontal = Dimens.f21)
                .padding(bottom = Dimens.f34)
        ) {
            SettingsGroup(stringResource(R.string.settings_section_appearance)) {
                SettingsInfo(stringResource(R.string.settings_theme_title), stringResource(R.string.settings_theme_body))
                SettingsChips(
                    listOf(
                        ThemeMode.AUTO to stringResource(R.string.theme_auto),
                        ThemeMode.LIGHT to stringResource(R.string.theme_light),
                        ThemeMode.DARK to stringResource(R.string.theme_dark)
                    ),
                    settings.themeMode
                ) { v -> onChange { it.copy(themeMode = v) } }
                SettingsInfo(stringResource(R.string.settings_language_title), stringResource(R.string.settings_language_body))
                SettingsChips(
                    listOf(
                        AppLanguage.SYSTEM to stringResource(R.string.language_system),
                        AppLanguage.ENGLISH to "English",
                        AppLanguage.FRENCH to "Français",
                        AppLanguage.GERMAN to "Deutsch",
                        AppLanguage.ITALIAN to "Italiano",
                        AppLanguage.SPANISH to "Español"
                    ),
                    settings.language
                ) { v -> onChange { it.copy(language = v) } }
            }

            SettingsGroup(stringResource(R.string.settings_section_recording)) {
                Info(R.string.settings_format_title, R.string.settings_format_body)
                SettingsInfo { SettingsNote(stringResource(R.string.settings_split_intro)) }
                SettingsToggle(
                    stringResource(R.string.settings_split_size_title), stringResource(R.string.settings_split_size_body), settings.splitBySize
                ) { v -> onChange { it.copy(splitBySize = v) } }
                if (settings.splitBySize) {
                    SettingsChips(RecorderSettings.SIZE_PRESETS_MB.map { it to stringResource(R.string.settings_unit_mb, it) }, settings.maxSizeMb) { v ->
                        onChange { it.copy(maxSizeMb = v) }
                    }
                    SettingsInfo {
                        SettingsNote(stringResource(R.string.settings_size_estimate, AudioRecorder.minutesForMegabytes(settings.maxSizeMb)))
                    }
                }
                SettingsToggle(
                    stringResource(R.string.settings_split_duration_title), stringResource(R.string.settings_split_duration_body), settings.splitByDuration
                ) { v -> onChange { it.copy(splitByDuration = v) } }
                if (settings.splitByDuration) {
                    SettingsChips(RecorderSettings.DURATION_PRESETS_MIN.map { it to stringResource(R.string.settings_unit_min, it) }, settings.maxDurationMinutes) { v ->
                        onChange { it.copy(maxDurationMinutes = v) }
                    }
                }
                SettingsInfo { SettingsNote(stringResource(R.string.settings_split_note)) }
            }

            SettingsGroup(stringResource(R.string.settings_section_security)) {
                LockOption(enabled = settings.lockEnabled, onEnabledChange = { v -> onChange { it.copy(lockEnabled = v) } })
                Info(R.string.settings_local_title, R.string.settings_local_body)
                Info(R.string.settings_storage_title, R.string.settings_storage_body)
                Info(R.string.settings_metadata_title, R.string.settings_metadata_body)
                Info(R.string.settings_permissions_title, R.string.settings_permissions_body)
            }

            SettingsGroup(stringResource(R.string.settings_section_tips)) {
                Info(R.string.settings_refresh_title, R.string.settings_refresh_body)
                Info(R.string.settings_swipe_title, R.string.settings_swipe_body)
                Info(R.string.settings_widget_title, R.string.settings_widget_body)
            }

            SettingsGroup(stringResource(R.string.settings_section_updates)) {
                UpdateOption(settings.updateCheckEnabled, versionName, update, checking, checkResult, onCheckUpdate, download, onInstallUpdate)
                SettingsToggle(stringResource(R.string.settings_update_title), stringResource(R.string.settings_update_body), settings.updateCheckEnabled) { v ->
                    onChange { it.copy(updateCheckEnabled = v) }
                    if (v) onCheckUpdate()
                }
                SettingsNav(stringResource(R.string.settings_changelog_title), stringResource(R.string.settings_changelog_body)) { showChangelog = true }
            }

            SettingsGroup(stringResource(R.string.settings_section_legal)) {
                SettingsNav(stringResource(R.string.settings_legal_title), stringResource(R.string.settings_legal_body)) { showLegal = true }
            }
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
private fun Info(title: Int, body: Int) = SettingsInfo(stringResource(title), stringResource(body))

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

    SettingsToggle(
        stringResource(R.string.settings_lock_title),
        stringResource(if (available) R.string.settings_lock_body else R.string.settings_lock_unavailable),
        checked = enabled && available,
        enabled = available
    ) { wantOn ->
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
}

/** The installed version, and what GitHub has newer. Nothing is asked to GitHub while the check is off. */
@Composable
private fun UpdateOption(
    enabled: Boolean,
    versionName: String,
    update: UpdateChecker.Release?,
    checking: Boolean,
    result: MainViewModel.UpdateResult?,
    onCheck: () -> Unit,
    download: MainViewModel.UpdateDownload,
    onInstall: () -> Unit
) = SettingsInfo {
    Text(stringResource(R.string.settings_version, versionName), style = MaterialTheme.typography.bodyLarge)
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
        if (status != null) {
            SettingsNote(
                status,
                error = download is MainViewModel.UpdateDownload.Failed || (update == null && !checking && result == MainViewModel.UpdateResult.FAILED)
            )
        }
        val below = Modifier.padding(top = Dimens.f8)
        when {
            checking || download is MainViewModel.UpdateDownload.Downloading -> LinearProgressIndicator(below.fillMaxWidth())
            update != null -> Button(onInstall, below) { Text(stringResource(R.string.update_install)) }
            else -> OutlinedButton(onCheck, below) { Text(stringResource(R.string.update_check)) }
        }
    }
}

private tailrec fun Context.findFragmentActivity(): FragmentActivity? = when (this) {
    is FragmentActivity -> this
    is ContextWrapper -> baseContext.findFragmentActivity()
    else -> null
}
