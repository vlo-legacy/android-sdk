package com.chatsdk.webrtc.libcall;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by tantn on 3/12/2016.
 */
public class WebRTCCallInfo {
    public int from;
    public int to;
    public int callId;
    public int userId;
    public JSONObject sdp;
    public int status;
    public List<JSONObject> candidateQueues = new ArrayList<>();
    public long timeStartAnswer = 0;//thoi diem nghe may
    public boolean isTimer = false;
    public boolean isCallout = false;
    public boolean isCallin = false;
    public boolean isStart = false;
    public int isEndCall = 0;
}
