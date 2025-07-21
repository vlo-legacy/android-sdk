package com.chatsdk.network.worker.call;

import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.network.connect.ConnectionManager;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.worker.ProcessorBase;

import vn.onchat.voip.CallUtil;

/**
 * @author Zaider
 *         DATA={"status":100,"relayServerPort":"","relayServer"
 *         :"","rbt":1,"codec"
 *         :"pcmu","rel":"INVITE","from":"84986776707","callId":39} //truong hop
 *         callout thi relayport vs relayserver null
 *          status 402 thì trả về mã lỗi charging:
 * - "chargingError" :
 * private static final int ERROR_JSON_PARSE = -1;
 * private static final int ERROR_COMMON = -2;
 * private static final int ERROR_CALLOUT_BUSSY = -3;
 * private static final int ERROR_BALANCE_ZERO = -4;
 * private static final int ERROR_NOT_EXIST_PRICE = -5;
 */
public class CallChangeStatus extends ProcessorBase {

    @Override
    public void process(Packet packet) {
        packet.decodeJson();
        try {
            int callId = packet.getFieldInt("callId");
            final int status = packet.getFieldInt("status");
            final String signature = packet.optFieldString("callSign", "");
            int chargingError = packet.optFieldInt("chargingError", 0);
            int reason = packet.optFieldInt("reason", 0);

            if (Common.callChangeStatusListener != null) {
                if (reason == 0)
                    Common.callChangeStatusListener.onChangeStatus(callId, status, signature, chargingError);
                else if (reason == 1)
                    Common.callChangeStatusListener.onChangeStatus(callId, 702, signature, chargingError);//end do gsm
            }

            if (Common.incomeCallChangeStatusListener != null) {
                if (reason == 0)
                    Common.incomeCallChangeStatusListener.onChangeStatus(callId, status, signature, chargingError);
                if (reason == 1)
                    Common.incomeCallChangeStatusListener.onChangeStatus(callId, 702, signature, chargingError);
            }
            // NotifyUtils.changeCallStatus(userId, status, signature);
            if (status >= 0) {
                if (CallUtil.currentCall != null && status == 100 && CallUtil.currentCall.getCurrentStatus() < 100) {
                    int rbt = 0;
                    try {
                        rbt = packet.getFieldInt("rbt");
                    } catch (Exception ex) {
                        rbt = 0;
                    }

                    String codec = packet.getFieldString("codec");
                    int echoTails = packet.optFieldInt("echoTails", Constant.ECHO_CANCELLATION_TAIL);
                    int volume = packet.optFieldInt("volumeAdj", 50);
                    final int fRbt = rbt;
                    // Thong bao voi nguoi dung co nhac chuong hay ko
                    // NotifyUtils.notifyRingtone(userId, rbt);
                    if (Common.callChangeStatusListener != null) {
                        Common.callChangeStatusListener.onHaveRingtone(callId, fRbt);
                    }

                    String relayServer = packet.optFieldString("relayServer", "");
                    int port = packet.optFieldInt("relayServerPort", 0);
                    if (port > 0) {
                        port += 2;
                    }
                    CallUtil.currentCall.setRelayIp(relayServer);
                    CallUtil.currentCall.setRelayPort(port);
                    CallUtil.startCall1(CallUtil.currentCall.getRelayIp(), CallUtil.currentCall.getRelayPort(),
                            "username__" + Common.userId, ConnectionManager.slaveClient.getLocalIp(),
                            CallUtil.currentCall.getCallUsername(), 1, 6, codec, Constant.SRTP_TX_KEY, Constant.SRTP_RX_KEY, CallUtil.currentCall.getSrtpCall(), echoTails, volume);
                } else if (CallUtil.currentCall != null && status == 200) {
                    CallUtil.currentCall.setCallStartTime(System.currentTimeMillis());

                    // tat nhac cho
                    CallUtil.setCalleeAnswered1();
                } else if (status == 700) {
                    if (CallUtil.currentCall != null && CallUtil.currentCall.getCurrentStatus() <= 200
                            && CallUtil.currentCall.getCurrentStatus() >= 100) {
                        Thread thread = new Thread(new Runnable() {
                            @Override
                            public void run() {
                                CallUtil.stopCall1();
                            }
                        });
                        thread.start();
                    }
                } else if (status == 600 || status == 603 || status == 480) {
                    // tu choi cuoc goi,may ban, timeout
                    if (CallUtil.currentCall != null && CallUtil.currentCall.getCurrentStatus() > 0) {
                        CallUtil.stopCall1();
                    }
                } else if (status == 402) {

                }

                if (CallUtil.currentCall != null) {
                    CallUtil.currentCall.setCurrentStatus(status);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

    }
}
