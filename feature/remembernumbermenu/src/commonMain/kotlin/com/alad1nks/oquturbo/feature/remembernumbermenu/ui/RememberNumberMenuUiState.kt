package com.alad1nks.oquturbo.feature.remembernumbermenu.ui

internal enum class SprintMode(val digits: String?) {
    Classic("0123456789"),
    Binary("01"),
    Custom(null),
}

internal data class RememberNumberMenuUiState(
    val mode: SprintMode = SprintMode.Classic,
    val customOptionsDialog: CustomOptionsDialog = CustomOptionsDialog(),
    val themeIcon: ThemeIcon = ThemeIcon(),
) {
    data class CustomOptionsDialog(
        val maxLength: Int = 4,
        val digitsAvailability: List<Boolean> = List(10) { true },
        val show: Boolean = false,
    )

    data class ThemeIcon(
        val darkTheme: Boolean = false,
        val show: Boolean = false,
    )
}
