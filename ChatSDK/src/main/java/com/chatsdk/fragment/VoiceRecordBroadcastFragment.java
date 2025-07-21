package com.chatsdk.fragment;

import android.app.Activity;
import android.media.MediaPlayer;
import android.media.MediaPlayer.OnCompletionListener;
import android.media.MediaRecorder;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.chatsdk.R;
import com.chatsdk.business.AsyncTaskProgressManager;
import com.chatsdk.business.FileMessageManager;
import com.chatsdk.business.GroupManager;
import com.chatsdk.business.UploadFileToServer;
import com.chatsdk.common.AudioUtils;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.DateTimeUtils;
import com.chatsdk.common.Utils;
import com.chatsdk.database.model.Attachment;
import com.chatsdk.database.model.AzContact;
import com.chatsdk.database.model.Group;
import com.chatsdk.database.model.IMMessage;
import com.chatsdk.fragment.VoiceRecordFragment.VoiceRecordListener;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.packet.ServiceType;
import com.chatsdk.view.dialog.AzDialog;
import com.chatsdk.view.dialog.AzDialog.BtnDialogListener;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

public class VoiceRecordBroadcastFragment extends Fragment {
    private VoiceRecordListener voiceRecordListener;

    private ImageView btnControl;
    private ImageView btnPlay;
    private ImageButton btnDone, btnCancel;
    private TextView tvTime;

    int controlState = 0;// 0:normal, 1:recording, 2:stop recording, 3:playing
    private MediaRecorder mediaRecorder;
    private int userId;
    private static IMMessage mMessage;
    private static Attachment attachment;
    private int attachmentId;
    private String filePath, fileName;
    private File file;
    private int duration;
    private int playDuration;
    private Timer timer;
    private TimerTask timerTask;
    private TimerTask playTask;
    private Handler handler = new Handler();
    private List<AzContact> users = new ArrayList<AzContact>();

    public VoiceRecordBroadcastFragment(int userId, VoiceRecordListener listener) {
        super();
        this.userId = userId;
        this.voiceRecordListener = listener;
        users = Common.userDb.getAllUserByBroadcastId(userId);
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public void onResume() {
        super.onResume();
        AudioUtils.stopAllAudio();
        AudioUtils.stopAudioIncome();
    }

    @Override
    public void onAttach(Activity activity) {
        super.onAttach(activity);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.azstack_fragment_send_voice, null);

        btnControl = (ImageView) view.findViewById(R.id.im_control);
        btnPlay = (ImageView) view.findViewById(R.id.im_play);
        btnDone = (ImageButton) view.findViewById(R.id.btn_done);
        btnCancel = (ImageButton) view.findViewById(R.id.btn_cancel);
        tvTime = (TextView) view.findViewById(R.id.tv_time);

        btnControl.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View arg0) {
                clickControl();
            }
        });
        btnPlay.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View arg0) {
                clickPlay();
            }
        });
        btnDone.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View arg0) {
                clickDone();
            }
        });
        btnCancel.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View arg0) {
                clickCancel();
            }
        });

        initData();

        return view;
    }

    public boolean isRecording() {
        if (controlState == 1)
            return true;
        return false;
    }

    public void pause() {
        if (controlState == 1)
            clickControl();
        else if (controlState == 3) {
            controlState = 2;
            btnPlay.setImageResource(R.drawable.azstack_play_icon);
            tvTime.setText(Utils.getCallTime(duration));
            if (timer != null) {
                timer.cancel();
                timer.purge();
            }
            pausePlaying();
            try {
                if (Common.mPlayer != null) {
                    Common.mPlayer.stop();
                    Common.mPlayer.release();
                    Common.mPlayer = null;
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

    private void initData() {
        btnDone.setVisibility(View.GONE);
        btnCancel.setVisibility(View.GONE);
        btnControl.setImageResource(R.drawable.azstack_record);
        btnPlay.setImageResource(R.drawable.azstack_ic_recording);
        tvTime.setText("00:00");
        controlState = 0;
        duration = 0;
        mediaRecorder = null;
        mMessage = null;
        filePath = null;
    }

    private void doRecord() {
        controlState = 1;
        btnPlay.setImageResource(R.drawable.azstack_ic_recording);
        btnControl.setImageResource(R.drawable.azstack_stop_record);
        fileName = System.currentTimeMillis() + ".aac";
        file = new File(Utils.getAppSubDirectory(getActivity(), Constant.AUDIO), fileName);
        filePath = file.getPath();
        startRecording(filePath);

        // chay timer
        final long startTime = System.currentTimeMillis();
        timer = new Timer();
        timerTask = new TimerTask() {

            @Override
            public void run() {
                handler.post(new Runnable() {

                    @Override
                    public void run() {
                        duration = (int) (System.currentTimeMillis() - startTime);
                        tvTime.setText(Utils.getCallTime(duration));
                        if (tvTime.getText().equals(Constant.Param.TIME_RECORD_MAX_STRING)) {
                            if (controlState == 1) {
                                // show toast limit
                                Toast.makeText(getActivity(), getString(R.string.chatsdk_overtime_record),
                                        Toast.LENGTH_LONG).show();
                                clickControl();
                            }
                        }
                    }
                });
            }
        };
        timer.schedule(timerTask, 0, 1000);
    }

    private void startRecording(String filepath) {
        if (mediaRecorder == null) {
            mediaRecorder = new MediaRecorder();
            mediaRecorder.setAudioSource(MediaRecorder.AudioSource.MIC);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.GINGERBREAD_MR1) {
                mediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
                mediaRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
            } else {
                mediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP);
                mediaRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB);
            }
        }
        mediaRecorder.setOutputFile(filepath);
        try {
            mediaRecorder.prepare();
            mediaRecorder.start();
        } catch (IllegalStateException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
        voiceRecordListener.startRecording();
    }

    private void stopRecording() {
        if (mediaRecorder != null) {
            try {
                mediaRecorder.stop();
                mediaRecorder.release();
                mediaRecorder = null;
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

    private void releaseResource() {

        if (mediaRecorder != null) {
            try {
                mediaRecorder.stop();
                mediaRecorder.release();
                mediaRecorder = null;
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }

        if (Common.mPlayer != null) {
            if (Common.mPlayer.isPlaying()) {
                Common.mPlayer.stop();
            }
            Common.mPlayer.release();
            Common.mPlayer = null;
        }

        if (timer != null) {
            timer.cancel();
            timer = null;
        }
    }

    private void cancelVoice() {
        btnControl.setImageResource(R.drawable.azstack_record);
        btnPlay.setImageResource(R.drawable.azstack_ic_recording);
        tvTime.setText("00:00");
        btnCancel.setVisibility(View.GONE);
        btnDone.setVisibility(View.GONE);
        if (mMessage != null) {
            Common.messageDb.deleteAttachment(attachmentId);
            Common.messageDb.deleteMessageById(mMessage.getId());
            Packet packet = new Packet(ServiceType.SEND_FILE_CANCEL);
            packet.setField("to", userId);
            packet.setField("id", mMessage.getMsgId());
        }
        try {
            if (filePath != null) {
                File file = new File(filePath);
                file.delete();
            }
            releaseResource();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        voiceRecordListener.stopRecording();
    }

    private void clickControl() {
        if (controlState == 0) {
            doRecord();
        } else if (controlState == 1) {
            controlState = 2;
            if (timer != null) {
                timer.cancel();
                timer.purge();
            }
            stopRecording();
            btnDone.setVisibility(View.VISIBLE);
            btnCancel.setVisibility(View.VISIBLE);
            btnControl.setImageResource(R.drawable.azstack_record);
            btnPlay.setImageResource(R.drawable.azstack_play_icon);
        } else {
            AzDialog dialog = new AzDialog(getActivity());
            dialog.setContent(getString(R.string.chatsdk_cancel_voice));
            dialog.setNegative(getString(R.string.chatsdk_no), null);
            dialog.setPositive(getString(R.string.chatsdk_yes), new BtnDialogListener() {

                @Override
                public void onClick() {
                    cancelVoice();
                    doRecord();
                }
            });
            dialog.show();
        }
    }

    private void clickPlay() {
        if (controlState == 2 && duration >= 1000) {
            if (timer != null) {
                timer.cancel();
                timer.purge();
            }
            btnPlay.setImageResource(R.drawable.azstack_play_icon);
            tvTime.setText(Utils.getCallTime(duration));
            try {
                if (Common.mPlayer != null) {
                    Common.mPlayer.stop();
                    Common.mPlayer.release();
                    Common.mPlayer = null;
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
            controlState = 3;
            btnPlay.setImageResource(R.drawable.azstack_stop_icon);
            final long startTime = System.currentTimeMillis();
            timer = new Timer();
            playTask = new TimerTask() {

                @Override
                public void run() {
                    handler.post(new Runnable() {

                        @Override
                        public void run() {
                            playDuration = (int) (System.currentTimeMillis() - startTime);
                            int remainDuration = duration - playDuration;
                            if (remainDuration < 0) {
                                remainDuration = 0;
                            }
                            int n = remainDuration / 1000;
                            if (remainDuration % 1000 == 0) {
                                remainDuration = n * 1000;
                            } else {
                                remainDuration = (n + 1) * 1000;
                            }
                            if (remainDuration >= duration) {
                                remainDuration = duration;
                            }

                            tvTime.setText(Utils.getCallTime(remainDuration));
                        }
                    });
                }
            };
            timer.schedule(playTask, 0, 1000);
            startPlaying(filePath);
            Common.mPlayer.setOnCompletionListener(new OnCompletionListener() {

                @Override
                public void onCompletion(MediaPlayer mp) {
                    controlState = 2;
                    timer.cancel();
                    btnPlay.setImageResource(R.drawable.azstack_play_icon);
                    tvTime.setText(Utils.getCallTime(duration));
                    Common.mPlayer.release();
                    Common.mPlayer = null;
                }
            });
        } else if (controlState == 3) {
            controlState = 2;
            btnPlay.setImageResource(R.drawable.azstack_play_icon);
            tvTime.setText(Utils.getCallTime(duration));
            if (timer != null) {
                timer.cancel();
            }
            pausePlaying();
            try {
                if (Common.mPlayer != null) {
                    Common.mPlayer.stop();
                    Common.mPlayer.release();
                    Common.mPlayer = null;
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        } else if (controlState == 4) {
            controlState = 3;
            btnPlay.setImageResource(R.drawable.azstack_stop_icon);
            final long startTime = System.currentTimeMillis();
            timer = new Timer();
            playTask = new TimerTask() {

                @Override
                public void run() {
                    handler.post(new Runnable() {

                        @Override
                        public void run() {
                            int remainDuration = duration - playDuration
                                    - (int) (System.currentTimeMillis() - startTime);
                            if (remainDuration < 0) {
                                remainDuration = 0;
                            }

                            int n = remainDuration / 1000;
                            if (remainDuration % 1000 == 0) {
                                remainDuration = n * 1000;
                            } else {
                                remainDuration = (n + 1) * 1000;
                            }

                            tvTime.setText(Utils.getCallTime(remainDuration));
                        }
                    });
                }
            };
            timer.schedule(playTask, 0, 1000);
            continuePlaying();
        }
    }

    public void clickCancel() {
        AzDialog dialog = new AzDialog(getActivity());
        dialog.setContent(getString(R.string.chatsdk_cancel_voice));
        dialog.setNegative(getString(R.string.chatsdk_no), null);
        dialog.setPositive(getString(R.string.chatsdk_yes), new BtnDialogListener() {

            @Override
            public void onClick() {
                cancelVoice();
                initData();
                voiceRecordListener.onButtonCancelClick();
            }
        });
        dialog.show();
    }

    public void clickDone() {
        if (duration >= 2000) {
            stopRecording();
            Group group = Common.userDb.getBroadcastByBroadcastId(userId);
            if (!group.isContainMe()) {
                Utils.reportMessage(getActivity(), getString(R.string.chatsdk_not_member_of_group));
                voiceRecordListener.stopRecording();
                return;
            }

            sendAudio();
            releaseResource();
            if (mMessage != null)
                voiceRecordListener.onButtonDoneClick(mMessage);

            initData();
        } else {
            Toast toast = Toast
                    .makeText(getActivity(), getString(R.string.chatsdk_audio_too_short), Toast.LENGTH_SHORT);
            toast.show();
        }
    }

    private void sendAudio() {
        // Save to db
        File file = new File(filePath);
        int length = (int) file.length();
        attachment = new Attachment();
        attachment.setFileSize(length / 1000);
        attachment.setType(Constant.ATTACHMENT_TYPE_IMAGE);
        attachment.setPath(filePath);
        String filename = "";
        if (filePath != null) {
            String[] strArray = filePath.split("/");
            if (strArray != null && strArray.length > 0) {
                filename = strArray[strArray.length - 1];
            }
        }
        attachment.setName(filename);
        attachmentId = Common.messageDb.saveAttachment(attachment);

        Date date = new Date();
        SimpleDateFormat format = new SimpleDateFormat(Constant.DATETIME_FORMAT);
        String strTime = format.format(date);

        mMessage = new IMMessage(Common.userId, userId, Utils.getCallTime(duration), strTime, Constant.TYPE_AUDIO_SENT,
                Constant.CHAT_TYPE_BROADCAST);
        mMessage.setMsgId(++Common.messageId);
        Common.messageId += users.size();
        mMessage.setState(Constant.MESSAGE_SENDING);
        mMessage.setIsRead(Constant.MESSAGE_READ);
        mMessage.setAttachment(attachmentId);
        mMessage.setPath(filePath);
        mMessage.setSenderId(Common.userId);
        mMessage.setShortDate(DateTimeUtils.getTime(date));
        mMessage.setDuration((float) (duration / 1000));
        mMessage.setBroadcastId(userId);
        int id = Common.messageDb.insertMessage(mMessage);
        mMessage.setId(id);
        attachment.setMessageId(id);
        Common.messageDb.updateMessageId(attachment);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.HONEYCOMB) {
            UploadFileToServer uploadFileToServer = new UploadFileToServer(mMessage.getMsgId(), filePath, userId,
                    attachment);
            uploadFileToServer.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);
            AsyncTaskProgressManager.getInstance().putAsyncTaskByMsgid(mMessage.getMsgId(), uploadFileToServer);
        } else {
            UploadFileToServer uploadFileToServer = new UploadFileToServer(mMessage.getMsgId(), filePath, userId,
                    attachment);
            uploadFileToServer.execute();
            AsyncTaskProgressManager.getInstance().putAsyncTaskByMsgid(mMessage.getMsgId(), uploadFileToServer);
        }

        try {
            // kiem tra xem co du lieu chua
            if (FileMessageManager.getInstance().containFileUrl(mMessage.getMsgId())) {
                // neu co roi thi get ra va gui di
                String url = FileMessageManager.getInstance().getFileUrlByMsgid(mMessage.getMsgId());
                Group group = GroupManager.getInstance().getGroup(mMessage.getToUserId());
                Common.mSendPacketBusiness.sendFileToBroadcast(mMessage, attachment.getName(), attachment.getFileSize(),
                        url, 2, group.getGroupName());
            } else {
                // chua co thi day vao day
                FileMessageManager.getInstance().putFileMessage(mMessage.getMsgId(), mMessage);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void startPlaying(String filepath) {
        if (Common.mPlayer == null) {
            Common.mPlayer = new MediaPlayer();
            try {
                Common.mPlayer.setDataSource(filepath);
                Common.mPlayer.prepare();
                Common.mPlayer.start();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public static void pausePlaying() {
        if (Common.mPlayer != null && Common.mPlayer.isPlaying()) {
            Common.mPlayer.pause();
        }
    }

    public static void continuePlaying() {
        if (Common.mPlayer != null) {
            Common.mPlayer.start();
        }
    }

    public static void stopPlaying() {
        if (Common.mPlayer != null) {
            Common.mPlayer.stop();
        }
    }

}
