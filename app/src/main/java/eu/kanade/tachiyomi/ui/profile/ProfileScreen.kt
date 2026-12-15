package eu.kanade.tachiyomi.ui.profile

import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import dev.zacsweers.metrox.viewmodel.metroViewModel
import eu.kanade.presentation.components.AppBar
import eu.kanade.presentation.components.AppBarActions
import eu.kanade.presentation.more.settings.screen.openSettings
import eu.kanade.presentation.more.stats.ProfileScreenContent
import eu.kanade.presentation.more.stats.data.ProfileScreenState
import eu.kanade.presentation.more.stats.data.ProfileShelf
import kotlinx.coroutines.launch
import mihon.core.navigation.DownloadQueueRoute
import mihon.core.navigation.DownloadedMangaRoute
import mihon.core.navigation.LocalNavigator
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.Settings
import mihon.presentation.core.util.isTabletUi
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.screens.LoadingScreen

@Composable
fun ProfileScreen(showNavigationUp: Boolean = true) {
    val navigator = LocalNavigator.current
    val isTabletUi = isTabletUi()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val viewModel = metroViewModel<ProfileViewModel>()
    val state by viewModel.state.collectAsState()
    var showImportDialog by remember { mutableStateOf(false) }
    var importText by remember { mutableStateOf("") }
    val pickAvatar = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            viewModel.updateAvatar(uri.toString())
        }
    }

    Scaffold(
        topBar = { scrollBehavior ->
            AppBar(
                title = stringResource(MR.strings.profile_title),
                navigateUp = if (showNavigationUp) ({ navigator.pop() }) else null,
                actions = {
                    AppBarActions(
                        listOf(
                            AppBar.Action(
                                title = stringResource(MR.strings.label_settings),
                                icon = MaterialSymbols.Rounded.Settings,
                                onClick = { navigator.openSettings(twoPane = isTabletUi) },
                            ),
                        ),
                    )
                },
                scrollBehavior = scrollBehavior,
            )
        },
    ) { paddingValues ->
        when (val current = state) {
            ProfileScreenState.Loading -> LoadingScreen()
            is ProfileScreenState.Success -> ProfileScreenContent(
                state = current,
                paddingValues = paddingValues,
                onNameChange = viewModel::updateDisplayName,
                onBioChange = viewModel::updateBio,
                onAvatarChange = viewModel::updateAvatar,
                onPickAvatar = { pickAvatar.launch(arrayOf("image/*")) },
                onImportList = { showImportDialog = true },
                onShareShelf = { shelf ->
                    val intent = Intent(Intent.ACTION_SEND)
                        .setType("text/plain")
                        .putExtra(Intent.EXTRA_TEXT, shelf.shareContent)
                    context.startActivity(Intent.createChooser(intent, shelf.name))
                },
                onClickDownloads = { navigator.push(DownloadedMangaRoute) },
                onClickDownloadQueue = { navigator.push(DownloadQueueRoute) },
                onClickSettings = { navigator.openSettings(twoPane = isTabletUi) },
            )
        }
    }

    if (showImportDialog) {
        val importError = stringResource(MR.strings.profile_import_error)
        val importedLabel = stringResource(MR.strings.profile_imported)
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            title = { Text(stringResource(MR.strings.profile_import_list)) },
            text = {
                OutlinedTextField(
                    value = importText,
                    onValueChange = { importText = it },
                    label = { Text(stringResource(MR.strings.profile_import_paste)) },
                    minLines = 4,
                    maxLines = 8,
                )
            },
            confirmButton = {
                TextButton(
                    enabled = importText.isNotBlank(),
                    onClick = {
                        scope.launch {
                            val importedCount = viewModel.importList(importText)
                            val message = if (importedCount == null) {
                                importError
                            } else {
                                "$importedLabel: $importedCount"
                            }
                            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                            showImportDialog = false
                            importText = ""
                        }
                    },
                ) {
                    Text(stringResource(MR.strings.profile_import_list))
                }
            },
            dismissButton = {
                TextButton(onClick = { showImportDialog = false }) {
                    Text(stringResource(MR.strings.action_cancel))
                }
            },
        )
    }
}
