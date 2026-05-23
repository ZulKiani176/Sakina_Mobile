package com.sakina.app.presentation.screens.verify

import com.sakina.app.presentation.components.library.sakinaScreenBackground

import com.sakina.app.ui.theme.SakinaColors

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun ImamApplicationFormScreen(
    onNavigateBack: () -> Unit,
    onSubmitted: () -> Unit,
    vm: ImamApplicationViewModel = hiltViewModel()
) {
    val state = vm.uiState

    LaunchedEffect(state.submitted) {
        if (state.submitted) onSubmitted()
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .sakinaScreenBackground(),
        contentAlignment = Alignment.TopCenter
    ) {
        val contentModifier = if (maxWidth < 600.dp) {
            Modifier.fillMaxSize()
        } else {
            Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp)
        }

        Column(modifier = contentModifier) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onNavigateBack) {
                    Icon(
                        Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "Back",
                        tint = SakinaColors.PrimaryGreen
                    )
                }
                Text(
                    text = "Imam application",
                    color = SakinaColors.PrimaryGreen,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp)
            ) {
                Text(
                    text = "MOSQUE DETAILS",
                    color = SakinaColors.MutedText,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = state.mosqueName,
                    onValueChange = { vm.onChange(mosqueName = it) },
                    label = { Text("Mosque name") },
                    singleLine = true,
                    isError = state.mosqueNameError != null,
                    supportingText = state.mosqueNameError?.let { { Text(it) } },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("imam_application_mosque_name_field")
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = state.mosqueAddress,
                    onValueChange = { vm.onChange(mosqueAddress = it) },
                    label = { Text("Mosque address") },
                    isError = state.mosqueAddressError != null,
                    supportingText = state.mosqueAddressError?.let { { Text(it) } },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(96.dp)
                        .testTag("imam_application_mosque_address_field")
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = state.contactPhone,
                    onValueChange = { vm.onChange(contactPhone = it) },
                    label = { Text("Contact phone") },
                    singleLine = true,
                    isError = state.contactPhoneError != null,
                    supportingText = {
                        Text(state.contactPhoneError ?: "UK format, for example 07123456789 or +447123456789")
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("imam_application_contact_phone_field")
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = state.notes,
                    onValueChange = { vm.onChange(notes = it) },
                    label = { Text("Notes for admin") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .testTag("imam_application_notes_field")
                )

                state.errorMessage?.let { error ->
                    Spacer(Modifier.height(12.dp))
                    Text(text = error, color = SakinaColors.ErrorRed, fontSize = 13.sp)
                }

                Spacer(Modifier.height(24.dp))
                Button(
                    onClick = { vm.submitApplication() },
                    enabled = state.isValid(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SakinaColors.PrimaryGreen,
                        contentColor = SakinaColors.Background
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("imam_application_submit_button")
                ) {
                    if (state.isSubmitting) {
                        CircularProgressIndicator(
                            color = SakinaColors.Background,
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Submit application", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}
