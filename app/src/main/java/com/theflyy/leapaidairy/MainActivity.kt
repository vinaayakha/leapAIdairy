package com.theflyy.leapaidairy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.theflyy.leapaidairy.model.LocalModelManager
import com.theflyy.leapaidairy.ui.theme.ChatState
import com.theflyy.leapaidairy.ui.theme.ChatViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Ensure the model bundle in assets is copied & loaded on app start
        lifecycleScope.launch {
            LocalModelManager.ensureLoaded(
                context = this@MainActivity,
                assetName = "LFM2-350M-8da4w_output_8da8w-seq_4096.bundle"
            )
        }

        setContent {
            MaterialTheme(colorScheme = lightColorScheme()) {
                Surface(Modifier.fillMaxSize(), color = Color(0xFFF9F8FC)) {
                    val vm: ChatViewModel = viewModel()
                    // Collect the StateFlow here and pass a plain ChatState to the composable
                    val chatState by vm.state.collectAsState()

                    ChatScreen(
                        state = chatState,
                        onSend = { vm.sendUserMessage(it) },
                        onClear = { vm.clearChat() }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    state: ChatState,                    // <-- now a plain ChatState
    onSend: (String) -> Unit,
    onClear: () -> Unit
) {
    val Bg = Color(0xFFF9F8FC)
    val TextPrimary = Color(0xFF100D1B)
    val TextSecondary = Color(0xFF594C9A)
    val Accent = Color(0xFF5F42F0)
    val InputBg = Color(0xFFE9E7F3)

    var input by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Bg)
            .imePadding()
    ) {
        TopAppBar(
            title = { Text("Stitch Chat (Local LLM)", color = TextPrimary, fontWeight = FontWeight.Bold) },
            actions = { TextButton(onClick = onClear) { Text("Clear", color = Accent) } },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Bg)
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(vertical = 12.dp)
        ) {
            itemsIndexed(state.messages) { _, msg ->
                val isUser = msg.role.equals("user", ignoreCase = true)
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                ) {
                    Surface(
                        color = if (isUser) Accent else Color.White,
                        contentColor = if (isUser) Bg else TextPrimary,
                        shape = RoundedCornerShape(14.dp),
                        tonalElevation = if (isUser) 0.dp else 2.dp,
                        shadowElevation = if (isUser) 0.dp else 2.dp
                    ) {
                        Text(
                            msg.content,
                            modifier = Modifier.padding(12.dp),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .background(InputBg, RoundedCornerShape(12.dp))
            ) {
                TextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = { Text("Write your message…", color = TextSecondary) },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = InputBg,
                        unfocusedContainerColor = InputBg,
                        disabledContainerColor = InputBg,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        cursorColor = TextPrimary
                    ),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = {
                        val text = input.trim()
                        if (text.isNotEmpty()) {
                            onSend(text)
                            input = ""
                        }
                    }),
                    modifier = Modifier
                        .matchParentSize()
                        .padding(end = 84.dp)
                )

                Row(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = {
                            val text = input.trim()
                            if (text.isNotEmpty()) {
                                onSend(text); input = ""
                            }
                        },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Accent,
                            contentColor = Bg
                        ),
                        enabled = input.isNotBlank(),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Icon(Icons.Outlined.Send, contentDescription = "Send")
                        Spacer(Modifier.width(6.dp))
                        Text("Send", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}
