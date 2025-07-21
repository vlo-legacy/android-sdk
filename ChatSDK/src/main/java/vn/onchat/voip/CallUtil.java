package vn.onchat.voip;

import android.content.Context;
import android.media.AudioManager;

import com.chatsdk.common.Common;

import java.util.Random;

public class CallUtil {

    private static Random random = new Random();
    private static int originalAudioMode;

    static {
        System.loadLibrary("onchatvoip");
    }

    private static boolean callStarted = false;
    private static Object lock = new Object();
    private static CallUtil callUtil = new CallUtil();

    public static boolean isInCall = false;
    public static CallInfo currentCall;
    public static String selectedCodec = "";

    //luu cac gia tri cua lai trong truong hop thay doi mang
    public static String mRelayIp, mUsername, mPrivateIp, mPeerUsername, mCodec, mSrtpTxKey, mSrtpRxKey;
    public static int mRelayPort, mUserAgentType, mLogLevel, mUseSrtp, mEchoCancellationTailMs, mVolume;

    private static int startCallSeqTmp = (int) (System.currentTimeMillis() / 1000);

    public static void startCall1(final String relayIp, final int relayPort,
                                  final String username, final String privateIp, final String peerUsername,
                                  final int userAgentType, final int logLevel, final String codec, final String srtpTxKey, final String srtpRxKey, final int useSrtp, final int echoCancellationTailMs, final int volume) {
        synchronized (lock) {
            if (callStarted) {
                callUtil.stopCall();
                try {
                    Thread.sleep(150);
                } catch (InterruptedException e) {
                }
            }

            final int localPort = 40000 + random.nextInt(10000);

            startCallSeqTmp++;

            AudioManager audioManager = (AudioManager) Common.context.getSystemService(Context.AUDIO_SERVICE);
            originalAudioMode = audioManager.getMode();
            audioManager.setMode(AudioManager.MODE_IN_COMMUNICATION);
            callUtil.startCall(relayIp, relayPort, username, privateIp, peerUsername, userAgentType, logLevel, codec, localPort, srtpTxKey, srtpRxKey, useSrtp, echoCancellationTailMs, volume, startCallSeqTmp);
            callStarted = true;

            mRelayIp = relayIp;
            mRelayPort = relayPort;
            mUsername = username;
            mPrivateIp = privateIp;
            mPeerUsername = peerUsername;
            mCodec = codec;
            mSrtpTxKey = srtpTxKey;
            mSrtpRxKey = srtpRxKey;
            mUseSrtp = useSrtp;
            mEchoCancellationTailMs = echoCancellationTailMs;
            mVolume = volume;
            mLogLevel = logLevel;
            mUserAgentType = userAgentType;
        }
    }

    public static void stopCall1() {
        synchronized (lock) {
            if (callStarted) {
                callUtil.stopCall();
                callStarted = false;
                AudioManager audioManager = (AudioManager) Common.context.getSystemService(Context.AUDIO_SERVICE);
                audioManager.setMode(originalAudioMode);
            }
        }
    }

    // Tang am luong LOA: output = input * (adj_level+128) / 128 ==>
    // adj_level=128 tuc la tang am luong them 100%
    public static void adjustVolume(int adjLevel) {
        synchronized (lock) {
            callUtil.adjustRxLevel(1, adjLevel);
        }
    }

    public static void adjustBgMusicVolumne1(int adjLevel) {
        synchronized (lock) {
            callUtil.adjustBgMusicVolumne(adjLevel);
        }
    }

    public static void addBgMusic1(String fileName, int adjLevel) {
        synchronized (lock) {
            callUtil.addBgMusic(fileName, adjLevel);
        }
    }

    public static void removeBgMusic1() {
        synchronized (lock) {
            callUtil.removeBgMusic();
        }
    }

    public static void hasRingbackTone1(String mediaServerIp,
                                        int mediaServerPort) {
        synchronized (lock) {
            callUtil.hasRingbackTone(mediaServerIp, mediaServerPort);
        }
    }

    public static void setCalleeAnswered1() {
        synchronized (lock) {
            callUtil.setCalleeAnswered();
        }
    }

    public static int p2p() {
        return callUtil.isPeerToPeer();
    }

    public native String startCall(String relayIp, int relayPort, String username, String privateIp, String peerUsername, int userAgentType, int logLevel, String codec, int localPort, String srtpTxKey, String srtpRxKey, int useSrtp, int echoCancellationTailMs, int adjustRxLevel, int startCallSeq);

    public native String stopCall();

    public native int hasRingbackTone(String mediaServerIp, int mediaServerPort);

    public native int setCalleeAnswered();

    // slot=1: gui di (tang am luong mic)
    // Tang am luong: output = input * (adj_level+128) / 128 ==> adj_level=128
    // tuc la tang am luong them 100%
    public native int adjustTxLevel(int slot, int adjLevel);

    // Tang am luong: output = input * (adj_level+128) / 128 ==> adj_level=128
    // tuc la tang am luong them 100%
    // slot=1: nhan ve (tang am luong loa)
    public native int adjustRxLevel(int slot, int adjLevel);

    // output = input * (adj_level+128) / 128 ==> adjLevel=-128 tuc la giam am
    // luong ve 0
    public native int addBgMusic(String fileName, int adjLevel);

    // tat nhac nen cuoc goi
    public native int removeBgMusic();

    // dieu chinh am luong nhac nen cuoc goi
    public native int adjustBgMusicVolumne(int adjLevel);

    // cuoc goi co phai la P2P ko?
    public native int isPeerToPeer();

}
