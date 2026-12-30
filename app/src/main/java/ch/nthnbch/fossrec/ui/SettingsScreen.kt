package ch.nthnbch.fossrec.ui

import android.Manifest
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import ch.nthnbch.fossrec.MainViewModel
import ch.nthnbch.fossrec.R
import ch.nthnbch.fossrec.UpdateJob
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
    val context = LocalContext.current
    val notifications = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
    var showLegal by remember { mutableStateOf(false) }
    var showPrivacy by remember { mutableStateOf(false) }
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
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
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
                val system = stringResource(R.string.settings_system)
                SettingsChoice(
                    stringResource(R.string.settings_theme_title),
                    listOf(ThemeMode.AUTO to system, ThemeMode.LIGHT to stringResource(R.string.theme_light), ThemeMode.DARK to stringResource(R.string.theme_dark)),
                    settings.themeMode
                ) { v -> onChange { it.copy(themeMode = v) } }
                SettingsChoice(
                    stringResource(R.string.settings_language_title),
                    listOf(
                        AppLanguage.SYSTEM to system,
                        AppLanguage.ENGLISH to "English",
                        AppLanguage.FRENCH to "Français",
                        AppLanguage.GERMAN to "Deutsch",
                        AppLanguage.SPANISH to "Español",
                        AppLanguage.ITALIAN to "Italiano"
                    ),
                    settings.language
                ) { v -> onChange { it.copy(language = v) } }
            }

            SettingsGroup(stringResource(R.string.settings_section_recording)) {
                SettingsInfo(stringResource(R.string.settings_format_title), stringResource(R.string.settings_format_body))
                SettingsToggle(
                    stringResource(R.string.settings_split_size_title), stringResource(R.string.settings_split_size_body), settings.splitBySize
                ) { v -> onChange { it.copy(splitBySize = v) } }
                if (settings.splitBySize) {
                    SettingsChoice(
                        null, RecorderSettings.SIZE_PRESETS_MB.map { it to stringResource(R.string.settings_unit_mb, it) }, settings.maxSizeMb,
                        note = stringResource(R.string.settings_size_estimate, AudioRecorder.minutesForMegabytes(settings.maxSizeMb))
                    ) { v -> onChange { it.copy(maxSizeMb = v) } }
                }
                SettingsToggle(
                    stringResource(R.string.settings_split_duration_title), stringResource(R.string.settings_split_duration_body), settings.splitByDuration
                ) { v -> onChange { it.copy(splitByDuration = v) } }
                if (settings.splitByDuration) {
                    SettingsChoice(
                        null, RecorderSettings.DURATION_PRESETS_MIN.map { it to stringResource(R.string.settings_unit_min, it) }, settings.maxDurationMinutes,
                        note = if (settings.splitBySize) stringResource(R.string.settings_split_note) else null
                    ) { v -> onChange { it.copy(maxDurationMinutes = v) } }
                }
                SettingsNav(stringResource(R.string.settings_legal_title)) { showLegal = true }
            }

            SettingsGroup(stringResource(R.string.settings_section_security)) {
                LockOption(enabled = settings.lockEnabled, onEnabledChange = { v -> onChange { it.copy(lockEnabled = v) } })
                SettingsNav(stringResource(R.string.settings_privacy_title), stringResource(R.string.settings_privacy_body)) { showPrivacy = true }
            }

            SettingsGroup(stringResource(R.string.settings_section_updates)) {
                UpdateOption(versionName, update, checking, checkResult, onCheckUpdate, download, onInstallUpdate)
                SettingsToggle(stringResource(R.string.settings_update_auto), stringResource(R.string.settings_update_auto_hint), settings.updateCheckEnabled) { v ->
                    onChange { it.copy(updateCheckEnabled = v) }
                    UpdateJob.apply(context, v)
                    if (v) {
                        onCheckUpdate()
                        if (Build.VERSION.SDK_INT >= 33) notifications.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }
                SettingsNav(stringResource(R.string.settings_changelog)) { showChangelog = true }
                val uri = LocalUriHandler.current
                SettingsNav(stringResource(R.string.settings_source), REPO_URL.removePrefix("https://")) { runCatching { uri.openUri(REPO_URL) } }
            }
        }
    }

    if (showPrivacy) {
        AlertDialog(
            onDismissRequest = { showPrivacy = false },
            title = { Text(stringResource(R.string.settings_privacy_title)) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(Dimens.f13)) {
                    PRIVACY.forEach { (title, body) ->
                        Column {
                            Text(stringResource(title), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                            Text(stringResource(body), style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showPrivacy = false }) { Text(stringResource(R.string.close)) }
            }
        )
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

private const val REPO_URL = "https://github.com/nthnbch/Recordium"

private val PRIVACY = listOf(
    R.string.settings_local_title to R.string.settings_local_body,
    R.string.settings_section_updates to R.string.settings_update_body,
    R.string.settings_storage_title to R.string.settings_storage_body,
    R.string.settings_metadata_title to R.string.settings_metadata_body,
    R.string.settings_permissions_title to R.string.settings_permissions_body
)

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

/** The installed version, and what GitHub has newer. GitHub is only asked when the button is tapped, or at launch when the automatic check is on. */
@Composable
private fun UpdateOption(
    versionName: String,
    update: UpdateChecker.Release?,
    checking: Boolean,
    result: MainViewModel.UpdateResult?,
    onCheck: () -> Unit,
    download: MainViewModel.UpdateDownload,
    onInstall: () -> Unit
) = SettingsInfo {
    SettingsTitle(stringResource(R.string.settings_version, versionName))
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
    when {
        checking -> SettingsProgress()
        download is MainViewModel.UpdateDownload.Downloading -> SettingsProgress(download.percent.takeIf { it >= 0 }?.let { it / 100f })
        update != null -> SettingsButton(stringResource(R.string.update_install), primary = true, onClick = onInstall)
        else -> SettingsButton(stringResource(R.string.update_check), onClick = onCheck)
    }
}

private tailrec fun Context.findFragmentActivity(): FragmentActivity? = when (this) {
    is FragmentActivity -> this
    is ContextWrapper -> baseContext.findFragmentActivity()
    else -> null
}
