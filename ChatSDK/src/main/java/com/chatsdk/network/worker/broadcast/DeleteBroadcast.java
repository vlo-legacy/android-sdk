package com.chatsdk.network.worker.broadcast;

import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.worker.ProcessorBase;
import com.chatsdk.service.NotifyService;

import org.json.JSONException;

/**
 * Created by VuVan on 09/05/2016.
 */
public class DeleteBroadcast extends ProcessorBase {
    @Override
    public void process(Packet packet) {

        packet.decodeJson();

        try {
            int r = packet.optFieldInt("r", 1);
            int broadcastId = packet.getFieldInt("id");

            NotifyService.notifyDeleteBroadcast(r, broadcastId);

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
}
