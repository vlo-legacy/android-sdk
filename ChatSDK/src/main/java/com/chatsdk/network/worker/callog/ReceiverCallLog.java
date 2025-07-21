package com.chatsdk.network.worker.callog;

import com.chatsdk.common.Common;
import com.chatsdk.database.model.AzCallLog;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.worker.ProcessorBase;
import com.chatsdk.service.NotifyService;

import org.json.JSONObject;

public class ReceiverCallLog extends ProcessorBase {
    //    DATA={"data":{"callId":1539234379,"duration":0,"recordTime":1539234415000,"azUserId":45355,
// "urlRecord":"http:\/\/record.chatsdk.co\/","from":"0983571545","to":"0899199907","callType":2,"status":2,"tags":""}}
    @Override
    public void process(Packet packet) {
        packet.decodeJson();
        try {
            JSONObject obData = (JSONObject) packet.getField("data");
            AzCallLog azCallLog = new AzCallLog();
            azCallLog.callId = obData.optLong("callId");
            azCallLog.recordTime = obData.optLong("recordTime");
            azCallLog.duration = obData.optInt("duration");
            azCallLog.userId = obData.optInt("azUserId");
            azCallLog.callType = obData.optInt("callType");
            azCallLog.status = obData.optInt("status");
            azCallLog.from = obData.optString("from");
            azCallLog.to = obData.optString("to");
            Common.callLogDb.insertCallLog(azCallLog);
            NotifyService.notifyCallLog(azCallLog);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
