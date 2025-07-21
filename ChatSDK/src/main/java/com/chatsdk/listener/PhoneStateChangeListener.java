package com.chatsdk.listener;

import android.telephony.PhoneStateListener;
import android.telephony.TelephonyManager;
import android.util.Log;

import com.chatsdk.common.Common;
import com.chatsdk.service.NotifyService;
import com.chatsdk.webrtc.libcall.WebRtcCallUtil;

import vn.onchat.voip.CallUtil;

/**
 * Created by tantn on 1/8/2016.
 */
public class PhoneStateChangeListener extends PhoneStateListener {
    public static boolean wasRinging;

    @Override
    public void onCallStateChanged(int state, String incomingNumber) {
        switch (state) {
            case TelephonyManager.CALL_STATE_RINGING:
                Log.i("TAG", "+++++++++++++++RINGING GSM");
                //stop call ip
                if (Common.callChangeStatusListener != null) {
                    Common.callChangeStatusListener.onChangeStatus(CallUtil.currentCall.getCallId(), 703, null, 0);
                }
                if (Common.incomeCallChangeStatusListener != null) {
                    Common.incomeCallChangeStatusListener.onChangeStatus(CallUtil.currentCall.getCallId(), 703, null, 0);
                }

                if (WebRtcCallUtil.webRTCCallInfo != null)
                    NotifyService.changeCallWebRTCStatus(WebRtcCallUtil.webRTCCallInfo.callId, 703);
                break;
        }
    }
}
