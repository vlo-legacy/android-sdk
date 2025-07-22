package com.chatsdk.activity;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.os.Vibrator;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import com.chatsdk.ChatSdkClient;
import com.chatsdk.R;
import com.chatsdk.business.AppUserManager;
import com.chatsdk.business.SendPacketBusiness;
import com.chatsdk.business.UserManager;
import com.chatsdk.common.CallBack;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.DataHandler;
import com.chatsdk.common.DateTimeUtils;
import com.chatsdk.common.Notify;
import com.chatsdk.common.OnOneClickListener;
import com.chatsdk.common.Utils;
import com.chatsdk.database.model.AzContact;
import com.chatsdk.database.model.Conversation;
import com.chatsdk.database.model.IMMessage;
import com.chatsdk.listener.AppUserInfoListener;
import com.chatsdk.network.connect.PacketSenderThread;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.packet.ServiceType;
import com.chatsdk.service.NotifyService;
import com.chatsdk.view.dialog.AzDialog.BtnDialogListener;
import com.chatsdk.view.dialog.AzOkDialog;
import com.chatsdk.webrtc.libcall.MyWebRtcCallListener;
import com.chatsdk.webrtc.libcall.PeerConnectionManager;
import com.chatsdk.webrtc.libcall.WebRTCCallInfo;
import com.chatsdk.webrtc.libcall.WebRtcCallListener;
import com.chatsdk.webrtc.libcall.WebRtcCallUtil;

import org.json.JSONArray;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Timer;
import java.util.TimerTask;

//public class CallFromActivity extends CusActionbarActivity{
public class CallOutFromActivity extends CusActionbarActivity implements SensorEventListener, CallBack {
    private BroadcastReceiver connectedReceiver;
    private BroadcastReceiver diconnectedReceiver;
    private BroadcastReceiver callWebRTCStatusChangeReceiver;

    private ImageView imAvatar;
    private TextView tvName;
    private TextView tvStatus;
    private Button btnMute;
    private Button btnSpeaker;
    private FrameLayout btnEndcall;
    private String avatar;
    private String fullname;
    private int mUserId;
    private boolean isMute = false;
    private boolean isSpeaker = false;
    private Handler handler = new Handler();
    private int callId;
    private TimerTask timerTask;
    private Timer timer;
    private TimerTask timeoutTimerTask;
    private Timer timeoutTimer;
    private MediaPlayer busyPlayer;
    private MediaPlayer noRingtonePlayer;
    private MyOneClickListener oneClickListener = new MyOneClickListener();
    private IMMessage mMessage;
    private AudioManager audioManager;
    private Conversation mConversation;
    private SensorManager mSensorManager;
    private Sensor mProximity;
    private View vBlack;
    private Vibrator vibrator;
    private String chatSdkUserId;
    private String phoneNumber;
    private AzContact mContact;

    public static final int REQUEST_PERMISSION_CALL = 1;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.chatsdk_activity_free_call);
        // Keep screen active
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        getSupportActionBar().hide();

        Common.isCalling = true;

        mSensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        mProximity = mSensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY);
        mSensorManager.registerListener(this, mProximity, SensorManager.SENSOR_DELAY_NORMAL);
        mSensorManager.registerListener(this, mProximity, SensorManager.SENSOR_DELAY_NORMAL);
        vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);

        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            phoneNumber = extras.getString("phoneNumber");
            chatSdkUserId = extras.getString("chatSdkUserId");
            fullname = extras.getString("name");
            avatar = extras.getString("avatar");
        } else if (savedInstanceState != null) {
            phoneNumber = savedInstanceState.getString("phoneNumber");
            chatSdkUserId = savedInstanceState.getString("chatSdkUserId");
            fullname = savedInstanceState.getString("name");
            avatar = savedInstanceState.getString("avatar");
        }

        findViewById(R.id.tv_call_out).setVisibility(View.VISIBLE);
        imAvatar = (ImageView) findViewById(R.id.im_avatar);
        tvName = (TextView) findViewById(R.id.tv_name);
        tvStatus = (TextView) findViewById(R.id.tv_status);
        btnMute = (Button) findViewById(R.id.btn_mute);
        btnMute.setOnClickListener(oneClickListener);
        btnSpeaker = (Button) findViewById(R.id.btn_speaker);
        btnSpeaker.setOnClickListener(oneClickListener);
        btnEndcall = (FrameLayout) findViewById(R.id.btn_end);
        btnEndcall.setOnClickListener(oneClickListener);
        vBlack = findViewById(R.id.v_black);
        vBlack.setOnClickListener(oneClickListener);

        busyPlayer = MediaPlayer.create(this, R.raw.chatsdk_call_busy);
        busyPlayer.setVolume(1.0f, 1.0f);
        busyPlayer.setAudioStreamType(AudioManager.STREAM_MUSIC);
        busyPlayer.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
            @Override
            public void onCompletion(MediaPlayer mp) {
                audioManager.setSpeakerphoneOn(false);
                busyPlayer.release();
                busyPlayer = null;
            }
        });
        audioManager = (AudioManager) getSystemService(Context.AUDIO_SERVICE);

        Utils.displayPhoto(this, avatar, imAvatar);
        if (fullname != null) {
            tvName.setText(fullname);
        }

        registerListener();

        mContact = UserManager.getInstance().getContactUserId(mUserId);
        if (mContact == null && chatSdkUserId != null) {
            mContact = UserManager.getInstance().getContactByChatSdkUserId(chatSdkUserId);
        }

        if (mContact != null) {
            mUserId = mContact.getUserId();
            chatSdkUserId = mContact.getChatSdkUserId();
        }


        // check chatSdkUserId == null thi call luon
        if (chatSdkUserId == null || mUserId > 0) {
            startCall();
        } else {
            showProgressDialog(R.string.chatsdk_waiting_for_get_user_info, true);

            if (mContact == null) {
                mContact = new AzContact();
                if (chatSdkUserId != null) {
                    mContact.setChatSdkUserId(chatSdkUserId);
                    AppUserManager.getInstance().add(mContact);
                } else if (mUserId > 0) {
                    mContact.setUserId(mUserId);
                    UserManager.getInstance().addContact(mContact);
                }
            }

            mContact.setName(fullname);
            mContact.setAvatar(avatar);
            if (chatSdkUserId != null) {
                Packet packet = new Packet(ServiceType.LIST_USERINFO_BY_USERNAME);
                packet.setField("purpose", Constant.GET_USER_INFO_TO_CALL);
                packet.setField("appId", ChatSdkClient.getAppId());
                JSONArray jsonArray = new JSONArray();
                jsonArray.put(chatSdkUserId);
                packet.setField("usernameList", jsonArray);
                PacketSenderThread.getInstance().send(packet);
            }
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        mSensorManager.unregisterListener(this);

        PacketSenderThread.getInstance().clearAllCallInvite();
    }

    @Override
    public void onSaveInstanceState(Bundle outState) {
        outState.putString("chatSdkUserId", chatSdkUserId);
        outState.putString("name", fullname);
        outState.putString("avatar", avatar);
    }

    @Override
    public void onBackPressed() {
        WebRtcCallUtil.webRTCCallInfo = null;
        if (PeerConnectionManager.getInstance().callStarted)
            WebRtcCallUtil.stopCall();
        if (timer != null)
            timer.cancel();
        finish();
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if ((keyCode == KeyEvent.KEYCODE_HOME || keyCode == KeyEvent.KEYCODE_MENU)) {
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    private int saveCall() {
        SimpleDateFormat format = new SimpleDateFormat(Constant.DATETIME_FORMAT);
        Date date = new Date();
        String strTime = format.format(date);
        mMessage = new IMMessage(Common.userId, mUserId, "00:00", strTime, Constant.TYPE_CALL_OUT,
                Constant.CHAT_TYPE_PRIVATE);
        if (mContact != null) {
            mMessage.setFullname(mContact.getName());
        } else {
            mMessage.setFullname(fullname);
        }
        mMessage.setMsgId(++Common.messageId);
        mMessage.setIsRead(Constant.MESSAGE_READ);
        mMessage.setState(Constant.MESSAGE_SENT);
        mMessage.setShortDate(DateTimeUtils.getTime(date));
        int messageId = Common.messageDb.insertMessage(mMessage);
        mMessage.setId(messageId);
        // Save conversation
        mConversation = Common.messageDb.getConversationByUserId(mUserId, Constant.CHAT_TYPE_PRIVATE);
        boolean isExist = false;
        if (mConversation != null) {
            isExist = true;
        } else {
            isExist = false;
            mConversation = new Conversation();
        }
        mConversation.setUserId(mUserId);
        mConversation.setText(getString(R.string.chatsdk_call_message));
        mConversation.setDatetime(strTime);
        mConversation.setLastMsgId(mMessage.getMsgId());
        mConversation.setMsgType(Constant.CON_MSG_SEND);
        mConversation.setType(Constant.TYPE_CALL_OUT);
        mConversation.setChatType(Constant.CHAT_TYPE_PRIVATE);
        if (Common.context != null) {
            mConversation.setShortDate(Utils.getConversationTime(strTime, Common.context));
        }
        mConversation.setName(fullname);
        mConversation.setAvatar(avatar);
        if (isExist) {
            Common.messageDb.updateConversation(mConversation);
        } else {
            Common.messageDb.insertConversation(mConversation);
        }

        return messageId;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           String permissions[], int[] grantResults) {
        boolean isGranted = false;
        if (grantResults.length > 0) {
            for (int i = 0; i < grantResults.length; i++) {
                if (grantResults[i] != PackageManager.PERMISSION_GRANTED) {
                    isGranted = false;
                    break;
                } else {
                    isGranted = true;
                }
            }
        }
        switch (requestCode) {
            case REQUEST_PERMISSION_CALL:
                if (!isGranted) {
                    onBackPressed();
                } else {
                    startCall();
                }
                break;
        }
    }

    private class MyOneClickListener extends OnOneClickListener {

        @Override
        public void onOneClick(View v) {
            if (v.getId() == R.id.btn_mute) {
                isMute = !isMute;
                if (isMute) {
                    audioManager.setMicrophoneMute(true);
                    btnMute.setBackgroundResource(R.drawable.chatsdk_mute_selected);
                } else {
                    audioManager.setMicrophoneMute(false);
                    btnMute.setBackgroundResource(R.drawable.chatsdk_mute);
                }
            } else if (v.getId() == R.id.btn_speaker) {
                isSpeaker = !isSpeaker;
                if (isSpeaker) {
                    audioManager.setSpeakerphoneOn(true);
                    btnSpeaker.setBackgroundResource(R.drawable.chatsdk_ic_speaker_selected);
                } else {
                    audioManager.setSpeakerphoneOn(false);
                    btnSpeaker.setBackgroundResource(R.drawable.chatsdk_ic_speaker);
                }
            } else if (v.getId() == R.id.btn_end) {
                // Update ui
                tvStatus.setText(R.string.chatsdk_call_ended);
                btnEndcall.setEnabled(false);
                vBlack.setVisibility(View.VISIBLE);
                vBlack.setBackgroundResource(R.color.chatsdk_ab_bg_black);
                handler.postDelayed(new Runnable() {

                    @Override
                    public void run() {
                        btnEndcall.setBackgroundResource(R.drawable.chatsdk_btn_endcall_pressed);
                    }
                }, 500);

                // Shutdow call screen after 2 senconds
                handler.postDelayed(new Runnable() {

                    @Override
                    public void run() {
                        reset();
                        Common.isCalling = false;
                        unRegisterListener();
                        onBackPressed();
                    }
                }, 2000);

                // Stop call
                // Tat tieng tut tut
                if (noRingtonePlayer != null && noRingtonePlayer.isPlaying()) {
                    audioManager.setSpeakerphoneOn(false);
                    noRingtonePlayer.stop();
                    noRingtonePlayer.release();
                    noRingtonePlayer = null;
                }

                int answered = 0;
                if (WebRtcCallUtil.webRTCCallInfo != null) {
                    //check neu dang goi thi gui ban tin end call
                    if (WebRtcCallUtil.webRTCCallInfo.status == 200) {
                        SendPacketBusiness.webRTCCallOutStopCall();
//                                SendPacketBusiness.webRTCCallStatusChange(WebRtcCallUtil.webRTCCallInfo.userId, WebRtcCallUtil.webRTCCallInfo.callId, 700);//ngat cuoc goi
                    } else {//chua nge may, tu choi cuoc goi
                        SendPacketBusiness.webRTCCallOutStopCall();
//                                SendPacketBusiness.webRTCCallStatusChange(WebRtcCallUtil.webRTCCallInfo.userId, WebRtcCallUtil.webRTCCallInfo.callId, 603);//tu choi
                    }
                    if (PeerConnectionManager.getInstance().callStarted)
                        WebRtcCallUtil.stopCall();
                    long duration = 0;
                    duration = System.currentTimeMillis() - WebRtcCallUtil.webRTCCallInfo.timeStartAnswer;
                    updateFinishCall(mMessage, (int) duration, Constant.MESSAGE_DELIVERED);
                }

                // Stop timeout check
                if (timeoutTimer != null)
                    timeoutTimer.cancel();
                if (timer != null)
                    timer.cancel();
            } else if (v.getId() == R.id.v_black) {
            }
        }
    }

    private void reset() {
        audioManager.setSpeakerphoneOn(false);
    }

    @Override
    public void onAccuracyChanged(Sensor arg0, int arg1) {

    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        float value = event.values[0];
        if (value == 0) {
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
            getWindow().clearFlags(WindowManager.LayoutParams.FLAG_FORCE_NOT_FULLSCREEN);
            vBlack.setVisibility(View.VISIBLE);
        } else {
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_FORCE_NOT_FULLSCREEN);
            getWindow().clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
            vBlack.setVisibility(View.GONE);
        }
    }

    private void updateFinishCall(IMMessage imMessage, int duration, int state) {
        Object[] params = new Object[3];
        params[0] = imMessage;
        params[1] = duration;
        params[2] = state;
        DataHandler handler = new DataHandler(this, this);
        handler.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, params);
    }

    private void doUpdateFinishCall(IMMessage imMessage, int duration, int state) {
        WebRtcCallUtil.webRTCCallInfo.status = 1000;
        imMessage.setText(Utils.getCallTime(duration));
        imMessage.setState(state);
        Common.messageDb.updateCall(imMessage);
        mConversation.setState(state);
        Common.messageDb.updateConversation(mConversation);
        NotifyService.notifyMakeCall(imMessage);
    }

    @Override
    public void start() {
    }

    @Override
    public void doWork(Object... params) {
        doUpdateFinishCall((IMMessage) params[0], (Integer) params[1], (Integer) params[2]);
    }

    @Override
    public void end(Object[] params) {
    }

    private void registerListener() {
        Common.appUserInfoListenerForCall = new AppUserInfoListener() {

            @Override
            public void onDoneReceiveUserInfo(final int result, final int userId,
                                              final String chatSdkUserId) {
                handler.post(new Runnable() {

                    @Override
                    public void run() {
                        if (CallOutFromActivity.this.chatSdkUserId != null && chatSdkUserId != null && CallOutFromActivity.this.chatSdkUserId.equals(chatSdkUserId)) {
                            dismissProgressDialog();
                            if (result == 0) {
                                AzContact contact = UserManager.getInstance().getContactUserId(userId);
                                if (contact != null) {
                                    mUserId = contact.getUserId();
                                    startCall();
                                }
                            } else {
                                String name = CallOutFromActivity.this.chatSdkUserId;
                                if (fullname != null && fullname.trim().length() > 0) {
                                    name = fullname;
                                }
                                AzOkDialog dialog = new AzOkDialog(CallOutFromActivity.this);
                                dialog.setContent(getString(R.string.chatsdk_app_userid_not_registered, name,
                                        name));
                                dialog.setOkListener(new BtnDialogListener() {

                                    @Override
                                    public void onClick() {
                                        onBackPressed();
                                    }
                                });
                                dialog.setCancelable(false);
                                dialog.show();
                            }
                        }
                    }
                });
            }
        };

        IntentFilter filter1 = new IntentFilter(Notify.DICONNECTED.getValue());
        diconnectedReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
            }
        };
        LocalBroadcastManager.getInstance(this).registerReceiver(diconnectedReceiver, filter1);
        IntentFilter filter2 = new IntentFilter(Notify.CONNECTED.getValue());
        connectedReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
            }
        };
        LocalBroadcastManager.getInstance(this).registerReceiver(connectedReceiver, filter2);

        callWebRTCStatusChangeReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                int callId = intent.getIntExtra("callId", 0);
                int status = intent.getIntExtra("status", 0);
                WebRtcCallUtil.webRTCCallInfo.status = status;
                if (WebRtcCallUtil.webRTCCallInfo == null || WebRtcCallUtil.webRTCCallInfo.callId != callId)
                    return;
                if (status < 0) {
                    // Block
                    String text = "";
                    if (status == -3) {
                        text = getString(R.string.chatsdk_call_block, fullname);
                    } else if (status == -2) {
                        text = getString(R.string.chatsdk_call_friend_only, fullname);
                    }
                    tvStatus.setText(text);
                    btnEndcall.setEnabled(false);
                    btnEndcall.setBackgroundResource(R.drawable.chatsdk_btn_endcall_pressed);
                    vBlack.setVisibility(View.VISIBLE);
                    vBlack.setBackgroundResource(R.color.chatsdk_ab_bg_black);

                    handler.postDelayed(new Runnable() {

                        @Override
                        public void run() {
                            Common.isCalling = false;
                            // unRegisterReceiver();
                            unRegisterListener();
                            onBackPressed();
                        }
                    }, 2000);

                    if (busyPlayer != null && !busyPlayer.isPlaying()) {
                        audioManager.setSpeakerphoneOn(false);
                        busyPlayer.start();
                    }
                    updateFinishCall(mMessage, 0, Constant.MESSAGE_BLOCK);
                    reset();
                } else if (status == 100) {//connect den server
                    WebRtcCallUtil.webRTCCallInfo.status = 100;
                    tvStatus.setText(R.string.chatsdk_calling);
                } else if (status == 180) {//do chuong
                    WebRtcCallUtil.webRTCCallInfo.status = 180;
                    tvStatus.setText(R.string.chatsdk_ringing);
                } else if (status == 200) {
                    WebRtcCallUtil.webRTCCallInfo.status = 200;
                    // Connected
                    vibrator.vibrate(500);
                    timer = new Timer();
                    timerTask = new TimerTask() {

                        @Override
                        public void run() {
                            handler.post(new Runnable() {

                                @Override
                                public void run() {
                                    if (WebRtcCallUtil.webRTCCallInfo != null) {
                                        tvStatus.setText(Utils.getCallTime(System.currentTimeMillis(),
                                                WebRtcCallUtil.webRTCCallInfo.timeStartAnswer));
                                    }
                                }
                            });
                        }
                    };
                    timer.schedule(timerTask, 0, 1000);
                    WebRtcCallUtil.webRTCCallInfo.timeStartAnswer = System.currentTimeMillis();
                    WebRtcCallUtil.webRTCCallInfo.isTimer = true;
                } else if (status == 600) {//busy
                    WebRtcCallUtil.webRTCCallInfo.status = 600;
                    tvStatus.setText(R.string.chatsdk_call_busy);
                    btnEndcall.setEnabled(false);
                    btnEndcall.setBackgroundResource(R.drawable.chatsdk_btn_endcall_pressed);
                    vBlack.setVisibility(View.VISIBLE);
                    vBlack.setBackgroundResource(R.color.chatsdk_ab_bg_black);

                    updateFinishCall(mMessage, 0, Constant.MESSAGE_DELIVERED);

                    // Busy
                    if (busyPlayer != null && !busyPlayer.isPlaying()) {
                        audioManager.setSpeakerphoneOn(false);
                        busyPlayer.start();
                    }

                    handler.postDelayed(new Runnable() {

                        @Override
                        public void run() {
                            reset();
                            Common.isCalling = false;
                            // unRegisterReceiver();
                            unRegisterListener();
                            onBackPressed();
                        }
                    }, 2000);
                } else if (status == 603) {//tu choi cuoc goi
                    WebRtcCallUtil.webRTCCallInfo.status = 603;
                    tvStatus.setText(R.string.chatsdk_reject);
                    btnEndcall.setEnabled(false);
                    btnEndcall.setBackgroundResource(R.drawable.chatsdk_btn_endcall_pressed);
                    vBlack.setVisibility(View.VISIBLE);
                    vBlack.setBackgroundResource(R.color.chatsdk_ab_bg_black);

                    updateFinishCall(mMessage, 0, Constant.MESSAGE_DELIVERED);

                    // Reject
                    if (busyPlayer != null && !busyPlayer.isPlaying()) {
                        audioManager.setSpeakerphoneOn(false);
                        busyPlayer.start();
                    }

                    handler.postDelayed(new Runnable() {

                        @Override
                        public void run() {
                            reset();
                            Common.isCalling = false;
                            unRegisterListener();
                            onBackPressed();
                        }
                    }, 2000);
                } else if (status == 700 || status == -555 || status == 486) {//ngat may/dang call tren may khac
                    WebRtcCallUtil.webRTCCallInfo.status = 700;
                    btnEndcall.setEnabled(false);
                    btnEndcall.setBackgroundResource(R.drawable.chatsdk_btn_endcall_pressed);
                    vBlack.setVisibility(View.VISIBLE);
                    vBlack.setBackgroundResource(R.color.chatsdk_ab_bg_black);

                    // End call
                    if (busyPlayer != null && !busyPlayer.isPlaying()) {
                        audioManager.setSpeakerphoneOn(false);
                        busyPlayer.start();
                    }

                    handler.postDelayed(new Runnable() {

                        @Override
                        public void run() {
                            reset();
                            Common.isCalling = false;
                            unRegisterListener();
                            onBackPressed();
                        }
                    }, 2000);
                    // Save call log
                    long duration = 0;
                    duration = System.currentTimeMillis() - WebRtcCallUtil.webRTCCallInfo.timeStartAnswer;
                    updateFinishCall(mMessage, (int) duration, Constant.MESSAGE_DELIVERED);
                    // Disconnect
                    if (timer != null)
                        timer.cancel();
                    tvStatus.setText(R.string.chatsdk_call_ended);
                }
            }
        };
        LocalBroadcastManager.getInstance(this).registerReceiver(callWebRTCStatusChangeReceiver, new IntentFilter(Notify.CHANGE_CALL_STATUS.getValue()));
    }

    private void unRegisterListener() {
        Common.callChangeStatusListener = null;
        Common.appUserInfoListenerForCall = null;
        LocalBroadcastManager.getInstance(this).unregisterReceiver(connectedReceiver);
        LocalBroadcastManager.getInstance(this).unregisterReceiver(diconnectedReceiver);
        LocalBroadcastManager.getInstance(this).unregisterReceiver(callWebRTCStatusChangeReceiver);
    }

    private void startCall() {
        // tao timer check time out cuoc goi di >>>> stopcall
        final long startCalltime = System.currentTimeMillis();
        timeoutTimer = new Timer();
        timeoutTimerTask = new TimerTask() {

            @Override
            public void run() {
                if ((System.currentTimeMillis() - startCalltime) > 60000) {
                    //check neu do chuong hoac dang connect sau 60s thi ngat cuoc goi
                    if (WebRtcCallUtil.webRTCCallInfo != null && WebRtcCallUtil.webRTCCallInfo.status < 200) {
                        timeoutTimer.cancel();
                        handler.post(new Runnable() {

                            @Override
                            public void run() {
                                btnEndcall.setEnabled(false);
                                btnEndcall.setBackgroundResource(R.drawable.chatsdk_btn_endcall_pressed);
                                tvStatus.setText(R.string.chatsdk_call_time_out);
                                vBlack.setVisibility(View.VISIBLE);
                                vBlack.setBackgroundResource(R.color.chatsdk_ab_bg_black);
                            }
                        });
                        handler.postDelayed(new Runnable() {

                            @Override
                            public void run() {
                                Common.isCalling = false;
                                reset();
                                unRegisterListener();
                                onBackPressed();
                            }
                        }, 2000);

                        if (noRingtonePlayer != null && noRingtonePlayer.isPlaying()) {
                            audioManager.setSpeakerphoneOn(false);
                            noRingtonePlayer.stop();
                            noRingtonePlayer.release();
                            noRingtonePlayer = null;
                        }

                        if (busyPlayer != null && !busyPlayer.isPlaying()) {
                            audioManager.setSpeakerphoneOn(false);
                            busyPlayer.start();
                        }
                        handler.post(new Runnable() {
                            @Override
                            public void run() {
                                if (PeerConnectionManager.getInstance().callStarted) {
                                    WebRtcCallUtil.stopCall();
                                }
                            }
                        });
                        updateFinishCall(mMessage, 0, Constant.MESSAGE_DELIVERED);
                    }
                }
            }
        };
        timeoutTimer.schedule(timeoutTimerTask, 0, 1000);

        // Save log
        callId = saveCall();
        WebRtcCallUtil.webRTCCallInfo = new WebRTCCallInfo();
        WebRtcCallUtil.webRTCCallInfo.from = Common.userId;
        WebRtcCallUtil.webRTCCallInfo.to = mUserId;
        WebRtcCallUtil.webRTCCallInfo.userId = mUserId;
        WebRtcCallUtil.webRTCCallInfo.callId = callId;
        WebRtcCallUtil.webRTCCallInfo.status = 0;//start
        WebRtcCallUtil.webRTCCallInfo.timeStartAnswer = 0;
        WebRtcCallUtil.webRTCCallInfo.isCallout = true;

        //sen invite
        WebRtcCallListener listener = new MyWebRtcCallListener();
        if (!PeerConnectionManager.getInstance().callStarted) {
            //send ban tin invite len
            SendPacketBusiness.webRTCCallOutInvite("0967915018", callId);

            WebRtcCallUtil.startCall(Common.context, listener, true, null, null, false);
        }
    }
}
