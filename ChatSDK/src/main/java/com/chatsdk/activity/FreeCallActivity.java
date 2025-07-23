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
import com.chatsdk.listener.CallChangeStatusListener;
import com.chatsdk.network.connect.PacketSenderThread;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.packet.ServiceType;
import com.chatsdk.service.NotifyService;
import com.chatsdk.universalimageloader.core.DisplayImageOptions;
import com.chatsdk.universalimageloader.core.ImageLoader;
import com.chatsdk.view.dialog.AzDialog.BtnDialogListener;
import com.chatsdk.view.dialog.AzOkDialog;

import org.json.JSONArray;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

import vn.onchat.voip.CallInfo;
import vn.onchat.voip.CallUtil;

public class FreeCallActivity extends CusActionbarActivity implements SensorEventListener, CallBack {
    private BroadcastReceiver connectedReceiver;
    private BroadcastReceiver diconnectedReceiver;

    private int stateNetwork = 1;//trag thai dang co mang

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
    private String appUserId;
    private AzContact mContact;
//    private int mOriginalMode;

    public static final int REQUEST_PERMISSION_CALL = 1;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.chatsdk_activity_free_call);
        // Keep screen active
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        getSupportActionBar().hide();
        ChatSdkClient.getInstance().clearAllNotification();

        Common.isCalling = true;

        mSensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        mProximity = mSensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY);
        mSensorManager.registerListener(this, mProximity, SensorManager.SENSOR_DELAY_NORMAL);
        mSensorManager.registerListener(this, mProximity, SensorManager.SENSOR_DELAY_NORMAL);
        vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);

        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            appUserId = extras.getString(Constant.ID);
            fullname = extras.getString(Constant.NAME);
            avatar = extras.getString(Constant.AVATAR);
        } else if (savedInstanceState != null) {
            appUserId = savedInstanceState.getString(Constant.ID);
            fullname = savedInstanceState.getString(Constant.NAME);
            avatar = savedInstanceState.getString(Constant.AVATAR);
        }

//        View vLayout = findViewById(R.id.v_layout);
//        vLayout.setBackgroundColor(AzUI.getInstance(this).getHeaderColor());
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

        if (avatar != null) {
            DisplayImageOptions options;
            options = new DisplayImageOptions.Builder().showImageOnLoading(R.drawable.chatsdk_avatar_contact_large)
                    .showImageForEmptyUri(R.drawable.chatsdk_avatar_contact_large)
                    .showImageOnFail(R.drawable.chatsdk_avatar_contact_large).cacheInMemory(true).cacheOnDisk(true)
                    .build();
            try {
                ImageLoader.getInstance().displayImage(avatar, imAvatar, options);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if (fullname != null) {
            tvName.setText(fullname);
        }

        registerListener();

        mContact = UserManager.getInstance().getContactUserId(mUserId);
        if (mContact == null) {
            mContact = UserManager.getInstance().getContactByChatSdkUserId(appUserId);
        }

        if (mContact != null) {
            mUserId = mContact.getUserId();
            appUserId = mContact.getChatSdkUserId();
        }

        if (mUserId > 0 && appUserId != null) {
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
        } else {
            showProgressDialog(R.string.chatsdk_waiting_for_get_user_info, true);

            if (mContact == null) {
                mContact = new AzContact();
                if (appUserId != null) {
                    mContact.setChatSdkUserId(appUserId);
                    AppUserManager.getInstance().add(mContact);
                } else if (mUserId > 0) {
                    mContact.setUserId(mUserId);
                    UserManager.getInstance().addContact(mContact);
                }
            }

            mContact.setName(fullname);
            mContact.setAvatar(avatar);
            if (appUserId != null) {
                Packet packet = new Packet(ServiceType.LIST_USERINFO_BY_USERNAME);
                packet.setField("purpose", Constant.GET_USER_INFO_TO_CALL);
                packet.setField("appId", ChatSdkClient.getAppId());
                JSONArray jsonArray = new JSONArray();
                jsonArray.put(appUserId);
                packet.setField("usernameList", jsonArray);
                PacketSenderThread.getInstance().send(packet);
            } else if (mUserId > 0) {
                Packet packet = new Packet(ServiceType.LIST_USERINFO_BY_USERID);
                packet.setField("purpose", Constant.GET_USER_INFO_TO_CALL);
                packet.setField("appId", ChatSdkClient.getAppId());
                JSONArray jsonArray = new JSONArray();
                jsonArray.put(mUserId);
                packet.setField("userIdList", jsonArray);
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
        outState.putString(Constant.ID, appUserId);
        outState.putString(Constant.NAME, fullname);
        outState.putString(Constant.AVATAR, avatar);
    }

    @Override
    public void onBackPressed() {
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
        mMessage = new IMMessage(Common.userId, mUserId, "00:00", strTime, Constant.TYPE_CALL_SENT,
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
        mConversation.setType(Constant.TYPE_CALL_SENT);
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

        return Common.messageId;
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
                    finish();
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
//                    audioManager.setStreamVolume(AudioManager.STREAM_VOICE_CALL, audioManager.getStreamMaxVolume(AudioManager.STREAM_VOICE_CALL), 0);
                    btnSpeaker.setBackgroundResource(R.drawable.chatsdk_ic_speaker_selected);
                } else {
                    audioManager.setSpeakerphoneOn(false);
//                    audioManager.setStreamVolume(AudioManager.STREAM_VOICE_CALL, audioManager.getStreamMaxVolume(AudioManager.STREAM_VOICE_CALL), 0);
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
                        // unRegisterReceiver();
                        unRegisterListener();
//                        audioManager.setMode(mOriginalMode);
                        finish();
                    }
                }, 2000);

                // Stop call
                Thread thread = new Thread(new Runnable() {

                    @Override
                    public void run() {
                        // Tat tieng tut tut
                        if (noRingtonePlayer != null && noRingtonePlayer.isPlaying()) {
                            audioManager.setSpeakerphoneOn(false);
                            noRingtonePlayer.stop();
                            noRingtonePlayer.release();
                            noRingtonePlayer = null;
                        }

                        int answered = 0;
                        if (CallUtil.currentCall != null) {
                            if (CallUtil.currentCall.getCurrentStatus() == 200) {
                                answered = 1;
                            }
                            CallUtil.currentCall.setCurrentStatus(700);
                        }

                        if (CallUtil.currentCall.getCurrentStatus() > 0) {
                            CallUtil.stopCall1();
                        }

                        long duration = 0;
                        if (CallUtil.isInCall) {
                            if (CallUtil.currentCall != null && CallUtil.currentCall.getCallStartTime() > 0) {
                                duration = (System.currentTimeMillis() - CallUtil.currentCall.getCallStartTime());
                            }
                            updateCall(mMessage, (int) duration, Constant.MESSAGE_SENDING);
                        }

                        // Send end call status
                        Packet packet = new Packet(ServiceType.CALL_STATUS_CHANGE);
                        packet.setField("to", mUserId);
                        packet.setField("callId", callId);
                        packet.setField("status", 700);
                        packet.setField("answered", answered);
                        packet.setField("p2p", CallUtil.p2p());
                        packet.setField("duration", (float) duration / 1000);
                        PacketSenderThread.getInstance().send(packet);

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
            } else if (v.getId() == R.id.v_black) {
            }
        }
    }

    private void reset() {
        // audioManager.setMode(AudioManager.MODE_NORMAL);
        audioManager.setSpeakerphoneOn(false);
        // btnSpeaker.setBackgroundResource(R.drawable.ic_speaker);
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

    private void updateCall(IMMessage imMessage, int duration, int state) {
        Object[] params = new Object[3];
        params[0] = imMessage;
        params[1] = duration;
        params[2] = state;
        DataHandler handler = new DataHandler(this, this);
        handler.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, params);
    }

    private void doUpdateCall(IMMessage imMessage, int duration, int state) {
        CallUtil.isInCall = false;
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
        doUpdateCall((IMMessage) params[0], (Integer) params[1], (Integer) params[2]);
    }

    @Override
    public void end(Object[] params) {

    }

    private void registerListener() {
        Common.callChangeStatusListener = new CallChangeStatusListener() {

            @Override
            public void onChangeStatus(final int id, final int status, String signature, int chargingError) {
                handler.post(new Runnable() {
                                 public void run() {
                                     if (callId == id) {
                                         if (status >= 200 || status < 0) {
                                             // Stop timeout check
                                             if (timeoutTimer != null) {
                                                 timeoutTimer.cancel();
                                             }

                                             if (noRingtonePlayer != null && noRingtonePlayer.isPlaying()) {
                                                 audioManager.setSpeakerphoneOn(false);
                                                 noRingtonePlayer.stop();
                                                 noRingtonePlayer.release();
                                                 noRingtonePlayer = null;
                                             }
                                         }
                                         switch (status) {
                                             case -3:
                                             case -2:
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
                                                         finish();
                                                     }
                                                 }, 2000);

                                                 if (busyPlayer != null && !busyPlayer.isPlaying()) {
                                                     audioManager.setSpeakerphoneOn(true);
                                                     busyPlayer.start();
                                                 }
                                                 updateCall(mMessage, 0, Constant.MESSAGE_BLOCK);
                                                 reset();

                                                 break;
                                             case 100:
                                                 // Connecting
                                                 tvStatus.setText(R.string.chatsdk_calling);
                                                 break;
                                             case 180:
                                                 // Ringing
                                                 tvStatus.setText(R.string.chatsdk_ringing);
                                                 break;
                                             case 200:
                                                 // Connected
                                                 vibrator.vibrate(500);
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
                                                 break;
                                             case 480:
                                                 if (CallUtil.isInCall) {
                                                     // Save log
                                                     updateCall(mMessage, 0, Constant.MESSAGE_SENDING);
                                                 }
                                                 // Time out
                                                 tvStatus.setText(R.string.chatsdk_call_time_out);
                                                 btnEndcall.setEnabled(false);
                                                 btnEndcall.setBackgroundResource(R.drawable.chatsdk_btn_endcall_pressed);
                                                 vBlack.setVisibility(View.VISIBLE);
                                                 vBlack.setBackgroundResource(R.color.chatsdk_ab_bg_black);
                                                 handler.postDelayed(new Runnable() {

                                                     @Override
                                                     public void run() {
                                                         reset();
                                                         Common.isCalling = false;
                                                         // unRegisterReceiver();
                                                         unRegisterListener();
                                                         finish();
                                                     }
                                                 }, 2000);
                                                 break;
                                             case 600:
                                                 tvStatus.setText(R.string.chatsdk_call_busy);
                                                 btnEndcall.setEnabled(false);
                                                 btnEndcall.setBackgroundResource(R.drawable.chatsdk_btn_endcall_pressed);
                                                 vBlack.setVisibility(View.VISIBLE);
                                                 vBlack.setBackgroundResource(R.color.chatsdk_ab_bg_black);

                                                 if (CallUtil.isInCall) {
                                                     // Save log
                                                     updateCall(mMessage, 0, Constant.MESSAGE_DELIVERED);
                                                 }

                                                 // Busy
                                                 if (busyPlayer != null && !busyPlayer.isPlaying()) {
                                                     audioManager.setSpeakerphoneOn(true);
                                                     busyPlayer.start();
                                                 }

                                                 handler.postDelayed(new Runnable() {

                                                     @Override
                                                     public void run() {
                                                         reset();
                                                         Common.isCalling = false;
                                                         // unRegisterReceiver();
                                                         unRegisterListener();
                                                         finish();
                                                     }
                                                 }, 2000);
                                                 break;
                                             case 603:
                                                 tvStatus.setText(R.string.chatsdk_reject);
                                                 btnEndcall.setEnabled(false);
                                                 btnEndcall.setBackgroundResource(R.drawable.chatsdk_btn_endcall_pressed);
                                                 vBlack.setVisibility(View.VISIBLE);
                                                 vBlack.setBackgroundResource(R.color.chatsdk_ab_bg_black);

                                                 if (CallUtil.isInCall) {
                                                     // Save log
                                                     updateCall(mMessage, 0, Constant.MESSAGE_DELIVERED);
                                                 }

                                                 // Reject
                                                 if (busyPlayer != null && !busyPlayer.isPlaying()) {
                                                     audioManager.setSpeakerphoneOn(true);
                                                     busyPlayer.start();
                                                 }

                                                 handler.postDelayed(new Runnable() {

                                                     @Override
                                                     public void run() {
                                                         reset();
                                                         Common.isCalling = false;
                                                         // unRegisterReceiver();
                                                         unRegisterListener();
                                                         finish();
                                                     }
                                                 }, 2000);
                                                 break;
                                             case 700: {
                                                 tvStatus.setText(R.string.chatsdk_call_ended);
                                                 btnEndcall.setEnabled(false);
                                                 btnEndcall.setBackgroundResource(R.drawable.chatsdk_btn_endcall_pressed);
                                                 vBlack.setVisibility(View.VISIBLE);
                                                 vBlack.setBackgroundResource(R.color.chatsdk_ab_bg_black);

                                                 // End call
                                                 if (busyPlayer != null && !busyPlayer.isPlaying()) {
                                                     audioManager.setSpeakerphoneOn(true);
                                                     busyPlayer.start();
                                                 }

                                                 handler.postDelayed(new Runnable() {

                                                     @Override
                                                     public void run() {
                                                         reset();
                                                         Common.isCalling = false;
                                                         // unRegisterReceiver();
                                                         unRegisterListener();
//                                                         audioManager.setMode(mOriginalMode);
                                                         finish();
                                                     }
                                                 }, 2000);

                                                 if (CallUtil.isInCall) {
                                                     // Save call log
                                                     long duration = 0;
                                                     if (CallUtil.currentCall != null && CallUtil.currentCall.getCallStartTime() > 0) {
                                                         duration = System.currentTimeMillis() - CallUtil.currentCall.getCallStartTime();
                                                     }
                                                     updateCall(mMessage, (int) duration, Constant.MESSAGE_DELIVERED);
                                                 }

                                                 // Stop timeout check
                                                 if (timeoutTimer != null) {
                                                     timeoutTimer.cancel();
                                                 }

                                                 // Disconnect
                                                 if (timer != null) {
                                                     timer.cancel();
                                                 }
                                             }
                                             break;
                                             case 702: {//co cuoc goi tu gsm
                                                 tvStatus.setText(R.string.chatsdk_call_in_other);
                                                 btnEndcall.setEnabled(false);
                                                 btnEndcall.setBackgroundResource(R.drawable.chatsdk_btn_endcall_pressed);
                                                 vBlack.setVisibility(View.VISIBLE);
                                                 vBlack.setBackgroundResource(R.color.chatsdk_ab_bg_black);

                                                 // End call
                                                 if (busyPlayer != null && !busyPlayer.isPlaying()) {
                                                     busyPlayer.start();
                                                 }

                                                 handler.postDelayed(new Runnable() {

                                                     @Override
                                                     public void run() {
                                                         reset();
                                                         Common.isCalling = false;
                                                         // unRegisterReceiver();
                                                         unRegisterListener();
//                                                         audioManager.setMode(mOriginalMode);
                                                         finish();
                                                     }
                                                 }, 2000);

                                                 if (CallUtil.isInCall) {
                                                     // Save call log
                                                     long duration = 0;
                                                     if (CallUtil.currentCall != null && CallUtil.currentCall.getCallStartTime() > 0) {
                                                         duration = System.currentTimeMillis() - CallUtil.currentCall.getCallStartTime();
                                                     }
                                                     updateCall(mMessage, (int) duration, Constant.MESSAGE_DELIVERED);
                                                 }

                                                 // Stop timeout check
                                                 if (timeoutTimer != null) {
                                                     timeoutTimer.cancel();
                                                 }

                                                 // Disconnect
                                                 if (timer != null) {
                                                     timer.cancel();
                                                 }
                                             }
                                             break;
                                             case 703: {//co gsm den, gui ban tin change status vs resion = 1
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
                                                         // unRegisterReceiver();
                                                         unRegisterListener();
//                                                         audioManager.setMode(mOriginalMode);
                                                         finish();
                                                     }
                                                 }, 2000);

                                                 // Stop call
                                                 Thread thread = new Thread(new Runnable() {

                                                     @Override
                                                     public void run() {
                                                         // Tat tieng tut tut
                                                         if (noRingtonePlayer != null && noRingtonePlayer.isPlaying()) {
                                                             audioManager.setSpeakerphoneOn(false);
                                                             noRingtonePlayer.stop();
                                                             noRingtonePlayer.release();
                                                             noRingtonePlayer = null;
                                                         }

                                                         int answered = 0;
                                                         if (CallUtil.currentCall != null) {
                                                             if (CallUtil.currentCall.getCurrentStatus() == 200) {
                                                                 answered = 1;
                                                             }
                                                             CallUtil.currentCall.setCurrentStatus(700);
                                                         }

                                                         if (CallUtil.currentCall.getCurrentStatus() > 0) {
                                                             CallUtil.stopCall1();
                                                         }

                                                         long duration = 0;
                                                         if (CallUtil.isInCall) {
                                                             if (CallUtil.currentCall != null && CallUtil.currentCall.getCallStartTime() > 0) {
                                                                 duration = (System.currentTimeMillis() - CallUtil.currentCall.getCallStartTime());
                                                             }
                                                             updateCall(mMessage, (int) duration, Constant.MESSAGE_SENDING);
                                                         }

                                                         // Send end call status
                                                         Packet packet = new Packet(ServiceType.CALL_STATUS_CHANGE);
                                                         packet.setField("to", mUserId);
                                                         packet.setField("callId", callId);
                                                         packet.setField("status", 700);
                                                         packet.setField("reason", 1);
                                                         packet.setField("answered", answered);
                                                         packet.setField("p2p", CallUtil.p2p());
                                                         packet.setField("duration", (float) duration / 1000);
                                                         PacketSenderThread.getInstance().send(packet);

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
                                             }
                                             break;
                                             default:
                                                 break;
                                         }
                                     }
                                 }
                             }

                );
            }

            @Override
            public void onHaveRingtone(final int id, final int rbt) {
                handler.post(new Runnable() {
                    public void run() {
                        if (callId == id && rbt == 0) {
                            if (noRingtonePlayer == null) {
                                noRingtonePlayer = MediaPlayer
                                        .create(FreeCallActivity.this, R.raw.chatsdk_call_ringing);
                                noRingtonePlayer.setAudioStreamType(AudioManager.STREAM_MUSIC);
                                noRingtonePlayer.setVolume(1.0f, 1.0f);
                                noRingtonePlayer.setLooping(true);
                            }
                            if (!noRingtonePlayer.isPlaying()) {
                                audioManager.setSpeakerphoneOn(true);
                                noRingtonePlayer.start();
                            }
                        }
                    }
                });
            }
        }

        ;

        Common.appUserInfoListenerForCall = new

                AppUserInfoListener() {

                    @Override
                    public void onDoneReceiveUserInfo(final int result, final int userId,
                                                      final String chatSdkUserId) {
                        handler.post(new Runnable() {

                            @Override
                            public void run() {
                                if (appUserId != null && chatSdkUserId != null && appUserId.equals(chatSdkUserId)) {
                                    dismissProgressDialog();
                                    if (result == 0) {
                                        AzContact contact = UserManager.getInstance().getContactUserId(userId);
                                        if (contact != null) {
                                            mUserId = contact.getUserId();
                                            startCall();
                                        }
                                    } else {
                                        String name = appUserId;
                                        if (fullname != null && fullname.trim().length() > 0) {
                                            name = fullname;
                                        }
                                        AzOkDialog dialog = new AzOkDialog(FreeCallActivity.this);
                                        dialog.setContent(getString(R.string.chatsdk_app_userid_not_registered, name,
                                                name));
                                        dialog.setOkListener(new BtnDialogListener() {

                                            @Override
                                            public void onClick() {
                                                finish();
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
        Common.callChangeStatusListener = null;
        Common.appUserInfoListenerForCall = null;
        LocalBroadcastManager.getInstance(this).unregisterReceiver(connectedReceiver);
        LocalBroadcastManager.getInstance(this).unregisterReceiver(diconnectedReceiver);
    }

    private void startCall() {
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
                                CallUtil.isInCall = false;
                                Common.isCalling = false;
                                reset();
                                // unRegisterReceiver();
                                unRegisterListener();
                                finish();
                            }
                        }, 2000);

                        if (noRingtonePlayer != null && noRingtonePlayer.isPlaying()) {
                            audioManager.setSpeakerphoneOn(false);
                            noRingtonePlayer.stop();
                            noRingtonePlayer.release();
                            noRingtonePlayer = null;
                        }

                        if (busyPlayer != null && !busyPlayer.isPlaying()) {
                            audioManager.setSpeakerphoneOn(true);
                            busyPlayer.start();
                        }

                        // Stop call
                        if (CallUtil.currentCall.getCurrentStatus() >= 100) {
                            CallUtil.stopCall1();
                        }

                        updateCall(mMessage, 0, Constant.MESSAGE_SENDING);
                    }
                }
            }
        };
        timeoutTimer.schedule(timeoutTimerTask, 0, 1000);

        // Save log
        callId = saveCall();

        CallInfo callInfo = new CallInfo();
        callInfo.setCallId(callId);
        callInfo.setUserId(mUserId);
        callInfo.setCallUsername("username__" + mUserId);
        CallUtil.currentCall = callInfo;
        CallUtil.isInCall = true;

        // Send call invite
        Packet packet = new Packet(ServiceType.CALL_INVITE);
        packet.setField("to", mUserId);
        packet.setField("callId", callId);
        packet.setField("codec", "");
        PacketSenderThread.getInstance().send(packet);
    }
}
