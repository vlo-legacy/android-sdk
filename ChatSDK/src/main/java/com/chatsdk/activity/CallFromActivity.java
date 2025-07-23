package com.chatsdk.activity;

import android.Manifest;
import android.content.BroadcastReceiver;
import android.content.Context;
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
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Vibrator;

import androidx.annotation.RequiresPermission;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import android.telephony.PhoneStateListener;
import android.telephony.TelephonyManager;
import android.view.KeyEvent;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.widget.ImageView;
import android.widget.RelativeLayout;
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
import com.chatsdk.listener.PhoneStateChangeListener;
import com.chatsdk.network.connect.PacketSenderThread;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.packet.ServiceType;
import com.chatsdk.service.ChatSdkHeadsetIntentReceiver;
import com.chatsdk.service.CallNotificationService;
import com.chatsdk.service.NotifyService;
import com.chatsdk.universalimageloader.core.DisplayImageOptions;
import com.chatsdk.universalimageloader.core.ImageLoader;
import com.chatsdk.view.dialog.AzDialog.BtnDialogListener;
import com.chatsdk.view.dialog.AzOkDialog;
import com.chatsdk.webrtc.libcall.MyWebRtcCallListener;
import com.chatsdk.webrtc.libcall.PeerConnectionManager;
import com.chatsdk.webrtc.libcall.WebRTCCallInfo;
import com.chatsdk.webrtc.libcall.WebRtcCallListener;
import com.chatsdk.webrtc.libcall.WebRtcCallUtil;

import org.json.JSONArray;
import org.json.JSONObject;
import org.webrtc.CameraVideoCapturer;
import org.webrtc.EglBase;
import org.webrtc.MediaStream;
import org.webrtc.SurfaceViewRenderer;
import org.webrtc.VideoRenderer;
import org.webrtc.VideoTrack;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

//public class CallFromActivity extends CusActionbarActivity{
public class CallFromActivity extends CusActionbarActivity implements SensorEventListener,
        CallBack {
    private BroadcastReceiver connectedReceiver;
    private BroadcastReceiver diconnectedReceiver;
    private BroadcastReceiver callWebRTCStatusChangeReceiver;
    private BroadcastReceiver headsetReceiver;
    private ChatSdkHeadsetIntentReceiver chatSdkHeadsetIntentReceiver;

    private ImageView imAvatar, imAvatarSmall;
    private TextView tvName, tvNameSmall;
    private TextView tvStatus, tvStatusSmall;
    private View btnMute;
    private View btnSpeaker;
    private View btnEndcall;
    private String avatar;
    private String fullname;
    private int mUserId;
    private boolean isMute = false;
    private boolean isSpeaker = false;
    private boolean isOffCamera = false;
    private Handler handler = new Handler();
    private int callId;
    private TimerTask timerTask;
    private Timer timer;
    private TimerTask timeoutTimerTask;
    private Timer timeoutTimer;
    private MediaPlayer busyPlayer;
    private MediaPlayer ringtonePlayer;
    private MyOneClickListener oneClickListener = new MyOneClickListener();
    private IMMessage mMessage;
    private AudioManager audioManager;
    private Conversation mConversation;
    private SensorManager mSensorManager;
    private Sensor mProximity;
    private View vBlack;
    private View vBlackSmall;
    private Vibrator vibrator;
    private String chatSdkUserId;
    private AzContact mContact;
    private SurfaceViewRenderer renderBig, renderSmall;
    private View vTop, vBottom;
    private RelativeLayout vSmallVideo;
    private EglBase.Context localContext;
    private EglBase.Context remoteContext;

    public static final int REQUEST_PERMISSION_CALL = 1;

    private boolean hasVideo = false;
    private ImageView imSwitchCamera;
    private boolean isBackCamera = false;
    private boolean isSpeakerOn;
    private boolean isMicrophoneMute;
    private boolean isChangedRender;

    private boolean isLiveSupport = false;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getIntent().hasExtra("livesupport")) {
            if (getIntent().getBooleanExtra("livesupport", false)) {
                isLiveSupport = true;
            }
        }
        hasVideo = getIntent().getIntExtra("mediaType", 1) == 2;
        if (!hasVideo) {
            setContentView(R.layout.chatsdk_activity_free_call);
        } else {
            setContentView(R.layout.chatsdk_activity_video_from);
        }
        // Keep screen active
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON |
                WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD |
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED |
                WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON);

        getSupportActionBar().hide();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Window window = getWindow();
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(Color.BLACK);
        }

        Common.isWebRTCCalling = true;
        Common.handler = new Handler();
        mSensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        mProximity = mSensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY);
        mSensorManager.registerListener(this, mProximity, SensorManager.SENSOR_DELAY_NORMAL);
        mSensorManager.registerListener(this, mProximity, SensorManager.SENSOR_DELAY_NORMAL);
        vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);

        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            chatSdkUserId = extras.getString("chatSdkUserId");
            fullname = extras.getString("name");
            avatar = extras.getString("avatar");
        } else if (savedInstanceState != null) {
            chatSdkUserId = savedInstanceState.getString("chatSdkUserId");
            fullname = savedInstanceState.getString("name");
            avatar = savedInstanceState.getString("avatar");
            hasVideo = savedInstanceState.getBoolean("hasVideo");
        }

        if (hasVideo) {
            vSmallVideo = (RelativeLayout) findViewById(R.id.v_small_video);
            vBlackSmall = findViewById(R.id.v_black_small);
            renderBig = (SurfaceViewRenderer) findViewById(R.id.rd_big);
            renderBig.setMirror(true);
            renderSmall = (SurfaceViewRenderer) findViewById(R.id.rd_small);
            renderSmall.setMirror(true);
            localContext = EglBase.create().getEglBaseContext();
            remoteContext = EglBase.create().getEglBaseContext();
            renderBig.init(remoteContext, null);
            renderSmall.init(localContext, null);
            renderSmall.setZOrderMediaOverlay(true);
            vTop = findViewById(R.id.v_top);
            vBottom = findViewById(R.id.v_bottom);
        }
        imSwitchCamera = (ImageView) findViewById(R.id.im_switch_camera);
        imAvatar = (ImageView) findViewById(R.id.im_avatar);
        tvName = (TextView) findViewById(R.id.tv_name);
        tvStatus = (TextView) findViewById(R.id.tv_status);
        imAvatarSmall = (ImageView) findViewById(R.id.im_avatar_small);
        tvNameSmall = (TextView) findViewById(R.id.tv_name_small);
        tvStatusSmall = (TextView) findViewById(R.id.tv_status_small);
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
        audioManager.setMicrophoneMute(false);
        audioManager.setSpeakerphoneOn(hasVideo);
        if (audioManager.isWiredHeadsetOn()) {
            audioManager.setSpeakerphoneOn(false);
        }

        busyPlayer = MediaPlayer.create(this, R.raw.chatsdk_call_busy);
        busyPlayer.setVolume(1.0f, 1.0f);
        busyPlayer.setAudioStreamType(AudioManager.STREAM_MUSIC);
        busyPlayer.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
            @Override
            public void onCompletion(MediaPlayer mp) {
                busyPlayer.release();
                busyPlayer = null;
            }
        });

        if (fullname != null) {
            tvName.setText(fullname);
            if (hasVideo) {
                tvNameSmall.setText(fullname);
            }
        }
        if (avatar != null) {
            DisplayImageOptions options = new DisplayImageOptions.Builder()
                    .showImageOnLoading(R.drawable.chatsdk_avatar_contact_large)
                    .showImageForEmptyUri(R.drawable.chatsdk_avatar_contact_large)
                    .showImageOnFail(R.drawable.chatsdk_avatar_contact_large).cacheInMemory(true)
                    .cacheOnDisk(true)
                    .build();
            try {
                ImageLoader.getInstance().displayImage(avatar, imAvatar, options);
                if (hasVideo) {
                    ImageLoader.getInstance().displayImage(avatar, imAvatarSmall, options);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        registerListener();

        /*PhoneStateChangeListener pscl = new PhoneStateChangeListener();
        TelephonyManager tm = (TelephonyManager) getSystemService(Context.TELEPHONY_SERVICE);
        tm.listen(pscl, PhoneStateListener.LISTEN_CALL_STATE);//vandc*/

        mContact = UserManager.getInstance().getContactUserId(mUserId);
        if (mContact == null) {
            mContact = UserManager.getInstance().getContactByChatSdkUserId(chatSdkUserId);
        }

        if (mContact != null) {
            mUserId = mContact.getUserId();
            chatSdkUserId = mContact.getChatSdkUserId();
        }

        if (mUserId > 0 && chatSdkUserId != null) {
            // Check permission
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                List<String> lstPermissions = new ArrayList<>();

                if (ContextCompat.checkSelfPermission(this,
                        Manifest.permission.RECORD_AUDIO)
                        != PackageManager.PERMISSION_GRANTED) {
                    lstPermissions.add(Manifest.permission.RECORD_AUDIO);
                }

                if (hasVideo) {
                    if (ContextCompat.checkSelfPermission(this,
                            Manifest.permission.CAMERA)
                            != PackageManager.PERMISSION_GRANTED) {
                        lstPermissions.add(Manifest.permission.CAMERA);
                    }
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

        handlerIfGrantPermission();
    }

    private void handlerIfGrantPermission() {
        if (mUserId > 0 && chatSdkUserId != null) {
            startCall();
        }
        if (WebRtcCallUtil.webRTCCallInfo != null && WebRtcCallUtil.webRTCCallInfo.isEndCall > 0) {
            NotifyService.changeCallWebRTCStatus(WebRtcCallUtil.webRTCCallInfo.callId,
                    WebRtcCallUtil.webRTCCallInfo.isEndCall);
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();

        if (ringtonePlayer != null && ringtonePlayer.isPlaying()) {
            ringtonePlayer.stop();
            ringtonePlayer.release();
            ringtonePlayer = null;
        }
        stopService();
        mSensorManager.unregisterListener(this);

        PacketSenderThread.getInstance().clearAllCallInvite();
    }

    @Override
    public void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("chatSdkUserId", chatSdkUserId);
        outState.putString("name", fullname);
        outState.putString("avatar", avatar);
    }

    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            onBackPressed();
        }
        return true;
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        if (ChatSdkClient.getInstance().getChatSdkClickBackCallListener() != null) {
            ChatSdkClient.getInstance().getChatSdkClickBackCallListener().onClick();
        }
    }

    public void endCall() {
        if (WebRtcCallUtil.webRTCCallInfo != null && WebRtcCallUtil.webRTCCallInfo.callId == callId)
            WebRtcCallUtil.webRTCCallInfo = null;
        if (PeerConnectionManager.getInstance().callStarted)
            WebRtcCallUtil.stopCall();
        if (timer != null)
            timer.cancel();
        if (timeoutTimer != null)
            timeoutTimer.cancel();
        Common.isWebRTCCalling = false;
        stopService();
        reset();
//        finish();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            this.finishAndRemoveTask();
        } else {
            this.finishAffinity();
        }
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
        if (isLiveSupport) {
            if (getIntent().hasExtra("group_id")) {
                int group_id = getIntent().getIntExtra("group_id", 0);
                mMessage = new IMMessage(Common.userId, group_id, "00:00", strTime, Constant.TYPE_CALL_SENT,
                        Constant.CHAT_TYPE_GROUP);
            }
        } else {
            mMessage = new IMMessage(Common.userId, mUserId, "00:00", strTime, Constant.TYPE_CALL_SENT,
                    Constant.CHAT_TYPE_PRIVATE);
        }

        if (mContact != null) {
            mMessage.setFullname(mContact.getName());
        } else {
            mMessage.setFullname(fullname);
        }
        mMessage.setMsgId(++Common.messageId);
        mMessage.setIsRead(Constant.MESSAGE_READ);
        mMessage.setState(Constant.MESSAGE_SENT);
        mMessage.setShortDate(DateTimeUtils.getTime(date));
        mMessage.setCreated(date.getTime());
        int messageId = Common.messageDb.insertMessage(mMessage);
        mMessage.setId(messageId);

        // Save conversation
        if (isLiveSupport) {
            if (getIntent().hasExtra("group_id")) {
                int group_id = getIntent().getIntExtra("group_id", 0);
                mConversation = Common.messageDb.getConversationByGroupId(group_id);
                boolean isExist = false;
                if (mConversation != null) {
                    isExist = true;
                } else {
                    isExist = false;
                    mConversation = new Conversation();
                }
//                mConversation.setUserId(mUserId);
                mConversation.setText(getString(R.string.chatsdk_outgoing_call));
                mConversation.setDatetime(strTime);
                mConversation.setLastMsgId(mMessage.getMsgId());
                mConversation.setMsgType(Constant.CON_MSG_SEND);
                mConversation.setType(Constant.TYPE_CALL_SENT);
                mConversation.setChatType(Constant.CHAT_TYPE_GROUP);
                if (Common.context != null) {
                    mConversation.setShortDate(Utils.getConversationTime(strTime, Common.context));
                }
//                mConversation.setName(fullname);
//                mConversation.setAvatar(avatar);
                if (isExist) {
                    Common.messageDb.updateConversation(mConversation);
                } else {
                    int id = Common.messageDb.insertConversation(mConversation);
                    mConversation.setId(id);
                }
            }
        } else {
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
            mConversation.setText(getString(R.string.chatsdk_outgoing_call));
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
                int id = Common.messageDb.insertConversation(mConversation);
                mConversation.setId(id);
            }
        }


        return Common.messageId;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           String permissions[], int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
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
                    handlerIfGrantPermission();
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
                    if (hasVideo) {
                        btnMute.setBackgroundResource(R.drawable.chatsdk_ic_mute_new);
                    } else {
                        btnMute.setBackgroundResource(R.drawable.chatsdk_mute_selected);
                    }
                } else {
                    audioManager.setMicrophoneMute(false);
                    if (hasVideo) {
                        btnMute.setBackgroundResource(R.drawable.chatsdk_ic_mic);
                    } else {
                        btnMute.setBackgroundResource(R.drawable.chatsdk_mute);
                    }
                }
            } else if (v.getId() == R.id.btn_speaker) {
                if (hasVideo) {
                    isOffCamera = !isOffCamera;
                    if (isOffCamera) {
                        if (!isChangedRender) {
                            vBlack.setVisibility(View.VISIBLE);
                        }
                        vBlackSmall.setVisibility(View.VISIBLE);
                        WebRtcCallUtil.offVideo();
                        btnSpeaker.setBackgroundResource(R.drawable.chatsdk_ic_video_off);
                    } else {
                        if (!isChangedRender) {
                            vBlack.setVisibility(View.GONE);
                        }
                        vBlackSmall.setVisibility(View.GONE);
                        WebRtcCallUtil.onVideo();
                        btnSpeaker.setBackgroundResource(R.drawable.chatsdk_ic_video_new);
                    }
                } else {
                    isSpeaker = !isSpeaker;
                    if (isSpeaker) {
                        audioManager.setSpeakerphoneOn(true);
                        btnSpeaker.setBackgroundResource(R.drawable.chatsdk_ic_speaker_selected);
                    } else {
                        audioManager.setSpeakerphoneOn(false);
                        btnSpeaker.setBackgroundResource(R.drawable.chatsdk_ic_speaker);
                    }
                }
            } else if (v.getId() == R.id.btn_end) {
                if (WebRtcCallUtil.webRTCCallInfo != null)
                    WebRtcCallUtil.webRTCCallInfo.status = 700;
                // Update ui
                tvStatus.setText(R.string.chatsdk_call_ended);
                if (hasVideo) {
                    tvStatusSmall.setText(tvStatus.getText());
                }
                btnEndcall.setEnabled(false);
                vBlack.setVisibility(View.VISIBLE);
                vBlack.setBackgroundResource(R.color.chatsdk_ab_bg_black);
                handler.postDelayed(new Runnable() {

                    @Override
                    public void run() {
                        //btnEndcall.setBackgroundResource(R.drawable.chatsdk_btn_endcall_pressed);
                    }
                }, 500);

                // Stop call
                if (ringtonePlayer != null && ringtonePlayer.isPlaying()) {
                    ringtonePlayer.stop();
                    ringtonePlayer.release();
                    ringtonePlayer = null;
                }

                if (WebRtcCallUtil.webRTCCallInfo != null) {
                    //check neu dang goi thi gui ban tin end call
                    SendPacketBusiness.webRTCCallStatusChange(WebRtcCallUtil.webRTCCallInfo
                            .userId, WebRtcCallUtil.webRTCCallInfo.callId, 700);//ngat cuoc goi
                    long duration = 0;
                    if (WebRtcCallUtil.webRTCCallInfo.timeStartAnswer > 0)
                        duration = System.currentTimeMillis() - WebRtcCallUtil.webRTCCallInfo
                                .timeStartAnswer;
                    updateFinishCall(mMessage, duration, Constant.MESSAGE_DELIVERED);
                }

                // Stop timeout check
                if (timeoutTimer != null)
                    timeoutTimer.cancel();
                if (timer != null)
                    timer.cancel();

                // Shutdow call screen after 2 senconds
                handler.postDelayed(new Runnable() {

                    @Override
                    public void run() {
                        reset();
                        Common.isWebRTCCalling = false;
                        unRegisterListener();
                        endCall();
                    }
                }, 2000);
            } else if (v.getId() == R.id.v_black) {
                if (isHide) {
                    vTop.setVisibility(View.VISIBLE);
                    vBottom.setVisibility(View.VISIBLE);
                    Animation animation1 = android.view.animation
                            .AnimationUtils.loadAnimation
                                    (CallFromActivity.this, R.anim.chatsdk_slide_open_from_top);
                    vTop.startAnimation(animation1);
                    Animation animation2 = android.view.animation
                            .AnimationUtils.loadAnimation
                                    (CallFromActivity.this, R.anim.chatsdk_slide_open_from_bottom);
                    vBottom.startAnimation(animation2);
                    isHide = false;
                }
                startTimerHideTopAndBottom();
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
            vBlack.setVisibility(View.VISIBLE);
        } else {
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_FORCE_NOT_FULLSCREEN);
            getWindow().clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
            vBlack.setVisibility(View.GONE);
        }
    }

    private void updateFinishCall(IMMessage imMessage, long duration, int state) {
        Object[] params = new Object[3];
        params[0] = imMessage;
        params[1] = duration;
        params[2] = state;
        DataHandler handler = new DataHandler(this, this);
        handler.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, params);
    }

    private void doUpdateFinishCall(IMMessage imMessage, long duration, int state) {
        if (WebRtcCallUtil.webRTCCallInfo != null)
            WebRtcCallUtil.webRTCCallInfo.status = 1000;
        imMessage.setText(Utils.getCallTime(duration));
        imMessage.setState(state);
        Common.messageDb.updateCall(imMessage);
        mConversation.setState(state);
        //make read all message
        Common.messageDb.updateAllMessagesRead(mUserId);
        Common.messageDb.updateConversationRead(mUserId, Constant.CHAT_TYPE_PRIVATE);
        Common.messageDb.updateConversation(mConversation);
        NotifyService.notifyMakeCall(imMessage);
    }

    @Override
    public void start() {
    }

    @Override
    public void doWork(Object... params) {
        doUpdateFinishCall((IMMessage) params[0], (Long) params[1], (Integer) params[2]);
    }

    @Override
    public void end(Object[] params) {
    }

    private void registerListener() {
        try {
            IntentFilter filter = new IntentFilter(Notify.HEADSET.getValue());
            headsetReceiver = new BroadcastReceiver() {
                @Override
                public void onReceive(Context context, Intent intent) {
                    boolean plugged = intent.getBooleanExtra("plugged", false);
                    if (audioManager != null) {
                        if (hasVideo) {
                            audioManager.setSpeakerphoneOn(!plugged);
                        } else {
                            if (plugged) {
                                audioManager.setSpeakerphoneOn(false);
                            } else {
                                audioManager.setSpeakerphoneOn(isSpeaker);
                            }
                        }
                    }
                }
            };
            LocalBroadcastManager.getInstance(this).registerReceiver(headsetReceiver, filter);

            IntentFilter receiverFilter = new IntentFilter(Intent.ACTION_HEADSET_PLUG);
            chatSdkHeadsetIntentReceiver = new ChatSdkHeadsetIntentReceiver();
            registerReceiver(chatSdkHeadsetIntentReceiver, receiverFilter);

            Common.appUserInfoListenerForCall = new AppUserInfoListener() {

                @Override
                public void onDoneReceiveUserInfo(final int result, final int userId,
                                                  final String chatSdkUserId) {
                    handler.post(new Runnable() {

                        @Override
                        public void run() {
                            if (CallFromActivity.this.chatSdkUserId != null && chatSdkUserId != null
                                    && CallFromActivity.this.chatSdkUserId.equals(chatSdkUserId)) {
                                dismissProgressDialog();
                                if (result == 0) {
                                    AzContact contact = UserManager.getInstance()
                                            .getContactUserId(userId);
                                    if (contact != null) {
                                        mUserId = contact.getUserId();
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                                            List<String> lstPermissions = new ArrayList<>();

                                            if (ContextCompat.checkSelfPermission
                                                    (CallFromActivity.this,
                                                            Manifest.permission.RECORD_AUDIO)
                                                    != PackageManager.PERMISSION_GRANTED) {
                                                lstPermissions.add(Manifest.permission
                                                        .RECORD_AUDIO);
                                            }

                                            if (hasVideo) {
                                                if (ContextCompat.checkSelfPermission
                                                        (CallFromActivity.this,
                                                                Manifest.permission.CAMERA)
                                                        != PackageManager.PERMISSION_GRANTED) {
                                                    lstPermissions.add(Manifest.permission.CAMERA);
                                                }
                                            }

                                            if (lstPermissions.size() > 0) {
                                                String[] permissions = new String[lstPermissions
                                                        .size()];
                                                for (int i = 0; i < lstPermissions.size(); i++) {
                                                    permissions[i] = lstPermissions.get(i);
                                                }
                                                ActivityCompat.requestPermissions
                                                        (CallFromActivity.this,
                                                                permissions,
                                                                REQUEST_PERMISSION_CALL);
                                                return;
                                            }
                                        }
                                        startCall();
                                    }
                                } else {
                                    String name = CallFromActivity.this.chatSdkUserId;
                                    if (fullname != null && fullname.trim().length() > 0) {
                                        name = fullname;
                                    }
                                    AzOkDialog dialog = new AzOkDialog(CallFromActivity.this);
                                    dialog.setContent(getString(R.string
                                                    .chatsdk_app_userid_not_registered, name,
                                            name));
                                    dialog.setOkListener(new BtnDialogListener() {

                                        @Override
                                        public void onClick() {
                                            endCall();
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
                @RequiresPermission(Manifest.permission.VIBRATE)
                @Override
                public void onReceive(Context context, Intent intent) {
                    int callId = intent.getIntExtra("callId", 0);
                    int status = intent.getIntExtra("status", 0);
                    if (ChatSdkClient.getInstance().getChatSdkCallListener() != null) {
                        ChatSdkClient.getInstance().getChatSdkCallListener().onChangeStatus(callId, status);
                    }
                    if (WebRtcCallUtil.webRTCCallInfo == null || WebRtcCallUtil.webRTCCallInfo
                            .callId != callId)
                        return;
                    if (status < WebRtcCallUtil.webRTCCallInfo.status)
                        return;
                    WebRtcCallUtil.webRTCCallInfo.status = status;
                    if (status < 0) {
                        // Block
                        String text = "";
                        if (status == -3) {
                            text = getString(R.string.chatsdk_call_block, fullname);
                        } else if (status == -2) {
                            text = getString(R.string.chatsdk_call_friend_only, fullname);
                        }
                        tvStatus.setText(text);
                        if (hasVideo) {
                            tvStatusSmall.setText(tvStatus.getText());
                        }
                        btnEndcall.setEnabled(false);
//                        btnEndcall.setBackgroundResource(R.drawable.chatsdk_btn_endcall_pressed);
                        vBlack.setVisibility(View.VISIBLE);
                        vBlack.setBackgroundResource(R.color.chatsdk_ab_bg_black);

                        handler.postDelayed(new Runnable() {

                            @Override
                            public void run() {
                                Common.isWebRTCCalling = false;
                                unRegisterListener();
                                endCall();
                            }
                        }, 2000);

                        if (busyPlayer != null && !busyPlayer.isPlaying()) {
//                        audioManager.setSpeakerphoneOn(true);
                            busyPlayer.start();
                        }
                        updateFinishCall(mMessage, 0, Constant.MESSAGE_BLOCK);
                        reset();
                    } else if (status == 100) {//connect den server
                        WebRtcCallUtil.webRTCCallInfo.status = 100;
                        tvStatus.setText(R.string.chatsdk_calling);
                        if (hasVideo) {
                            tvStatusSmall.setText(tvStatus.getText());
                        }
                    } else if (status == 180) {//do chuong
                        WebRtcCallUtil.webRTCCallInfo.status = 180;
                        tvStatus.setText(R.string.chatsdk_ringing);
                        if (hasVideo) {
                            tvStatusSmall.setText(tvStatus.getText());
                        }

                        //do chuong
                        if (ringtonePlayer == null) {
                            ringtonePlayer = MediaPlayer
                                    .create(CallFromActivity.this, R.raw.chatsdk_call_ringing);
                            ringtonePlayer.setAudioStreamType(AudioManager.STREAM_MUSIC);
                            ringtonePlayer.setVolume(1.0f, 1.0f);
                            ringtonePlayer.setLooping(true);
                        }
                        if (!ringtonePlayer.isPlaying()) {
//                        audioManager.setSpeakerphoneOn(true);
                            ringtonePlayer.start();
                        }
                    } else if (status == 200) {
                        boolean isTimer = intent.getBooleanExtra("isTimer", false);
                        WebRtcCallUtil.webRTCCallInfo.status = 200;
                        if (isTimer) {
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
                                                tvStatus.setText(Utils.getCallTime(System
                                                                .currentTimeMillis(),
                                                        WebRtcCallUtil.webRTCCallInfo
                                                                .timeStartAnswer));
                                                if (hasVideo) {
                                                    tvStatusSmall.setText(tvStatus.getText());
                                                }
                                            }
                                        }
                                    });
                                }
                            };
                            timer.schedule(timerTask, 0, 1000);
                            WebRtcCallUtil.webRTCCallInfo.timeStartAnswer = System
                                    .currentTimeMillis();
                            WebRtcCallUtil.webRTCCallInfo.isTimer = true;
                        } else {
                            tvStatus.setText(R.string.chatsdk_starting);
                            if (hasVideo) {
                                tvStatusSmall.setText(tvStatus.getText());
                            }

                            if (ringtonePlayer != null && ringtonePlayer.isPlaying()) {
//                            audioManager.setSpeakerphoneOn(false);
                                ringtonePlayer.stop();
                                ringtonePlayer.release();
                                ringtonePlayer = null;
                            }

                            //scall man hinh cua minh lai
                            if (hasVideo) {
                                imAvatarSmall.setVisibility(View.VISIBLE);
                                tvNameSmall.setVisibility(View.VISIBLE);
                                tvStatusSmall.setVisibility(View.VISIBLE);
                                imAvatar.setVisibility(View.GONE);
                                tvName.setVisibility(View.GONE);
                                tvStatus.setVisibility(View.GONE);
                                WebRtcCallUtil.changeRender(renderSmall);
                                isChangedRender = true;
                                RelativeLayout.LayoutParams params = (RelativeLayout
                                        .LayoutParams) vSmallVideo.getLayoutParams();
                                params.width = Utils.dpToPx(Common.context, 80);
                                params.height = Utils.dpToPx(Common.context, 120);
                                params.addRule(RelativeLayout.BELOW, R.id.v_top);
                                int pxMargin = Utils.dpToPx(Common.context, 10);
                                params.setMargins(pxMargin, pxMargin, pxMargin, pxMargin);
                                vSmallVideo.setLayoutParams(params);
                            }
                        }
                    } else if (status == 600) {//busy
                        WebRtcCallUtil.webRTCCallInfo.status = 600;
                        tvStatus.setText(R.string.chatsdk_call_busy);
                        if (hasVideo) {
                            tvStatusSmall.setText(tvStatus.getText());
                        }
                        btnEndcall.setEnabled(false);
//                        btnEndcall.setBackgroundResource(R.drawable.chatsdk_btn_endcall_pressed);
                        vBlack.setVisibility(View.VISIBLE);
                        vBlack.setBackgroundResource(R.color.chatsdk_ab_bg_black);

                        updateFinishCall(mMessage, 0, Constant.MESSAGE_DELIVERED);

                        // Busy
                        if (busyPlayer != null && !busyPlayer.isPlaying()) {
//                        audioManager.setSpeakerphoneOn(true);
                            busyPlayer.start();
                        }

                        handler.postDelayed(new Runnable() {

                            @Override
                            public void run() {
                                reset();
                                Common.isWebRTCCalling = false;
                                // unRegisterReceiver();
                                unRegisterListener();
                                endCall();
                            }
                        }, 2000);

                        if (ringtonePlayer != null && ringtonePlayer.isPlaying()) {
//                        audioManager.setSpeakerphoneOn(false);
                            ringtonePlayer.stop();
                            ringtonePlayer.release();
                            ringtonePlayer = null;
                        }
                    } else if (status == 603) {//tu choi cuoc goi
                        WebRtcCallUtil.webRTCCallInfo.status = 603;
                        tvStatus.setText(R.string.chatsdk_reject);
                        if (hasVideo) {
                            tvStatusSmall.setText(tvStatus.getText());
                        }
                        btnEndcall.setEnabled(false);
                        //btnEndcall.setBackgroundResource(R.drawable.chatsdk_btn_endcall_pressed);
                        vBlack.setVisibility(View.VISIBLE);
                        vBlack.setBackgroundResource(R.color.chatsdk_ab_bg_black);

                        updateFinishCall(mMessage, 0, Constant.MESSAGE_DELIVERED);

                        // Reject
                        if (busyPlayer != null && !busyPlayer.isPlaying()) {
//                        audioManager.setSpeakerphoneOn(true);
                            busyPlayer.start();
                        }

                        handler.postDelayed(new Runnable() {

                            @Override
                            public void run() {
                                reset();
                                Common.isWebRTCCalling = false;
                                unRegisterListener();
                                endCall();
                            }
                        }, 2000);

                        if (ringtonePlayer != null && ringtonePlayer.isPlaying()) {
//                        audioManager.setSpeakerphoneOn(false);
                            ringtonePlayer.stop();
                            ringtonePlayer.release();
                            ringtonePlayer = null;
                        }
                    } else if (status == 700 || status == 703) {//ngat may, 703: calling in gsm
                        WebRtcCallUtil.webRTCCallInfo.status = 700;
                        tvStatus.setText(R.string.chatsdk_call_ended);
                        if (hasVideo) {
                            tvStatusSmall.setText(tvStatus.getText());
                        }
                        if (status == 703) {
                            tvStatus.setText(R.string.chatsdk_call_in_other);
                            if (hasVideo) {
                                tvStatusSmall.setText(tvStatus.getText());
                            }
                            if (WebRtcCallUtil.webRTCCallInfo.status == 200) {
                                SendPacketBusiness.webRTCCallStatusChange(WebRtcCallUtil
                                        .webRTCCallInfo.userId, WebRtcCallUtil.webRTCCallInfo
                                        .callId, 700);//ngat cuoc goi
                            } else {//chua nge may, tu choi cuoc goi
                                SendPacketBusiness.webRTCCallStatusChange(WebRtcCallUtil
                                        .webRTCCallInfo.userId, WebRtcCallUtil.webRTCCallInfo
                                        .callId, 603);//tu choi
                            }
                        }
                        btnEndcall.setEnabled(false);
                        //btnEndcall.setBackgroundResource(R.drawable.chatsdk_btn_endcall_pressed);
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
                                Common.isWebRTCCalling = false;
                                unRegisterListener();
                                endCall();
                            }
                        }, 2000);
                        // Save call log
                        long duration = 0;
                        if (WebRtcCallUtil.webRTCCallInfo.timeStartAnswer > 0)
                            duration = System.currentTimeMillis() - WebRtcCallUtil.webRTCCallInfo
                                    .timeStartAnswer;
                        updateFinishCall(mMessage, duration, Constant.MESSAGE_DELIVERED);
                        // Disconnect
                        if (timer != null)
                            timer.cancel();

                        if (ringtonePlayer != null && ringtonePlayer.isPlaying()) {
//                        audioManager.setSpeakerphoneOn(false);
                            ringtonePlayer.stop();
                            ringtonePlayer.release();
                            ringtonePlayer = null;
                        }
                    }
                }
            };
            LocalBroadcastManager.getInstance(this).registerReceiver
                    (callWebRTCStatusChangeReceiver, new IntentFilter(Notify.CHANGE_CALL_STATUS
                            .getValue()));
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void unRegisterListener() {
        try {
            Common.appUserInfoListenerForCall = null;
            LocalBroadcastManager.getInstance(this).unregisterReceiver(connectedReceiver);
            LocalBroadcastManager.getInstance(this).unregisterReceiver(diconnectedReceiver);
            LocalBroadcastManager.getInstance(this).unregisterReceiver
                    (callWebRTCStatusChangeReceiver);
            LocalBroadcastManager.getInstance(this).unregisterReceiver(headsetReceiver);
            unregisterReceiver(chatSdkHeadsetIntentReceiver);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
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
                    if (WebRtcCallUtil.webRTCCallInfo != null && WebRtcCallUtil.webRTCCallInfo
                            .status < 200) {
                        timeoutTimer.cancel();
                        handler.post(new Runnable() {

                            @Override
                            public void run() {
                                btnEndcall.setEnabled(false);
//                                btnEndcall.setBackgroundResource(R.drawable
//                                        .chatsdk_btn_endcall_pressed);
                                tvStatus.setText(R.string.chatsdk_call_time_out);
                                if (hasVideo) {
                                    tvStatusSmall.setText(tvStatus.getText());
                                }
                                vBlack.setVisibility(View.VISIBLE);
                                vBlack.setBackgroundResource(R.color.chatsdk_ab_bg_black);
                            }
                        });
                        handler.postDelayed(new Runnable() {

                            @Override
                            public void run() {
                                Common.isWebRTCCalling = false;
                                reset();
                                unRegisterListener();
                                endCall();
                            }
                        }, 2000);

                        if (busyPlayer != null && !busyPlayer.isPlaying()) {
//                            audioManager.setSpeakerphoneOn(true);
                            busyPlayer.start();
                        }
//                        if (PeerConnectionManager.getInstance().callStarted)
//                            WebRtcCallUtil.stopCall();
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

        //sen invite
        WebRtcCallListener listener = new MyWebRtcCallListener();
        if (!PeerConnectionManager.getInstance().callStarted) {
            WebRtcCallUtil.startCall(Common.context, new WebRtcCallListener() {
                @Override
                public void onIceCandidate(JSONObject candidate) {
                    if (WebRtcCallUtil.webRTCCallInfo != null) {
                        if (WebRtcCallUtil.webRTCCallInfo.isCallout) {
                            try {
                                String strCandidate = candidate.getString("sdp");
                                candidate.put("candidate", strCandidate);
                                candidate.remove("sdp");
                                SendPacketBusiness.webRTCCallOutDataCandidate(candidate);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        } else {
                            SendPacketBusiness.webRTCCallData(WebRtcCallUtil
                                    .webRTCCallInfo.userId, WebRtcCallUtil.webRTCCallInfo
                                    .callId, 2, candidate);
                        }
                    }
                }

                @Override
                public void onSdp(JSONObject sdp) {
                    if (WebRtcCallUtil.webRTCCallInfo != null) {
                        if (WebRtcCallUtil.webRTCCallInfo.isCallout) {
                            SendPacketBusiness.webRTCCallOutDataSdp(sdp);
                        } else {
                            if (WebRtcCallUtil.webRTCCallInfo.from == Common.userId) {
                                SendPacketBusiness.webRTCCallInvite(WebRtcCallUtil
                                        .webRTCCallInfo.userId, WebRtcCallUtil
                                        .webRTCCallInfo.callId, sdp, hasVideo);
                            } else {
                                SendPacketBusiness.webRTCCallData(WebRtcCallUtil
                                        .webRTCCallInfo.userId, WebRtcCallUtil
                                        .webRTCCallInfo.callId, 1, sdp);
                            }
                        }
                    }
                }

                @Override
                public void onFirstRTPReceived() {
                }

                @Override
                public void ongAddStream(final MediaStream stream) {
                    Utils.log("onAddStream: videoTracks size =" + stream.videoTracks.size()
                            + "\n audioTracks size =" + stream.audioTracks.size());
                    if (stream.videoTracks.size() == 0) {
                        return;
                    }
                    CallFromActivity.this.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            renderBig.setMirror(false);
                            VideoRenderer videoRenderer = new VideoRenderer(renderBig);
                            VideoTrack videoTrack = stream.videoTracks.get(0);
                            videoTrack.addRenderer(videoRenderer);
                            videoTrack.setEnabled(true);
                        }
                    });
                }
            }, true, hasVideo, renderSmall, localContext, remoteContext, false);
            CallFromActivity.this.runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    if (hasVideo && imSwitchCamera != null) {
                        imSwitchCamera.setVisibility(View.VISIBLE);
                        imSwitchCamera.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                imSwitchCamera.setVisibility(View.GONE);
                                WebRtcCallUtil.switchCamera(new CameraVideoCapturer.CameraSwitchHandler() {
                                    @Override
                                    public void onCameraSwitchDone(boolean b) {
                                        renderSmall.setMirror(b);
                                        if (!isChangedRender) {
                                            renderBig.setMirror(b);
                                        }
                                        CallFromActivity.this.runOnUiThread(new Runnable() {
                                            @Override
                                            public void run() {
                                                isBackCamera = !isBackCamera;
                                                if (isBackCamera) {
                                                    imSwitchCamera.setImageResource(R
                                                            .drawable
                                                            .chatsdk_ic_back_camera);
                                                } else {
                                                    imSwitchCamera.setImageResource(R
                                                            .drawable
                                                            .chatsdk_ic_front_camera);
                                                }
                                                imSwitchCamera.setVisibility(View.VISIBLE);
                                            }
                                        });
                                    }

                                    @Override
                                    public void onCameraSwitchError(String s) {
                                    }
                                });
                            }
                        });
                        startTimerHideTopAndBottom();
                        renderBig.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                if (isHide) {
                                    vTop.setVisibility(View.VISIBLE);
                                    vBottom.setVisibility(View.VISIBLE);
                                    Animation animation1 = android.view.animation
                                            .AnimationUtils.loadAnimation
                                                    (CallFromActivity.this, R.anim
                                                            .chatsdk_slide_open_from_top);
                                    vTop.startAnimation(animation1);
                                    Animation animation2 = android.view.animation
                                            .AnimationUtils.loadAnimation
                                                    (CallFromActivity.this, R.anim
                                                            .chatsdk_slide_open_from_bottom);
                                    vBottom.startAnimation(animation2);
                                    isHide = false;
                                }
                                startTimerHideTopAndBottom();
                            }
                        });
                    }
                }
            });
        }
    }

    private CountDownTimer countDownTimer;
    boolean isHide = false;

    private void startTimerHideTopAndBottom() {
        if (countDownTimer != null)
            countDownTimer.cancel();
        countDownTimer = new CountDownTimer(4000, 1000) {

            @Override
            public void onTick(long millisUntilFinished) {
            }

            @Override
            public void onFinish() {
                Animation animation1 = android.view.animation.AnimationUtils.loadAnimation
                        (CallFromActivity.this, R.anim.chatsdk_slide_close_from_top);
                animation1.setAnimationListener(new Animation.AnimationListener() {
                    @Override
                    public void onAnimationStart(Animation animation) {
                    }

                    @Override
                    public void onAnimationEnd(Animation animation) {
                        vTop.setVisibility(View.GONE);
                        vBottom.setVisibility(View.GONE);
                    }

                    @Override
                    public void onAnimationRepeat(Animation animation) {
                    }
                });
                vTop.startAnimation(animation1);
                Animation animation2 = android.view.animation.AnimationUtils.loadAnimation
                        (CallFromActivity.this, R.anim.chatsdk_slide_close_from_bottom);
                vBottom.startAnimation(animation2);
                isHide = true;
            }
        };
        countDownTimer.start();
    }

    private void stopService() {
        Intent intent = new Intent();
        intent.setAction(CallNotificationService.ACTION);
        intent.putExtra(CallNotificationService.STOP_SERVICE_BROADCAST_KEY, CallNotificationService.RQS_STOP_SERVICE);
        intent.putExtra(Constant.AREA_NAME, 0);
        intent.putExtra(Constant.NAME_CALL, fullname);
        this.sendBroadcast(intent);
    }

    @Override
    public void onPause() {
        super.onPause();
        if (WebRtcCallUtil.webRTCCallInfo != null) {
            Intent intent = new Intent(this, CallNotificationService.class);
            intent.putExtra(Constant.AREA_NAME, 0);
            intent.putExtra(Constant.NAME_CALL, fullname);
            startService(intent);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        stopService();
    }
}
