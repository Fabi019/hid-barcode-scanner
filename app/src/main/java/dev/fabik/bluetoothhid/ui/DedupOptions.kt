package dev.fabik.bluetoothhid.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import dev.fabik.bluetoothhid.R
import dev.fabik.bluetoothhid.utils.PreferenceStore
import dev.fabik.bluetoothhid.utils.rememberPreference

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DedupOptionsModal() {
    var dedupEnabled by rememberPreference(PreferenceStore.DEDUP_ENABLED)

    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showSheet by rememberSaveable { mutableStateOf(false) }

    ButtonPreference(
        title = stringResource(R.string.dedup_handling),
        desc = stringResource(R.string.dedup_handling_desc),
        icon = Icons.Default.FilterAlt,
        onClick = { showSheet = true },
        extra = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                VerticalDivider(
                    Modifier
                        .height(32.dp)
                        .padding(horizontal = 24.dp)
                )
                Switch(dedupEnabled, onCheckedChange = {
                    dedupEnabled = it
                }, modifier = Modifier.semantics(mergeDescendants = true) {
                    stateDescription =
                        "Duplicate handling is ${if (dedupEnabled) "On" else "Off"}"
                })
            }
        }
    )

    if (showSheet) {
        ModalBottomSheet(
            sheetState = state,
            onDismissRequest = { showSheet = false },
            content = {
                DedupOptionsContent()
            }
        )
    }
}

@Composable
fun DedupOptionsContent() {
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Text(
            stringResource(R.string.dedup_handling),
            style = MaterialTheme.typography.titleLarge,
        )

        AdvancedEnumSelectionOption(
            stringResource(R.string.dedup_strategy),
            stringArrayResource(R.array.dedup_strategy_values),
            PreferenceStore.DEDUP_STRATEGY
        )

        AdvancedSliderOption(
            stringResource(R.string.dedup_recent_count),
            1 to 50,
            PreferenceStore.DEDUP_RECENT_COUNT
        )

        Spacer(Modifier.height(12.dp))
    }
}
