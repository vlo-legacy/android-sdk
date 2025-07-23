package com.chatsdk.listener;

import com.chatsdk.ChatSdkMessage;

import java.util.List;

/**
 * Created by Zaider
 */
public interface ChatSdkSyncMessageListener {
    public void onUpdateMessages(int conversationId, List<ChatSdkMessage> updateMessages);

    public void onSyncMessagesComplete(int conversationId);
}
