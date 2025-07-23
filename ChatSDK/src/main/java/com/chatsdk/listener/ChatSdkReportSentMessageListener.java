package com.chatsdk.listener;

/**
 * Created by Zaider
 */
public interface ChatSdkReportSentMessageListener {
    public void onUpdateState(int msgId, int conversationId, int state);
}
