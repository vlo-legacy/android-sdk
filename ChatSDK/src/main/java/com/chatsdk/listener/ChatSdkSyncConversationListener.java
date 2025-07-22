package com.chatsdk.listener;

import com.chatsdk.ChatSdkConversation;

import java.util.List;

/**
 * Created by Zaider
 */
public interface ChatSdkSyncConversationListener {
    public void onUpdateConversations(List<ChatSdkConversation> chatSdkConversations);
}
