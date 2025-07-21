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
import com.chatsdk.business.UserManager;
import com.chatsdk.common.ColorGenerator;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.Utils;
import com.chatsdk.database.model.AzContact;
import com.chatsdk.database.model.IMMessage;
import com.chatsdk.service.NotifyService;
import com.chatsdk.view.circleprogress.DonutProgressTo;

public class FileToHolderNotLast extends BaseHolder {
    private TextView tvTime;
    private TextView tvMessage, tvName;
    private ImageView btnOpen, imvBroadcast;// open or download
    private DonutProgressTo uploadProgress;
    private View vUpload;
    private TextView tvTypeFile;
    Timer timer;
    Handler handler;
    private Context mContext;

    @SuppressLint("InflateParams")
    public FileToHolderNotLast(Context context, LayoutInflater inflater) {
        this.mContext = context;
        if (AzOptions.CODE_TYPE == 0) {
            view = inflater.inflate(R.layout.azstack_row_file_to, null);
        }
        if (AzOptions.CODE_TYPE == 1) {
            view = inflater.inflate(R.layout.emma_row_file_to, null);
            imvBroadcast = (ImageView) view.findViewById(R.id.imv_broadcast);
        }
        tvTime = (TextView) view.findViewById(R.id.tv_time);
        tvMessage = (TextView) view.findViewById(R.id.tv_message);
        tvMessage.setMaxWidth(Common.maxWidthBubbleChatSticker);
        tvName = (TextView) view.findViewById(R.id.tv_name);
        btnOpen = (ImageView) view.findViewById(R.id.im_open_file);
        vUpload = view.findViewById(R.id.v_pr_upload);
        uploadProgress = (DonutProgressTo) view.findViewById(R.id.pr_upload);
        tvTypeFile = (TextView) view.findViewById(R.id.tv_type_file);
        tvTypeFile.setMaxWidth(Common.maxWidthBubbleChatSticker);
        uploadProgress.setVisibility(View.GONE);
        vUpload.setVisibility(View.GONE);

        if (AzOptions.CODE_TYPE == 1) {
            View vFile = view.findViewById(R.id.v_file);
            LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) vFile.getLayoutParams();
            params.width = Common.screenSize.x * 6 / 10;
            params.height = Common.screenSize.x * 4 / 10;
            vFile.setLayoutParams(params);
        }

        view.setTag(this);
    }

    @Override
    public void setMessage(final IMMessage message) {
        if (AzOptions.CODE_TYPE == 0) {
            if (message.getChatType() == Constant.CHAT_TYPE_GROUP || message.getChatType() == Constant.CHAT_TYPE_ROOM) {
                int userId = message.getSenderId();
                AzContact contact = UserManager.getInstance().getContactUserId(userId);
                if (contact != null) {
                    tvName.setText(contact.getName());
                    tvName.setTextColor(ColorGenerator.DEFAULT.getColorByIndex(userId));
                }
            }
        } else if (AzOptions.CODE_TYPE == 1) {
            int userId = message.getFromUserId();
            if (message.getChatType() == Constant.CHAT_TYPE_GROUP || message.getChatType() == Constant.CHAT_TYPE_ROOM)
                userId = message.getSenderId();
            AzContact contact = UserManager.getInstance().getContactUserId(userId);
            if (contact != null) {
                tvName.setText(contact.getName());
                tvName.setTextColor(ColorGenerator.DEFAULT.getColorByIndex(userId));
            }

//            if(message.getBroadcastId() > 0){
//                imvBroadcast.setVisibility(View.VISIBLE);
//            }else{
//                imvBroadcast.setVisibility(View.GONE);
//            }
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
            btnOpen.setImageResource(R.drawable.azstack_ic_download_file);
        } else if (message.getIsDownloadFile() == 1) {
            // da download
            btnOpen.setImageResource(R.drawable.azstack_ic_open_file);
        }

        getContent().setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                //check quen truoc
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
                        // fai check xem file co ton tai khong
                        File file = new File(Utils.getAppSubDirectory(Common.context, Constant.FILE), message.getText());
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
                            btnOpen.setImageResource(R.drawable.azstack_ic_download_file);
                            Utils.reportMessage(Common.context,
                                    Common.context.getString(R.string.chatsdk_file_not_found_download_again));
                        }
                    }
                }
            }
        });

        if (ProgressManager.getInstance().containProgress(message.getMsgId())) {
            uploadProgress.setVisibility(View.VISIBLE);
            vUpload.setVisibility(View.VISIBLE);
            btnOpen.setVisibility(View.GONE);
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
                                Log.i("TAG", "Running progress: messageId=" + message.getMsgId() + " progress="
                                        + progress + "%");
                                uploadProgress.setProgress(progress);
                                if (progress == 100) {
                                    ProgressManager.getInstance().removeProgressByMsgid(message.getMsgId());
                                    uploadProgress.setVisibility(View.GONE);
                                    vUpload.setVisibility(View.GONE);
                                    btnOpen.setVisibility(View.VISIBLE);

                                    // set message downloaded
                                    btnOpen.setImageResource(R.drawable.azstack_ic_open_file);
                                    try {
                                        // notify download complete
                                        message.setIsDownloadFile(1);
                                        NotifyService.notifyDownloadComplete(message.getMsgId(),
                                                message.getIsDownloadFile());

                                        Common.messageDb.updateMessageDownloadState(message);
                                    } catch (Exception e) {
                                        e.printStackTrace();
                                    }

                                    if (timer != null) {
                                        timer.cancel();
                                        timer.purge();
                                    }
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

        uploadProgress.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View arg0) {
                // stop upload
                try {
                    DownloadFileFromServer downloadFileFromServer = (DownloadFileFromServer) AsyncTaskProgressManager
                            .getInstance().getProgressByMsgid(message.getMsgId());
                    downloadFileFromServer.stop();
                } catch (Exception e) {
                }
            }
        });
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
                                btnOpen.setImageResource(R.drawable.azstack_ic_open_file);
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
        timer.schedule(timerTask, 0, 100);
    }
}
