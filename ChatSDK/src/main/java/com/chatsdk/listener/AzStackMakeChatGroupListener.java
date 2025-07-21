package com.chatsdk.listener;

import com.chatsdk.AzStackContact;

import java.util.List;

/**
 * Created by tantn on 3/29/2016.
 */
public interface AzStackMakeChatGroupListener {
    public void onMakeChatGroupComplete(int r, int groupId, String groupName, List<AzStackContact> azStackContacts, String tag);
}
