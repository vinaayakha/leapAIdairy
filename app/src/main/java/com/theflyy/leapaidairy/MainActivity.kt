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
import com.theflyy.leapaidairy.ui.theme.ChatScreen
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
