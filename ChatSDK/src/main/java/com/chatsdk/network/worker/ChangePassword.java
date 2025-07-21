package com.chatsdk.network.worker;

import com.chatsdk.AzStackClient;
import com.chatsdk.network.packet.Packet;

/**
 * Created by tantn on 4/29/2016.
 */
public class ChangePassword extends ProcessorBase {
    @Override
    public void process(Packet packet) {
        if (AzStackClient.getInstance().getAzStackChangePasswordListener() != null)
            AzStackClient.getInstance().getAzStackChangePasswordListener().onChangePasswordFromOtherDevice();
    }
}
