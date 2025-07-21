package com.chatsdk.network.worker;

import com.chatsdk.common.Utils;
import com.chatsdk.network.packet.Packet;

public class UnRegisterPush extends ProcessorBase {

    @Override
    public void process(Packet packet) {
        packet.decodeJson();
        try {
            int r = packet.getFieldInt("r");
            if (r == 1) {
                Utils.logout();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
