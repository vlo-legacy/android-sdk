package com.chatsdk.listener;

import com.chatsdk.ChatSdkMessage;

/**
 * Created by Zaider
 */
public interface ChatSdkMessageListener {
    public void onAddMessage(ChatSdkMessage message);
}
