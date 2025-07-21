package com.chatsdk.activity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

import org.json.JSONArray;

import vn.onchat.voip.CallInfo;
import vn.onchat.voip.CallUtil;

import android.Manifest;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.graphics.Color;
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
import androidx.appcompat.app.AlertDialog;
import android.telephony.PhoneStateListener;
import android.telephony.TelephonyManager;
import android.view.KeyEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.TextView;

import com.chatsdk.AzOptions;
import com.chatsdk.AzStackClient;
import com.chatsdk.R;
import com.chatsdk.business.AppUserManager;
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
import com.chatsdk.listener.PhoneStateChangeListener;
import com.chatsdk.network.connect.PacketSenderThread;
import com.chatsdk.listener.AppUserInfoListener;
import com.chatsdk.listener.CallChangeStatusListener;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.packet.ServiceType;
import com.chatsdk.service.NotifyService;
import com.chatsdk.view.dialog.AzDialog.BtnDialogListener;
import com.chatsdk.view.dialog.AzOkDialog;
import com.chatsdk.universalimageloader.core.DisplayImageOptions;
import com.chatsdk.universalimageloader.core.ImageLoader;

public class CallOutSentActivity extends CusActionbarActivity implements SensorEventListener,
        CallBack {
    private BroadcastReceiver callOutUserSipReplyReceiver;
    private BroadcastReceiver callOutUserAnswerReceiver;
    private BroadcastReceiver callOutEndCallReceiver;
    private BroadcastReceiver callOutBalanceFreeReceiver;

    private ImageView imAvatar;
    private TextView tvName;
    private TextView tvStatus;
    private View btnMute;
    private View btnSpeaker;
    private View btnEndcall;
    private String avatar;
    private String fullname;
    private int mUserId;// cho thang callout
    private boolean isMute = false;
    private boolean isSpeaker = false;
    private Handler handler = new Handler();
    private int mCallId;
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
    private String azStackUserId;
    private String phoneNumber;
    private boolean isSpeakerOn;
    private boolean isMicrophoneMute;

    public static final int REQUEST_PERMISSION_CALL = 1;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.azstack_activity_free_call);
        // Keep screen active
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        getSupportActionBar().hide();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Window window = getWindow();
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(Color.BLACK);
        }

        Common.isCalling = true;

        mSensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        mProximity = mSensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY);
        mSensorManager.registerListener(this, mProximity, SensorManager.SENSOR_DELAY_NORMAL);
        mSensorManager.registerListener(this, mProximity, SensorManager.SENSOR_DELAY_NORMAL);
        vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);

        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            azStackUserId = extras.getString(Constant.ID);
            fullname = extras.getString(Constant.NAME);
            avatar = extras.getString(Constant.AVATAR);
            phoneNumber = extras.getString("phoneNumber");
        } else if (savedInstanceState != null) {
            azStackUserId = savedInstanceState.getString(Constant.ID);
            fullname = savedInstanceState.getString(Constant.NAME);
            avatar = savedInstanceState.getString(Constant.AVATAR);
            phoneNumber = savedInstanceState.getString("phoneNumber");
        }

        if (phoneNumber == null || phoneNumber.length() == 0) {
            Utils.reportMessage(getBaseContext(), getString(R.string.chatsdk_cannot_callout));
            finish();
            return;
        }

        TextView tvCallOut = (TextView) findViewById(R.id.tv_call_out);
        tvCallOut.setVisibility(View.VISIBLE);
        imAvatar = (ImageView) findViewById(R.id.im_avatar);
        tvName = (TextView) findViewById(R.id.tv_name);
        tvStatus = (TextView) findViewById(R.id.tv_status);
        tvStatus.setText(R.string.chatsdk_calling);
        btnMute = findViewById(R.id.btn_mute);
        btnMute.setOnClickListener(oneClickListener);
        btnSpeaker = findViewById(R.id.btn_speaker);
        btnSpeaker.setOnClickListener(oneClickListener);
        btnEndcall = findViewById(R.id.btn_end);
        btnEndcall.setOnClickListener(oneClickListener);
        vBlack = findViewById(R.id.v_black);
        vBlack.setOnClickListener(oneClickListener);


        audioManager = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
        isSpeakerOn = audioManager.isSpeakerphoneOn();
        isMicrophoneMute = audioManager.isMicrophoneMute();
        audioManager.requestAudioFocus(new AudioManager.OnAudioFocusChangeListener() {
            @Override
            public void onAudioFocusChange(int i) {

            }
        }, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN);
        audioManager.setSpeakerphoneOn(false);
        busyPlayer = MediaPlayer.create(this, R.raw.azstack_call_busy);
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

        if (avatar != null) {
            DisplayImageOptions options;
            options = new DisplayImageOptions.Builder().showImageOnLoading(R.drawable
                    .azstack_avatar_contact_large)
                    .showImageForEmptyUri(R.drawable.azstack_avatar_contact_large)
                    .showImageOnFail(R.drawable.azstack_avatar_contact_large).cacheInMemory(true)
                    .cacheOnDisk(true)
                    .build();
            ImageLoader.getInstance().displayImage(avatar, imAvatar, options);
        }

        if (fullname != null) {
            tvName.setText(fullname);
        }

        registerListener();

        /*PhoneStateChangeListener pscl = new PhoneStateChangeListener();
        TelephonyManager tm = (TelephonyManager) getSystemService(Context.TELEPHONY_SERVICE);
        tm.listen(pscl, PhoneStateListener.LISTEN_CALL_STATE);vandc*/

        AzContact mContact = UserManager.getInstance().getContactUserId(mUserId);
        if (azStackUserId != null) {
            mContact = UserManager.getInstance().getContactByAzStackUserId(azStackUserId);
        }
        if (mContact != null) {
            mUserId = mContact.getUserId();
            azStackUserId = mContact.getAzStackUserId();
        }

        // check azStackUserId == null thi call luon
        if (azStackUserId == null) {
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
                    ActivityCompat.requestPermissions(this, permissions,
                            REQUEST_PERMISSION_CALL);
                    return;
                }
            }
            startCall();
        } else {
            if (mUserId > 0) {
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
                        ActivityCompat.requestPermissions(this, permissions,
                                REQUEST_PERMISSION_CALL);
                        return;
                    }
                }
                startCall();
            } else {
                // thang azStackUserId!=null thi get userId
                showProgressDialog(R.string.chatsdk_waiting_for_get_user_info, false);

                if (mContact == null) {
                    mContact = new AzContact();
                    mContact.setAzStackUserId(azStackUserId);
                    AppUserManager.getInstance().add(mContact);
                }
                mContact.setName(fullname);
                mContact.setAvatar(avatar);
                if (azStackUserId != null) {
                    Packet packet = new Packet(ServiceType.LIST_USERINFO_BY_USERNAME);
                    packet.setField("purpose", Constant.GET_USER_INFO_TO_CALL);
                    packet.setField("appId", AzStackClient.getAppId());
                    JSONArray jsonArray = new JSONArray();
                    jsonArray.put(azStackUserId);
                    packet.setField("usernameList", jsonArray);
                    PacketSenderThread.getInstance().send(packet);
                } else if (mUserId > 0) {
                    Packet packet = new Packet(ServiceType.LIST_USERINFO_BY_USERID);
                    packet.setField("purpose", Constant.GET_USER_INFO_TO_CALL);
                    packet.setField("appId", AzStackClient.getAppId());
                    JSONArray jsonArray = new JSONArray();
                    jsonArray.put(mUserId);
                    packet.setField("userIdList", jsonArray);
                    PacketSenderThread.getInstance().send(packet);
                }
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
        outState.putString(Constant.ID, azStackUserId);
        outState.putString(Constant.NAME, fullname);
        outState.putString(Constant.AVATAR, avatar);
        outState.putString("phoneNumber", phoneNumber);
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
                    endCall();
                } else {
                    startCall();
                }
                break;
        }
    }

    private int saveCall() {
        SimpleDateFormat format = new SimpleDateFormat(Constant.DATETIME_FORMAT);
        Date date = new Date();
        String strTime = format.format(date);
        mMessage = new IMMessage(Common.userId, mUserId, "00:00", strTime, Constant.TYPE_CALL_OUT,
                Constant.CHAT_TYPE_PRIVATE);
        mMessage.setFullname(fullname);
        mMessage.setPhoneNumber(phoneNumber);
        mMessage.setMsgId(++Common.messageId);
        mMessage.setIsRead(Constant.MESSAGE_READ);
        mMessage.setState(Constant.MESSAGE_SENT);
        mMessage.setShortDate(DateTimeUtils.getTime(date));
        int messageId = Common.messageDb.insertMessage(mMessage);
        mMessage.setId(messageId);
        if (mUserId > 0) {
            // Save conversation
            mConversation = Common.messageDb.getConversationByUserId(mUserId, Constant
                    .CHAT_TYPE_PRIVATE);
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
        }

        return Common.messageId;
    }

    private class MyOneClickListener extends OnOneClickListener {

        @Override
        public void onOneClick(View v) {
            if (v.getId() == R.id.btn_mute) {
                isMute = !isMute;
                if (isMute) {
                    audioManager.setMicrophoneMute(true);
                    btnMute.setBackgroundResource(R.drawable.azstack_mute_selected);
                } else {
                    audioManager.setMicrophoneMute(false);
                    btnMute.setBackgroundResource(R.drawable.azstack_mute);
                }
            } else if (v.getId() == R.id.btn_speaker) {
                isSpeaker = !isSpeaker;
                if (isSpeaker) {
                    // audioManager.setMode(AudioManager.MODE_CURRENT);
                    audioManager.setSpeakerphoneOn(true);
                    btnSpeaker.setBackgroundResource(R.drawable.azstack_ic_speaker_selected);
                } else {
                    // audioManager.setMode(AudioManager.MODE_NORMAL);
                    audioManager.setSpeakerphoneOn(false);
                    btnSpeaker.setBackgroundResource(R.drawable.azstack_ic_speaker);
                }
            } else if (v.getId() == R.id.btn_end) {
                //sent ban tin
                Packet packet = new Packet(ServiceType.CALLOUT_END_CALL);
                packet.setField("to", phoneNumber);
                packet.setField("callId", mCallId);
                PacketSenderThread.getInstance().send(packet);

                // Update ui
                tvStatus.setText(R.string.chatsdk_call_ended);
                btnEndcall.setEnabled(false);
                vBlack.setVisibility(View.VISIBLE);
                vBlack.setBackgroundResource(R.color.chatsdk_ab_bg_black);
                handler.postDelayed(new Runnable() {

                    @Override
                    public void run() {
                        //btnEndcall.setBackgroundResource(R.drawable.azstack_btn_endcall_pressed);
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
                            if (CallUtil.currentCall != null && CallUtil.currentCall
                                    .getCallStartTime() > 0) {
                                duration = (System.currentTimeMillis() - CallUtil.currentCall
                                        .getCallStartTime());
                            }
                            updateCall(mMessage, (int) duration, Constant.MESSAGE_SENDING);
                        }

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
        audioManager.setSpeakerphoneOn(isSpeakerOn);
        audioManager.setMicrophoneMute(isMicrophoneMute);
        audioManager.abandonAudioFocus(new AudioManager.OnAudioFocusChangeListener() {
            @Override
            public void onAudioFocusChange(int i) {

            }
        });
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
            if (vBlack != null)
                vBlack.setVisibility(View.VISIBLE);
        } else {
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_FORCE_NOT_FULLSCREEN);
            getWindow().clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
            if (vBlack != null)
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
        if (mConversation != null) {
            mConversation.setState(state);
            Common.messageDb.updateConversation(mConversation);
        }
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
            public void onChangeStatus(final int userId, final int status, String signature,
                                       final int chargingError) {
                handler.post(new Runnable() {
                    public void run() {
                        if (userId == mCallId) {
                            if (status >= 200 || status < 0) {
                                // Stop timeout check
                                if (timeoutTimer != null) {
                                    timeoutTimer.cancel();
                                }

                                if (noRingtonePlayer != null && noRingtonePlayer.isPlaying()) {
//                                    audioManager.setSpeakerphoneOn(false);
                                    noRingtonePlayer.stop();
                                    noRingtonePlayer.release();
                                    noRingtonePlayer = null;
                                }
                            }
                            switch (status) {
                                case 402: {
                                    //chargingError = :
                                    //* private static final int ERROR_JSON_PARSE = -1;
                                    //* private static final int ERROR_COMMON = -2;
                                    //* private static final int ERROR_CALLOUT_BUSSY = -3;
                                    //* private static final int ERROR_BALANCE_ZERO = -4;
                                    //* private static final int ERROR_NOT_EXIST_PRICE = -5;
                                    if (chargingError == -1) {
                                        tvStatus.setText(R.string.chatsdk_json_parse);
                                    } else if (chargingError == -2) {
                                        tvStatus.setText(R.string.chatsdk_common);
                                    } else if (chargingError == -3) {
                                        tvStatus.setText(R.string.chatsdk_callout_bussy);
                                    } else if (chargingError == -4) {
                                        tvStatus.setText(R.string.chatsdk_balance_zero);
                                    } else if (chargingError == -5) {
                                        tvStatus.setText(R.string.chatsdk_not_exist_price);
                                    }
                                    btnEndcall.setEnabled(false);
//                                    btnEndcall.setBackgroundResource(R.drawable
//                                            .chatsdk_btn_endcall_pressed);
                                    vBlack.setVisibility(View.VISIBLE);
                                    vBlack.setBackgroundResource(R.color.chatsdk_ab_bg_black);

                                    if (CallUtil.isInCall) {
                                        // Save log
                                        updateCall(mMessage, 0, Constant.MESSAGE_DELIVERED);
                                    }

                                    // Busy
                                    if (busyPlayer != null && !busyPlayer.isPlaying()) {
//                                        audioManager.setSpeakerphoneOn(true);
                                        busyPlayer.start();
                                    }

                                    handler.postDelayed(new Runnable() {

                                        @Override
                                        public void run() {
                                            reset();
                                            Common.isCalling = false;
                                            // unRegisterReceiver();
                                            unRegisterListener();

                                            if (chargingError == -4) {
                                                if (AzOptions.CODE_TYPE == 0) {
                                                    //show toast
                                                    AlertDialog alertDialog = new AlertDialog
                                                            .Builder(CallOutSentActivity.this)
                                                            .setMessage(R.string
                                                                    .chatsdk_balance_zero_confirm).setNegativeButton(R.string.chatsdk_cancel, new DialogInterface.OnClickListener() {
                                                                @Override
                                                                public void onClick(DialogInterface
                                                                                            dialogInterface, int i) {
                                                                    finish();
                                                                }
                                                            }).setPositiveButton(R.string
                                                                            .chatsdk_topup,
                                                                    new DialogInterface
                                                                            .OnClickListener() {
                                                                        @Override
                                                                        public void onClick
                                                                                (DialogInterface
                                                                                         dialogInterface, int i) {
                                                                            AzStackClient
                                                                                    .getInstance()
                                                                                    .azStackTopUpListener
                                                                                    .onShowTopUpListener();
                                                                            finish();
                                                                        }
                                                                    }).create();
                                                    alertDialog.show();
                                                    alertDialog.setCanceledOnTouchOutside(false);
                                                } else if (AzOptions.CODE_TYPE == 1) {
                                                    //show toast
                                                    AlertDialog alertDialog = new AlertDialog
                                                            .Builder(CallOutSentActivity.this)
                                                            .setMessage(R.string
                                                                    .emma_balance_zero_confirm).
                                                                    setPositiveButton(R.string
                                                                            .chatsdk_ok, new
                                                                            DialogInterface
                                                                                    .OnClickListener() {
                                                                                @Override
                                                                                public void onClick
                                                                                        (DialogInterface
                                                                                                 dialogInterface,
                                                                                         int i) {
                                                                                    finish();
                                                                                }
                                                                            }).create();
                                                    alertDialog.show();
                                                    alertDialog.setCanceledOnTouchOutside(false);
                                                }
                                            } else {
                                                finish();
                                            }
                                        }
                                    }, 2000);
                                }
                                break;
                                case -3:
                                case -2:
                                    // Block
                                    String text = "";
                                    if (status == -3) {
                                        text = getString(R.string.chatsdk_call_block, fullname);
                                    } else if (status == -2) {
                                        text = getString(R.string.chatsdk_call_friend_only,
                                                fullname);
                                    }
                                    tvStatus.setText(text);
                                    btnEndcall.setEnabled(false);
//                                    btnEndcall.setBackgroundResource(R.drawable
//                                            .chatsdk_btn_endcall_pressed);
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
//                                        audioManager.setSpeakerphoneOn(true);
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
                                                        tvStatus.setText(Utils.getCallTime(System
                                                                        .currentTimeMillis(),
                                                                CallUtil.currentCall
                                                                        .getCallStartTime()));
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
//                                    btnEndcall.setBackgroundResource(R.drawable
//                                            .chatsdk_btn_endcall_pressed);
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
//                                    tvStatus.setText(R.string.chatsdk_call_busy);
//                                    btnEndcall.setEnabled(false);
//                                    btnEndcall.setBackgroundResource(R.drawable
// .chatsdk_btn_endcall_pressed);
//                                    vBlack.setVisibility(View.VISIBLE);
//                                    vBlack.setBackgroundResource(R.color.chatsdk_ab_bg_black);
//
//                                    if (CallUtil.isInCall) {
//                                        // Save log
//                                        updateCall(mMessage, 0, Constant.MESSAGE_DELIVERED);
//                                    }
//
//                                    // Busy
//                                    if (busyPlayer != null && !busyPlayer.isPlaying()) {
//                                        busyPlayer.start();
//                                    }
//
//                                    handler.postDelayed(new Runnable() {
//
//                                        @Override
//                                        public void run() {
//                                            reset();
//                                            Common.isCalling = false;
//                                            // unRegisterReceiver();
//                                            unRegisterListener();
//                                            finish();
//                                        }
//                                    }, 2000);
                                    break;
                                case 603:
                                    tvStatus.setText(R.string.chatsdk_reject);
                                    btnEndcall.setEnabled(false);
//                                    btnEndcall.setBackgroundResource(R.drawable
//                                            .chatsdk_btn_endcall_pressed);
                                    vBlack.setVisibility(View.VISIBLE);
                                    vBlack.setBackgroundResource(R.color.chatsdk_ab_bg_black);

                                    if (CallUtil.isInCall) {
                                        // Save log
                                        updateCall(mMessage, 0, Constant.MESSAGE_DELIVERED);
                                    }

                                    // Reject
                                    if (busyPlayer != null && !busyPlayer.isPlaying()) {
//                                        audioManager.setSpeakerphoneOn(true);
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
                                case 700:
                                case 703://have gsm
                                    tvStatus.setText(R.string.chatsdk_call_ended);
                                    btnEndcall.setEnabled(false);
//                                    btnEndcall.setBackgroundResource(R.drawable
//                                            .chatsdk_btn_endcall_pressed);
                                    vBlack.setVisibility(View.VISIBLE);
                                    vBlack.setBackgroundResource(R.color.chatsdk_ab_bg_black);

                                    // End call
                                    if (busyPlayer != null && !busyPlayer.isPlaying()) {
//                                        audioManager.setSpeakerphoneOn(true);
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

                                    if (CallUtil.isInCall) {
                                        // Save call log
                                        long duration = 0;
                                        if (CallUtil.currentCall != null && CallUtil.currentCall
                                                .getCallStartTime() > 0) {
                                            duration = System.currentTimeMillis() - CallUtil
                                                    .currentCall.getCallStartTime();
                                        }
                                        updateCall(mMessage, (int) duration, Constant
                                                .MESSAGE_DELIVERED);
                                    }

                                    // Disconnect
                                    if (timer != null) {
                                        timer.cancel();
                                    }

                                    break;

                                default:
                                    break;
                            }
                        }
                    }
                });
            }

            @Override
            public void onHaveRingtone(final int userId, final int rbt) {
                handler.post(new Runnable() {
                    public void run() {
                        if (userId == mCallId && rbt == 0) {
                            if (noRingtonePlayer == null) {
                                noRingtonePlayer = MediaPlayer.create(CallOutSentActivity.this,
                                        R.raw.azstack_call_ringing);
                                noRingtonePlayer.setAudioStreamType(AudioManager.STREAM_MUSIC);
                                noRingtonePlayer.setVolume(1.0f, 1.0f);
                                noRingtonePlayer.setLooping(true);
                            }
                            if (!noRingtonePlayer.isPlaying()) {
//                                audioManager.setSpeakerphoneOn(true);
                                noRingtonePlayer.start();
                            }
                        }
                    }
                });
            }
        };

        Common.appUserInfoListenerForCall = new AppUserInfoListener() {

            @Override
            public void onDoneReceiveUserInfo(final int result, final int userId, final String
                    azStackUserId) {
                handler.post(new Runnable() {

                    @Override
                    public void run() {
                        if (CallOutSentActivity.this.azStackUserId != null && azStackUserId !=
                                null && CallOutSentActivity.this.azStackUserId.equals
                                (azStackUserId)) {
                            dismissProgressDialog();

                            if (result == 0) {
                                AzContact contact = UserManager.getInstance().getContactUserId
                                        (userId);
                                if (contact != null) {
                                    mUserId = contact.getUserId();

                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                                        List<String> lstPermissions = new ArrayList<>();

                                        if (ContextCompat.checkSelfPermission(CallOutSentActivity
                                                        .this,
                                                Manifest.permission.RECORD_AUDIO)
                                                != PackageManager.PERMISSION_GRANTED) {
                                            lstPermissions.add(Manifest.permission.RECORD_AUDIO);
                                        }

                                        if (lstPermissions.size() > 0) {
                                            String[] permissions = new String[lstPermissions.size
                                                    ()];
                                            for (int i = 0; i < lstPermissions.size(); i++) {
                                                permissions[i] = lstPermissions.get(i);
                                            }
                                            ActivityCompat.requestPermissions(CallOutSentActivity
                                                            .this, permissions,
                                                    REQUEST_PERMISSION_CALL);
                                            return;
                                        }
                                    }
                                    startCall();
                                }
                            } else {
                                AzOkDialog dialog = new AzOkDialog(CallOutSentActivity.this);
                                dialog.setContent(getString(R.string
                                                .chatsdk_app_userid_not_registered,
                                        CallOutSentActivity
                                                .this.azStackUserId,
                                        CallOutSentActivity.this.azStackUserId));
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

        IntentFilter filter1 = new IntentFilter(Notify.CALLOUT_USER_SIP_REPLY.getValue());
        callOutUserSipReplyReceiver = new BroadcastReceiver() {

            @Override
            public void onReceive(Context context, Intent data) {
                int callId = data.getIntExtra("callId", 0);
                int code = data.getIntExtra("code", 0);
                if (callId == mCallId) {
                    if (code >= 180 && code <= 189) {
                        tvStatus.setText(R.string.chatsdk_ringing);
                    } else if (code == 404) {
                        // so khong ton tai
                        tvStatus.setText(R.string.chatsdk_phonenumber_not_exist);
                        btnEndcall.setEnabled(false);
//                        btnEndcall.setBackgroundResource(R.drawable.azstack_btn_endcall_pressed);
                        vBlack.setVisibility(View.VISIBLE);
                        vBlack.setBackgroundResource(R.color.chatsdk_ab_bg_black);

                        if (CallUtil.isInCall) {
                            // Save log
                            updateCall(mMessage, 0, Constant.MESSAGE_DELIVERED);
                        }

                        // Busy
                        if (busyPlayer != null && !busyPlayer.isPlaying()) {
//                            audioManager.setSpeakerphoneOn(true);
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
                    } else if (code == 408 || code == 603 || code == 600 || code == 700 || code
                            == 486 || code == 480) {
                        // may ban
                        tvStatus.setText(R.string.chatsdk_call_busy);
                        if (code == 480) {
                            tvStatus.setText(R.string.chatsdk_call_time_out);
                        }
                        if (code == 700) {
                            tvStatus.setText(R.string.chatsdk_call_ended);
                        }
                        btnEndcall.setEnabled(false);
//                        btnEndcall.setBackgroundResource(R.drawable.azstack_btn_endcall_pressed);
                        vBlack.setVisibility(View.VISIBLE);
                        vBlack.setBackgroundResource(R.color.chatsdk_ab_bg_black);

                        if (CallUtil.isInCall) {
                            // Save call log
                            long duration = 0;
                            if (CallUtil.currentCall != null && CallUtil.currentCall
                                    .getCallStartTime() > 0) {
                                duration = System.currentTimeMillis() - CallUtil
                                        .currentCall.getCallStartTime();
                            }
                            updateCall(mMessage, (int) duration, Constant
                                    .MESSAGE_DELIVERED);
                        }

                        // Busy
                        if (busyPlayer != null && !busyPlayer.isPlaying()) {
//                            audioManager.setSpeakerphoneOn(true);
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
                    }
                }
            }
        };
        LocalBroadcastManager.getInstance(getBaseContext()).registerReceiver
                (callOutUserSipReplyReceiver, filter1);

        IntentFilter filter2 = new IntentFilter(Notify.CALLOUT_USER_ANSWER.getValue());
        callOutUserAnswerReceiver = new BroadcastReceiver() {

            @Override
            public void onReceive(Context context, Intent data) {
                int callId = data.getIntExtra("callId", 0);

                if (callId == mCallId) {
                    // Connected
                    vibrator.vibrate(500);
                    CallUtil.currentCall.setCallStartTime(System.currentTimeMillis());
                    timer = new Timer();
                    timerTask = new TimerTask() {

                        @Override
                        public void run() {
                            handler.post(new Runnable() {

                                @Override
                                public void run() {
                                    if (CallUtil.currentCall != null) {
                                        tvStatus.setText(Utils.getCallTime(System
                                                        .currentTimeMillis(),
                                                CallUtil.currentCall.getCallStartTime()));
                                    }
                                }
                            });
                        }
                    };
                    timer.schedule(timerTask, 0, 1000);
                }
            }
        };
        LocalBroadcastManager.getInstance(getBaseContext()).registerReceiver
                (callOutUserAnswerReceiver, filter2);

        IntentFilter filter3 = new IntentFilter(Notify.CALLOUT_END_CALL.getValue());
        callOutEndCallReceiver = new BroadcastReceiver() {

            @Override
            public void onReceive(Context context, Intent data) {
                int callId = data.getIntExtra("callId", 0);

                if (callId == mCallId) {
                    // Connected
                    if (CallUtil.currentCall != null) {

                        timeoutTimer.cancel();
                        handler.post(new Runnable() {

                            @Override
                            public void run() {
                                btnEndcall.setEnabled(false);
//                                btnEndcall.setBackgroundResource(R.drawable
//                                        .chatsdk_btn_endcall_pressed);
                                tvStatus.setText(R.string.chatsdk_call_ended);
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
                        long duration = 0;
                        if (CallUtil.isInCall) {
                            if (CallUtil.currentCall != null && CallUtil.currentCall
                                    .getCallStartTime() > 0) {
                                duration = (System.currentTimeMillis() - CallUtil.currentCall
                                        .getCallStartTime());
                            }
                            updateCall(mMessage, (int) duration, Constant.MESSAGE_DELIVERED);
                        }
                    }
                }
            }
        };
        LocalBroadcastManager.getInstance(getBaseContext()).registerReceiver
                (callOutEndCallReceiver, filter3);

        IntentFilter filter4 = new IntentFilter(Notify.CALL_OUT_BALANCE_FREE.getValue());
        callOutBalanceFreeReceiver = new BroadcastReceiver() {

            @Override
            public void onReceive(Context context, Intent data) {
                int callId = data.getIntExtra("callId", 0);

                if (callId == mCallId) {
                    // Connected
                    if (CallUtil.currentCall != null) {

                        timeoutTimer.cancel();
                        handler.post(new Runnable() {

                            @Override
                            public void run() {
                                btnEndcall.setEnabled(false);
//                                btnEndcall.setBackgroundResource(R.drawable
//                                        .chatsdk_btn_endcall_pressed);
                                tvStatus.setText(R.string.chatsdk_balance_zero);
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

                                //show toast
                                AlertDialog alertDialog = new AlertDialog.Builder
                                        (CallOutSentActivity.this).setMessage(R.string
                                        .chatsdk_balance_zero_confirm).setNegativeButton(R.string
                                        .chatsdk_cancel, new DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface dialogInterface, int i) {
                                        finish();
                                    }
                                }).setPositiveButton(R.string.chatsdk_topup, new DialogInterface
                                        .OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface dialogInterface, int i) {
                                        AzStackClient.getInstance().azStackTopUpListener
                                                .onShowTopUpListener();
                                        finish();
                                    }
                                }).create();
                                alertDialog.show();
                                alertDialog.setCanceledOnTouchOutside(false);
                                try {
                                    // Disconnect
                                    if (timer != null) {
                                        timer.purge();
                                        timer.cancel();
                                    }
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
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
        LocalBroadcastManager.getInstance(getBaseContext()).registerReceiver
                (callOutBalanceFreeReceiver, filter4);
    }

    private void unRegisterListener() {
        Common.callChangeStatusListener = null;
        Common.appUserInfoListenerForCall = null;

        LocalBroadcastManager.getInstance(getBaseContext()).unregisterReceiver
                (callOutUserSipReplyReceiver);
        LocalBroadcastManager.getInstance(getBaseContext()).unregisterReceiver
                (callOutUserAnswerReceiver);
        LocalBroadcastManager.getInstance(getBaseContext()).unregisterReceiver
                (callOutEndCallReceiver);
        LocalBroadcastManager.getInstance(getBaseContext()).unregisterReceiver
                (callOutBalanceFreeReceiver);
    }

    private void startCall() {
        // tao timer check time out cuoc goi di >>>> stopcall
        final long startCalltime = System.currentTimeMillis();
        timeoutTimer = new Timer();
//        timeoutTimerTask = new TimerTask() {
//
//            @Override
//            public void run() {
//                // New goi qua 60s khong co tin hieu tra loi
//                if ((System.currentTimeMillis() - startCalltime) > 60000) {
//                    if (CallUtil.currentCall != null && CallUtil.currentCall.getCurrentStatus()
// < 200) {
//
//                        timeoutTimer.cancel();
//                        handler.post(new Runnable() {
//
//                            @Override
//                            public void run() {
//                                btnEndcall.setEnabled(false);
//                                btnEndcall.setBackgroundResource(R.drawable
// .chatsdk_btn_endcall_pressed);
//                                tvStatus.setText(R.string.chatsdk_call_time_out);
//                                vBlack.setVisibility(View.VISIBLE);
//                                vBlack.setBackgroundResource(R.color.chatsdk_ab_bg_black);
//                            }
//                        });
//
//                        handler.postDelayed(new Runnable() {
//
//                            @Override
//                            public void run() {
//                                CallUtil.isInCall = false;
//                                Common.isCalling = false;
//                                reset();
//                                // unRegisterReceiver();
//                                unRegisterListener();
//                                finish();
//                            }
//                        }, 2000);
//
//                        if (noRingtonePlayer != null && noRingtonePlayer.isPlaying()) {
//                            noRingtonePlayer.stop();
//                        }
//
//                        if (busyPlayer != null && !busyPlayer.isPlaying()) {
//                            busyPlayer.start();
//                        }
//
//                        // Stop call
//                        if (CallUtil.currentCall.getCurrentStatus() >= 100) {
//                            CallUtil.stopCall1();
//                        }
//
//                        updateCall(mMessage, 0, Constant.MESSAGE_SENDING);
//                    }
//                }
//            }
//        };
//        timeoutTimer.schedule(timeoutTimerTask, 0, 1000);

        // Save log
        mCallId = saveCall();

        CallInfo callInfo = new CallInfo();
        callInfo.setCallId(mCallId);
        callInfo.setUserId(mUserId);
        callInfo.setCallUsername("username__" + mUserId);
        callInfo.setSrtpCall(Constant.SRTP_CALLOUT);
        CallUtil.currentCall = callInfo;
        CallUtil.isInCall = true;

        // Send call invite
        Packet packet = new Packet(ServiceType.CALLOUT_INVITE);
        packet.setField("to", phoneNumber);
        packet.setField("callId", mCallId);
        packet.setField("codec", "speex/16000;speex/8000;pcmu;speex/32000");
        PacketSenderThread.getInstance().send(packet);
    }

    private void endCall() {
        if (timeoutTimerTask != null) {
            timeoutTimerTask.cancel();
        }
        if (timeoutTimer != null) {
            timeoutTimer.cancel();
        }
        reset();
        finish();
    }
}
