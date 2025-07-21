package com.chatsdk.listener;

import com.chatsdk.AzStackMessage;

/**
 * Created by tantn on 3/26/2016.
 */
public interface AzStackMessageListener {
    public void onAddMessage(AzStackMessage message);
}
