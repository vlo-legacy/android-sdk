package com.chatsdk.common;

import java.io.IOException;
import java.util.Timer;
import java.util.TimerTask;

import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.MediaPlayer.OnCompletionListener;
import android.os.Handler;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.chatsdk.R;
import com.chatsdk.database.model.IMMessage;

public class AudioUtils {
    public static IMMessage messageT;
    public static TextView textviewT;
    public static ImageView imPlayT;
    public static ProgressBar pbAudioT;
    public static Timer timerT;
    public static float percentAudio;

    public static void initHandler() {
        if (handler == null)
            handler = new Handler();
    }

    public static void playAudio(final IMMessage message, final TextView tvTime, final ImageView imPlay,
                                 final ProgressBar pbAudio, final Timer timer) {
        messageT = message;
        textviewT = tvTime;
        imPlayT = imPlay;
        pbAudioT = pbAudio;

        if (Common.mPlayer != null) {
            Common.mPlayer.stop();
            Common.mPlayer.release();
            Common.mPlayer = null;
        }
        if (timerT != null) {
            timerT.cancel();
        }
        messageT.setPlayed(false);
        textviewT.setText(message.getText());
        pbAudioT.setProgress(0);
        percentAudio = 0.0f;
        imPlayT.setImageResource(R.drawable.chatsdk_ic_stop);
        // Display playing time
        final long startTime = System.currentTimeMillis();
        final Handler handler = new Handler();
        TimerTask timerTask = new TimerTask() {

            @Override
            public void run() {
                handler.post(new Runnable() {

                    @Override
                    public void run() {
                        float fPlayDuration = System.currentTimeMillis() - startTime;
                        int playDuration = (int) fPlayDuration;
                        int duration = (int) ((messageT.getDuration() * 1000) - playDuration);
                        if (duration < 0) {
                            duration = 0;
                        }
                        percentAudio = (float) (fPlayDuration / 1000) / (float) messageT.getDuration();
                        int n = duration / 1000;
                        if (duration % 1000 == 0) {
                            duration = n * 1000;
                        } else {
                            duration = n * 1000;
                        }


                        int progress = (int) (percentAudio * 100);
                        if (progress < 100) {
                            pbAudioT.setProgress(progress);
                            textviewT.setText(Utils.getCallTime(duration));
                        } else {
                            pbAudioT.setProgress(0);
                            textviewT.setText(message.getText());
                            imPlayT.setImageResource(R.drawable.chatsdk_ic_play_black2);
                        }
                    }
                });
            }
        };

        Common.mPlayer = new MediaPlayer();
        Common.mPlayer.setOnCompletionListener(new OnCompletionListener() {

            @Override
            public void onCompletion(MediaPlayer mp) {
                imPlayT.setImageResource(R.drawable.chatsdk_ic_play_black);
                Common.mPlayer.stop();
                Common.mPlayer.release();
                Common.mPlayer = null;
                if (timerT != null) {
                    timerT.cancel();
                }
                messageT.setPlayed(false);
                textviewT.setText(message.getText());
                percentAudio = 0.0f;
                pbAudioT.setProgress(0);
            }
        });
        try {
            Common.mPlayer.setDataSource(message.getPath());
            Common.mPlayer.prepare();
        } catch (IOException e) {
            e.printStackTrace();
        }
        Common.mPlayer.start();
        timer.schedule(timerTask, 0, 20);
        messageT.setPlayed(true);
        timerT = timer;
    }

    private static Handler handler;
    private static Timer timer;
    private static Timer checkPlayingTimer;
    public static TextView tvTimeT;
    public static IMMessage imMessageT;
    public static boolean isLoadedAudio;

    private static void releaseResource() {
        if (timer != null) {
            timer.cancel();
        }

        if (checkPlayingTimer != null) {
            checkPlayingTimer.cancel();
        }

        if (Common.mPlayer != null) {
            Common.mPlayer.release();
            Common.mPlayer = null;
        }
    }

    public static void releaseAll() {
        Thread thread = new Thread(new Runnable() {

            @Override
            public void run() {
                releaseResource();
            }
        });
        thread.start();

    }

    public static void stopAudioIncome() {
        if (imMessageT == null)
            return;
        stopAudio(imMessageT, tvTimeT, imPlayT, pbAudioT, timer);
        releaseAll();
    }

    public static void playAudioTo(final IMMessage message, final TextView tvTime, final ImageView imPlay,
                                   final ProgressBar pbAudio, final Timer timer) {
        if (handler == null)
            return;

        tvTimeT = tvTime;
        imPlayT = imPlay;
        pbAudioT = pbAudio;
        imMessageT = message;

        // Display playing time
        if (timerT != null) {
            timerT.cancel();
        }
        if (checkPlayingTimer != null) {
            checkPlayingTimer.cancel();
        }
        if (Common.mPlayer != null) {
            Common.mPlayer.release();
            Common.mPlayer = null;
        }
        imMessageT.setPlayed(true);
        percentAudio = 0.0f;
        isLoadedAudio = false;
        handler.post(new Runnable() {

            @Override
            public void run() {
                pbAudioT.setProgress(0);
                tvTimeT.setText(message.getText());
                imPlayT.setImageResource(R.drawable.chatsdk_ic_loading);
            }
        });

        Common.mPlayer = new MediaPlayer();
        Common.mPlayer.setAudioStreamType(AudioManager.STREAM_MUSIC);
        Common.mPlayer.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {

            @Override
            public void onPrepared(MediaPlayer mp) {
                isLoadedAudio = true;
                Common.mPlayer.start();
                imMessageT.setPlayed(true);
                imPlayT.setImageResource(R.drawable.chatsdk_ic_stop_black);
                final long startTime = System.currentTimeMillis();
                TimerTask timerTask = new TimerTask() {

                    @Override
                    public void run() {
                        handler.post(new Runnable() {

                            @Override
                            public void run() {
                                float fPlayDuration = System.currentTimeMillis() - startTime;
                                int playDuration = (int) fPlayDuration;
                                int duration = (int) ((imMessageT.getDuration() * 1000) - playDuration);
                                percentAudio = (float) (fPlayDuration / 1000) / (float) imMessageT.getDuration();
                                if (duration < 0) {
                                    duration = 0;
                                }

                                int n = duration / 1000;
                                if (duration % 1000 == 0) {
                                    duration = n * 1000;
                                } else {
                                    duration = (n + 1) * 1000;
                                }

                                tvTimeT.setText(Utils.getCallTime(duration));
                                int progress = (int) (percentAudio * 100);
                                if (progress < 100) {
                                    pbAudioT.setProgress(progress);
                                    tvTimeT.setText(Utils.getCallTime(duration));
                                } else {
                                    pbAudioT.setProgress(0);
                                    tvTimeT.setText(message.getText());
                                    imPlayT.setImageResource(R.drawable.chatsdk_ic_play_black2);
                                }
                            }
                        });
                    }
                };
                timer.schedule(timerTask, 0, 20);
                if (checkPlayingTimer != null) {
                    checkPlayingTimer.cancel();
                }
            }
        });
        Common.mPlayer.setOnCompletionListener(new OnCompletionListener() {

            @Override
            public void onCompletion(MediaPlayer mp) {
                imPlayT.setImageResource(R.drawable.chatsdk_ic_play_black2);
                if (timer != null) {
                    timer.cancel();
                }
                if (checkPlayingTimer != null) {
                    checkPlayingTimer.cancel();
                }
                Common.mPlayer.release();
                Common.mPlayer = null;
                imMessageT.setPlayed(false);
                isLoadedAudio = false;
                percentAudio = 0.0f;
                pbAudioT.setProgress(0);
                tvTimeT.setText(imMessageT.getText());
            }
        });
        Common.mPlayer.setOnErrorListener(new MediaPlayer.OnErrorListener() {

            @Override
            public boolean onError(MediaPlayer mp, int what, int extra) {
                handler.post(new Runnable() {

                    @Override
                    public void run() {
                        imPlayT.setImageResource(R.drawable.chatsdk_ic_play_black2);
                        if (timer != null) {
                            timer.cancel();
                        }
                        if (checkPlayingTimer != null) {
                            checkPlayingTimer.cancel();
                        }
                        imMessageT.setPlayed(false);
                        isLoadedAudio = false;
                        pbAudioT.setProgress(0);
                        tvTimeT.setText(message.getText());
                    }
                });
                return false;
            }
        });

        try {
            Common.mPlayer.setDataSource(message.getPath());
            Common.mPlayer.prepareAsync();
        } catch (Exception e) {
            e.printStackTrace();
            handler.post(new Runnable() {

                @Override
                public void run() {
                    imPlayT.setImageResource(R.drawable.chatsdk_ic_play_black2);
                    if (timer != null) {
                        timer.cancel();
                    }
                    if (checkPlayingTimer != null) {
                        checkPlayingTimer.cancel();
                    }
                    imMessageT.setPlayed(false);
                    isLoadedAudio = false;
                    pbAudioT.setProgress(0);
                    tvTimeT.setText(message.getText());
                }
            });
        }
        timerT = timer;
    }

    /**
     * Stop audio player
     */
    public static void stopAudio(IMMessage message, TextView tvTime, ImageView imPlay, ProgressBar pbAudio, Timer timer) {
        try {
            if (Common.mPlayer != null) {
                Common.mPlayer.stop();
                Common.mPlayer.release();
                Common.mPlayer = null;
            }
        } catch (Exception ex) {
        }

        if (timer != null) {
            timer.cancel();
        }
        message.setPlayed(false);
        if (message.getToUserId() != Common.userId) {
            imPlay.setImageResource(R.drawable.chatsdk_ic_play_black);
        } else {
            imPlay.setImageResource(R.drawable.chatsdk_ic_play_black2);
        }
        tvTime.setText(message.getText());
        pbAudio.setProgress(0);
    }

    public static void stopAllAudio() {
        if (messageT == null)
            return;
        try {
            if (Common.mPlayer != null) {
                Common.mPlayer.stop();
                Common.mPlayer.release();
                Common.mPlayer = null;
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        if (timerT != null) {
            timerT.cancel();
        }
        messageT.setPlayed(false);
        if (imPlayT != null) {
            imPlayT.setImageResource(R.drawable.chatsdk_ic_play_black);
            textviewT.setText(messageT.getText());
            pbAudioT.setProgress(0);
        }
    }
}
