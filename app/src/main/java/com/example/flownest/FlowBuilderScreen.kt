package com.flownest.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlowBuilderScreen(
    onDone: () -> Unit,
    vm: FlowBuilderViewModel = hiltViewModel()
) {
    val state by vm.state.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    val scroll = rememberScrollState()

    // Navigate back after successful save
    LaunchedEffect(state.saved) {
        if (state.saved) {
            snackbar.showSnackbar("Saved ✓")
            delay(250)
            onDone()
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Flow Builder") }) },
        snackbarHost = { SnackbarHost(snackbar) },

        // ✅ Use content-lambda overload to avoid ambiguity
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = { vm.save() }) {
                Text("Save")
            }
        },
        floatingActionButtonPosition = FabPosition.End,
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .verticalScroll(scroll),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "Create a routine flow",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold
            )

            // Flow name
            OutlinedTextField(
                value = state.title,
                onValueChange = vm::updateTitle,
                label = { Text("Flow name") },
                singleLine = true,
                isError = state.titleError != null,
                supportingText = { state.titleError?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth()
            )

            // Purpose (optional)
            OutlinedTextField(
                value = state.purpose,
                onValueChange = vm::updatePurpose,
                label = { Text("Purpose (optional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Anchor time
            OutlinedTextField(
                value = state.anchorHHmm,
                onValueChange = vm::updateAnchor,
                label = { Text("Anchor (HH:mm)") },
                singleLine = true,
                isError = state.anchorError != null,
                supportingText = { state.anchorError?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth()
            )

            // Mode + actions
            Text("Mode: ${state.mode}", style = MaterialTheme.typography.bodyLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = vm::toggleMode) { Text("Toggle Long/Short") }
                OutlinedButton(onClick = vm::addStep) { Text("Add step") }
            }

            // Steps editor
            state.steps.forEachIndexed { i, s ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = s,
                        onValueChange = { vm.editStep(i, it) },
                        label = { Text("Step ${i + 1}") },
                        singleLine = true,
                        isError = state.stepsErrorIndex == i,
                        supportingText = {
                            if (state.stepsErrorIndex == i) Text("Step ${i + 1} required")
                        },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(
                        onClick = { vm.removeStep(i) },
                        enabled = state.steps.size > 1
                    ) { Text("Remove") }
                }
            }

            // Spacer so last field doesn't sit under FAB
            Spacer(Modifier.height(96.dp))
        }
    }
}
