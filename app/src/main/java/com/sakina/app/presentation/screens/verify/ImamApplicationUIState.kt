package com.sakina.app.presentation.screens.verify

data class ImamApplicationUIState(
    val mosqueName: String = "",
    val mosqueAddress: String = "",
    val contactPhone: String = "",
    val notes: String = "",
    val mosqueNameError: String? = null,
    val mosqueAddressError: String? = null,
    val contactPhoneError: String? = null,
    val isSubmitting: Boolean = false,
    val submitted: Boolean = false,
    val errorMessage: String? = null
) {
    fun isValid(): Boolean {
        return mosqueName.isNotBlank() &&
                mosqueAddress.isNotBlank() &&
                contactPhone.isNotBlank() &&
                mosqueNameError == null &&
                mosqueAddressError == null &&
                contactPhoneError == null &&
                !isSubmitting
    }
}
