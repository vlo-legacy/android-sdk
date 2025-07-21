package com.chatsdk.view.holder;

import java.util.Timer;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.chatsdk.AzOptions;
import com.chatsdk.R;
import com.chatsdk.business.UserManager;
import com.chatsdk.common.AudioUtils;
import com.chatsdk.common.ColorGenerator;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.Utils;
import com.chatsdk.database.model.AzContact;
import com.chatsdk.database.model.IMMessage;

public class AudioToHolderNotLast extends BaseHolder {
    private Context context;
    private TextView tvTime, tvTimeAudio, tvName;
    private ImageView imvPlay, imvBroadcast;
    private ProgressBar prAudio;
    private View vContent;
    private Timer timer;

    @SuppressLint("InflateParams")
    public AudioToHolderNotLast(Context context, LayoutInflater inflater) {
        this.context = context;
        if (AzOptions.CODE_TYPE == 0) {
            view = inflater.inflate(R.layout.azstack_row_audio_to, null);
        } else if (AzOptions.CODE_TYPE == 1) {
            view = inflater.inflate(R.layout.emma_row_audio_to, null);
            imvBroadcast = (ImageView) view.findViewById(R.id.imv_broadcast);
        }
        vContent = view.findViewById(R.id.v_content);
        tvTime = (TextView) view.findViewById(R.id.tv_time);
        tvName = (TextView) view.findViewById(R.id.tv_name);
        tvTimeAudio = (TextView) view.findViewById(R.id.tv_time_audio);
        imvPlay = (ImageView) view.findViewById(R.id.im_play);
        prAudio = (ProgressBar) view.findViewById(R.id.progressbar);
        view.setTag(this);
    }

    @Override
    public void setMessage(final IMMessage imMessage) {
        tvTime.setText(imMessage.getShortDate());
        if (AzOptions.CODE_TYPE == 0) {
            if (imMessage.getChatType() == Constant.CHAT_TYPE_GROUP || imMessage.getChatType() == Constant.CHAT_TYPE_ROOM) {
                int userId = imMessage.getSenderId();
                AzContact contact = UserManager.getInstance().getContactUserId(userId);
                if (contact != null) {
                    tvName.setText(contact.getName());
                    tvName.setTextColor(ColorGenerator.DEFAULT.getColorByIndex(userId));
                }
            }
        } else if (AzOptions.CODE_TYPE == 1) {
            int userId = imMessage.getFromUserId();
            if (imMessage.getChatType() == Constant.CHAT_TYPE_GROUP || imMessage.getChatType() == Constant.CHAT_TYPE_ROOM)
                userId = imMessage.getSenderId();
            AzContact contact = UserManager.getInstance().getContactUserId(userId);
            if (contact != null) {
                tvName.setText(contact.getName());
                tvName.setTextColor(ColorGenerator.DEFAULT.getColorByIndex(userId));
            }

//            if(imMessage.getBroadcastId() > 0){
//                imvBroadcast.setVisibility(View.VISIBLE);
//            }else{
//                imvBroadcast.setVisibility(View.GONE);
//            }
        }

        if (imMessage.isPlayed()) {
            AudioUtils.imPlayT = imvPlay;
            AudioUtils.textviewT = tvTimeAudio;
            AudioUtils.pbAudioT = prAudio;
            if (!AudioUtils.isLoadedAudio)
                imvPlay.setImageResource(R.drawable.azstack_ic_loading);
            else
                imvPlay.setImageResource(R.drawable.azstack_ic_stop_black);
            prAudio.setProgress((int) AudioUtils.percentAudio * 100);
            int temp = (int) ((1 - AudioUtils.percentAudio) * imMessage.getDuration() * 1000);
            AudioUtils.textviewT.setText(Utils.getCallTime(temp));
        } else {
            tvTimeAudio.setText(imMessage.getText());
            prAudio.setProgress(0);
        }

        vContent.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View arg0) {
                if (!imMessage.isPlayed()) {
                    if (Common.mPlayer == null) {
                        AudioUtils.initHandler();
                        Thread thread = new Thread(new Runnable() {

                            @Override
                            public void run() {
                                timer = new Timer();
                                AudioUtils.playAudioTo(imMessage, tvTimeAudio, imvPlay, prAudio, timer);
                            }
                        });
                        thread.start();
                    } else {
                        Utils.reportMessage(context, context.getString(R.string.chatsdk_play_multi_voice_error));
                    }
                } else {
                    // Stop audio
                    AudioUtils.stopAudio(imMessage, tvTimeAudio, imvPlay, prAudio, timer);
                }
            }
        });
    }

    @Override
    public View getView() {
        return view;
    }
}
