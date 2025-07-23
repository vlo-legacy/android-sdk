package com.chatsdk.network.worker;

import com.chatsdk.ChatSdkClient;
import com.chatsdk.network.packet.Packet;

/**
 * Created by Zaider
 */

class ListLiveSupport extends ProcessorBase {
    @Override
    public void process(Packet packet) {

        if (ChatSdkClient.getInstance().getConversationLiveSupportListener() != null) {
            String dataString = new String(packet.getData());
            ChatSdkClient.getInstance().getConversationLiveSupportListener().onLoadCompleted(dataString);
        }
    }
}
