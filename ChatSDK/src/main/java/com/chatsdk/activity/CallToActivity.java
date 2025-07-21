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
import android.widget.TextView;

import com.chatsdk.AzStackClient;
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
import com.chatsdk.listener.PhoneStateChangeListener;
import com.chatsdk.service.AzStackHeadsetIntentReceiver;
import com.chatsdk.service.CallNotificationService;
import com.chatsdk.service.Notification;
import com.chatsdk.service.NotifyService;
import com.chatsdk.universalimageloader.core.DisplayImageOptions;
import com.chatsdk.universalimageloader.core.ImageLoader;
import com.chatsdk.webrtc.libcall.PeerConnectionManager;
import com.chatsdk.webrtc.libcall.WebRtcCallListener;
import com.chatsdk.webrtc.libcall.WebRtcCallUtil;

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

//public class CallToActivity extends CusActionbarActivity{
public class CallToActivity extends CusActionbarActivity implements SensorEventListener, CallBack {
    private BroadcastReceiver connectedReceiver;
    private BroadcastReceiver diconnectedReceiver;
    private BroadcastReceiver callWebRTCStatusChangeReceiver;
    private BroadcastReceiver headsetReceiver;
    private BroadcastReceiver screenOffReceiver;
    private AzStackHeadsetIntentReceiver azStackHeadsetIntentReceiver;

    private int stateNetwork = 1;//dang connect mang

    private int mUserId;
    private int callId;
    private MediaPlayer ringingPlayer;
    private MediaPlayer endcallPlayer;
    private Handler handler = new Handler();
    private TimerTask timerTask;
    private Timer timer;
    private TextView tvStatus, tvStatusSmall;
    private TextView tvName, tvNameSmall;
    private View vBottom, vTop;
    private View vReject;
    private View vSpeaker;
    private View vAccept;
    private TimerTask timeoutTimerTask;
    private Timer timeoutTimer;
    private MyOneClickListener myOneClickListener = new MyOneClickListener();
    private IMMessage mMessage;
    private boolean isSpeaker = false;
    private View btnSpeaker;
    private AudioManager audioManager;
    private boolean isOffVideo = false;
    private boolean isMute = false;
    private View btnMute;
    private Conversation mConversation;
    private View btnEndcall;
    private View vBlack;
    private View vBlackSmall;
    private SensorManager mSensorManager;
    private Sensor mProximity;
    private String name;
    private String avatar;
    private Vibrator vibrator;
    private SurfaceViewRenderer renderBig, renderSmall;
    private boolean hasVideo = false;
    private ImageView imSwitchCamera;
    private boolean isBackCamera = false;
    private ImageView imAvatar, imAvatarSmall;
    private boolean isSpeakerOn;
    private boolean isMicrophoneMute;
    private EglBase.Context localContext;
    private EglBase.Context remoteContext;

    private boolean isCallFromVisitor = false;
    private String azStackUserIdVisitor;
    private int groupIdIfIsCallFromVisitor;

    public static final int REQUEST_PERMISSION_CALL = 1;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        hasVideo = getIntent().getIntExtra("mediaType", 1) == 2;
        if (!hasVideo)
            setContentView(R.layout.azstack_activity_income_call);
        else
            setContentView(R.layout.azstack_activity_video_to);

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

        Utils.turnOnScreen(this);

        Common.handler = new Handler();
        Common.isWebRTCCalling = true;
        mSensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        mProximity = mSensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY);
        vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);

        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            mUserId = extras.getInt("userId");
            callId = extras.getInt("callId");
            name = extras.getString("name");
            avatar = extras.getString("avatar");
        } else if (savedInstanceState != null) {
            mUserId = savedInstanceState.getInt("userId");
            callId = savedInstanceState.getInt("callId");
            name = savedInstanceState.getString("name");
            avatar = savedInstanceState.getString("avatar");
        }

        if (extras.containsKey("azStackUserId")) {
            azStackUserIdVisitor = extras.getString("azStackUserId");
            if (azStackUserIdVisitor.contains("azc")) {
                isCallFromVisitor = true;
                if (AzStackClient.getInstance().getAzStackCallFromVisitorListenner() != null) {
                    groupIdIfIsCallFromVisitor = AzStackClient.getInstance().getAzStackCallFromVisitorListenner().getGroupIdOfSupport(azStackUserIdVisitor);

                }
            }
        }

        // tao timer check time out cuoc goi di >>>> stopcall
        final long startCalltime = System.currentTimeMillis();
        timeoutTimer = new Timer();
        timeoutTimerTask = new TimerTask() {

            @Override
            public void run() {
                // New goi qua 60s khong co tin hieu tra loi
                if ((System.currentTimeMillis() - startCalltime) > 60000) {
                    if (WebRtcCallUtil.webRTCCallInfo != null && WebRtcCallUtil.webRTCCallInfo
                            .status < 200) {
                        timeoutTimer.cancel();
                        handler.post(new Runnable() {

                            @Override
                            public void run() {
                                //vBottom.setVisibility(View.INVISIBLE);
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
                                if (endcallPlayer != null && endcallPlayer.isPlaying()) {
                                    endcallPlayer.stop();
                                }
                                reset();
                                unRegisterListener();
                                if (AzStackClient.getInstance().getChatBackListener() != null) {
//                                    AzStackClient.getInstance().getChatBackListener()
// .onChatBackClick(CallToActivity.this);
                                }
                                endCall();
                            }
                        }, 2000);

                        vibrator.cancel();

                        if (ringingPlayer != null && ringingPlayer.isPlaying()) {
                            ringingPlayer.stop();
                        }

                        if (endcallPlayer != null && !endcallPlayer.isPlaying()) {
                            endcallPlayer.start();
                        }

                        mMessage.setIsRead(Constant.MESSAGE_UNREAD);
                        updateFinishCall(mMessage, 0);
                    }
                }
            }
        };
        timeoutTimer.schedule(timeoutTimerTask, 0, 1000);

        imAvatar = (ImageView) findViewById(R.id.im_avatar);
        imAvatarSmall = (ImageView) findViewById(R.id.im_avatar_small);
        tvName = (TextView) findViewById(R.id.tv_name);
        tvNameSmall = (TextView) findViewById(R.id.tv_name_small);
        tvStatus = (TextView) findViewById(R.id.tv_status);
        tvStatusSmall = (TextView) findViewById(R.id.tv_status_small);

        vAccept = findViewById(R.id.v_accept);
        vSpeaker = findViewById(R.id.v_speaker);
        vBottom = findViewById(R.id.v_bottom);
        vReject = findViewById(R.id.btn_reject);
        vReject.setOnClickListener(myOneClickListener);

        imSwitchCamera = (ImageView) findViewById(R.id.im_switch_camera);
        btnSpeaker = findViewById(R.id.btn_speaker);
        btnSpeaker.setOnClickListener(myOneClickListener);
        btnMute = findViewById(R.id.btn_mute);
        btnMute.setOnClickListener(myOneClickListener);
        btnEndcall = findViewById(R.id.btn_end);
        btnEndcall.setOnClickListener(myOneClickListener);
        vBlack = findViewById(R.id.v_black);
        vBlack.setOnClickListener(myOneClickListener);
        if (hasVideo) {
            vBlackSmall = findViewById(R.id.v_black_small);
            renderBig = (SurfaceViewRenderer) findViewById(R.id.rd_big);
            renderBig.setMirror(false);
            renderSmall = (SurfaceViewRenderer) findViewById(R.id.rd_small);
            renderSmall.setMirror(true);
            localContext = EglBase.create().getEglBaseContext();
            remoteContext = EglBase.create().getEglBaseContext();
            renderBig.init(remoteContext, null);
            renderSmall.init(localContext, null);
            renderSmall.setZOrderMediaOverlay(true);
            vTop = findViewById(R.id.v_top);
        }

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
            if (hasVideo) {
                tvNameSmall.setText(name);
            }
        }

        if (avatar != null) {
            DisplayImageOptions options = new DisplayImageOptions.Builder()
                    .showImageOnLoading(R.drawable.azstack_avatar_contact_large)
                    .showImageForEmptyUri(R.drawable.azstack_avatar_contact_large)
                    .showImageOnFail(R.drawable.azstack_avatar_contact_large).cacheInMemory(true)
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

        if (audioManager.getRingerMode() == AudioManager.RINGER_MODE_NORMAL) {
            ringingPlayer = MediaPlayer.create(this, R.raw.azstack_incoming_call_ring3);
            ringingPlayer.setAudioStreamType(AudioManager.STREAM_MUSIC);
            ringingPlayer.setLooping(true);
            ringingPlayer.start();
        }
        long[] pattern = {0, 2000, 1000};
        vibrator.vibrate(pattern, 0);

        endcallPlayer = MediaPlayer.create(this, R.raw.azstack_call_ended);
        endcallPlayer.setAudioStreamType(AudioManager.STREAM_MUSIC);
//        endcallPlayer.setLooping(true);

        // Save call
        haveReceiveCall();

        //register receiver
        registerListener();

        /*PhoneStateChangeListener pscl = new PhoneStateChangeListener();
        TelephonyManager tm = (TelephonyManager) getSystemService(Context.TELEPHONY_SERVICE);
        tm.listen(pscl, PhoneStateListener.LISTEN_CALL_STATE);//vandc*/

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

        handlerIfGrantPermission();
    }


    private void handlerIfGrantPermission() {
        if (WebRtcCallUtil.webRTCCallInfo != null && WebRtcCallUtil.webRTCCallInfo.isEndCall > 0) {
            NotifyService.changeCallWebRTCStatus(WebRtcCallUtil.webRTCCallInfo.callId,
                    WebRtcCallUtil.webRTCCallInfo.isEndCall);
        }

        //send 180//ringing
        SendPacketBusiness.webRTCCallStatusChange(mUserId, callId, 180);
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
        if (AzStackClient.getInstance().getAzStackClickBackCallListener() != null) {
            AzStackClient.getInstance().getAzStackClickBackCallListener().onClick();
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
                    if (hasVideo) {
                        tvStatusSmall.setText(tvStatus.getText());
                    }
                    vReject.setEnabled(false);
                    vBlack.setVisibility(View.VISIBLE);
                    vBlack.setBackgroundResource(R.color.chatsdk_ab_bg_black);
                    handler.postDelayed(new Runnable() {

                        @Override
                        public void run() {
                            //vReject.setBackgroundResource(R.drawable.azstack_btn_endcall_pressed);
                        }
                    }, 500);
                    handler.postDelayed(new Runnable() {

                        @Override
                        public void run() {
                            reset();
                            Common.isWebRTCCalling = false;
                            unRegisterListener();
                            endCall();
                        }
                    }, 2000);
                    WebRtcCallUtil.webRTCCallInfo.status = 603;
                    updateFinishCall(mMessage, 0);

                    // Stop timeout check
                    if (timeoutTimer != null) {
                        timeoutTimer.cancel();
                    }
                    SendPacketBusiness.webRTCCallStatusChange(WebRtcCallUtil.webRTCCallInfo
                            .userId, WebRtcCallUtil.webRTCCallInfo.callId, 200);
                    vibrator.cancel();

                    if (ringingPlayer != null && ringingPlayer.isPlaying()) {
                        ringingPlayer.stop();
                    }
                } else {
                    handlerIfGrantPermission();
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
        if (isCallFromVisitor) {
            mMessage = new IMMessage(groupIdIfIsCallFromVisitor, Common.userId, "00:00", strTime, Constant.TYPE_CALL_TO,
                    Constant.CHAT_TYPE_GROUP);
            mMessage.setIsRead(Constant.MESSAGE_READ);
            mMessage.setShortDate(DateTimeUtils.getTime(date));
            mMessage.setCreated(date.getTime());
            mMessage.setSenderId(mUserId);
        } else {
            mMessage = new IMMessage(mUserId, Common.userId, "00:00", strTime, Constant.TYPE_CALL_TO,
                    Constant.CHAT_TYPE_PRIVATE);
            mMessage.setIsRead(Constant.MESSAGE_READ);
            mMessage.setShortDate(DateTimeUtils.getTime(date));
            mMessage.setCreated(date.getTime());
        }
        int messageId = Common.messageDb.insertMessage(mMessage);
        mMessage.setId(messageId);
        // Save conversation
        boolean isExist = false;
        if (isCallFromVisitor) {
            mConversation = Common.messageDb.getConversationByGroupId(groupIdIfIsCallFromVisitor);

            if (mConversation != null) {
                isExist = true;
            } else {
                isExist = false;
                mConversation = new Conversation();
            }
            mConversation.setText(getString(R.string.chatsdk_incoming_call));
            mConversation.setDatetime(strTime);
            mConversation.setLastMsgId(mMessage.getMsgId());
            mConversation.setMsgType(Constant.CON_MSG_RECEIVE);
            mConversation.setType(Constant.TYPE_CALL_TO);
            mConversation.setChatType(Constant.CHAT_TYPE_GROUP);
            mConversation.setState(Constant.MESSAGE_CALL);
            if (Common.context != null) {
                mConversation.setShortDate(Utils.getConversationTime(strTime, Common.context));
            }
        } else {
            mConversation = Common.messageDb.getConversationByUserId(mUserId, Constant
                    .CHAT_TYPE_PRIVATE);

            if (mConversation != null) {
                isExist = true;
            } else {
                isExist = false;
                mConversation = new Conversation();
            }
            mConversation.setUserId(mUserId);
            mConversation.setText(getString(R.string.chatsdk_incoming_call));
            mConversation.setDatetime(strTime);
            mConversation.setLastMsgId(mMessage.getMsgId());
            mConversation.setMsgType(Constant.CON_MSG_RECEIVE);
            mConversation.setType(Constant.TYPE_CALL_TO);
            mConversation.setChatType(Constant.CHAT_TYPE_PRIVATE);
            mConversation.setState(Constant.MESSAGE_CALL);
            if (Common.context != null) {
                mConversation.setShortDate(Utils.getConversationTime(strTime, Common.context));
            }
            mConversation.setName(name);
            mConversation.setAvatar(avatar);
        }
        if (isExist) {
            Common.messageDb.updateConversation(mConversation);
        } else {
            int id = Common.messageDb.insertConversation(mConversation);
            mConversation.setId(id);
        }

        return messageId;
    }

    private class MyOneClickListener extends OnOneClickListener {

        @Override
        public void onOneClick(View v) {
            if (v.getId() == R.id.btn_answer) {
                WebRtcCallUtil.webRTCCallInfo.status = 200;
                mSensorManager.registerListener(CallToActivity.this, mProximity,
                        SensorManager.SENSOR_DELAY_NORMAL);
                vibrator.cancel();

                vSpeaker.setVisibility(View.VISIBLE);
                vAccept.setVisibility(View.GONE);
                btnEndcall.setVisibility(View.VISIBLE);

                // Stop timeout check
                if (timeoutTimer != null) {
                    timeoutTimer.cancel();
                }

                WebRtcCallUtil.webRTCCallInfo.timeStartAnswer = System.currentTimeMillis();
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
                                        SendPacketBusiness.webRTCCallOutDataCandidate
                                                (candidate);
                                    } catch (Exception e) {
                                        e.printStackTrace();
                                    }
                                } else {
                                    SendPacketBusiness.webRTCCallData(WebRtcCallUtil
                                            .webRTCCallInfo.userId, WebRtcCallUtil
                                            .webRTCCallInfo.callId, 2, candidate);
                                }
                            }
                        }

                        @Override
                        public void onSdp(JSONObject sdp) {
                            if (WebRtcCallUtil.webRTCCallInfo != null) {
                                if (WebRtcCallUtil.webRTCCallInfo.isCallout) {
                                    SendPacketBusiness.webRTCCallOutDataSdp(sdp);
                                } else {
                                    if (WebRtcCallUtil.webRTCCallInfo.from == Common
                                            .userId)//thang from gui
                                        SendPacketBusiness.webRTCCallInvite
                                                (WebRtcCallUtil.webRTCCallInfo.userId,
                                                        WebRtcCallUtil.webRTCCallInfo
                                                                .callId, sdp, hasVideo);
                                    else//thang nhan gui
                                        SendPacketBusiness.webRTCCallData(WebRtcCallUtil
                                                .webRTCCallInfo.userId, WebRtcCallUtil
                                                .webRTCCallInfo.callId, 1, sdp);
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
                            CallToActivity.this.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    VideoRenderer videoRenderer = new VideoRenderer
                                            (renderBig);
                                    VideoTrack videoTrack = stream.videoTracks.get(0);
                                    videoTrack.addRenderer(videoRenderer);
                                    videoTrack.setEnabled(true);
                                }
                            });
                        }
                    }, false, hasVideo, renderSmall, localContext, remoteContext, false);

                    PeerConnectionManager.getInstance().setRemoteDescription
                            (WebRtcCallUtil.webRTCCallInfo.sdp);
                    for (JSONObject obData : WebRtcCallUtil.webRTCCallInfo
                            .candidateQueues) {
                        PeerConnectionManager.getInstance().addIceCandidate(obData);
                    }
                    WebRtcCallUtil.webRTCCallInfo.candidateQueues.clear();

                    if (hasVideo && imSwitchCamera != null) {
                        imSwitchCamera.setVisibility(View.VISIBLE);
                        imSwitchCamera.setOnClickListener(new View
                                .OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                imSwitchCamera.setVisibility(View.GONE);
                                WebRtcCallUtil.switchCamera(new CameraVideoCapturer.CameraSwitchHandler() {
                                    @Override
                                    public void onCameraSwitchDone(boolean b) {
                                        renderSmall.setMirror(b);
                                        CallToActivity.this.runOnUiThread(new Runnable() {
                                            @Override
                                            public void run() {
                                                isBackCamera = !isBackCamera;
                                                if (isBackCamera) {
                                                    imSwitchCamera
                                                            .setImageResource(R
                                                                    .drawable
                                                                    .azstack_ic_back_camera);
                                                } else {
                                                    imSwitchCamera
                                                            .setImageResource(R
                                                                    .drawable
                                                                    .azstack_ic_front_camera);
                                                }
                                                imSwitchCamera.setVisibility(View
                                                        .VISIBLE);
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
                                                    (CallToActivity.this, R.anim
                                                            .azstack_slide_open_from_top);
                                    vTop.startAnimation(animation1);
                                    Animation animation2 = android.view.animation
                                            .AnimationUtils.loadAnimation
                                                    (CallToActivity.this, R.anim
                                                            .azstack_slide_open_from_bottom);
                                    vBottom.startAnimation(animation2);
                                    isHide = false;
                                }
                                startTimerHideTopAndBottom();
                            }
                        });
                    }

                    SendPacketBusiness.webRTCCallStatusChange(WebRtcCallUtil.webRTCCallInfo
                            .userId, WebRtcCallUtil.webRTCCallInfo.callId, 200);

                    if (ringingPlayer != null && ringingPlayer.isPlaying()) {
                        ringingPlayer.stop();
                    }

                    tvStatus.setText(R.string.chatsdk_starting);
                    if (hasVideo) {
                        tvStatusSmall.setText(tvStatus.getText());
                    }
                }
            } else if (v.getId() == R.id.btn_reject) {
                if (WebRtcCallUtil.webRTCCallInfo != null)
                    WebRtcCallUtil.webRTCCallInfo.status = 700;
                tvStatus.setText(R.string.chatsdk_call_ended);
                if (hasVideo) {
                    tvStatusSmall.setText(tvStatus.getText());
                }
                vReject.setEnabled(false);
                vBlack.setVisibility(View.VISIBLE);
                vBlack.setBackgroundResource(R.color.chatsdk_ab_bg_black);
                handler.postDelayed(new Runnable() {

                    @Override
                    public void run() {
                        //vReject.setBackgroundResource(R.drawable.azstack_btn_endcall_pressed);
                    }
                }, 500);
                handler.postDelayed(new Runnable() {

                    @Override
                    public void run() {
                        reset();
                        Common.isWebRTCCalling = false;
                        unRegisterListener();
                        if (AzStackClient.getInstance().getChatBackListener() != null) {
//                            AzStackClient.getInstance().getChatBackListener().onChatBackClick
// (CallToActivity.this);
                        }
                        endCall();
                    }
                }, 2000);

                // Save call log
                if (WebRtcCallUtil.webRTCCallInfo != null && WebRtcCallUtil.webRTCCallInfo.status
                        != 603) {
                    WebRtcCallUtil.webRTCCallInfo.status = 603;
                    updateFinishCall(mMessage, 0);
                }

                // Stop timeout check
                if (timeoutTimer != null)
                    timeoutTimer.cancel();

                SendPacketBusiness.webRTCCallStatusChange(WebRtcCallUtil.webRTCCallInfo.userId,
                        WebRtcCallUtil.webRTCCallInfo.callId, 603);//tu choi

                vibrator.cancel();
                if (ringingPlayer != null && ringingPlayer.isPlaying()) {
                    ringingPlayer.stop();
                }
            } else if (v.getId() == R.id.btn_end) {
                mSensorManager.unregisterListener(CallToActivity.this);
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
                        //btnEndcall.setBackgroundResource(R.drawable.azstack_btn_endcall_pressed);
                    }
                }, 500);
                handler.postDelayed(new Runnable() {

                    @Override
                    public void run() {
                        reset();
                        Common.isWebRTCCalling = false;
                        unRegisterListener();
                        if (AzStackClient.getInstance().getChatBackListener() != null) {
//                            AzStackClient.getInstance().getChatBackListener().onChatBackClick
// (CallToActivity.this);
                        }
                        endCall();
                    }
                }, 2000);

                // Stop call
                if (WebRtcCallUtil.webRTCCallInfo != null) {
                    //check neu dang goi thi gui ban tin end call
                    if (WebRtcCallUtil.webRTCCallInfo.status == 200) {
                        SendPacketBusiness.webRTCCallStatusChange(WebRtcCallUtil
                                .webRTCCallInfo.userId, WebRtcCallUtil.webRTCCallInfo
                                .callId, 700);//ngat cuoc goi
                    } else {//chua nge may, tu choi cuoc goi
                        SendPacketBusiness.webRTCCallStatusChange(WebRtcCallUtil
                                .webRTCCallInfo.userId, WebRtcCallUtil.webRTCCallInfo
                                .callId, 603);//tu choi
                    }
                    if (WebRtcCallUtil.webRTCCallInfo != null)
                        WebRtcCallUtil.webRTCCallInfo.status = 700;
                    if (PeerConnectionManager.getInstance().callStarted)
                        WebRtcCallUtil.stopCall();
                    long duration = 0;
                    duration = System.currentTimeMillis() - WebRtcCallUtil.webRTCCallInfo
                            .timeStartAnswer;
                    updateFinishCall(mMessage, (int) duration);
                }

                if (timer != null) {
                    timer.cancel();
                }
            } else if (v.getId() == R.id.btn_speaker) {
                if (hasVideo) {
                    isOffVideo = !isOffVideo;
                    if (isOffVideo) {
                        vBlackSmall.setVisibility(View.VISIBLE);
                        WebRtcCallUtil.offVideo();
                        btnSpeaker.setBackgroundResource(R.drawable.azstack_ic_video_off);
                    } else {
                        vBlackSmall.setVisibility(View.GONE);
                        WebRtcCallUtil.onVideo();
                        btnSpeaker.setBackgroundResource(R.drawable.azstack_ic_video_new);
                    }
                } else {
                    isSpeaker = !isSpeaker;
                    if (isSpeaker) {
                        audioManager.setSpeakerphoneOn(true);
                        btnSpeaker.setBackgroundResource(R.drawable.azstack_ic_speaker_selected);
                    } else {
                        audioManager.setSpeakerphoneOn(false);
                        btnSpeaker.setBackgroundResource(R.drawable.azstack_ic_speaker);
                    }
                }
            } else if (v.getId() == R.id.btn_mute) {
                isMute = !isMute;
                if (isMute) {
                    audioManager.setMicrophoneMute(true);
                    if (hasVideo) {
                        btnMute.setBackgroundResource(R.drawable.azstack_ic_mute_new);
                    } else {
                        btnMute.setBackgroundResource(R.drawable.azstack_mute_selected);
                    }
                } else {
                    audioManager.setMicrophoneMute(false);
                    if (hasVideo) {
                        btnMute.setBackgroundResource(R.drawable.azstack_ic_mic);
                    } else {
                        btnMute.setBackgroundResource(R.drawable.azstack_mute);
                    }
                }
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

    private void updateFinishCall(IMMessage imMessage, long duration) {
        Object[] params = new Object[2];
        params[0] = imMessage;
        params[1] = duration;
        DataHandler handler = new DataHandler(this, this);
        handler.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, params);
    }

    private void doUpdateFinishCall(IMMessage imMessage, long duration) {
        if (WebRtcCallUtil.webRTCCallInfo != null)
            WebRtcCallUtil.webRTCCallInfo.status = 1000;
        imMessage.setText(Utils.getCallTime(duration));
        Common.messageDb.updateCall(imMessage);
        if (imMessage.getIsRead() == Constant.MESSAGE_UNREAD) {
            mConversation.setTotalUnread(mConversation.getTotalUnread() + 1);
            mConversation.setState(Constant.MESSAGE_CALL_MISSED);
            mConversation.setText(getString(R.string.chatsdk_miss_call));
            Common.messageDb.updateConversation(mConversation);
        } else {
            //make read all message
            Common.messageDb.updateAllMessagesRead(mUserId);
            Common.messageDb.updateConversationRead(mUserId, Constant.CHAT_TYPE_PRIVATE);
        }
        if (AzStackClient.getInstance().getCountNotifyListener() != null) {
            //get list message
            AzStackClient.getInstance().getCountNotifyListener().onUpdateCountNotify(Common
                    .messageDb.getCountMessageUnread());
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
        doUpdateFinishCall((IMMessage) params[0], (Long) params[1]);
    }

    @Override
    public void end(Object[] params) {
    }

    private void registerListener() {
        try {
            IntentFilter headsetFilter = new IntentFilter(Notify.HEADSET.getValue());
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
            LocalBroadcastManager.getInstance(this).registerReceiver(headsetReceiver, headsetFilter);

            IntentFilter receiverFilter = new IntentFilter(Intent.ACTION_HEADSET_PLUG);
            azStackHeadsetIntentReceiver = new AzStackHeadsetIntentReceiver();
            registerReceiver(azStackHeadsetIntentReceiver, receiverFilter);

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
                    try {
                        int callId = intent.getIntExtra("callId", 0);
                        int status = intent.getIntExtra("status", 0);
                        if (AzStackClient.getInstance().getAzStackCallListener() != null) {
                            AzStackClient.getInstance().getAzStackCallListener().onChangeStatus(callId, status);
                        }
                        if (WebRtcCallUtil.webRTCCallInfo == null || WebRtcCallUtil
                                .webRTCCallInfo.callId != callId)
                            return;
                        if (status < WebRtcCallUtil.webRTCCallInfo.status)
                            return;
                        if (status == 700 || status == 603 || status == 703 || status == 701) {
                            //703: end call khi co gsm
                            //701: end call khi nhac may tu device khac
                            WebRtcCallUtil.webRTCCallInfo.status = status;
                            mSensorManager.unregisterListener(CallToActivity.this);
                            tvStatus.setText(R.string.chatsdk_call_ended);
                            if (hasVideo) {
                                tvStatusSmall.setText(tvStatus.getText());
                                if (vTop.getVisibility() == View.GONE) {
                                    vTop.setVisibility(View.VISIBLE);
                                    Animation animation1 = android.view.animation.AnimationUtils
                                            .loadAnimation(CallToActivity.this, R.anim
                                                    .azstack_slide_open_from_top);
                                    vTop.startAnimation(animation1);
                                }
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
                            //vBottom.setVisibility(View.INVISIBLE);
                            vBlack.setVisibility(View.VISIBLE);
                            vBlack.setBackgroundResource(R.color.chatsdk_ab_bg_black);
                            handler.postDelayed(new Runnable() {

                                @Override
                                public void run() {
                                    if (endcallPlayer != null && endcallPlayer.isPlaying()) {
                                        endcallPlayer.stop();
                                    }
                                    reset();
                                    Common.isWebRTCCalling = false;
                                    unRegisterListener();
                                    if (AzStackClient.getInstance().getChatBackListener() != null) {
//                                    AzStackClient.getInstance().getChatBackListener()
// .onChatBackClick(CallToActivity.this);
                                    }
                                    endCall();
                                }
                            }, 2000);
                            vibrator.cancel();
                            if (ringingPlayer != null && ringingPlayer.isPlaying())
                                ringingPlayer.stop();
                            if (endcallPlayer != null && !endcallPlayer.isPlaying())
                                endcallPlayer.start();
                            if (timer != null)
                                timer.cancel();
                            try {
                                if (status == 701) {
                                    Common.messageDb.deleteMessageByMsgId(mUserId, mMessage
                                            .getMsgId());
                                } else {
                                    long duration = 0;
                                    if (WebRtcCallUtil.webRTCCallInfo != null && WebRtcCallUtil
                                            .webRTCCallInfo.timeStartAnswer > 0) {
                                        duration = System.currentTimeMillis() - WebRtcCallUtil
                                                .webRTCCallInfo.timeStartAnswer;
                                    }
                                    if (duration == 0) {
                                        mMessage.setIsRead(Constant.MESSAGE_UNREAD);
                                        mMessage.setState(Constant.MESSAGE_CALL_MISSED);
                                    } else {
                                        mMessage.setIsRead(Constant.MESSAGE_READ);
                                    }
                                    updateFinishCall(mMessage, duration);
                                }
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        } else if (status == 200) {
                            boolean isTimer = intent.getBooleanExtra("isTimer", false);
                            WebRtcCallUtil.webRTCCallInfo.status = 200;
                            if (isTimer) {
                                // Connected
                                vibrator.vibrate(500);
                                timer = new Timer();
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

                                if (hasVideo) {
                                    imAvatarSmall.setVisibility(View.VISIBLE);
                                    tvNameSmall.setVisibility(View.VISIBLE);
                                    tvStatusSmall.setVisibility(View.VISIBLE);
                                    imAvatar.setVisibility(View.GONE);
                                    tvName.setVisibility(View.GONE);
                                    tvStatus.setVisibility(View.GONE);
                                }
                            }
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            };
            LocalBroadcastManager.getInstance(this).registerReceiver
                    (callWebRTCStatusChangeReceiver, new IntentFilter(Notify.CHANGE_CALL_STATUS
                            .getValue()));
            IntentFilter filter = new IntentFilter(Intent.ACTION_SCREEN_OFF);
            screenOffReceiver = new BroadcastReceiver() {
                @Override
                public void onReceive(Context context, Intent intent) {
                    if (ringingPlayer != null && ringingPlayer.isPlaying()) {
                        ringingPlayer.stop();
                    }
                }
            };
            registerReceiver(screenOffReceiver, filter);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void unRegisterListener() {
        try {
            LocalBroadcastManager.getInstance(this).unregisterReceiver(connectedReceiver);
            LocalBroadcastManager.getInstance(this).unregisterReceiver(diconnectedReceiver);
            LocalBroadcastManager.getInstance(this).unregisterReceiver
                    (callWebRTCStatusChangeReceiver);
            LocalBroadcastManager.getInstance(this).unregisterReceiver(headsetReceiver);
            unregisterReceiver(azStackHeadsetIntentReceiver);
            unregisterReceiver(screenOffReceiver);
        } catch (Exception ex) {
            ex.printStackTrace();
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
                        (CallToActivity.this, R.anim.azstack_slide_close_from_top);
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
                vTop.startAnimation(animation1);
                Animation animation2 = android.view.animation.AnimationUtils.loadAnimation
                        (CallToActivity.this, R.anim.azstack_slide_close_from_bottom);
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
        intent.putExtra(Constant.AREA_NAME, 1);
        intent.putExtra(Constant.NAME_CALL, name);
        this.sendBroadcast(intent);
    }

    @Override
    protected void onDestroy() {
        if (WebRtcCallUtil.webRTCCallInfo != null) {
            SendPacketBusiness.webRTCCallStatusChange(WebRtcCallUtil.webRTCCallInfo.userId, WebRtcCallUtil.webRTCCallInfo.callId, 700);
            endCall();
        }
        super.onDestroy();
    }

    @Override
    public void onPause() {
        super.onPause();
        if (WebRtcCallUtil.webRTCCallInfo != null) {
            Intent intent = new Intent(this, CallNotificationService.class);
            intent.putExtra(Constant.AREA_NAME, 1);
            intent.putExtra(Constant.NAME_CALL, name);
            startService(intent);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        stopService();
    }
}
