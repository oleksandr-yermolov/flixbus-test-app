package com.flixbus.testapp.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import flixbustestapp.shared.generated.resources.Res
import flixbustestapp.shared.generated.resources.app_title
import flixbustestapp.shared.generated.resources.departure_description
import flixbustestapp.shared.generated.resources.departure_description_delayed
import flixbustestapp.shared.generated.resources.expected_time
import flixbustestapp.shared.generated.resources.load_failed
import flixbustestapp.shared.generated.resources.no_departures
import flixbustestapp.shared.generated.resources.refresh_departures
import flixbustestapp.shared.generated.resources.refresh_failed
import flixbustestapp.shared.generated.resources.retry
import flixbustestapp.shared.generated.resources.times_in_zone
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private val BrandGreen = Color(0xFF97D700)

@Composable
fun TimetableScreen(viewModel: TimetableViewModel = koinViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    TimetableScreen(
        state = state,
        onRefresh = viewModel::refresh,
        onRefreshErrorShown = viewModel::onRefreshErrorShown,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimetableScreen(
    state: TimetableUiState,
    onRefresh: () -> Unit,
    onRefreshErrorShown: () -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val refreshFailedMessage = stringResource(Res.string.refresh_failed)
    val refreshFailed = (state as? TimetableUiState.Content)?.refreshFailed == true

    LaunchedEffect(refreshFailed) {
        if (refreshFailed) {
            snackbarHostState.showSnackbar(refreshFailedMessage)
            onRefreshErrorShown()
        }
    }

    Scaffold(
        topBar = {
            // Not TopAppBar: its fixed height clips a wrapped station name at large text sizes.
            Surface(color = BrandGreen, contentColor = Color.White) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(TopAppBarDefaults.windowInsets)
                        .heightIn(min = 64.dp)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.Center,
                ) {
                    Title(state)
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        val modifier = Modifier.fillMaxSize().padding(padding)
        when (state) {
            TimetableUiState.Loading -> Box(modifier, contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            TimetableUiState.Error -> LoadError(onRetry = onRefresh, modifier = modifier)
            is TimetableUiState.Content -> PullToRefreshBox(
                isRefreshing = state.isRefreshing,
                onRefresh = onRefresh,
                modifier = modifier,
            ) {
                DepartureList(state.departures, onRefresh)
            }
        }
    }
}

@Composable
private fun Title(state: TimetableUiState) {
    if (state !is TimetableUiState.Content) {
        Text(
            text = stringResource(Res.string.app_title),
            style = MaterialTheme.typography.titleLarge
        )
        return
    }
    Text(
        text = state.stationName,
        style = MaterialTheme.typography.titleLarge
    )
    Text(
        text = stringResource(Res.string.times_in_zone, state.timeZoneId),
        style = MaterialTheme.typography.bodySmall,
    )
}

@Composable
private fun DepartureList(departures: List<DepartureUiModel>, onRefresh: () -> Unit) {
    // Screen readers can't do the pull gesture, so every item also offers refresh as an action.
    val refreshLabel = stringResource(Res.string.refresh_departures)
    val refreshActions = remember(refreshLabel, onRefresh) {
        listOf(CustomAccessibilityAction(refreshLabel) { onRefresh(); true })
    }
    LazyColumn(Modifier.fillMaxSize()) {
        if (departures.isEmpty()) {
            item {
                Text(
                    text = stringResource(Res.string.no_departures),
                    modifier = Modifier
                        .fillParentMaxSize()
                        .wrapContentSize()
                        .semantics { customActions = refreshActions },
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        items(departures, key = { it.id }) { departure ->
            DepartureRow(departure, refreshActions)
            HorizontalDivider()
        }
    }
}

@Composable
private fun DepartureRow(departure: DepartureUiModel, accessibilityActions: List<CustomAccessibilityAction>) {
    val description = with(departure) {
        delayedDepartureTime
            ?.let { stringResource(Res.string.departure_description_delayed, lineCode, direction, departureTime, it) }
            ?: stringResource(Res.string.departure_description, lineCode, direction, departureTime)
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clearAndSetSemantics {
                contentDescription = description
                customActions = accessibilityActions
            }
            .padding(
                horizontal = 16.dp,
                vertical = 12.dp
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = departure.direction,
                style = MaterialTheme.typography.bodyLarge,
                color = Color.Black,
            )
            Text(
                text = departure.lineCode,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.width(16.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = departure.departureTime,
                style = MaterialTheme.typography.titleMedium
            )
            departure.delayedDepartureTime?.let {
                Text(
                    text = stringResource(Res.string.expected_time, it),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

@Composable
private fun LoadError(onRetry: () -> Unit, modifier: Modifier) {
    Column(
        modifier = modifier.padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(Res.string.load_failed),
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.padding(8.dp))
        Button(
            onClick = onRetry,
            colors = ButtonDefaults.buttonColors(
                containerColor = BrandGreen,
                contentColor = Color.White
            ),
        ) {
            Text(
                text = stringResource(Res.string.retry)
            )
        }
    }
}
