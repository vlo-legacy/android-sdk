package com.chatsdk.network.worker.callog;

import com.chatsdk.common.Common;
import com.chatsdk.database.model.AzCallLog;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.worker.ProcessorBase;

import org.json.JSONArray;
import org.json.JSONObject;

public class CallogList extends ProcessorBase {
    @Override
    public void process(Packet packet) {
        packet.decodeJson();
        try {
            int r = packet.optFieldInt("r", 0);
            if (r == 1) {
                JSONArray arrData = (JSONArray) packet.getField("data");
                for (int i = 0; i < arrData.length(); i++) {
                    AzCallLog azCallLog = new AzCallLog();
                    JSONObject obItem = arrData.getJSONObject(i);
                    azCallLog.callId = obItem.optLong("callId");
                    azCallLog.recordTime = obItem.optLong("recordTime");
                    azCallLog.duration = obItem.optInt("duration");
                    azCallLog.userId = obItem.optInt("userId");
                    azCallLog.callType = obItem.optInt("callType");
                    azCallLog.status = obItem.optInt("status");
                    azCallLog.from = obItem.optString("from");
                    azCallLog.to = obItem.optString("to");
                    if (Common.callLogDb.getCallLogById(azCallLog.callId) == null) {
                        Common.callLogDb.insertCallLog(azCallLog);
                    }
                }
            }
//            NotifyService.sendListCallLog(lstCallLog);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
