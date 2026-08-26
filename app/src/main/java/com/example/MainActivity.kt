package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.ContextFlowUiState
import com.example.ui.ContextFlowViewModel
import com.example.ui.components.ChatView
import com.example.ui.components.ContextPanel
import com.example.ui.components.InputBar
import com.example.ui.components.TopBar
import com.example.ui.theme.ContextFlowTheme
import com.example.ui.theme.Cyan400
import com.example.ui.theme.Indigo500

class MainActivity : ComponentActivity() {

    private val viewModel: ContextFlowViewModel by viewModels()

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            ContextFlowTheme(darkTheme = uiState.isDarkMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    ContextFlowMainScreen(
                        uiState = uiState,
                        viewModel = viewModel
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContextFlowMainScreen(
    uiState: ContextFlowUiState,
    viewModel: ContextFlowViewModel,
    modifier: Modifier = Modifier
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isDesktop = maxWidth >= 720.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.statusBars,
            topBar = {
                TopBar(
                    isDarkMode = uiState.isDarkMode,
                    showInlineInterpretation = uiState.showInlineInterpretation,
                    activeSimulation = uiState.activeSimulationFlow,
                    simulationStep = uiState.simulationStep,
                    totalSteps = uiState.totalSimulationSteps,
                    hasActiveMessages = uiState.conversation.isNotEmpty(),
                    entityCount = uiState.currentContext.entitiesMentioned.size,
                    isDesktopLayout = isDesktop,
                    onToggleDarkMode = { viewModel.toggleDarkMode() },
                    onToggleInlineInterpretation = { viewModel.toggleInlineInterpretation() },
                    onStopSimulation = { viewModel.stopSimulation() },
                    onResetConversation = { viewModel.resetConversation() },
                    onOpenMobileContextDrawer = { viewModel.toggleMobileContextDrawer() }
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = innerPadding.calculateTopPadding())
            ) {
                if (isDesktop) {
                    // Two-Column Layout for Desktop / Tablets / Expanded width
                    Row(modifier = Modifier.fillMaxSize()) {
                        // Left: Chat Conversation & Input (~62% width)
                        Column(
                            modifier = Modifier
                                .weight(0.62f)
                                .fillMaxHeight()
                        ) {
                            ChatView(
                                conversation = uiState.conversation,
                                isGenerating = uiState.isGenerating,
                                showInlineInterpretation = uiState.showInlineInterpretation,
                                copiedMessageId = uiState.copiedMessageId,
                                onSelectStarterFlow = { viewModel.startGuidedFlow(it) },
                                onSelectPromptSuggestion = { viewModel.sendMessage(it) },
                                onCopyMessage = { text, id -> viewModel.copyToClipboard(text, id) },
                                onRetryMessage = { viewModel.retryMessage(it) },
                                modifier = Modifier.weight(1f)
                            )

                            InputBar(
                                isGenerating = uiState.isGenerating,
                                onSendMessage = { viewModel.sendMessage(it) }
                            )
                        }

                        // Vertical Divider
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .fillMaxHeight()
                                .background(MaterialTheme.colorScheme.outlineVariant)
                        )

                        // Right: Live Context Panel (~38% width)
                        ContextPanel(
                            contextState = uiState.currentContext,
                            previousContextState = uiState.previousContext,
                            intentTimeline = uiState.intentTimeline,
                            lastChangedFields = uiState.lastChangedFields,
                            onCopyJson = { viewModel.copyToClipboard(it) },
                            modifier = Modifier
                                .weight(0.38f)
                                .fillMaxHeight()
                        )
                    }
                } else {
                    // Mobile Single Column Layout
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Mobile Floating Context Quick Bar (tappable to open Context Drawer)
                        if (uiState.currentContext.turnNumber > 0) {
                            MobileContextQuickPill(
                                activeTopic = uiState.currentContext.activeTopic,
                                entityCount = uiState.currentContext.entitiesMentioned.size,
                                intent = uiState.currentContext.lastUserIntent,
                                onClick = { viewModel.setMobileContextDrawer(true) }
                            )
                        }

                        ChatView(
                            conversation = uiState.conversation,
                            isGenerating = uiState.isGenerating,
                            showInlineInterpretation = uiState.showInlineInterpretation,
                            copiedMessageId = uiState.copiedMessageId,
                            onSelectStarterFlow = { viewModel.startGuidedFlow(it) },
                            onSelectPromptSuggestion = { viewModel.sendMessage(it) },
                            onCopyMessage = { text, id -> viewModel.copyToClipboard(text, id) },
                            onRetryMessage = { viewModel.retryMessage(it) },
                            modifier = Modifier.weight(1f)
                        )

                        InputBar(
                            isGenerating = uiState.isGenerating,
                            onSendMessage = { viewModel.sendMessage(it) }
                        )
                    }

                    // Slide-over Bottom Sheet / Drawer for Context Panel on Mobile
                    if (uiState.showMobileContextDrawer) {
                        ModalBottomSheet(
                            onDismissRequest = { viewModel.setMobileContextDrawer(false) },
                            sheetState = sheetState,
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 4.dp,
                            modifier = Modifier.testTag("mobile_context_bottom_sheet")
                        ) {
                            ContextPanel(
                                contextState = uiState.currentContext,
                                previousContextState = uiState.previousContext,
                                intentTimeline = uiState.intentTimeline,
                                lastChangedFields = uiState.lastChangedFields,
                                onCopyJson = { viewModel.copyToClipboard(it) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .fillMaxHeight(0.85f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MobileContextQuickPill(
    activeTopic: String,
    entityCount: Int,
    intent: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("mobile_context_quick_bar"),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f, fill = false)
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .background(Indigo500, CircleShape)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Topic: $activeTopic",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "• $entityCount ${if (entityCount == 1) "entity" else "entities"}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp
                    ),
                    color = Cyan400
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Context State",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.primary
                )
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "View context details",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
