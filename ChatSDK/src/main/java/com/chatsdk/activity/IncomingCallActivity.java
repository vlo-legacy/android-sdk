package com.chatsdk.activity;

import android.Manifest;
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
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Vibrator;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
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
import com.chatsdk.listener.CallChangeStatusListener;
import com.chatsdk.network.connect.ConnectionManager;
import com.chatsdk.network.connect.PacketSenderThread;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.packet.ServiceType;
import com.chatsdk.service.Notification;
import com.chatsdk.service.NotifyService;
import com.chatsdk.universalimageloader.core.DisplayImageOptions;
import com.chatsdk.universalimageloader.core.ImageLoader;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

import vn.onchat.voip.CallInfo;
import vn.onchat.voip.CallUtil;

public class IncomingCallActivity extends CusActionbarActivity implements SensorEventListener, CallBack {
    private BroadcastReceiver connectedReceiver;
    private BroadcastReceiver diconnectedReceiver;

    private int stateNetwork = 1;//dang connect mang

    private int mUserId;
    private int callId;
    private MediaPlayer ringingPlayer;
    private MediaPlayer endcallPlayer;
    private Handler handler = new Handler();
    private TimerTask timerTask;
    private Timer timer;
    private TextView tvStatus;
    private View vBottom;
    private View vReject;
    private String relayServer = "";
    private int port;
    private View vSpeaker;
    private View vAccept;
    private TimerTask timeoutTimerTask;
    private Timer timeoutTimer;
    private MyOneClickListener myOneClickListener = new MyOneClickListener();
    private IMMessage mMessage;
    private boolean isSpeaker = false;
    private Button btnSpeaker;
    private AudioManager audioManager;
    private boolean isMute = false;
    private Button btnMute;
    private Conversation mConversation;
    //    private Button btnAdd;
    private FrameLayout btnEndcall;
    private View vBlack;
    private SensorManager mSensorManager;
    private Sensor mProximity;
    private String name;
    private String avatar;
    private Vibrator vibrator;
//    private int mOriginalMode;

    public static final int REQUEST_PERMISSION_CALL = 1;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.chatsdk_activity_income_call);

        Utils.log("start IncomingCallActivity");

        // Keep screen active
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        getSupportActionBar().hide();

        Utils.turnOnScreen(this);
        Common.isCalling = true;
        mSensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        mProximity = mSensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY);
        vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);

        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            mUserId = extras.getInt(Constant.USER_ID);
            callId = extras.getInt(Constant.CALL_ID);
            relayServer = extras.getString(Constant.RELAY_SERVER);
            port = extras.getInt(Constant.RELAY_SERVER_PORT);
            name = extras.getString(Constant.NAME);
            avatar = extras.getString(Constant.AVATAR);
        } else if (savedInstanceState != null) {
            mUserId = savedInstanceState.getInt(Constant.USER_ID);
            callId = savedInstanceState.getInt(Constant.CALL_ID);
            relayServer = savedInstanceState.getString(Constant.RELAY_SERVER);
            port = savedInstanceState.getInt(Constant.RELAY_SERVER_PORT);
            name = savedInstanceState.getString(Constant.NAME);
            avatar = savedInstanceState.getString(Constant.AVATAR);
        }

        // tao timer check time out cuoc goi di >>>> stopcall
        final long startCalltime = System.currentTimeMillis();
        timeoutTimer = new Timer();
        timeoutTimerTask = new TimerTask() {

            @Override
            public void run() {
                // New goi qua 60s khong co tin hieu tra loi
                if ((System.currentTimeMillis() - startCalltime) > 60000) {
                    if (CallUtil.currentCall != null && CallUtil.currentCall.getCurrentStatus() < 200) {
                        timeoutTimer.cancel();
                        handler.post(new Runnable() {

                            @Override
                            public void run() {
                                vBottom.setVisibility(View.INVISIBLE);
                                tvStatus.setText(R.string.chatsdk_call_time_out);
                                vBlack.setVisibility(View.VISIBLE);
                                vBlack.setBackgroundResource(R.color.chatsdk_ab_bg_black);
                            }
                        });
                        handler.postDelayed(new Runnable() {

                            @Override
                            public void run() {
                                if (endcallPlayer != null && endcallPlayer.isPlaying()) {
                                    audioManager.setSpeakerphoneOn(false);
                                    endcallPlayer.stop();
                                    endcallPlayer.release();
                                    endcallPlayer = null;
                                }
                                CallUtil.isInCall = false;
                                reset();
                                Common.isCalling = false;
                                unRegisterListener();
                                if (ChatSdkClient.getInstance().getChatBackListener() != null) {
                                    //ChatSdkClient.getInstance().getChatBackListener().onChatBackClick(IncomingCallActivity.this);
                                }
                                finish();
                            }
                        }, 2000);

                        vibrator.cancel();

                        if (ringingPlayer != null && ringingPlayer.isPlaying()) {
                            audioManager.setSpeakerphoneOn(false);
                            ringingPlayer.stop();
                            ringingPlayer.release();
                            ringingPlayer = null;
                        }

                        if (endcallPlayer != null && !endcallPlayer.isPlaying()) {
                            audioManager.setSpeakerphoneOn(true);
                            endcallPlayer.start();
                        }

                        mMessage.setIsRead(Constant.MESSAGE_UNREAD);
                        updateCall(mMessage, 0);
                    }
                }
            }
        };
        timeoutTimer.schedule(timeoutTimerTask, 0, 1000);

        ImageView imAvatar = (ImageView) findViewById(R.id.im_avatar);
        TextView tvName = (TextView) findViewById(R.id.tv_name);
        tvStatus = (TextView) findViewById(R.id.tv_status);

        vAccept = findViewById(R.id.v_accept);
        vSpeaker = findViewById(R.id.v_speaker);
        vBottom = findViewById(R.id.v_bottom);
        vReject = findViewById(R.id.v_reject);
        vReject.setOnClickListener(myOneClickListener);

        btnSpeaker = (Button) findViewById(R.id.btn_speaker);
        btnSpeaker.setOnClickListener(myOneClickListener);
        btnMute = (Button) findViewById(R.id.btn_mute);
        btnMute.setOnClickListener(myOneClickListener);
        btnEndcall = (FrameLayout) findViewById(R.id.btn_end);
        btnEndcall.setOnClickListener(myOneClickListener);
        vBlack = findViewById(R.id.v_black);
        vBlack.setOnClickListener(myOneClickListener);

        View btnAnswer = findViewById(R.id.btn_answer);
        btnAnswer.setOnClickListener(myOneClickListener);

        if (name == null || name.length() == 0) {
            AzContact contact = UserManager.getInstance().getContactUserId(mUserId);
            if (contact != null) {
                name = contact.getName();
                avatar = contact.getAvatar();
            }
        }

        if (name != null) {
            tvName.setText(name);
        }

        if (avatar != null) {
            DisplayImageOptions options = new DisplayImageOptions.Builder()
                    .showImageOnLoading(R.drawable.chatsdk_avatar_contact_large)
                    .showImageForEmptyUri(R.drawable.chatsdk_avatar_contact_large)
                    .showImageOnFail(R.drawable.chatsdk_avatar_contact_large).cacheInMemory(true).cacheOnDisk(true)
                    .build();
            try {
                ImageLoader.getInstance().displayImage(avatar, imAvatar, options);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        audioManager = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
        if (audioManager.getRingerMode() == AudioManager.RINGER_MODE_NORMAL) {
            ringingPlayer = MediaPlayer.create(this, R.raw.chatsdk_incoming_call_ring3);
            ringingPlayer.setAudioStreamType(AudioManager.STREAM_MUSIC);
            audioManager.setSpeakerphoneOn(true);
            ringingPlayer.setLooping(true);
            ringingPlayer.start();
        }
        long[] pattern = {0, 2000, 1000};
        vibrator.vibrate(pattern, 0);

        endcallPlayer = MediaPlayer.create(this, R.raw.chatsdk_call_ended);
        endcallPlayer.setAudioStreamType(AudioManager.STREAM_MUSIC);
        endcallPlayer.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
            @Override
            public void onCompletion(MediaPlayer mp) {
                audioManager.setSpeakerphoneOn(false);
                endcallPlayer.release();
                endcallPlayer = null;
            }
        });

        // Save call
        haveReceiveCall();

        // Check permission
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            List<String> lstPermissions = new ArrayList<>();
            if (ContextCompat.checkSelfPermission(this,
                    Manifest.permission.RECORD_AUDIO)
                    != PackageManager.PERMISSION_GRANTED) {
                lstPermissions.add(Manifest.permission.RECORD_AUDIO);
            }

            if (lstPermissions.size() > 0) {
                String[] permissions = new String[lstPermissions.size()];
                for (int i = 0; i < lstPermissions.size(); i++) {
                    permissions[i] = lstPermissions.get(i);
                }
                ActivityCompat.requestPermissions(this, permissions, REQUEST_PERMISSION_CALL);
                return;
            }
        }

        startCall();
    }

    @Override
    public void onBackPressed() {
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
                    tvStatus.setText(R.string.chatsdk_call_ended);
                    vReject.setEnabled(false);
                    vBlack.setVisibility(View.VISIBLE);
                    vBlack.setBackgroundResource(R.color.chatsdk_ab_bg_black);
                    handler.postDelayed(new Runnable() {

                        @Override
                        public void run() {
                            vReject.setBackgroundResource(R.drawable.chatsdk_btn_endcall_pressed);
                        }
                    }, 500);
                    handler.postDelayed(new Runnable() {

                        @Override
                        public void run() {
                            reset();
                            Common.isCalling = false;
                            unRegisterListener();
                            if (ChatSdkClient.getInstance().getChatBackListener() != null) {
                                //ChatSdkClient.getInstance().getChatBackListener().onChatBackClick(IncomingCallActivity.this);
                            }
                            finish();
                        }
                    }, 2000);
                    if (CallUtil.currentCall != null) {
                        CallUtil.currentCall.setCurrentStatus(603);
                    }
                    // Save call log
                    if (CallUtil.isInCall) {
                        updateCall(mMessage, 0);
                    }

                    // Stop timeout check
                    if (timeoutTimer != null) {
                        timeoutTimer.cancel();
                    }

                    Packet packet1 = new Packet(ServiceType.CALL_STATUS_CHANGE);
                    packet1.setField("to", mUserId);
                    packet1.setField("callId", callId);
                    packet1.setField("status", 603);
                    packet1.setField("answered", 0);
                    packet1.setField("p2p", 0);
                    packet1.setField("duration", 0);
                    PacketSenderThread.getInstance().send(packet1);

                    vibrator.cancel();

                    if (ringingPlayer != null && ringingPlayer.isPlaying()) {
                        audioManager.setSpeakerphoneOn(false);
                        ringingPlayer.stop();
                        ringingPlayer.release();
                        ringingPlayer = null;
                    }
                } else {
                    startCall();
                }
                break;
        }
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if ((keyCode == KeyEvent.KEYCODE_HOME || keyCode == KeyEvent.KEYCODE_MENU)) {
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    private int haveReceiveCall() {
        SimpleDateFormat format = new SimpleDateFormat(Constant.DATETIME_FORMAT);
        Date date = new Date();
        String strTime = format.format(date);
        mMessage = new IMMessage(mUserId, Common.userId, "00:00", strTime, Constant.TYPE_CALL_TO,
                Constant.CHAT_TYPE_PRIVATE);
        mMessage.setIsRead(Constant.MESSAGE_READ);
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
        mConversation.setMsgType(Constant.CON_MSG_RECEIVE);
        mConversation.setType(Constant.TYPE_CALL_TO);
        mConversation.setChatType(Constant.CHAT_TYPE_PRIVATE);
        if (Common.context != null) {
            mConversation.setShortDate(Utils.getConversationTime(strTime, Common.context));
        }
        mConversation.setName(name);
        mConversation.setAvatar(avatar);
        if (isExist) {
            Common.messageDb.updateConversation(mConversation);
        } else {
            Common.messageDb.insertConversation(mConversation);
        }

        return messageId;
    }

    private class MyOneClickListener extends OnOneClickListener {

        @Override
        public void onOneClick(View v) {
            if (v.getId() == R.id.btn_answer) {
                //check connect chatsdkclient
                if (ChatSdkClient.getInstance() != null)
                    ChatSdkClient.getInstance().connectIfDiconnect();

                mSensorManager.registerListener(IncomingCallActivity.this, mProximity,
                        SensorManager.SENSOR_DELAY_NORMAL);
                vibrator.cancel();

                vSpeaker.setVisibility(View.VISIBLE);
                vAccept.setVisibility(View.GONE);
                btnEndcall.setVisibility(View.VISIBLE);

                // Stop timeout check
                if (timeoutTimer != null) {
                    timeoutTimer.cancel();
                }

                Packet packet = new Packet(ServiceType.CALL_STATUS_CHANGE);
                packet.setField("to", mUserId);
                packet.setField("callId", callId);
                packet.setField("status", 200);
                packet.setField("codec", CallUtil.selectedCodec);
                PacketSenderThread.getInstance().send(packet);

                CallUtil.currentCall.setCurrentStatus(200);
                CallUtil.currentCall.setCallStartTime(System.currentTimeMillis());
                audioManager.setMode(AudioManager.MODE_IN_COMMUNICATION);
                CallUtil.startCall1(CallUtil.currentCall.getRelayIp(), CallUtil.currentCall.getRelayPort(),
                        "username__" + Common.userId, ConnectionManager.slaveClient.getLocalIp(),
                        CallUtil.currentCall.getCallUsername(), 2, 6, CallUtil.selectedCodec, Constant.SRTP_TX_KEY, Constant.SRTP_RX_KEY, Constant.SRTP_APP_TO_APP, CallUtil.mEchoCancellationTailMs, CallUtil.mVolume);

                if (ringingPlayer != null && ringingPlayer.isPlaying()) {
                    audioManager.setSpeakerphoneOn(false);
                    ringingPlayer.stop();
                    ringingPlayer.release();
                    ringingPlayer = null;
                }

                timer = new Timer();
                timerTask = new TimerTask() {

                    @Override
                    public void run() {
                        handler.post(new Runnable() {

                            @Override
                            public void run() {
                                if (CallUtil.currentCall != null) {
                                    tvStatus.setText(Utils.getCallTime(System.currentTimeMillis(),
                                            CallUtil.currentCall.getCallStartTime()));
                                }
                            }
                        });
                    }
                };
                timer.schedule(timerTask, 0, 1000);
            } else if (v.getId() == R.id.v_reject) {
                //check connect chatsdkclient
                if (ChatSdkClient.getInstance() != null)
                    ChatSdkClient.getInstance().connectIfDiconnect();

                tvStatus.setText(R.string.chatsdk_call_ended);
                vReject.setEnabled(false);
                vBlack.setVisibility(View.VISIBLE);
                vBlack.setBackgroundResource(R.color.chatsdk_ab_bg_black);
                handler.postDelayed(new Runnable() {

                    @Override
                    public void run() {
                        vReject.setBackgroundResource(R.drawable.chatsdk_btn_endcall_pressed);
                    }
                }, 500);
                handler.postDelayed(new Runnable() {

                    @Override
                    public void run() {
                        reset();
                        Common.isCalling = false;
                        unRegisterListener();
                        if (ChatSdkClient.getInstance().getChatBackListener() != null) {
                            //ChatSdkClient.getInstance().getChatBackListener().onChatBackClick(IncomingCallActivity.this);
                        }
                        finish();
                    }
                }, 2000);
//                Thread thread = new Thread(new Runnable() {
//
//                    @Override
//                    public void run() {
                if (CallUtil.currentCall != null) {
                    CallUtil.currentCall.setCurrentStatus(603);
                }
                // Save call log
                if (CallUtil.isInCall) {
                    updateCall(mMessage, 0);
                }

                // Stop timeout check
                if (timeoutTimer != null) {
                    timeoutTimer.cancel();
                }

                Packet packet1 = new Packet(ServiceType.CALL_STATUS_CHANGE);
                packet1.setField("to", mUserId);
                packet1.setField("callId", callId);
                packet1.setField("status", 603);
                packet1.setField("answered", 0);
                packet1.setField("p2p", 0);
                packet1.setField("duration", 0);
                PacketSenderThread.getInstance().send(packet1);

                vibrator.cancel();

                if (ringingPlayer != null && ringingPlayer.isPlaying()) {
                    audioManager.setSpeakerphoneOn(false);
                    ringingPlayer.stop();
                    ringingPlayer.release();
                    ringingPlayer = null;
                }
//                    }
//                });
//                thread.start();
            } else if (v.getId() == R.id.btn_end) {
                //check connect chatsdkclient
                if (ChatSdkClient.getInstance() != null)
                    ChatSdkClient.getInstance().connectIfDiconnect();

                mSensorManager.unregisterListener(IncomingCallActivity.this);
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
                handler.postDelayed(new Runnable() {

                    @Override
                    public void run() {
                        reset();
                        Common.isCalling = false;
                        unRegisterListener();
                        if (ChatSdkClient.getInstance().getChatBackListener() != null) {
                            //ChatSdkClient.getInstance().getChatBackListener().onChatBackClick(IncomingCallActivity.this);
                        }
                        finish();
                    }
                }, 2000);

                Thread thread = new Thread(new Runnable() {

                    @Override
                    public void run() {
                        // Stop call
                        int answered = 0;
                        if (CallUtil.currentCall != null && CallUtil.currentCall.getCurrentStatus() == 200) {
                            answered = 1;
                            CallUtil.stopCall1();
                            CallUtil.currentCall.setCurrentStatus(700);
                        }
                        long duration = 0;
                        if (CallUtil.isInCall) {
                            if (CallUtil.currentCall != null && CallUtil.currentCall.getCallStartTime() > 0) {
                                duration = System.currentTimeMillis() - CallUtil.currentCall.getCallStartTime();
                            }
                            updateCall(mMessage, duration);
                        }

                        Packet packet2 = new Packet(ServiceType.CALL_STATUS_CHANGE);
                        packet2.setField("to", mUserId);
                        packet2.setField("callId", callId);
                        packet2.setField("status", 700);
                        packet2.setField("answered", answered);
                        packet2.setField("p2p", CallUtil.p2p());
                        packet2.setField("duration", (float) duration / 1000);
                        PacketSenderThread.getInstance().send(packet2);

                        // Stop timeout check
                        if (timeoutTimer != null) {
                            timeoutTimer.cancel();
                        }

                        if (timer != null) {
                            timer.cancel();
                        }
                    }
                });
                thread.start();
            } else if (v.getId() == R.id.btn_speaker) {
                isSpeaker = !isSpeaker;
                if (isSpeaker) {
                    // audioManager.setMode(AudioManager.MODE_CURRENT);
                    audioManager.setSpeakerphoneOn(true);
                    btnSpeaker.setBackgroundResource(R.drawable.chatsdk_ic_speaker_selected);
                } else {
                    // audioManager.setMode(AudioManager.MODE_NORMAL);
                    audioManager.setSpeakerphoneOn(false);
                    btnSpeaker.setBackgroundResource(R.drawable.chatsdk_ic_speaker);
                }
            } else if (v.getId() == R.id.btn_mute) {
                isMute = !isMute;
                if (isMute) {
                    audioManager.setMicrophoneMute(true);
                    btnMute.setBackgroundResource(R.drawable.chatsdk_mute_selected);
                } else {
                    audioManager.setMicrophoneMute(false);
                    btnMute.setBackgroundResource(R.drawable.chatsdk_mute);
                }
            }
        }
    }

    private void reset() {
        // audioManager.setMode(AudioManager.MODE_NORMAL);
        audioManager.setSpeakerphoneOn(false);
        btnSpeaker.setBackgroundResource(R.drawable.chatsdk_ic_speaker);
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {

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

    private void updateCall(IMMessage imMessage, long duration) {
        Object[] params = new Object[2];
        params[0] = imMessage;
        params[1] = duration;
        DataHandler handler = new DataHandler(this, this);
        handler.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, params);
    }

    private void doUpdateCall(IMMessage imMessage, long duration) {
        CallUtil.isInCall = false;
        imMessage.setText(Utils.getCallTime(duration));
        Common.messageDb.updateCall(imMessage);
        if (imMessage.getIsRead() == Constant.MESSAGE_UNREAD) {
            mConversation.setTotalUnread(mConversation.getTotalUnread() + 1);
            mConversation.setState(Constant.MESSAGE_CALL_MISSED);
            mConversation.setText(getString(R.string.chatsdk_miss_call));
            Common.messageDb.updateConversation(mConversation);
        }
        NotifyService.notifyHaveCall(imMessage);

        if (imMessage.getState() == Constant.MESSAGE_CALL_MISSED) {
            Notification.showSingleCallNotification(this);
        }
    }

    @Override
    public void start() {

    }

    @Override
    public void doWork(Object... params) {
        doUpdateCall((IMMessage) params[0], (Long) params[1]);
    }

    @Override
    public void end(Object[] params) {

    }

    private void registerListener() {
        Common.incomeCallChangeStatusListener = new CallChangeStatusListener() {

            @Override
            public void onHaveRingtone(int userId, int rbt) {

            }

            @Override
            public void onChangeStatus(final int id, final int status, String signature, int chargingError) {
                handler.post(new Runnable() {

                    @Override
                    public void run() {

                    }
                });
            }
        };

        IntentFilter filter1 = new IntentFilter(Notify.DICONNECTED.getValue());
        diconnectedReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                if (stateNetwork == 1 && CallUtil.currentCall != null && CallUtil.currentCall.getCurrentStatus() > 100) {
                    CallUtil.stopCall1();
                    stateNetwork = 0;
                }
            }
        };
        LocalBroadcastManager.getInstance(this).registerReceiver(diconnectedReceiver, filter1);
        IntentFilter filter2 = new IntentFilter(Notify.CONNECTED.getValue());
        connectedReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                if (stateNetwork == 0 && CallUtil.currentCall != null && CallUtil.currentCall.getCurrentStatus() > 100) {
                    try {
                        Thread.sleep(500);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    audioManager.setMode(AudioManager.MODE_IN_COMMUNICATION);
                    CallUtil.startCall1(CallUtil.mRelayIp, CallUtil.mRelayPort, CallUtil.mUsername, CallUtil.mPrivateIp, CallUtil.mPeerUsername, 1, CallUtil.mLogLevel, CallUtil.mCodec, CallUtil.mSrtpTxKey, CallUtil.mSrtpRxKey, CallUtil.mUseSrtp, CallUtil.mEchoCancellationTailMs, CallUtil.mVolume);

                    //send ban tin call stream control
                    SendPacketBusiness.callStreamControl(callId, mUserId, 0);

                    stateNetwork = 1;
                }
            }
        };
        LocalBroadcastManager.getInstance(this).registerReceiver(connectedReceiver, filter2);
    }

    private void unRegisterListener() {
        Common.incomeCallChangeStatusListener = null;
        LocalBroadcastManager.getInstance(this).unregisterReceiver(connectedReceiver);
        LocalBroadcastManager.getInstance(this).unregisterReceiver(diconnectedReceiver);
    }

    private void startCall() {
        CallInfo callInfo = new CallInfo();
        callInfo.setCallId(callId);
        callInfo.setUserId(mUserId);
        callInfo.setCallUsername("username__" + mUserId);
        callInfo.setRelayIp(relayServer);
        callInfo.setRelayPort(port);
        CallUtil.currentCall = callInfo;
        CallUtil.isInCall = true;

        registerListener();
        // Change status to 180(ringing)
        Packet packet1 = new Packet(ServiceType.CALL_STATUS_CHANGE);
        packet1.setField("to", mUserId);
        packet1.setField("callId", callId);
        packet1.setField("status", 180);
        PacketSenderThread.getInstance().send(packet1);
    }
}
