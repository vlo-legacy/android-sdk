package com.chatsdk.webrtc.libcall;

import android.content.Context;
import android.media.AudioManager;
import android.util.Log;

import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.PrefUtils;
import com.chatsdk.common.Utils;
import com.chatsdk.webrtc.libcall.observer.PCObserver;
import com.chatsdk.webrtc.libcall.observer.SDPObserver;

import org.json.JSONArray;
import org.json.JSONObject;
import org.webrtc.AudioSource;
import org.webrtc.AudioTrack;
import org.webrtc.Camera1Enumerator;
import org.webrtc.Camera2Enumerator;
import org.webrtc.CameraEnumerator;
import org.webrtc.CameraVideoCapturer;
import org.webrtc.EglBase;
import org.webrtc.Logging;
import org.webrtc.MediaConstraints;
import org.webrtc.MediaStream;
import org.webrtc.PeerConnection;
import org.webrtc.PeerConnectionFactory;
import org.webrtc.StatsObserver;
import org.webrtc.StatsReport;
import org.webrtc.SurfaceViewRenderer;
import org.webrtc.VideoCapturer;
import org.webrtc.VideoRenderer;
import org.webrtc.VideoSource;
import org.webrtc.VideoTrack;

import java.util.LinkedList;

/**
 * Created by daungochuy on 2/23/16.
 */
public class WebRtcCallUtil {
    public static WebRTCCallInfo webRTCCallInfo;
    public static boolean isCalling = false;
    public static final String AUDIO_TRACK_ID = "ARDAMSa0";
    public static final String VIDEO_TRACK_ID = "ARDAMSv0";
    private static final String TAG = "PCRTCClient";
    private static final String AUDIO_CODEC_OPUS = "opus";
    private static final String AUDIO_CODEC_ISAC = "ISAC";
    private static final String VIDEO_CODEC_PARAM_START_BITRATE = "x-google-start-bitrate";
    private static final String AUDIO_CODEC_PARAM_BITRATE = "maxaveragebitrate";
    private static final String AUDIO_ECHO_CANCELLATION_CONSTRAINT = "googEchoCancellation";
    private static final String AUDIO_AUTO_GAIN_CONTROL_CONSTRAINT = "googAutoGainControl";
    private static final String AUDIO_HIGH_PASS_FILTER_CONSTRAINT = "googHighpassFilter";
    private static final String AUDIO_NOISE_SUPPRESSION_CONSTRAINT = "googNoiseSuppression";
    private static final String DTLS_SRTP_KEY_AGREEMENT_CONSTRAINT = "DtlsSrtpKeyAgreement";
    private static final String MAX_VIDEO_WIDTH_CONSTRAINT = "maxWidth";
    private static final String MIN_VIDEO_WIDTH_CONSTRAINT = "minWidth";
    private static final String MAX_VIDEO_HEIGHT_CONSTRAINT = "maxHeight";
    private static final String MIN_VIDEO_HEIGHT_CONSTRAINT = "minHeight";
    private static AudioSource audioSource;
    private static int audioOriginalMode;
    private static Context context1;
    private static VideoSource videoSource;
    private static VideoCapturer videoCapturer;//to switch camera
    private static VideoTrack videoTrack;
    private static VideoRenderer oldRenderer;

    public static void startCall(Context context, WebRtcCallListener listener, boolean isCaller, EglBase.Context localContext, EglBase.Context remoteContext, boolean isCallIn) {
        startCall(context, listener, isCaller, false, null, localContext, remoteContext, isCallIn);
    }

    public static void startCall(Context context, WebRtcCallListener listener, boolean isCaller, boolean hasVideo, SurfaceViewRenderer surfaceViewRenderer, EglBase.Context localContext, EglBase.Context remoteContext, boolean isCallIn) {
        if (PeerConnectionManager.getInstance().callStarted) {
            return;
        }

        AudioManager am = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
        audioOriginalMode = am.getMode();
        am.setMode(AudioManager.MODE_IN_COMMUNICATION);
        context1 = context;

        PeerConnectionManager.getInstance().callStarted = true;
        PeerConnectionManager.getInstance().setHasVideo(hasVideo);

        //khoi tao WebRTC
        boolean initOk = PeerConnectionFactory.initializeAndroidGlobals(
                context,//context
                true,//initializeAudio
                true,//initializeVideo
                false//videoHwAcceleration
        );
        if (!initOk) {
            Log.e("demo", "initializeAndroidGlobals NOT OK");
            return;
        }

        Log.e("demo", "initializeAndroidGlobals OK");
        PeerConnectionFactory peerConnectionFactory = new PeerConnectionFactory(null);
        PeerConnectionManager.getInstance().peerConnectionFactory = peerConnectionFactory;
        PeerConnectionManager.getInstance().peerConnectionFactory.setVideoHwAccelerationOptions(localContext, remoteContext);

        //audio
        audioSource = peerConnectionFactory.createAudioSource(audioCons());
        AudioTrack localAudioTrack = peerConnectionFactory.createAudioTrack(AUDIO_TRACK_ID, audioSource);

        //tao media stream
        MediaStream mediaStream = peerConnectionFactory.createLocalMediaStream("ARDAMS" + "_" + Common.userId);
        mediaStream.addTrack(localAudioTrack);

        //video
        if (hasVideo) {
            videoCapturer = createVideoCapturer();
            videoSource = peerConnectionFactory.createVideoSource(videoCapturer);
            videoCapturer.startCapture(1280, 720, 30);
            videoTrack = peerConnectionFactory.createVideoTrack(VIDEO_TRACK_ID, videoSource);
            videoTrack.setEnabled(true);

            VideoRenderer videoRenderer = new VideoRenderer(surfaceViewRenderer);
            videoTrack.addRenderer(videoRenderer);
            oldRenderer = videoRenderer;
            mediaStream.addTrack(videoTrack);
        }

        //tao PC ----------------------------------------------------------------- -->
        LinkedList<PeerConnection.IceServer> iceServers = createIceServers();
        PCObserver pcObserver = new PCObserver(listener);

        // Create peer connection constraints.
        MediaConstraints pcConstraints = new MediaConstraints();
        // Enable DTLS for normal calls and disable for loopback calls.
        pcConstraints.optional.add(new MediaConstraints.KeyValuePair(DTLS_SRTP_KEY_AGREEMENT_CONSTRAINT, "true"));//false = loopback

        PeerConnection.RTCConfiguration rtcConfiguration = new PeerConnection.RTCConfiguration(iceServers);
        PeerConnection peerConnection = peerConnectionFactory.createPeerConnection(rtcConfiguration, pcConstraints, pcObserver);

        PeerConnectionManager.getInstance().peerConnection = peerConnection;
        //tao PC ----------------------------------------------------------------- <--

        //add stream to PC
        peerConnection.addStream(mediaStream);
        // set remote description call-in
        if (isCallIn) {
            PeerConnectionManager.getInstance().setRemoteDescription(WebRtcCallUtil.webRTCCallInfo.sdp, listener);
            for (JSONObject obData : WebRtcCallUtil.webRTCCallInfo.candidateQueues) {
                PeerConnectionManager.getInstance().addIceCandidate(obData);
            }
            WebRtcCallUtil.webRTCCallInfo.candidateQueues.clear();
        }

        //4. Create offer/answer
        if (isCaller) {
            // Create SDP constraints.
            MediaConstraints sdpMediaConstraints = new MediaConstraints();
            sdpMediaConstraints.mandatory.add(new MediaConstraints.KeyValuePair("OfferToReceiveAudio", "true"));
            if (hasVideo)
                sdpMediaConstraints.mandatory.add(new MediaConstraints.KeyValuePair("OfferToReceiveVideo", "true"));
            else
                sdpMediaConstraints.mandatory.add(new MediaConstraints.KeyValuePair("OfferToReceiveVideo", "false"));
            //create thanh cong thi ham: onCreateSuccess trong SDPObserver se duoc goi
            if (!isCallIn)
//                peerConnection.createAnswer(new SDPObserver(false, listener), sdpMediaConstraints);
//            else
                peerConnection.createOffer(new SDPObserver(true, listener), sdpMediaConstraints);
        }
    }

    public static void changeRender(SurfaceViewRenderer renderer) {
        if (videoTrack != null && oldRenderer != null) {
            videoTrack.removeRenderer(oldRenderer);
            VideoRenderer videoRenderer = new VideoRenderer(renderer);
            videoTrack.addRenderer(videoRenderer);
        }
    }

    public static void switchCamera(CameraVideoCapturer.CameraSwitchHandler handler) {
        if (videoCapturer != null)
            ((CameraVideoCapturer) videoCapturer).switchCamera(handler);
    }

    public static void onVideo() {
        Thread thread = new Thread(new Runnable() {
            @Override
            public void run() {
                if (videoTrack != null)
                    videoTrack.setEnabled(true);
            }
        });
        thread.start();
    }

    public static void offVideo() {
        Thread thread = new Thread(new Runnable() {
            @Override
            public void run() {
                if (videoTrack != null)
                    videoTrack.setEnabled(false);
            }
        });
        thread.start();
    }

    private static LinkedList<PeerConnection.IceServer> createIceServers() {
        LinkedList<PeerConnection.IceServer> list = new LinkedList<PeerConnection.IceServer>();
        try {
            JSONArray arrayIceServer = new JSONArray(PrefUtils.getString(Constant.PREF_ICE_SERVER, null));
            for (int i = 0; i < arrayIceServer.length(); i++) {
                JSONObject ob = arrayIceServer.getJSONObject(i);
                String url = ob.optString("url", "");
                String username = ob.optString("username", "");
                String password = ob.optString("password", "");
                Utils.log("url=" + url + "--username=" + username + "--password" + password);
                PeerConnection.IceServer iceServer = new PeerConnection.IceServer(url, username, password);
                list.add(iceServer);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

//        LinkedList<PeerConnection.IceServer> list = new LinkedList<PeerConnection.IceServer>();
//        PeerConnection.IceServer iceServer1 = new PeerConnection.IceServer("stun:nat2.chatsdk.com:3478", "", "");
//        PeerConnection.IceServer iceServer2 = new PeerConnection.IceServer("turn:nat2.chatsdk.com:3478?transport=udp", "huydn", "123456");
//        PeerConnection.IceServer iceServer3 = new PeerConnection.IceServer("turn:nat2.chatsdk.com:3478?transport=tcp", "huydn", "123456");
//        list.add(iceServer1);
//        list.add(iceServer2);
//        list.add(iceServer3);
        return list;
    }

    private static MediaConstraints getVideoConstraints(int minWidth, int minHeight, int maxWidth, int maxHeight) {
        MediaConstraints videoConstraints = new MediaConstraints();
        videoConstraints.mandatory.add(new MediaConstraints.KeyValuePair(MIN_VIDEO_WIDTH_CONSTRAINT, Integer.toString(minWidth)));
        videoConstraints.mandatory.add(new MediaConstraints.KeyValuePair(MAX_VIDEO_WIDTH_CONSTRAINT, Integer.toString(maxWidth)));
        videoConstraints.mandatory.add(new MediaConstraints.KeyValuePair(MIN_VIDEO_HEIGHT_CONSTRAINT, Integer.toString(minHeight)));
        videoConstraints.mandatory.add(new MediaConstraints.KeyValuePair(MAX_VIDEO_HEIGHT_CONSTRAINT, Integer.toString(maxHeight)));
        return videoConstraints;
    }

    private static MediaConstraints audioCons() {
        MediaConstraints audioConstraints = new MediaConstraints();
        audioConstraints.mandatory.add(new MediaConstraints.KeyValuePair("echoCancellation", "true"));//check lai can ko?

        audioConstraints.mandatory.add(new MediaConstraints.KeyValuePair(AUDIO_ECHO_CANCELLATION_CONSTRAINT, "true"));
//        audioConstraints.mandatory.add(new MediaConstraints.KeyValuePair("googEchoCancellation2", "true"));

        audioConstraints.mandatory.add(new MediaConstraints.KeyValuePair(AUDIO_NOISE_SUPPRESSION_CONSTRAINT, "true"));
//        audioConstraints.mandatory.add(new MediaConstraints.KeyValuePair("googNoiseSuppression2", "true"));


        audioConstraints.mandatory.add(new MediaConstraints.KeyValuePair(AUDIO_AUTO_GAIN_CONTROL_CONSTRAINT, "true"));
        audioConstraints.mandatory.add(new MediaConstraints.KeyValuePair(AUDIO_HIGH_PASS_FILTER_CONSTRAINT, "true"));

        return audioConstraints;
    }

    public static void getStats() {
        if (PeerConnectionManager.getInstance().peerConnection == null) {
            return;
        }
        boolean success = PeerConnectionManager.getInstance().peerConnection.getStats(new StatsObserver() {
            @Override
            public void onComplete(final StatsReport[] reports) {
                //bao cao...
            }
        }, null);
    }

    public static void stopCall() {
        if (!PeerConnectionManager.getInstance().callStarted) {
            return;
        }

        if (PeerConnectionManager.getInstance().peerConnection != null) {
            PeerConnectionManager.getInstance().peerConnection.dispose();
            PeerConnectionManager.getInstance().peerConnection = null;
        }
        Utils.log("clear audioSource");
        if (audioSource != null) {
            audioSource.dispose();
            audioSource = null;
        }

        if (videoCapturer != null) {
            try {
                videoCapturer.stopCapture();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            videoCapturer.dispose();
            videoCapturer = null;
        }

        Utils.log("clear videoSource");
        if (videoSource != null) {
            videoSource.dispose();
            videoSource = null;
        }
        //Closing peer connection factory.
        if (PeerConnectionManager.getInstance().peerConnectionFactory != null) {
            PeerConnectionManager.getInstance().peerConnectionFactory.dispose();
            PeerConnectionManager.getInstance().peerConnectionFactory = null;
        }
        //Closing peer connection done.
//                PeerConnectionFactory.stopInternalTracingCapture();
//                PeerConnectionFactory.shutdownInternalTracer();

        PeerConnectionManager.getInstance().callStarted = false;
        PeerConnectionManager.getInstance().setSdpSent(false);
        PeerConnectionManager.getInstance().setLocalDescription(null);
        AudioManager am = (AudioManager) context1.getSystemService(Context.AUDIO_SERVICE);
        if (am != null) {
            am.setMode(audioOriginalMode);
        }
    }

    private static boolean useCamera2() {
        return Camera2Enumerator.isSupported(context1);
    }

    private static VideoCapturer createVideoCapturer() {
        VideoCapturer videoCapturer = null;
        if (useCamera2()) {
            videoCapturer = createCameraCapturer(new Camera2Enumerator(context1));
        } else {
            videoCapturer = createCameraCapturer(new Camera1Enumerator(true));
        }
        return videoCapturer;
    }

    private static VideoCapturer createCameraCapturer(CameraEnumerator enumerator) {
        final String[] deviceNames = enumerator.getDeviceNames();

        // First, try to find front facing camera
        Logging.d(TAG, "Looking for front facing cameras.");
        for (String deviceName : deviceNames) {
            if (enumerator.isFrontFacing(deviceName)) {
                Logging.e(TAG, "Creating front facing camera capturer. " + deviceName);
                VideoCapturer videoCapturer = enumerator.createCapturer(deviceName, null);

                if (videoCapturer != null) {
                    return videoCapturer;
                }
            }
        }

        // Front facing camera not found, try something else
        Logging.d(TAG, "Looking for other cameras.");
        for (String deviceName : deviceNames) {
            if (!enumerator.isFrontFacing(deviceName)) {
                Logging.d(TAG, "Creating other camera capturer.");
                VideoCapturer videoCapturer = enumerator.createCapturer(deviceName, null);

                if (videoCapturer != null) {
                    return videoCapturer;
                }
            }
        }

        return null;
    }
}
