package org.yellowdramatic.pixelhem

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
internal fun limitHint(issue: LimitIssue, max: String): String =
    when (issue) {
        LimitIssue.WIDTH -> stringResource(R.string.width_error)
        LimitIssue.HEIGHT -> stringResource(R.string.height_error)
        LimitIssue.AREA -> stringResource(R.string.area_error)
        LimitIssue.MINIMUM -> stringResource(R.string.min_error)
        LimitIssue.MAXIMUM -> stringResource(R.string.max_error)
        LimitIssue.RANGE -> stringResource(R.string.range_error, max.trim())
    }

private enum class Notice(val label: Int, val asset: String) {
    Project(R.string.project_license, "notices/GPL-3.0.txt"),
    Components(R.string.component_license, "notices/Apache-2.0.txt"),
    Font(R.string.font_license, "OFL.txt"),
}

@Composable
private fun Section(title: Int) {
    Text(
        stringResource(title),
        Modifier.semantics { heading() },
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.primary,
    )
}

@Composable
internal fun About(close: () -> Unit) {
    val context = LocalContext.current
    val version =
        remember(context) {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty()
        }
    val policyScroll = rememberLazyListState()
    var selected by rememberSaveable { mutableStateOf<Notice?>(null) }
    val notice = selected
    val back = { if (notice != null) selected = null else close() }
    BackHandler(onBack = back)
    Scaffold { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().padding(horizontal = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                Modifier.widthIn(max = 480.dp).fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(onClick = back) { Text(stringResource(R.string.back_label)) }
                Text(
                    stringResource(R.string.about),
                    Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            if (notice == null) {
                LazyColumn(
                    Modifier.widthIn(max = 480.dp).fillMaxWidth(),
                    state = policyScroll,
                    contentPadding = PaddingValues(vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item { Text(stringResource(R.string.about_version, version)) }
                    item { Section(R.string.privacy_title) }
                    items(
                        listOf(
                            R.string.policy_editing_title to R.string.policy_editing,
                            R.string.policy_storage_title to R.string.policy_storage,
                            R.string.policy_files_title to R.string.policy_files,
                            R.string.policy_contact_title to R.string.policy_contact,
                            R.string.policy_email_title to R.string.policy_email,
                        )
                    ) { (title, body) ->
                        Column {
                            Text(
                                stringResource(title),
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(stringResource(body))
                        }
                    }
                    item { Section(R.string.license_title) }
                    items(Notice.entries) { entry ->
                        OutlinedButton(
                            onClick = { selected = entry },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(stringResource(entry.label))
                        }
                    }
                }
            } else {
                val failure = stringResource(R.string.license_error)
                val paragraphs by
                    produceState<List<String>>(emptyList(), notice) {
                        value =
                            withContext(Dispatchers.IO) {
                                try {
                                    context.assets
                                        .open(notice.asset)
                                        .bufferedReader()
                                        .use { it.readText() }
                                        .split("\n\n")
                                        .filter { it.isNotBlank() }
                                } catch (_: IOException) {
                                    listOf(failure)
                                }
                            }
                    }
                LazyColumn(
                    Modifier.widthIn(max = 480.dp).fillMaxWidth(),
                    contentPadding = PaddingValues(vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item { Section(notice.label) }
                    items(paragraphs) { Text(it, style = MaterialTheme.typography.bodyMedium) }
                }
            }
        }
    }
}
