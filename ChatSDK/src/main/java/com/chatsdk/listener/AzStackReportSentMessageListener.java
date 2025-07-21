package com.chatsdk.listener;

/**
 * Created by tantn on 3/28/2016.
 */
public interface AzStackReportSentMessageListener {
    public void onUpdateState(int msgId, int conversationId, int state);
}
