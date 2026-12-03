package com.example.ui

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.model.CompanionComboSuggestion
import com.example.model.CompanionResponse
import com.example.model.NovaWindowState
import com.example.ui.theme.AstralViolet
import com.example.ui.theme.CosmicOutline
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.CosmicSurfaceElevated
import com.example.ui.theme.EmeraldNebula
import com.example.ui.theme.IonCyan
import com.example.ui.theme.MoltenGold
import com.example.ui.theme.NebulaMuted
import com.example.ui.theme.PlasmaRose
import com.example.ui.theme.StarlightWhite
import com.example.ui.theme.VoidObsidian
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CompanionSheet(
    isThinking: Boolean,
    response: CompanionResponse?,
    errorMessage: String?,
    windowState: NovaWindowState = NovaWindowState(),
    onAsk: (String) -> Unit,
    onRotateWindow: () -> Unit = {},
    onLoadSuggestion: (CompanionComboSuggestion) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var questionText by remember { mutableStateOf("") }
    var isListening by remember { mutableStateOf(false) }
    var voiceStatusHint by remember { mutableStateOf<String?>(null) }

    var speechRecognizer by remember { mutableStateOf<SpeechRecognizer?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            runCatching {
                speechRecognizer?.cancel()
                speechRecognizer?.destroy()
            }
            speechRecognizer = null
        }
    }

    val intentSpeechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        isListening = false
        if (result.resultCode == Activity.RESULT_OK) {
            val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val spoken = matches?.firstOrNull()?.trim().orEmpty()
            if (spoken.isNotEmpty()) {
                questionText = spoken.take(240)
                voiceStatusHint = null
            }
        }
    }

    fun launchSystemSpeechIntent() {
        runCatching {
            val fallbackIntent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                )
                putExtra(RecognizerIntent.EXTRA_PROMPT, "Ask Nova about combinations...")
            }
            isListening = true
            intentSpeechLauncher.launch(fallbackIntent)
        }.onFailure {
            isListening = false
            voiceStatusHint = "Speech recognition service is unavailable on this device."
        }
    }

    fun startVoiceRecognition() {
        voiceStatusHint = null
        val activeRecognizer = speechRecognizer ?: runCatching {
            if (SpeechRecognizer.isRecognitionAvailable(context)) {
                SpeechRecognizer.createSpeechRecognizer(context).also { speechRecognizer = it }
            } else {
                null
            }
        }.getOrNull()

        if (activeRecognizer != null) {
            val started = runCatching {
                activeRecognizer.setRecognitionListener(
                    object : RecognitionListener {
                        override fun onReadyForSpeech(params: Bundle?) {
                            isListening = true
                            voiceStatusHint = "Listening — speak your question for Nova..."
                        }

                        override fun onBeginningOfSpeech() {}
                        override fun onRmsChanged(rmsdB: Float) {}
                        override fun onBufferReceived(buffer: ByteArray?) {}
                        override fun onEndOfSpeech() {
                            isListening = false
                        }

                        override fun onError(error: Int) {
                            isListening = false
                            if (error == SpeechRecognizer.ERROR_CLIENT || error == SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS) {
                                voiceStatusHint = "Switching to system voice capture..."
                                launchSystemSpeechIntent()
                            } else {
                                voiceStatusHint = "Voice capture ended ($error). Try tapping the mic again or typing."
                            }
                        }

                        override fun onResults(results: Bundle?) {
                            isListening = false
                            val spoken = results
                                ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                                ?.firstOrNull()
                                ?.trim()
                                .orEmpty()
                            if (spoken.isNotEmpty()) {
                                questionText = spoken.take(240)
                                voiceStatusHint = null
                            }
                        }

                        override fun onPartialResults(partialResults: Bundle?) {
                            val partial = partialResults
                                ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                                ?.firstOrNull()
                                ?.trim()
                                .orEmpty()
                            if (partial.isNotEmpty()) {
                                questionText = partial.take(240)
                            }
                        }

                        override fun onEvent(eventType: Int, params: Bundle?) {}
                    }
                )
                val listenIntent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(
                        RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                        RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                    )
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                    putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                }
                isListening = true
                activeRecognizer.startListening(listenIntent)
                true
            }.getOrDefault(false)
            if (started) return
        }

        launchSystemSpeechIntent()
    }

    val recordAudioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startVoiceRecognition()
        } else {
            isListening = false
            voiceStatusHint = "Microphone permission denied. Type below or allow audio to talk to Nova."
        }
    }

    val quickPrompts = listOf(
        "What is your opinion on my latest discovery and what can I combine it with?" to "Opinion & next combos",
        "Suggest an awesome 3- to 5-reactant experiment!" to "Suggest multi-slot combos",
        "What rarity or pillar gate am I closest to unlocking next?" to "Check my Epoch gates",
        "What interesting things can I build from my docked reactants?" to "Analyze my Crucible"
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = CosmicSurface,
        contentColor = StarlightWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 8.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = IonCyan.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, IonCyan.copy(alpha = 0.5f)),
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = IonCyan,
                        modifier = Modifier.padding(8.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Nova • Crucible Companion",
                        style = MaterialTheme.typography.headlineSmall,
                        color = StarlightWhite
                    )
                    Text(
                        text = "Window #${windowState.windowNumber} • ${windowState.turns.size}/${windowState.maxTurnsPerWindow} turns • History Synced",
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = IonCyan
                    )
                }
                OutlinedButton(
                    onClick = onRotateWindow,
                    enabled = !isThinking && (windowState.turns.isNotEmpty() || windowState.condensedBrief.isNotBlank()),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, AstralViolet.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("nova_rotate_window_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.RestartAlt,
                        contentDescription = "Condense and open fresh Nova window",
                        tint = AstralViolet,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            if (!windowState.lastHandoffNotice.isNullOrBlank() || windowState.condensedBrief.isNotBlank()) {
                Surface(
                    color = AstralViolet.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, AstralViolet.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("nova_handoff_banner")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = windowState.lastHandoffNotice ?: "History Archive Handoff Active (Window #${windowState.windowNumber})",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldNebula,
                            fontWeight = FontWeight.Bold
                        )
                        if (windowState.condensedBrief.isNotBlank()) {
                            Text(
                                text = windowState.condensedBrief,
                                style = MaterialTheme.typography.bodySmall,
                                color = NebulaMuted
                            )
                        }
                    }
                }
            }

            if (windowState.turns.size > 1) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "WINDOW #${windowState.windowNumber} LOG",
                        style = MaterialTheme.typography.labelSmall,
                        color = NebulaMuted
                    )
                    windowState.turns.dropLast(1).takeLast(2).forEach { turn ->
                        Surface(
                            color = CosmicSurfaceElevated.copy(alpha = 0.65f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, CosmicOutline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "You: ${turn.question}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = IonCyan
                                )
                                Text(
                                    text = "Nova: ${turn.reply}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = StarlightWhite.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                quickPrompts.forEach { (prompt, chipLabel) ->
                    AssistChip(
                        onClick = { if (!isThinking) onAsk(prompt) },
                        label = { Text(chipLabel, style = MaterialTheme.typography.labelSmall) },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = CosmicSurfaceElevated,
                            labelColor = IonCyan
                        ),
                        border = BorderStroke(1.dp, IonCyan.copy(alpha = 0.35f)),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = questionText,
                    onValueChange = { if (it.length <= 240) questionText = it },
                    placeholder = {
                        Text(
                            text = if (isListening) "Listening..." else "Ask or speak to Nova...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (isListening) PlasmaRose else NebulaMuted
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = IonCyan,
                        unfocusedBorderColor = CosmicOutline,
                        focusedContainerColor = CosmicSurfaceElevated,
                        unfocusedContainerColor = CosmicSurfaceElevated,
                        focusedTextColor = StarlightWhite,
                        unfocusedTextColor = StarlightWhite
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("companion_input")
                )
                IconButton(
                    onClick = {
                        if (isListening) {
                            runCatching { speechRecognizer?.stopListening() }
                            isListening = false
                            voiceStatusHint = null
                        } else {
                            val hasMic = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.RECORD_AUDIO
                            ) == PackageManager.PERMISSION_GRANTED
                            if (hasMic) {
                                startVoiceRecognition()
                            } else {
                                recordAudioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        }
                    },
                    enabled = !isThinking,
                    modifier = Modifier
                        .size(48.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("companion_mic_button")
                ) {
                    Icon(
                        imageVector = if (isListening) Icons.Filled.MicOff else Icons.Filled.Mic,
                        contentDescription = if (isListening) "Stop voice input" else "Speak to Nova",
                        tint = if (isListening) PlasmaRose else IonCyan
                    )
                }
                IconButton(
                    onClick = {
                        val trimmed = questionText.trim()
                        if (trimmed.isNotEmpty() && !isThinking) {
                            onAsk(trimmed)
                            questionText = ""
                        }
                    },
                    enabled = questionText.isNotBlank() && !isThinking,
                    modifier = Modifier
                        .size(48.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("companion_send_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Ask Companion",
                        tint = if (questionText.isNotBlank() && !isThinking) MoltenGold else NebulaMuted
                    )
                }
            }

            if (!voiceStatusHint.isNullOrBlank()) {
                Text(
                    text = voiceStatusHint.orEmpty(),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isListening) IonCyan else NebulaMuted
                )
            }

            if (isThinking) {
                Surface(
                    color = CosmicSurfaceElevated,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, IonCyan.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = IonCyan,
                            strokeWidth = 2.dp
                        )
                        Text(
                            text = "Nova is scanning your cosmic inventory...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = IonCyan
                        )
                    }
                }
            }

            if (!errorMessage.isNullOrBlank()) {
                Surface(
                    color = PlasmaRose.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, PlasmaRose.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = PlasmaRose,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            response?.let { res ->
                Surface(
                    color = CosmicSurfaceElevated,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, AstralViolet.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = res.reply,
                        style = MaterialTheme.typography.bodyMedium,
                        color = StarlightWhite,
                        modifier = Modifier.padding(16.dp)
                    )
                }

                res.suggestions.forEach { suggestion ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = CosmicSurfaceElevated),
                        border = BorderStroke(1.dp, suggestion.recommendedCondition.accent.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = suggestion.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = StarlightWhite
                                )
                                Surface(
                                    color = suggestion.recommendedCondition.accent.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = suggestion.recommendedCondition.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = suggestion.recommendedCondition.accent,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            Text(
                                text = suggestion.reactantNames.joinToString(" + "),
                                style = MaterialTheme.typography.labelMedium,
                                color = IonCyan
                            )
                            if (suggestion.reason.isNotBlank()) {
                                Text(
                                    text = suggestion.reason,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = NebulaMuted
                                )
                            }
                            if (suggestion.missingReactants.isNotEmpty()) {
                                Surface(
                                    color = PlasmaRose.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, PlasmaRose.copy(alpha = 0.45f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Needs first: ${suggestion.missingReactants.joinToString(", ")}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = PlasmaRose,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                    )
                                }
                            }
                            val canLoad = suggestion.missingReactants.isEmpty()
                            Button(
                                onClick = { onLoadSuggestion(suggestion) },
                                enabled = canLoad,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MoltenGold,
                                    contentColor = VoidObsidian,
                                    disabledContainerColor = CosmicSurface,
                                    disabledContentColor = NebulaMuted
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                                    .minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Science,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (canLoad) "Load into Crucible" else "Craft Missing Items First",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
