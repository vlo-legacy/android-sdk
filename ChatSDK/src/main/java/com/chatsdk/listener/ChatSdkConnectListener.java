package com.chatsdk.listener;

import com.chatsdk.ChatSdkClient;
import com.chatsdk.exception.ChatSdkException;

public interface ChatSdkConnectListener {

    public void onConnectionConnected(ChatSdkClient client);

    public void onConnectionDisconnected(ChatSdkClient client);

    public void onConnectionError(ChatSdkClient client, ChatSdkException e);
}
