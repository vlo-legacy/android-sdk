package com.chatsdk.network.worker;


import com.chatsdk.AzStackClient;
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
            if (AzStackClient.getInstance().getChargingGetBalanceListener() != null)
                AzStackClient.getInstance().getChargingGetBalanceListener().onCharginGetBalanceComplete(balance);

            //TingTing
            if (AzStackClient.getInstance().getAzStackChargingMobiGoListener() != null)
                AzStackClient.getInstance().getAzStackChargingMobiGoListener().onGetTimeMobigo(balance);
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

}
