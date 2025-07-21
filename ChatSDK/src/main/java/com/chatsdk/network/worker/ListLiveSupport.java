package com.chatsdk.network.worker;

import com.chatsdk.AzStackClient;
import com.chatsdk.network.packet.Packet;

/**
 * Created by Dang Luu on 3/20/2017.
 */

class ListLiveSupport extends ProcessorBase {
    @Override
    public void process(Packet packet) {

        if (AzStackClient.getInstance().getConversationLiveSupportListener() != null) {
            String dataString = new String(packet.getData());
            AzStackClient.getInstance().getConversationLiveSupportListener().onLoadCompleted(dataString);
        }
    }
}
