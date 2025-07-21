package com.chatsdk.network.worker;


import com.chatsdk.AzStackClient;
import com.chatsdk.network.packet.Packet;

import org.json.JSONException;

//{"r":0,"balance":100000,"tmpId":2}
public class ChargingTopup extends ProcessorBase {

    @Override
    public void process(Packet packet) {
        packet.decodeJson();
        try {
            int r = packet.getFieldInt("r");
            AzStackClient.getInstance().getChargingGetBalanceListener().onCharginTopupComplete(r);
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

}
