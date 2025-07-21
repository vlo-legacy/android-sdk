package com.chatsdk.listener;

import com.chatsdk.AzStackConversation;

import java.util.List;

/**
 * Created by tantn on 3/26/2016.
 */
public interface AzStackSyncConversationListener {
    public void onUpdateConversations(List<AzStackConversation> azStackConversations);
}
