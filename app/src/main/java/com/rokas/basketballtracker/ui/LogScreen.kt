package com.rokas.basketballtracker.ui

import androidx.compose.runtime.Composable

@Composable
fun LogScreenContent(state: TrackerUiState, viewModel: BasketballTrackerViewModel) {
    if (state.activeSession == null) {
        LogStartTab(state, viewModel)
    } else {
        ActiveSessionTab(state, viewModel)
    }
}
