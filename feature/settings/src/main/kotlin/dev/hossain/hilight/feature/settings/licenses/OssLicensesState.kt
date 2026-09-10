package dev.hossain.hilight.feature.settings.licenses

import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState

sealed interface OssLicensesEvent : CircuitUiEvent {
    data object NavigateBack : OssLicensesEvent
}

data class OssLicenseItem(
    val name: String,
    val developer: String,
    val licenseType: String,
    val licenseText: String,
    val url: String? = null,
)

data class OssLicensesState(
    val licenses: List<OssLicenseItem>,
    val eventSink: (OssLicensesEvent) -> Unit = {},
) : CircuitUiState
