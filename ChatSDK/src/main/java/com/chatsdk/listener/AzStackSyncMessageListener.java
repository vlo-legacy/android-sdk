package com.chatsdk.listener;

import com.chatsdk.AzStackMessage;

import java.util.List;

/**
 * Created by tantn on 3/26/2016.
 */
public interface AzStackSyncMessageListener {
    public void onUpdateMessages(int conversationId, List<AzStackMessage> updateMessages);

    public void onSyncMessagesComplete(int conversationId);
}
