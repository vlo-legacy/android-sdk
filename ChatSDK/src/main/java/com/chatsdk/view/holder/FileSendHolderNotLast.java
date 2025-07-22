package com.chatsdk.view.holder;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Handler;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.chatsdk.AzOptions;
import com.chatsdk.R;
import com.chatsdk.activity.CusActionbarActivity;
import com.chatsdk.business.AsyncTaskProgressManager;
import com.chatsdk.business.DownloadFileFromServer;
import com.chatsdk.business.ProgressManager;
import com.chatsdk.business.UploadFileToServer;
import com.chatsdk.business.UserManager;
import com.chatsdk.common.ColorGenerator;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.Utils;
import com.chatsdk.database.model.AzContact;
import com.chatsdk.database.model.IMMessage;
import com.chatsdk.service.NotifyService;
import com.chatsdk.view.circleprogress.DonutProgress;

public class FileSendHolderNotLast extends BaseHolder {
    private TextView tvTime, tvMessage, tvName;
    private ImageView imvStatusSend, imvBroadcast;
    private View btnResend;
    private DonutProgress uploadProgress;
    private View vUpload;
    private ImageView btnOpen;
    private TextView tvTypeFile;
    Timer timer = new Timer();
    Handler handler = new Handler();
    private Context mContext;

    @SuppressLint("InflateParams")
    public FileSendHolderNotLast(Context context, LayoutInflater inflater) {
        mContext = context;
        if (AzOptions.CODE_TYPE == 0) {
            view = inflater.inflate(R.layout.chatsdk_row_file_send_not_last, null);
        }
        if (AzOptions.CODE_TYPE == 1) {
            view = inflater.inflate(R.layout.emma_row_file_send, null);
            imvBroadcast = (ImageView) view.findViewById(R.id.imv_broadcast);
        }
        tvTime = (TextView) view.findViewById(R.id.tv_time);
        tvName = (TextView) view.findViewById(R.id.tv_name);
        tvMessage = (TextView) view.findViewById(R.id.tv_message);
        tvMessage.setMaxWidth(Common.maxWidthBubbleChatSticker);
        imvStatusSend = (ImageView) view.findViewById(R.id.im_status_sent);
        btnResend = view.findViewById(R.id.btn_resend);
        vUpload = view.findViewById(R.id.v_pr_upload);
        btnOpen = (ImageView) view.findViewById(R.id.im_open_file);
        uploadProgress = (DonutProgress) view.findViewById(R.id.pr_upload);
        tvTypeFile = (TextView) view.findViewById(R.id.tv_type_file);
        tvTypeFile.setMaxWidth(Common.maxWidthBubbleChatSticker);

        if (AzOptions.CODE_TYPE == 1) {
            View vFile = view.findViewById(R.id.v_file);
            LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) vFile.getLayoutParams();
            params.width = Common.smallWidthBubbleChatPicture;
            params.height = Common.smallWidthBubbleChatPicture * 2 / 3;
            vFile.setLayoutParams(params);
        }

        view.setTag(this);
    }

    @Override
    public void setMessage(final IMMessage message) {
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
        tvTime.setText(message.getShortDate());
        tvMessage.setText(message.getText());

        String type = "";
        try {
            if (message.getText() != null) {
                String[] strArray = message.getText().split("\\.");
                if (strArray != null && strArray.length > 0) {
                    type = strArray[strArray.length - 1] + " file";
                }
            }
        } catch (Exception e) {
        }
        int size = message.getFileSize();
        String strSize = "";
        if (size / 1024 < 1) {
            strSize = String.format("%.2f", (float) size) + "KB";
        } else {
            float fsize = (float) size / 1024;
            strSize = String.format("%.2f", fsize) + "MB";
        }
        tvTypeFile.setText(type + " - " + strSize);

        // kiem tra xem da download chua
        if (message.getIsDownloadFile() == 0) {
            // chua download
            btnOpen.setImageResource(R.drawable.chatsdk_ic_download_file);
        } else if (message.getIsDownloadFile() == 1) {
            // da download
            btnOpen.setImageResource(R.drawable.chatsdk_ic_open_file);
        }

        if (ProgressManager.getInstance().containProgress(message.getMsgId())) {
            imvStatusSend.setVisibility(View.GONE);
            uploadProgress.setVisibility(View.VISIBLE);
            btnOpen.setVisibility(View.GONE);
            TimerTask timerTask = new TimerTask() {

                @Override
                public void run() {
                    handler.post(new Runnable() {

                        @Override
                        public void run() {
                            if (ProgressManager.getInstance().containProgress(message.getMsgId())) {
                                uploadProgress.setVisibility(View.VISIBLE);
                                vUpload.setVisibility(View.VISIBLE);
                                imvStatusSend.setVisibility(View.GONE);
                                btnOpen.setVisibility(View.GONE);
                                int progress = ProgressManager.getInstance().getProgressByMsgid(message.getMsgId());
                                Log.i("TAG", "Running progress: messageId=" + message.getMsgId() + " progress="
                                        + progress + "%");
                                uploadProgress.setProgress(progress);
                                if (progress == 100) {
                                    message.setState(Constant.MESSAGE_SENDING);
                                    Common.messageDb.updateMessageState(message);
                                    ProgressManager.getInstance().removeProgressByMsgid(message.getMsgId());
                                    uploadProgress.setVisibility(View.GONE);
                                    vUpload.setVisibility(View.GONE);
                                    imvStatusSend.setVisibility(View.VISIBLE);
                                    btnOpen.setVisibility(View.VISIBLE);
                                    if (timer != null) {
                                        timer.cancel();
                                        timer.purge();
                                    }
                                }
                            } else {
                                uploadProgress.setVisibility(View.GONE);
                                vUpload.setVisibility(View.GONE);
                                imvStatusSend.setVisibility(View.VISIBLE);
                                btnOpen.setVisibility(View.VISIBLE);
                            }
                        }
                    });
                }
            };
            if (timer != null) {
                timer.cancel();
                timer.purge();
            }
            timer = new Timer();
            timer.schedule(timerTask, 0, 100);
        }

        setStatusSend(message);
        // imvFile.setMaxWidth(Common.largerWidthBubbleChatPicture);

        getContent().setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    List<String> lstPermissions = new ArrayList<>();
                    if (ContextCompat.checkSelfPermission(mContext,
                            Manifest.permission.READ_EXTERNAL_STORAGE)
                            != PackageManager.PERMISSION_GRANTED) {
                        lstPermissions.add(Manifest.permission.READ_EXTERNAL_STORAGE);
                    }

                    if (ContextCompat.checkSelfPermission(mContext,
                            Manifest.permission.WRITE_EXTERNAL_STORAGE)
                            != PackageManager.PERMISSION_GRANTED) {
                        lstPermissions.add(Manifest.permission.WRITE_EXTERNAL_STORAGE);
                    }

                    if (lstPermissions.size() > 0) {
                        String[] permissions = new String[lstPermissions.size()];
                        for (int i = 0; i < lstPermissions.size(); i++) {
                            permissions[i] = lstPermissions.get(i);
                        }
                        ActivityCompat.requestPermissions((CusActionbarActivity) mContext, permissions, 100);
                        return;
                    }
                }

                if (message != null) {
                    // xu ly su kien khi click vao
                    File file = new File(Utils.getAppSubDirectory(Common.context, Constant.FILE), message.getText());
                    if (file.exists()) {
                        if (message.getPath().equals(message.getFileUrl())) {
                            message.setPath(file.getAbsolutePath());
                            message.setIsDownloadFile(1);
                            Common.messageDb.updateMessageDownloadState(message);
                        }
                    }
                    Log.i("TAG", "Open file: path=" + message.getPath());
                    // kiem tra xem da download chua
                    if (message.getIsDownloadFile() == 0) {
                        // chua download
                        // run download
                        if (!ProgressManager.getInstance().containProgress(message.getMsgId())) {
                            Log.i("TAG", "FileToHolder: Chua download, bat dau download");
                            DownloadFileFromServer downloadFileFromServer = new DownloadFileFromServer(message);
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.HONEYCOMB) {
                                downloadFileFromServer.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);
                            } else {
                                downloadFileFromServer.execute();
                            }
                            AsyncTaskProgressManager.getInstance().putAsyncTaskByMsgid(message.getMsgId(),
                                    downloadFileFromServer);
                            download(message);
                        }
                    } else if (message.getIsDownloadFile() == 1) {
                        // da download
                        if (file.exists()) {
                            // open file
                            Utils.openFile(file.getAbsolutePath());
                        } else {
                            // chuyen trang thai ve chua download
                            // thong bao file khong ton tai
                            message.setIsDownloadFile(0);
                            NotifyService.notifyDownloadComplete(message.getMsgId(), message.getIsDownloadFile());
                            Common.messageDb.updateMessageDownloadState(message);
                            vUpload.setVisibility(View.GONE);
                            btnOpen.setVisibility(View.VISIBLE);
                            btnOpen.setImageResource(R.drawable.chatsdk_ic_download_file);
                            Utils.reportMessage(Common.context,
                                    Common.context.getString(R.string.chatsdk_file_not_found_download_again));
                        }
                    } else if (message.getIsDownloadFile() == 2)
                        Utils.openFile(message.getPath());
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
                }
            }
        });
    }

    private void setStatusSend(IMMessage message) {
        btnResend.setVisibility(View.GONE);
        uploadProgress.setVisibility(View.GONE);
        vUpload.setVisibility(View.GONE);
        btnOpen.setVisibility(View.VISIBLE);

        switch (message.getState()) {
            case Constant.MESSAGE_UP_DOWNLOAD: {
                imvStatusSend.setVisibility(View.GONE);
                uploadProgress.setVisibility(View.VISIBLE);
                btnOpen.setVisibility(View.GONE);
            }
            break;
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

    private void download(final IMMessage message) {
        timer = new Timer();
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
                            btnOpen.setVisibility(View.GONE);
                            int progress = ProgressManager.getInstance().getProgressByMsgid(message.getMsgId());
                            Log.i("TAG", "Running progress: messageId=" + message.getMsgId() + " progress=" + progress
                                    + "%");
                            uploadProgress.setProgress(progress);
                            if (progress == 100) {
                                ProgressManager.getInstance().removeProgressByMsgid(message.getMsgId());
                                uploadProgress.setVisibility(View.GONE);
                                vUpload.setVisibility(View.GONE);
                                btnOpen.setVisibility(View.VISIBLE);

                                // set message downloaded
                                btnOpen.setImageResource(R.drawable.chatsdk_ic_open_file);
                                try {
                                    message.setIsDownloadFile(1);
                                    Common.messageDb.updateMessageDownloadState(message);
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }

                                if (timer != null) {
                                    timer.cancel();
                                    timer.purge();
                                }

                                File file = new File(Utils.getAppSubDirectory(Common.context, Constant.FILE), message.getText());
                                Utils.reportMessage(mContext, mContext.getString(R.string.chatsdk_done_download, file.getAbsolutePath()));
                            }
                        } else {
                            uploadProgress.setVisibility(View.GONE);
                            vUpload.setVisibility(View.GONE);
                            btnOpen.setVisibility(View.VISIBLE);
                        }
                    }
                });
            }
        };
        if (timer != null) {
            timer.cancel();
            timer.purge();
        }
        timer = new Timer();
        timer.schedule(timerTask, 0, 100);
    }
}
