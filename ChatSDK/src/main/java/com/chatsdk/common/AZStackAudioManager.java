package com.chatsdk.common;

import android.content.Context;
import android.media.AudioManager;

/**
 * Created by luannb
 */
public class AZStackAudioManager {

    private boolean initialized = false;
    private AudioManager audioManager;
    private int savedAudioMode = AudioManager.MODE_INVALID;
    private boolean savedIsSpeakerPhoneOn = false;
    private boolean savedIsMicrophoneMute = false;
    private static AZStackAudioManager azAudioManager;

    public static AZStackAudioManager getInstance(Context context) {
        if (azAudioManager == null) {
            azAudioManager = new AZStackAudioManager(context);
        }
        return azAudioManager;
    }

    private AZStackAudioManager(Context context) {
        audioManager = ((AudioManager) context.getSystemService(Context.AUDIO_SERVICE));
    }

    public void init() {
        if (initialized) {
            return;
        }

        // Store current audio state so we can restore it when close() is called.
        savedAudioMode = audioManager.getMode();
        savedIsSpeakerPhoneOn = audioManager.isSpeakerphoneOn();
        savedIsMicrophoneMute = audioManager.isMicrophoneMute();
        // Request audio focus before making any device switch.
        audioManager.requestAudioFocus(null, AudioManager.STREAM_VOICE_CALL, AudioManager.AUDIOFOCUS_GAIN);

        audioManager.setMode(AudioManager.MODE_IN_COMMUNICATION);

        setMicrophoneMute(false);

        initialized = true;
    }

    public void close() {
        if (!initialized) {
            return;
        }

        // Restore previously stored audio states.
        setSpeakerphoneOn(savedIsSpeakerPhoneOn);
        setMicrophoneMute(savedIsMicrophoneMute);
        audioManager.setMode(savedAudioMode);
        audioManager.abandonAudioFocus(null);

        initialized = false;
    }

    /**
     * Sets the microphone mute state.
     */
    public void setMicrophoneMute(boolean on) {
        boolean wasMuted = audioManager.isMicrophoneMute();
        if (wasMuted == on) {
            return;
        }
        audioManager.setMicrophoneMute(on);
    }

    /**
     * Sets the speaker phone mode.
     */
    public void setSpeakerphoneOn(boolean on) {
        boolean wasOn = audioManager.isSpeakerphoneOn();
        if (wasOn == on) {
            return;
        }
        audioManager.setSpeakerphoneOn(on);
    }

    public AudioManager getAudioManager() {
        return audioManager;
    }
}
