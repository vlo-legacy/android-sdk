package com.chatsdk.view.holder;

import java.io.File;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Bitmap.Config;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.chatsdk.AzOptions;
import com.chatsdk.R;
import com.chatsdk.business.UserManager;
import com.chatsdk.common.ColorGenerator;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.LocalImageLoader;
import com.chatsdk.database.model.AzContact;
import com.chatsdk.database.model.IMMessage;
import com.chatsdk.universalimageloader.core.DisplayImageOptions;
import com.chatsdk.universalimageloader.core.assist.FailReason;
import com.chatsdk.universalimageloader.core.listener.ImageLoadingListener;

public class StickerSendHolder extends BaseHolder {
    private TextView tvTime, tvName;
    private ImageView imvFile, imvStatusSend, imvBroadcast;
    private ProgressBar prLoading;
    private View btnResend, vSticker;

    private DisplayImageOptions options = new DisplayImageOptions.Builder().bitmapConfig(Config.RGB_565)
            .cacheInMemory(true).cacheOnDisk(true).resetViewBeforeLoading(true).build();

    @SuppressLint("InflateParams")
    public StickerSendHolder(Context context, LayoutInflater inflater) {
        if (AzOptions.CODE_TYPE == 0) {
            view = inflater.inflate(R.layout.azstack_row_sticker_send, null);
        } else if (AzOptions.CODE_TYPE == 1) {
            view = inflater.inflate(R.layout.emma_row_sticker_send, null);
            imvBroadcast = (ImageView) view.findViewById(R.id.imv_broadcast);
        }
        tvTime = (TextView) view.findViewById(R.id.tv_time);
        tvName = (TextView) view.findViewById(R.id.tv_name);
        prLoading = (ProgressBar) view.findViewById(R.id.pr_loading);
        imvFile = (ImageView) view.findViewById(R.id.im_file);
        imvStatusSend = (ImageView) view.findViewById(R.id.im_status_sent);
        btnResend = view.findViewById(R.id.btn_resend);
        vSticker = view.findViewById(R.id.v_file);

        if (AzOptions.CODE_TYPE == 0) {
            RelativeLayout.LayoutParams params = (RelativeLayout.LayoutParams) vSticker.getLayoutParams();
            params.height = Common.screenSize.x / 3;
            params.width = Common.screenSize.x / 2;
            vSticker.setLayoutParams(params);
        } else if (AzOptions.CODE_TYPE == 1) {
            LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) vSticker.getLayoutParams();
            params.height = Common.screenSize.x / 3;
            params.width = Common.screenSize.x / 2;
            vSticker.setLayoutParams(params);
        }
        view.setTag(this);
    }

    @Override
    public void setMessage(IMMessage message) {
        if (AzOptions.CODE_TYPE == 1) {
            AzContact contact = UserManager.getInstance().getContactUserId(Common.userId);
            if (contact != null)
                tvName.setText(contact.getName());
            tvName.setTextColor(ColorGenerator.DEFAULT.getColorByIndex(Common.userId));

            if(message.getBroadcastId() > 0){
                imvBroadcast.setVisibility(View.VISIBLE);
            }else{
                imvBroadcast.setVisibility(View.GONE);
            }
        }

        tvTime.setText(message.getShortDate());
        setStatusSend(message);

        int catId = message.getStickerCategory();
        String stickerName = "";
        if(message.getStickerName().length() == 1){
            stickerName = "00" + message.getStickerName() + ".png";
        }else if(message.getStickerName().length() == 2){
            stickerName = "0" + message.getStickerName() + ".png";
        }else{
            stickerName = message.getStickerName();
        }
        String path;
        if (catId == 1) {
            stickerName = stickerName.substring(0, stickerName.indexOf('.'));
            int index = 1;
            try {
                index = Integer.valueOf(stickerName) - 1;
            } catch (NumberFormatException e) {
                e.printStackTrace();
            }
            if (index < Constant.Stickers.stickerDefault.length)
                path = "drawable://" + Constant.Stickers.stickerDefault[index];
            else
                path = "drawable://" + Constant.Stickers.stickerDefault[Constant.Stickers.stickerDefault.length - 1];
        } else {
            File file = new File(Common.stickerPath + "/" + catId + "/" + stickerName);
            if (file.exists()) {
                path = "file://" + Common.stickerPath + "/" + catId + "/" + stickerName;
            } else {
                path = Constant.URL_STICKER + catId + "/" + stickerName;
            }
        }

        // load sticker
        LocalImageLoader.getInstance().loadImage(path, options, new ImageLoadingListener() {

            @Override
            public void onLoadingStarted(String imageUri, View view) {
                prLoading.setVisibility(View.VISIBLE);
            }

            @Override
            public void onLoadingFailed(String imageUri, View view, FailReason failReason) {
                prLoading.setVisibility(View.GONE);
            }

            @Override
            public void onLoadingComplete(String imageUri, View view, Bitmap loadedImage) {
                prLoading.setVisibility(View.GONE);

                // fix mac dinh height sticker = 1/3 chieu rong
                // float scale = (float) Common.stickerHeight /
                // loadedImage.getHeight();
                // Bitmap resize = Bitmap.createScaledBitmap(loadedImage, (int)
                // (loadedImage.getWidth() * scale),
                // (int) (loadedImage.getHeight() * scale), true);
                imvFile.setImageBitmap(loadedImage);
            }

            @Override
            public void onLoadingCancelled(String imageUri, View view) {
                prLoading.setVisibility(View.GONE);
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
        }
    }

    @Override
    public View getView() {
        return view;
    }
}
