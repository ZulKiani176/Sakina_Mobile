package com.sakina.app.presentation.screens.tasbeeh

import com.sakina.app.presentation.components.library.sakinaScreenBackground

import com.sakina.app.ui.theme.SakinaColors

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.sakina.app.data.tasbeeh.DhikrType
import com.sakina.app.presentation.components.library.PremiumCard
import com.sakina.app.presentation.components.library.QuietSectionHeader
import com.sakina.app.presentation.components.library.SakinaTopBar

@Composable
fun TasbeehScreen(
    onOpenDrawer: () -> Unit,
    onNavigateToHistory: () -> Unit,
    vm: TasbeehViewModel = hiltViewModel()
) {
    val state = vm.uiState

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .sakinaScreenBackground()
    ) {
        if (maxWidth < 600.dp) {
            TasbeehPhoneLayout(
                state = state,
                vm = vm,
                onOpenDrawer = onOpenDrawer,
                onNavigateToHistory = onNavigateToHistory
            )
        } else {
            TasbeehTabletLayout(
                state = state,
                vm = vm,
                onOpenDrawer = onOpenDrawer,
                onNavigateToHistory = onNavigateToHistory
            )
        }
    }
}

@Composable
private fun TasbeehPhoneLayout(
    state: TasbeehUIState,
    vm: TasbeehViewModel,
    onOpenDrawer: () -> Unit,
    onNavigateToHistory: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item { TasbeehTopBar(onOpenDrawer, onNavigateToHistory) }
        item { DhikrSection(state, vm) }
        item { CounterCard(state, vm, buttonSize = 180.dp) }
        item { TargetSection(state, vm) }
        item { ControlsRow(state, vm) }
        messagesAndCompletion(state, vm)
    }
}

@Composable
private fun TasbeehTabletLayout(
    state: TasbeehUIState,
    vm: TasbeehViewModel,
    onOpenDrawer: () -> Unit,
    onNavigateToHistory: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        TasbeehTopBar(onOpenDrawer, onNavigateToHistory)
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState())
            ) {
                DhikrSection(state, vm, horizontalPadding = 0.dp)
                TargetSection(state, vm, horizontalPadding = 0.dp)
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.Center
            ) {
                CounterCard(state, vm, buttonSize = 200.dp, horizontalPadding = 0.dp)
                ControlsRow(state, vm, horizontalPadding = 0.dp)
                state.savedMessage?.let { message ->
                    Text(
                        text = message,
                        color = SakinaColors.SuccessGreen,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
                state.errorMessage?.let { error ->
                    Text(
                        text = error,
                        color = SakinaColors.ErrorRed,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
                if (state.isComplete) {
                    Button(
                        onClick = { vm.resetSession() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SakinaColors.PrimaryGreen,
                            contentColor = SakinaColors.Background
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                            .height(52.dp)
                    ) {
                        Text(text = "Start another session", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun TasbeehTopBar(
    onOpenDrawer: () -> Unit,
    onNavigateToHistory: () -> Unit
) {
    SakinaTopBar(
        title = "Tasbeeh",
        onOpenDrawer = onOpenDrawer,
        action = {
        OutlinedButton(onClick = onNavigateToHistory) {
            Text(text = "History", color = SakinaColors.PrimaryGreen)
        }
        }
    )
}

@Composable
private fun DhikrSection(
    state: TasbeehUIState,
    vm: TasbeehViewModel,
    horizontalPadding: Dp = 24.dp
) {
    Column(modifier = Modifier.padding(horizontal = horizontalPadding, vertical = 8.dp)) {
        QuietSectionHeader("DHIKR")
        DhikrPicker(
            selected = state.selectedDhikrType,
            onSelected = { vm.onChange(selectedDhikrType = it) }
        )

        if (state.selectedDhikrType == DhikrType.CUSTOM) {
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = state.customLabel,
                onValueChange = { vm.onChange(customLabel = it) },
                label = { Text("Custom dhikr") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun CounterCard(
    state: TasbeehUIState,
    vm: TasbeehViewModel,
    buttonSize: Dp,
    horizontalPadding: Dp = 16.dp
) {
    PremiumCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPadding, vertical = 8.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = state.displayLabel,
                color = SakinaColors.PrimaryGreen,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(12.dp))
            CountButton(
                count = state.count,
                targetCount = state.targetCount,
                isSaving = state.isSaving,
                size = buttonSize,
                onClick = { vm.increment() }
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = "${state.count} / ${state.targetCount}",
                color = SakinaColors.BodyText,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { state.progress },
                color = SakinaColors.AccentGold,
                trackColor = SakinaColors.Sand,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
            )
        }
    }
}

@Composable
private fun TargetSection(
    state: TasbeehUIState,
    vm: TasbeehViewModel,
    horizontalPadding: Dp = 24.dp
) {
    Column(modifier = Modifier.padding(horizontal = horizontalPadding, vertical = 8.dp)) {
        QuietSectionHeader("TARGET")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TargetChip(label = "33", selected = state.targetCount == 33) {
                vm.onChange(targetCount = 33)
            }
            TargetChip(label = "99", selected = state.targetCount == 99) {
                vm.onChange(targetCount = 99)
            }
            TargetChip(label = "100", selected = state.targetCount == 100) {
                vm.onChange(targetCount = 100)
            }
        }
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = state.customTargetText,
            onValueChange = { value -> vm.onTargetTextChange(value) },
            label = { Text("Custom target") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun ControlsRow(
    state: TasbeehUIState,
    vm: TasbeehViewModel,
    horizontalPadding: Dp = 24.dp
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPadding, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedButton(
            onClick = { vm.decrement() },
            enabled = state.count > 0 && !state.isSaving,
            modifier = Modifier.weight(1f)
        ) {
            Text(text = "-1", color = SakinaColors.PrimaryGreen)
        }
        OutlinedButton(
            onClick = { vm.resetSession() },
            enabled = !state.isSaving,
            modifier = Modifier.weight(1f)
        ) {
            Text(text = "Reset", color = SakinaColors.PrimaryGreen)
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.messagesAndCompletion(
    state: TasbeehUIState,
    vm: TasbeehViewModel
) {
    state.savedMessage?.let { message ->
        item {
            Text(
                text = message,
                color = SakinaColors.SuccessGreen,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
            )
        }
    }

    state.errorMessage?.let { error ->
        item {
            Text(
                text = error,
                color = SakinaColors.ErrorRed,
                fontSize = 13.sp,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
            )
        }
    }

    if (state.isComplete) {
        item {
            Button(
                onClick = { vm.resetSession() },
                colors = ButtonDefaults.buttonColors(
                    containerColor = SakinaColors.PrimaryGreen,
                    contentColor = SakinaColors.Background
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp)
                    .height(52.dp)
            ) {
                Text(text = "Start another session", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun DhikrPicker(
    selected: DhikrType,
    onSelected: (DhikrType) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DhikrChip("SubhanAllah", selected == DhikrType.SUBHANALLAH, Modifier.weight(1f)) {
                onSelected(DhikrType.SUBHANALLAH)
            }
            DhikrChip("Alhamdulillah", selected == DhikrType.ALHAMDULILLAH, Modifier.weight(1f)) {
                onSelected(DhikrType.ALHAMDULILLAH)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DhikrChip("Allahu Akbar", selected == DhikrType.ALLAHU_AKBAR, Modifier.weight(1f)) {
                onSelected(DhikrType.ALLAHU_AKBAR)
            }
            DhikrChip("Custom", selected == DhikrType.CUSTOM, Modifier.weight(1f)) {
                onSelected(DhikrType.CUSTOM)
            }
        }
    }
}

@Composable
private fun DhikrChip(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        color = if (selected) SakinaColors.PrimaryGreen else SakinaColors.White,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .height(48.dp)
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                color = if (selected) SakinaColors.Background else SakinaColors.BodyText,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
        }
    }
}

@Composable
private fun CountButton(
    count: Int,
    targetCount: Int,
    isSaving: Boolean,
    size: Dp,
    onClick: () -> Unit
) {
    Surface(
        color = SakinaColors.PrimaryGreen,
        shape = CircleShape,
        modifier = Modifier
            .size(size)
            .semantics {
                contentDescription = "Increment dhikr counter, currently $count of $targetCount"
                role = Role.Button
            }
            .clickable(enabled = !isSaving, onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val canvasSize = this.size
                val minSide = kotlin.math.min(canvasSize.width, canvasSize.height)
                drawCircle(
                    color = SakinaColors.AccentGold.copy(alpha = 0.08f),
                    radius = minSide * 0.42f,
                    center = androidx.compose.ui.geometry.Offset(canvasSize.width * 0.35f, canvasSize.height * 0.25f)
                )
                drawCircle(
                    color = SakinaColors.Background.copy(alpha = 0.06f),
                    radius = minSide * 0.22f,
                    center = androidx.compose.ui.geometry.Offset(canvasSize.width * 0.7f, canvasSize.height * 0.72f)
                )
            }
            if (isSaving) {
                CircularProgressIndicator(color = SakinaColors.AccentGold)
            } else {
                Text(
                    text = count.toString(),
                    color = SakinaColors.AccentGold,
                    fontSize = 56.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun TargetChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        color = if (selected) SakinaColors.AccentGold else SakinaColors.White,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .width(72.dp)
            .height(44.dp)
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                color = SakinaColors.BodyText,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
