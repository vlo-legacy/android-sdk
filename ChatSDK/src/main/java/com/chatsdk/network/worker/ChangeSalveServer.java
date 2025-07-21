package com.chatsdk.network.worker;

import com.chatsdk.common.Common;
import com.chatsdk.network.connect.ConnectionManager;
import com.chatsdk.network.packet.Packet;

public class ChangeSalveServer extends ProcessorBase {

    @Override
    public void process(Packet packet) {
        packet.decodeJson();

        try {
            int now = packet.getFieldInt("now");
            String ip = packet.getFieldString("ip");
            int port = packet.getFieldInt("port");
            ConnectionManager.slaveAzStackServerIp = ip;
            ConnectionManager.slaveAzStackServerPort = port;
            if (Common.useSsl) {
                ConnectionManager.slaveAzStackServerPort += 1;
            }
            if (now != 0) {
                ConnectionManager.slaveClient.disconnect();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
