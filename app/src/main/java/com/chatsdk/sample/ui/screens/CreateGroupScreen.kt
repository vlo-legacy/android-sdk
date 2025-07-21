package com.chatsdk.sample.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chatsdk.sample.model.User
import com.chatsdk.sample.ui.components.*

@Composable
fun CreateGroupScreen(
    users: List<User>,
    selectedUsers: List<String>,
    onUserToggle: (User) -> Unit,
    onContinueClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(0.5.dp)
        ) {
            items(users) { user ->
                SelectableUserItem(
                    user = user,
                    isSelected = selectedUsers.contains(user.userId),
                    onToggle = { onUserToggle(user) }
                )
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        PrimaryButton(
            text = "Continue",
            onClick = onContinueClick,
            modifier = Modifier.align(Alignment.CenterHorizontally),
            enabled = selectedUsers.size > 1
        )
    }
}

@Composable
fun SelectableUserItem(
    user: User,
    isSelected: Boolean,
    onToggle: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        onClick = onToggle,
        color = if (isSelected) 
            MaterialTheme.colorScheme.primaryContainer 
        else 
            MaterialTheme.colorScheme.surface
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
            
            Spacer(modifier = Modifier.weight(1f))
            
            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Selected",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
} 