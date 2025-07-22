package com.chatsdk.listener;

import com.chatsdk.ChatSdkContact;

import java.util.List;

/**
 * Created by Zaider
 */
public interface ChatSdkMakeChatGroupListener {
    public void onMakeChatGroupComplete(int r, int groupId, String groupName, List<ChatSdkContact> chatSdkContacts, String tag);
}
