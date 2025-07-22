package com.chatsdk.network.worker;


import com.chatsdk.ChatSdkClient;
import com.chatsdk.network.packet.Packet;

import org.json.JSONException;

//{"r":0,"balance":100000,"tmpId":2}
public class ChargingGetBalance extends ProcessorBase {

    @Override
    public void process(Packet packet) {
        packet.decodeJson();
        try {

            //IMCall
            int balance = packet.getFieldInt("balance");
            if (ChatSdkClient.getInstance().getChargingGetBalanceListener() != null)
                ChatSdkClient.getInstance().getChargingGetBalanceListener().onCharginGetBalanceComplete(balance);

            //TingTing
            if (ChatSdkClient.getInstance().getChatSdkChargingMobiGoListener() != null)
                ChatSdkClient.getInstance().getChatSdkChargingMobiGoListener().onGetTimeMobigo(balance);
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

}
