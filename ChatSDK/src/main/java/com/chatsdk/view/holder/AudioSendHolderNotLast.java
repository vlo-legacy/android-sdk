package com.chatsdk.view.holder;

import java.util.Timer;
import java.util.TimerTask;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.chatsdk.AzOptions;
import com.chatsdk.R;
import com.chatsdk.business.AsyncTaskProgressManager;
import com.chatsdk.business.ProgressManager;
import com.chatsdk.business.UploadFileToServer;
import com.chatsdk.business.UserManager;
import com.chatsdk.common.AudioUtils;
import com.chatsdk.common.ColorGenerator;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.Utils;
import com.chatsdk.database.model.AzContact;
import com.chatsdk.database.model.IMMessage;
import com.chatsdk.service.NotifyService;
import com.chatsdk.view.circleprogress.DonutProgress;

public class AudioSendHolderNotLast extends BaseHolder {
    private Context context;
    private TextView tvTime, tvTimeAudio, tvName;
    private ImageView imvPlay, imvStatusSend, imvBroadcast;
    private ProgressBar prAudio;
    private Timer timer;
    private View vContent;
    private View btnResend;
    private DonutProgress uploadProgress;
    private View vUpload;
    Timer timer2 = new Timer();
    Handler handler = new Handler();

    @SuppressLint("InflateParams")
    public AudioSendHolderNotLast(Context context, LayoutInflater inflater) {
        this.context = context;
        if (AzOptions.CODE_TYPE == 0) {
            view = inflater.inflate(R.layout.azstack_row_audio_sent_not_last, null);
        } else if (AzOptions.CODE_TYPE == 1) {
            view = inflater.inflate(R.layout.emma_row_audio_sent, null);
            imvBroadcast = (ImageView) view.findViewById(R.id.imv_broadcast);
        }
        vContent = view.findViewById(R.id.v_content);
        tvName = (TextView) view.findViewById(R.id.tv_name);
        tvTime = (TextView) view.findViewById(R.id.tv_time);
        tvTimeAudio = (TextView) view.findViewById(R.id.tv_time_audio);
        imvPlay = (ImageView) view.findViewById(R.id.im_play);
        prAudio = (ProgressBar) view.findViewById(R.id.progressbar);
        imvStatusSend = (ImageView) view.findViewById(R.id.im_status_sent);
        btnResend = view.findViewById(R.id.btn_resend);
        vUpload = view.findViewById(R.id.v_pr_upload);
        uploadProgress = (DonutProgress) view.findViewById(R.id.pr_upload);
        uploadProgress.setVisibility(View.GONE);
        vUpload.setVisibility(View.GONE);
        view.setTag(this);
    }

    @Override
    public void setMessage(final IMMessage message) {
        tvTime.setText(message.getShortDate());
        if (AzOptions.CODE_TYPE == 1) {
            AzContact contact = UserManager.getInstance().getContactUserId(Common.userId);
            if (contact != null)
                tvName.setText(contact.getName());
            tvName.setTextColor(ColorGenerator.DEFAULT.getColorByIndex(Common.userId));

            if (message.getBroadcastId() > 0) {
                imvBroadcast.setVisibility(View.VISIBLE);
            } else {
                imvBroadcast.setVisibility(View.GONE);
            }
        }

        setStatusSend(message);

        if (ProgressManager.getInstance().containProgress(message.getMsgId())) {
            TimerTask timerTask = new TimerTask() {

                @Override
                public void run() {
                    handler.post(new Runnable() {

                        @Override
                        public void run() {
                            if (ProgressManager.getInstance().containProgress(message.getMsgId())) {
                                uploadProgress.setVisibility(View.VISIBLE);
                                vUpload.setVisibility(View.VISIBLE);
                                int progress = ProgressManager.getInstance().getProgressByMsgid(message.getMsgId());
                                Log.i("TAG", "Running progress: messageId=" + message.getMsgId() + " progress="
                                        + progress + "%");
                                uploadProgress.setProgress(progress);
                                if (progress == 100) {
                                    ProgressManager.getInstance().removeProgressByMsgid(message.getMsgId());
                                    uploadProgress.setVisibility(View.GONE);
                                    vUpload.setVisibility(View.GONE);
                                    if (timer != null) {
                                        timer.cancel();
                                        timer.purge();
                                    }
                                }
                            } else {
                                uploadProgress.setVisibility(View.GONE);
                                vUpload.setVisibility(View.GONE);
                            }
                        }
                    });
                }
            };
            if (timer2 != null) {
                timer2.cancel();
                timer2.purge();
            }
            timer2 = new Timer();
            timer2.schedule(timerTask, 0, 100);
        }

        if (message.isPlayed()) {
            AudioUtils.imPlayT = imvPlay;
            AudioUtils.textviewT = tvTimeAudio;
            AudioUtils.pbAudioT = prAudio;
            AudioUtils.imPlayT.setImageResource(R.drawable.azstack_ic_stop_black);
            AudioUtils.pbAudioT.setProgress((int) AudioUtils.percentAudio * 100);
            int temp = (int) ((1 - AudioUtils.percentAudio) * message.getDuration() * 1000);
            AudioUtils.textviewT.setText(Utils.getCallTime(temp));
        } else {
            tvTimeAudio.setText(message.getText());
            prAudio.setProgress(0);
        }

        vContent.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View arg0) {
                if (!message.isPlayed()) {
                    if (Common.mPlayer == null) {
                        timer = new Timer();
                        AudioUtils.playAudio(message, tvTimeAudio, imvPlay, prAudio, timer);
                    } else {
                        Utils.reportMessage(context, context.getString(R.string.chatsdk_play_multi_voice_error));
                    }
                } else {
                    // Stop audio
                    AudioUtils.stopAudio(message, tvTimeAudio, imvPlay, prAudio, timer);
                }
            }
        });
        uploadProgress.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View arg0) {
                // stop upload
                try {
                    UploadFileToServer uploadFileToServer = (UploadFileToServer) AsyncTaskProgressManager.getInstance()
                            .getProgressByMsgid(message.getMsgId());
                    uploadFileToServer.stop();
                    // send broadcast delete message
                    NotifyService.notifyDeleteMessage(message.getMsgId());
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    private void setStatusSend(IMMessage message) {
        btnResend.setVisibility(View.GONE);
        switch (message.getState()) {
            case Constant.MESSAGE_SENDING: {
                imvStatusSend.setImageResource(R.drawable.azstack_message_sending);
            }
            break;
            case Constant.MESSAGE_SENT: {
                if (message.getChatType() == Constant.CHAT_TYPE_BROADCAST || message.getChatType() == Constant.CHAT_TYPE_ROOM)
                    imvStatusSend.setVisibility(View.GONE);
                imvStatusSend.setImageResource(R.drawable.azstack_message_sent);
            }
            break;
            case Constant.MESSAGE_DELIVERED: {
                imvStatusSend.setImageResource(R.drawable.azstack_message_delivered);
            }
            break;
            case Constant.MESSAGE_BLOCK: {
                imvStatusSend.setImageResource(R.drawable.azstack_message_block);
            }
            break;
            case Constant.MESSAGE_SEND_ERROR: {
                imvStatusSend.setImageResource(R.drawable.azstack_message_error);
                btnResend.setVisibility(View.VISIBLE);
            }
            break;
            case Constant.MESSAGE_DELETED: {
                imvStatusSend.setVisibility(View.GONE);
            }
            break;
            default:
                break;
        }
    }

    @Override
    public View getView() {
        return view;
    }
}
