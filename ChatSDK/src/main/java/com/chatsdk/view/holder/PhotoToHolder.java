package com.chatsdk.view.holder;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.chatsdk.AzOptions;
import com.chatsdk.R;
import com.chatsdk.activity.ViewPagerPhotoActivity;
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

public class PhotoToHolder extends BaseHolder {
    private Context mContext;
    private TextView tvTime;
    private ImageView imvFile, imvBroadcast;
    private ProgressBar prLoading;
    private TextView tvName;
    private String fileUrl;

    @SuppressLint("InflateParams")
    public PhotoToHolder(Context context, LayoutInflater inflater) {
        mContext = context;
        if (AzOptions.CODE_TYPE == 0) {
            view = inflater.inflate(R.layout.chatsdk_row_photo_to, null);
        } else if (AzOptions.CODE_TYPE == 1) {
            view = inflater.inflate(R.layout.emma_row_photo_to, null);
            imvBroadcast = (ImageView) view.findViewById(R.id.imv_broadcast);
        }
        tvTime = (TextView) view.findViewById(R.id.tv_time);
        prLoading = (ProgressBar) view.findViewById(R.id.pr_loading);
        imvFile = (ImageView) view.findViewById(R.id.im_file);
        tvName = (TextView) view.findViewById(R.id.tv_name);

        RelativeLayout.LayoutParams params = (RelativeLayout.LayoutParams) imvFile.getLayoutParams();
        params.width = Common.smallWidthBubbleChatPicture;
        params.height = Common.smallWidthBubbleChatPicture;
        imvFile.setLayoutParams(params);

        view.setTag(this);
    }

    @Override
    public void setMessage(final IMMessage imMessage) {
        tvTime.setText(imMessage.getShortDate());

        //tinh toan kick thuoc file anh
        try {
            int width = Integer.valueOf(imMessage.getLatitude());
            int height = Integer.valueOf(imMessage.getLongitude());
            if (width > 0 && height > 0) {
                RelativeLayout.LayoutParams params = (RelativeLayout.LayoutParams) imvFile.getLayoutParams();
                float scale = (float) width / height;
                if (scale > 1) {
                    width = Common.smallWidthBubbleChatPicture;
                    height = (int) (Common.smallWidthBubbleChatPicture / scale);
                } else {
                    height = Common.smallWidthBubbleChatPicture;
                    width = (int) (Common.smallWidthBubbleChatPicture * scale);
                }
                params.width = width;
                params.height = height;
                imvFile.setLayoutParams(params);
                imvFile.setScaleType(ImageView.ScaleType.FIT_XY);
            } else {
                RelativeLayout.LayoutParams params = (RelativeLayout.LayoutParams) imvFile.getLayoutParams();
                params.width = Common.smallWidthBubbleChatPicture;
                params.height = Common.smallWidthBubbleChatPicture;
                imvFile.setLayoutParams(params);
                imvFile.setScaleType(ImageView.ScaleType.CENTER_CROP);
            }
        } catch (Exception e) {
        }

        if (AzOptions.CODE_TYPE == 0) {
            int userId = imMessage.getFromUserId();
            if (imMessage.getChatType() == Constant.CHAT_TYPE_GROUP || imMessage.getChatType() == Constant.CHAT_TYPE_ROOM)
                userId = imMessage.getSenderId();
            AzContact contact = UserManager.getInstance().getContactUserId(userId);
            if (contact != null) {
                tvName.setText(contact.getName());
                tvName.setTextColor(ColorGenerator.DEFAULT.getColorByIndex(userId));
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

        DisplayImageOptions options = new DisplayImageOptions.Builder().cacheInMemory(true).cacheOnDisk(true)
                .resetViewBeforeLoading(true).showImageOnLoading(R.drawable.chatsdk_photo_loading).showImageForEmptyUri(R.drawable.chatsdk_photo_loading)
                .showImageOnFail(R.drawable.chatsdk_photo_loading).resetViewBeforeLoading(true).build();
        fileUrl = imMessage.getFileUrl();
        String path = imMessage.getPath();
        if (path != null && path.length() > 10 && !path.equals(fileUrl)) {
            fileUrl = "file://" + path;
        }
        LocalImageLoader.getInstance().loadImage(fileUrl, options, new ImageLoadingListener() {
            @Override
            public void onLoadingStarted(String imageUri, View view) {
                if (imageUri.equals(fileUrl)) {
                    prLoading.setVisibility(View.VISIBLE);
                    imvFile.setVisibility(View.INVISIBLE);
                }
            }

            @Override
            public void onLoadingFailed(String imageUri, View view, FailReason failReason) {
                if (imageUri.equals(fileUrl)) {
                    prLoading.setVisibility(View.GONE);
                    imvFile.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onLoadingComplete(String imageUri, View view, Bitmap loadedImage) {
//                float scale = (float) loadedImage.getWidth() / loadedImage.getHeight();
//                int width, height;
//                if (scale > 1) {
//                    width = Common.smallWidthBubbleChatPicture;
//                    height = (int) (Common.smallWidthBubbleChatPicture / scale);
//                } else {
//                    height = Common.smallWidthBubbleChatPicture;
//                    width = (int) (Common.smallWidthBubbleChatPicture * scale);
//                }
//                loadedImage = Bitmap.createScaledBitmap(loadedImage, width, height, true);
//                loadedImage = Utils.getRoundedCornerBitmap(mContext, loadedImage, 3, loadedImage.getWidth(), loadedImage.getHeight(),
//                        false, false, false, false);
                imvFile.setImageBitmap(loadedImage);
                if (imageUri.equals(fileUrl)) {
                    prLoading.setVisibility(View.GONE);
                    imvFile.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onLoadingCancelled(String imageUri, View view) {
                if (imageUri.equals(fileUrl)) {
                    prLoading.setVisibility(View.GONE);
                    imvFile.setVisibility(View.VISIBLE);
                }
            }
        });

//        Utils.displayPhotoChat(mContext, imMessage.getFileUrl(), imvFile);

        getContent().setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                if (imMessage != null) {
                    int userId = imMessage.getFromUserId() == Common.userId ? imMessage.getToUserId() : imMessage.getFromUserId();
//                    Utils.displayImageMesage(mContext, imMessage.getPath());
                    Intent intent = new Intent(mContext, ViewPagerPhotoActivity.class);
                    intent.putExtra("currentPhoto", imMessage.getMsgId());
                    intent.putExtra("message", imMessage);
                    intent.putExtra("userId", userId);
                    if (imMessage.getChatType() == Constant.CHAT_TYPE_PRIVATE) {
                        intent.putExtra("chatType", 1);
                    } else if (imMessage.getChatType() == Constant.CHAT_TYPE_GROUP) {
                        intent.putExtra("chatType", 2);
                    } else if (imMessage.getChatType() == Constant.CHAT_TYPE_ROOM) {
                        intent.putExtra("chatType", 3);
                    } else if (imMessage.getChatType() == Constant.CHAT_TYPE_BROADCAST) {
                        intent.putExtra("chatType", 4);
                    }
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    mContext.startActivity(intent);
                }
            }
        });
    }

    @Override
    public View getView() {
        return view;
    }
}
