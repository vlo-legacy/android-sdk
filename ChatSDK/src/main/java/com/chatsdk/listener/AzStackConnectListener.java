package com.chatsdk.listener;

import com.chatsdk.AzStackClient;
import com.chatsdk.exception.AzStackException;

public interface AzStackConnectListener {

    public void onConnectionConnected(AzStackClient client);

    public void onConnectionDisconnected(AzStackClient client);

    public void onConnectionError(AzStackClient client, AzStackException e);
}
