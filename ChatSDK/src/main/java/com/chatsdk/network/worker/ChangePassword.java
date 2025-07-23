package com.chatsdk.network.worker;

import com.chatsdk.ChatSdkClient;
import com.chatsdk.network.packet.Packet;

/**
 * Created by Zaider
 */
public class ChangePassword extends ProcessorBase {
    @Override
    public void process(Packet packet) {
        if (ChatSdkClient.getInstance().getChatSdkChangePasswordListener() != null)
            ChatSdkClient.getInstance().getChatSdkChangePasswordListener().onChangePasswordFromOtherDevice();
    }
}
