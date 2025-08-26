package com.theflyy.leapaidairy.ui.theme

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.theflyy.leapaidairy.ui.theme.ChatState
import com.theflyy.leapaidairy.ui.theme.UiMessage
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    state: ChatState,
    onSend: (String) -> Unit,
    onClear: () -> Unit
) {
    val bg = Color(0xFFF7F7FB)
    val userBubble = Color(0xFF5F42F0)
    val botBubble = Color.White
    val textPrimary = Color(0xFF101114)
    val textOnPrimary = Color.White
    val inputBg = Color(0xFFEDECF6)

    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    // Scroll to bottom whenever a new message arrives
    LaunchedEffect(state.messages.size) {
        if (state.messages.isNotEmpty()) {
            listState.animateScrollToItem(state.messages.lastIndex)
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Liquid AI Chat", fontWeight = FontWeight.SemiBold)
                        Text(
                            "Local AI models.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                actions = {
                    IconButton(onClick = {
                        onClear()
                        scope.launch { listState.scrollToItem(0) }
                    }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Clear")
                    }
                }
            )
        },
        containerColor = bg
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
        ) {
            // Messages
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                state = listState,
                contentPadding = PaddingValues(top = 12.dp, bottom = 8.dp)
            ) {
                itemsIndexed(
                    items = state.messages,
                    key = { i, m -> "$i-${m.role}-${m.content.hashCode()}" }
                ) { _, msg ->
                    MessageBubble(
                        msg = msg,
                        userBubble = userBubble,
                        botBubble = botBubble,
                        textPrimary = textPrimary,
                        textOnPrimary = textOnPrimary
                    )
                }

                // Typing indicator while generating
                if (state.isGenerating) {
                    item {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.Start
                        ) {
                            AssistantAvatar()
                            Spacer(Modifier.width(8.dp))
                            Surface(
                                color = botBubble,
                                shape = bubbleShape(isUser = false),
                                tonalElevation = 1.dp,
                                shadowElevation = 1.dp
                            ) {
                                Box(
                                    Modifier
                                        .padding(horizontal = 14.dp, vertical = 10.dp)
                                ) {
                                    TypingDots()
                                }
                            }
                        }
                    }
                }
            }

            // Input bar
            InputBar(
                inputBg = inputBg,
                onSend = onSend,
                sendEnabled = !state.isGenerating
            )
        }
    }
}

@Composable
private fun MessageBubble(
    msg: UiMessage,
    userBubble: Color,
    botBubble: Color,
    textPrimary: Color,
    textOnPrimary: Color
) {
    val isUser = msg.role.equals("user", ignoreCase = true)
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Top
    ) {
        if (!isUser) {
            AssistantAvatar()
            Spacer(Modifier.width(8.dp))
        }

        Surface(
            color = if (isUser) userBubble else botBubble,
            contentColor = if (isUser) textOnPrimary else textPrimary,
            shape = bubbleShape(isUser),
            tonalElevation = if (isUser) 0.dp else 1.dp,
            shadowElevation = if (isUser) 0.dp else 1.dp,
            modifier = Modifier.fillMaxWidth(0.85f)
        ) {
            SelectionContainer {
                Text(
                    text = msg.content.trim(),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = Int.MAX_VALUE,
                    overflow = TextOverflow.Clip
                )
            }
        }

        if (isUser) Spacer(Modifier.width(8.dp))
    }
}

private fun bubbleShape(isUser: Boolean) = RoundedCornerShape(
    topStart = 16.dp,
    topEnd = 16.dp,
    bottomStart = if (isUser) 16.dp else 6.dp,
    bottomEnd = if (isUser) 6.dp else 16.dp
)

@Composable
private fun AssistantAvatar() {
    // Simple circular “A” avatar; you can swap with Image(painterResource(...))
    Box(
        Modifier
            .size(28.dp)
            .clip(CircleShape)
            .background(Color(0xFFEBE9FF)),
        contentAlignment = Alignment.Center
    ) {
        Text("A", color = Color(0xFF4639C6), style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
private fun InputBar(
    inputBg: Color,
    onSend: (String) -> Unit,
    sendEnabled: Boolean
) {
    var text by remember { mutableStateOf("") }

    Row(
        Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            color = inputBg,
            shape = RoundedCornerShape(14.dp),
            tonalElevation = 0.dp,
            modifier = Modifier.weight(1f)
        ) {
            TextField(
                value = text,
                onValueChange = { text = it },
                placeholder = { Text("Write your message…") },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                minLines = 1,
                maxLines = 5,
                keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = {
                    val t = text.trim()
                    if (t.isNotEmpty() && sendEnabled) {
                        onSend(t); text = ""
                    }
                })
            )
        }
        Spacer(Modifier.width(10.dp))
        FilledTonalButton(
            onClick = {
                val t = text.trim()
                if (t.isNotEmpty() && sendEnabled) {
                    onSend(t); text = ""
                }
            },
            enabled = text.isNotBlank() && sendEnabled,
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Icon(Icons.Outlined.Send, contentDescription = "Send")
            Spacer(Modifier.width(6.dp))
            Text("Send")
        }
    }
}

@Composable
private fun TypingDots() {
    val transition = rememberInfiniteTransition(label = "typing")
    val a1 by transition.animateFloat(
        initialValue = 0.3f, targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 1200
                1f at 200; 0.3f at 400; 0.3f at 1200
            }
        ),
        label = "a1"
    )
    val a2 by transition.animateFloat(
        initialValue = 0.3f, targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 1200
                0.3f at 200; 1f at 600; 0.3f at 800; 0.3f at 1200
            }
        ),
        label = "a2"
    )
    val a3 by transition.animateFloat(
        initialValue = 0.3f, targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 1200
                0.3f at 400; 0.3f at 600; 1f at 1000; 0.3f at 1200
            }
        ),
        label = "a3"
    )

    Row(
        Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Dot(alpha = a1)
        Spacer(Modifier.width(6.dp))
        Dot(alpha = a2)
        Spacer(Modifier.width(6.dp))
        Dot(alpha = a3)
    }
}

@Composable
private fun Dot(alpha: Float) {
    Box(
        Modifier
            .size(6.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            .alpha(alpha)
    )
}
