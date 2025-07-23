package com.chatsdk.sample.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chatsdk.sample.R
import com.chatsdk.sample.ui.components.ChatSdkLogo
import com.chatsdk.sample.ui.components.PrimaryButton

@Composable
fun MainScreen(
    onContinueClick: (String) -> Unit
) {
    var username by remember { mutableStateOf("") }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ChatSdkLogo()
        
        Spacer(modifier = Modifier.height(50.dp))
        
        Text(
            text = stringResource(R.string.choose_username_desc),
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
        
        Spacer(modifier = Modifier.height(5.dp))
        
        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text(stringResource(R.string.username_hint)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        
        Spacer(modifier = Modifier.height(10.dp))
        
        PrimaryButton(
            text = stringResource(R.string.next),
            onClick = { 
                if (username.isNotBlank()) {
                    onContinueClick(username.trim())
                }
            },
            modifier = Modifier.padding(horizontal = 20.dp),
            enabled = username.isNotBlank()
        )
    }
} 