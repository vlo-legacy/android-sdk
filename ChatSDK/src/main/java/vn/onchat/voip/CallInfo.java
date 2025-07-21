package vn.onchat.voip;

import com.chatsdk.common.Constant;

public class CallInfo {

    private int userId;
    private String relayIp;
    private int relayPort;
    private int currentStatus = 0;
    private int callId;
    private String callUsername;
    private long callStartTime;
    private int srtpCall = Constant.SRTP_APP_TO_APP;

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getRelayIp() {
        return relayIp;
    }

    public void setRelayIp(String relayIp) {
        this.relayIp = relayIp;
    }

    public int getRelayPort() {
        return relayPort;
    }

    public void setRelayPort(int relayPort) {
        this.relayPort = relayPort;
    }

    public int getCurrentStatus() {
        return currentStatus;
    }

    public void setCurrentStatus(int currentStatus) {
        this.currentStatus = currentStatus;
    }

    public int getCallId() {
        return callId;
    }

    public void setCallId(int callId) {
        this.callId = callId;
    }

    public String getCallUsername() {
        return callUsername;
    }

    public void setCallUsername(String callUsername) {
        this.callUsername = callUsername;
    }

    public long getCallStartTime() {
        return callStartTime;
    }

    public void setCallStartTime(long callStartTime) {
        this.callStartTime = callStartTime;
    }

    public int getSrtpCall() {
        return srtpCall;
    }

    public void setSrtpCall(int srtpCall) {
        this.srtpCall = srtpCall;
    }
}
