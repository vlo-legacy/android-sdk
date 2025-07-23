package com.chatsdk.view.holder;

import java.util.Timer;
import java.util.TimerTask;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RelativeLayout.LayoutParams;
import android.widget.TextView;

import com.chatsdk.AzOptions;
import com.chatsdk.R;
import com.chatsdk.activity.ViewPagerPhotoActivity;
import com.chatsdk.business.AsyncTaskProgressManager;
import com.chatsdk.business.ProgressManager;
import com.chatsdk.business.UploadFileToServer;
import com.chatsdk.business.UserManager;
import com.chatsdk.common.ColorGenerator;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.LocalImageLoader;
import com.chatsdk.database.model.AzContact;
import com.chatsdk.database.model.IMMessage;
import com.chatsdk.service.NotifyService;
import com.chatsdk.universalimageloader.core.DisplayImageOptions;
import com.chatsdk.universalimageloader.core.assist.FailReason;
import com.chatsdk.universalimageloader.core.listener.ImageLoadingListener;
import com.chatsdk.view.circleprogress.DonutProgress;

public class PhotoSendHolderNotLast extends BaseHolder {
    private TextView tvTime, tvName;
    private ImageView imvFile, imvStatusSend, imvBroadcast;
    private ProgressBar prLoading;
    private Context mContext;
    private View btnResend;
    private DonutProgress uploadProgress;
    private View vUpload;
    Timer timerProgress;
    Handler handler;
    String fileUrl;

    @SuppressLint("InflateParams")
    public PhotoSendHolderNotLast(Context context, LayoutInflater inflater) {
        mContext = context;
        if (AzOptions.CODE_TYPE == 0) {
            view = inflater.inflate(R.layout.chatsdk_row_photo_send_not_last, null);
        } else if (AzOptions.CODE_TYPE == 1) {
            view = inflater.inflate(R.layout.emma_row_photo_send, null);
            imvBroadcast = (ImageView) view.findViewById(R.id.imv_broadcast);
        }
        tvTime = (TextView) view.findViewById(R.id.tv_time);
        tvName = (TextView) view.findViewById(R.id.tv_name);
        prLoading = (ProgressBar) view.findViewById(R.id.pr_loading);
        imvFile = (ImageView) view.findViewById(R.id.im_file);
        imvStatusSend = (ImageView) view.findViewById(R.id.im_status_sent);
        btnResend = view.findViewById(R.id.btn_resend);
        vUpload = view.findViewById(R.id.v_pr_upload);
        uploadProgress = (DonutProgress) view.findViewById(R.id.pr_upload);
        uploadProgress.setVisibility(View.GONE);
        vUpload.setVisibility(View.GONE);

        LayoutParams params = (LayoutParams) imvFile.getLayoutParams();
        params.width = Common.smallWidthBubbleChatPicture;
        params.height = Common.smallWidthBubbleChatPicture;
        imvFile.setLayoutParams(params);

        view.setTag(this);
    }

    @Override
    public void setMessage(final IMMessage message) {
        tvTime.setText(message.getShortDate());

        //tinh toan kick thuoc file anh
        try {
            int width = Integer.valueOf(message.getLatitude());
            int height = Integer.valueOf(message.getLongitude());
            if (width > 0 && height > 0) {
                LayoutParams params = (LayoutParams) imvFile.getLayoutParams();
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
                LayoutParams params = (LayoutParams) imvFile.getLayoutParams();
                params.width = Common.smallWidthBubbleChatPicture;
                params.height = Common.smallWidthBubbleChatPicture;
                imvFile.setLayoutParams(params);
                imvFile.setScaleType(ImageView.ScaleType.CENTER_CROP);
            }
        } catch (Exception e) {
        }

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

        if (ProgressManager.getInstance().containProgress(message.getMsgId())) {
            timerProgress = new Timer();
            handler = new Handler();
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
                                    if (timerProgress != null) {
                                        timerProgress.cancel();
                                        timerProgress.purge();
                                    }
                                    uploadProgress.setVisibility(View.GONE);
                                    vUpload.setVisibility(View.GONE);
                                }
                            } else {
                                uploadProgress.setVisibility(View.GONE);
                                vUpload.setVisibility(View.GONE);
                            }
                        }
                    });
                }
            };
            if (timerProgress != null) {
                timerProgress.cancel();
                timerProgress.purge();
            }
            timerProgress = new Timer();
            timerProgress.schedule(timerTask, 0, 100);
        }

        setStatusSend(message);

        DisplayImageOptions options = new DisplayImageOptions.Builder().cacheInMemory(true).cacheOnDisk(true)
                .resetViewBeforeLoading(true).showImageOnLoading(R.drawable.chatsdk_photo_loading).showImageForEmptyUri(R.drawable.chatsdk_photo_loading)
                .showImageOnFail(R.drawable.chatsdk_photo_loading).resetViewBeforeLoading(true).build();
        fileUrl = message.getFileUrl();

        String path = message.getPath();
        if (path != null && path.length() > 10 && !path.equals(fileUrl)) {
            fileUrl = "file://" + path;
            Log.e("file path", fileUrl);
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

//        Utils.displayPhotoChat(mContext, fileUrl, imvFile);

        getContent().setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                if (message != null) {
                    int userId = message.getFromUserId() == Common.userId ? message.getToUserId() : message.getFromUserId();
//                    Utils.displayImageMesage(mContext, fileUrl);
                    Intent intent = new Intent(mContext, ViewPagerPhotoActivity.class);
                    intent.putExtra("currentPhoto", message.getMsgId());
                    intent.putExtra("message", message);
                    intent.putExtra("userId", userId);
                    if (message.getChatType() == Constant.CHAT_TYPE_PRIVATE) {
                        intent.putExtra("chatType", 1);
                    } else if (message.getChatType() == Constant.CHAT_TYPE_GROUP) {
                        intent.putExtra("chatType", 2);
                    } else if (message.getChatType() == Constant.CHAT_TYPE_ROOM) {
                        intent.putExtra("chatType", 3);
                    } else if (message.getChatType() == Constant.CHAT_TYPE_BROADCAST) {
                        intent.putExtra("chatType", 4);
                    }
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    mContext.startActivity(intent);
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
                imvStatusSend.setImageResource(R.drawable.chatsdk_message_sending);
            }
            break;
            case Constant.MESSAGE_SENT: {
                if (message.getChatType() == Constant.CHAT_TYPE_BROADCAST || message.getChatType() == Constant.CHAT_TYPE_ROOM)
                    imvStatusSend.setVisibility(View.GONE);
                imvStatusSend.setImageResource(R.drawable.chatsdk_message_sent);
            }
            break;
            case Constant.MESSAGE_DELIVERED: {
                imvStatusSend.setImageResource(R.drawable.chatsdk_message_delivered);
            }
            break;
            case Constant.MESSAGE_BLOCK: {
                imvStatusSend.setImageResource(R.drawable.chatsdk_message_block);
            }
            break;
            case Constant.MESSAGE_SEND_ERROR: {
                imvStatusSend.setImageResource(R.drawable.chatsdk_message_error);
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
