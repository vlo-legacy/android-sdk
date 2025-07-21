package com.chatsdk.sample.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chatsdk.sample.R
import com.chatsdk.sample.model.User
import com.chatsdk.sample.ui.components.*

@Composable
fun ChatWithScreen(
    users: List<User>,
    onUserClick: (User) -> Unit,
    onConversationsClick: () -> Unit,
    onCreateGroupClick: () -> Unit,
    onCallOutClick: (String) -> Unit
) {
    var phoneNumber by remember { mutableStateOf("01632796542") }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AzStackLogo()
        
        Spacer(modifier = Modifier.height(20.dp))
        
        Text(
            text = stringResource(R.string.view_conversations),
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
        
        Spacer(modifier = Modifier.height(20.dp))
        
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            PrimaryButton(
                text = stringResource(R.string.conversations),
                onClick = onConversationsClick
            )
            
            PrimaryButton(
                text = "Create group",
                onClick = onCreateGroupClick
            )
            
            PrimaryButton(
                text = "Call out",
                onClick = { onCallOutClick(phoneNumber) }
            )
        }
        
        Spacer(modifier = Modifier.height(20.dp))
        
        OutlinedTextField(
            value = phoneNumber,
            onValueChange = { phoneNumber = it },
            label = { Text("Phone number") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        
        Spacer(modifier = Modifier.height(20.dp))
        
        Text(
            text = stringResource(R.string.or),
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
        
        Spacer(modifier = Modifier.height(20.dp))
        
        Text(
            text = stringResource(R.string.choose_friend_from_list),
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
        
        DividerLine()
        
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(0.5.dp)
        ) {
            items(users) { user ->
                UserItem(
                    user = user,
                    onClick = { onUserClick(user) }
                )
            }
        }
    }
}

@Composable
fun UserItem(
    user: User,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        color = MaterialTheme.colorScheme.surface,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            UserAvatar()
            
            Spacer(modifier = Modifier.width(10.dp))
            
            Text(
                text = user.name,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
} 