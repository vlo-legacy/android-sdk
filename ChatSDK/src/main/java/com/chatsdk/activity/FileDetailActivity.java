package com.chatsdk.activity;

import android.content.Intent;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.chatsdk.AzStackClient;
import com.chatsdk.R;
import com.chatsdk.business.AsyncTaskProgressManager;
import com.chatsdk.business.DownloadFileFromServer;
import com.chatsdk.business.ProgressManager;
import com.chatsdk.business.UserManager;
import com.chatsdk.common.AudioUtils;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.DataHandler;
import com.chatsdk.common.Utils;
import com.chatsdk.database.model.AzContact;
import com.chatsdk.database.model.Conversation;
import com.chatsdk.database.model.IMFile;
import com.chatsdk.database.model.IMMessage;
import com.chatsdk.service.NotifyService;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

public class FileDetailActivity extends CusActionbarActivity {
    private static final String ACTION_GET_ALL_FILE = "get_all_file";

    private ImageView imAvatar, imIconFile, imPhoto;
    private View vLoadingDownload, vAudio, vFile;
    private TextView tvName, tvTime, tvFileName, tvFileSize, tvShareIn, tvTimeAudio, tvStorage;
    private Timer timer;
    private Handler handler;
    private TimerTask timerTask;
    private ImageView imvPlay;
    private ProgressBar prAudio;

    private AzContact fromContact;
    private ArrayList<IMFile> lstMessagePhoto = new ArrayList<>();
    private IMMessage imMessage;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.azstack_activity_file_detail);

        getSupportActionBar().setTitle(R.string.chatsdk_file_details);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        vFile = findViewById(R.id.v_file);
        vAudio = findViewById(R.id.v_audio);
        vLoadingDownload = findViewById(R.id.pr_download);
        imAvatar = (ImageView) findViewById(R.id.im_avatar);
        imIconFile = (ImageView) findViewById(R.id.im_icon_file);
        imPhoto = (ImageView) findViewById(R.id.im_photo);
        tvName = (TextView) findViewById(R.id.tv_name);
        tvTime = (TextView) findViewById(R.id.tv_time);
        tvFileName = (TextView) findViewById(R.id.tv_file_name);
        tvFileSize = (TextView) findViewById(R.id.tv_file_size);
        tvShareIn = (TextView) findViewById(R.id.tv_share_in);
        tvTimeAudio = (TextView) findViewById(R.id.tv_time_audio);
        imvPlay = (ImageView) findViewById(R.id.im_play);
        prAudio = (ProgressBar) findViewById(R.id.progressbar);
        tvStorage = (TextView) findViewById(R.id.tv_storate);

        final IMFile imFile = getIntent().getParcelableExtra("message");
        Log.e("photo size", lstMessagePhoto.size() + "");

        if (imFile != null) {
            imMessage = new IMMessage();
            imMessage.setMsgId(imFile.getMsgId());
            imMessage.setDuration(imFile.getDuration());
            imMessage.setPath(imFile.getPath());
            imMessage.setText(imFile.getText());
            imMessage.setToUserId(imFile.getToUserId());
            imMessage.setFileUrl(imFile.getFileUrl());

            if (imFile.getFileType() == IMFile.FILE_TYPE_IMAGE) {
                imPhoto.setVisibility(View.VISIBLE);
                imIconFile.setVisibility(View.GONE);
                Utils.displayPhoto(this, imFile.getFileUrl(), imPhoto);
                vAudio.setVisibility(View.GONE);
                vFile.setVisibility(View.VISIBLE);
            } else if (imFile.getFileType() == IMFile.FILE_TYPE_FILE) {
                imIconFile.setVisibility(View.VISIBLE);
                vAudio.setVisibility(View.GONE);
                vFile.setVisibility(View.VISIBLE);
            } else if (imFile.getFileType() == IMFile.FILE_TYPE_AUDIO) {
                vAudio.setVisibility(View.VISIBLE);
                vFile.setVisibility(View.GONE);
            }

            File file = new File(Utils.getAppSubDirectory(Common.context, Constant.FILE), imFile.getText());
            if (file.exists()) {
                imIconFile.setImageResource(R.drawable.emma_ic_file);
                tvStorage.setText(file.getAbsolutePath());
                tvStorage.setVisibility(View.VISIBLE);
                if (imFile.getPath().equals(imFile.getFileUrl())) {
                    imFile.setPath(file.getAbsolutePath());
                    imFile.setIsDownloadFile(1);
                    Common.messageDb.updateFileDownloadState(imFile);
                }
            } else {
                imIconFile.setImageResource(R.drawable.emma_ic_download);
                imFile.setIsDownloadFile(0);
                imFile.setPath(imFile.getFileUrl());
                Common.messageDb.updateFileDownloadState(imFile);
            }

            int fromId = imFile.getFromUserId();
            if (imFile.getChatType() == Constant.CHAT_TYPE_GROUP)
                fromId = imFile.getSenderId();
            fromContact = UserManager.getInstance().getContactUserId(fromId);
            tvName.setText(fromContact.getName());
            Utils.displayAvatar(this, fromContact, imAvatar);

            tvTime.setText(Utils.getConversationTime(imFile.getDatetime(), this));

            String type = "";
            try {
                if (imFile.getText() != null) {
                    String[] strArray = imFile.getText().split("\\.");
                    if (strArray != null && strArray.length > 0) {
                        type = strArray[strArray.length - 1] + " file";
                    }
                }
            } catch (Exception e) {
            }
            int size = imFile.getFileSize();
            String strSize = "";
            if (size / 1024 < 1) {
                strSize = String.format("%.2f", (float) size) + "KB";
            } else {
                float fsize = (float) size / 1024;
                strSize = String.format("%.2f", fsize) + "MB";
            }
            if (size > 0)
                type = type + " - " + strSize;

            if (imFile.getFileType() == IMFile.FILE_TYPE_AUDIO) {
                tvFileName.setText(R.string.chatsdk_audio);
                getSupportActionBar().setTitle(R.string.chatsdk_audio);
                tvFileSize.setText(imFile.getText());
                tvTimeAudio.setText(imFile.getText());
                prAudio.setProgress(0);
            } else {
                tvFileName.setText(imFile.getText());
                getSupportActionBar().setTitle(imFile.getText());
                tvFileSize.setText(type);
            }

            Conversation conversation = Common.messageDb.getConversationByUserId(imFile.getFromUserId() == Common.userId ? imFile.getToUserId() : imFile.getFromUserId(), imFile.getChatType());
            if (conversation != null)
                tvShareIn.setText(getString(R.string.chatsdk_share_in, conversation.getName()));

            imAvatar.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    AzStackClient.getInstance().getUserListener().viewUserInfo(fromContact.getAzStackUserId());
                }
            });

            tvName.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    AzStackClient.getInstance().getUserListener().viewUserInfo(fromContact.getAzStackUserId());
                }
            });

            vAudio.setOnClickListener(new View.OnClickListener() {

                @Override
                public void onClick(View arg0) {
                    if (!imFile.isPlayed()) {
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
                            Utils.reportMessage(getBaseContext(), getString(R.string.chatsdk_play_multi_voice_error));
                        }
                    } else {
                        // Stop audio
                        AudioUtils.stopAudio(imMessage, tvTimeAudio, imvPlay, prAudio, timer);
                    }
                }
            });

            vFile.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if (lstMessagePhoto.size() == 0) {
                        return;
                    }
                    if (imFile.getFileType() == IMFile.FILE_TYPE_IMAGE) {
                        Utils.log("FileDetail: display photo");
//                        Utils.displayImageMesage(getBaseContext(), message.getPath());
                        Intent intent = new Intent(FileDetailActivity.this, ViewPagerPhotoActivity.class);
                        intent.putExtra("currentPhoto", imFile.getMsgId());
                        ArrayList<IMMessage> lstMessage = new ArrayList<>();
                        for (IMFile file : lstMessagePhoto) {
                            IMMessage message = new IMMessage();
                            message.setMsgId(file.getMsgId());
                            message.setPath(file.getPath());
                            message.setFileUrl(file.getFileUrl());
                            message.setText(file.getText());
                            lstMessage.add(message);
                        }
                        intent.putParcelableArrayListExtra("listPhoto", lstMessage);
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(intent);
                    } else {
                        File file = new File(Utils.getAppSubDirectory(Common.context, Constant.FILE), imFile.getText());
                        if (file.exists()) {
                            if (imFile.getPath().equals(imFile.getFileUrl())) {
                                imFile.setPath(file.getAbsolutePath());
                                imFile.setIsDownloadFile(1);
                                Common.messageDb.updateFileDownloadState(imFile);
                            }
                        } else {
                            imFile.setIsDownloadFile(0);
                            imFile.setPath(imFile.getFileUrl());
                            Common.messageDb.updateFileDownloadState(imFile);
                        }

                        if (imFile.getIsDownloadFile() == 0) {
                            Utils.log("FileDetail: chua download");
                            // chua download
                            // run download
                            if (!ProgressManager.getInstance().containProgress(imFile.getMsgId())) {
                                Utils.log("FileDetail: Chua download, bat dau download");
                                DownloadFileFromServer downloadFileFromServer = new DownloadFileFromServer(imMessage);
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.HONEYCOMB) {
                                    downloadFileFromServer.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);
                                } else {
                                    downloadFileFromServer.execute();
                                }
                                AsyncTaskProgressManager.getInstance().putAsyncTaskByMsgid(imFile.getMsgId(),
                                        downloadFileFromServer);
                                download(imFile);
                            }
                        } else if (imFile.getIsDownloadFile() == 1) {
                            Utils.log("FileDetail: da download");
                            // da download
                            // fai check xem file co ton tai khong
                            if (file.exists()) {
                                // open file
                                Utils.openFile(file.getAbsolutePath());
                            } else {
                                // chuyen trang thai ve chua download
                                // thong bao file khong ton tai
                                imFile.setIsDownloadFile(0);
                                NotifyService.notifyDownloadComplete(imFile.getMsgId(), imFile.getIsDownloadFile());
                                Common.messageDb.updateFileDownloadState(imFile);
                                vLoadingDownload.setVisibility(View.GONE);
                                imIconFile.setVisibility(View.VISIBLE);
                                imIconFile.setImageResource(R.drawable.emma_ic_download);
                                Utils.reportMessage(Common.context,
                                        Common.context.getString(R.string.chatsdk_file_not_found_download_again));
                            }
                        } else if (imFile.getIsDownloadFile() == 2)
                            Utils.openFile(imFile.getPath());
                    }
                }
            });
        }

        getAllFile();
    }

    @Override
    public void onPause() {
        super.onPause();
        if (timer != null) {
            timer.cancel();
            timer.purge();
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            onBackPressed();
        }
        return true;
    }

    private void download(final IMFile message) {
        timer = new Timer();
        handler = new Handler();
        timerTask = new TimerTask() {

            @Override
            public void run() {
                handler.post(new Runnable() {

                    @Override
                    public void run() {
                        if (ProgressManager.getInstance().containProgress(message.getMsgId())) {
                            vLoadingDownload.setVisibility(View.VISIBLE);
                            imIconFile.setVisibility(View.GONE);
                            int progress = ProgressManager.getInstance().getProgressByMsgid(message.getMsgId());
                            if (progress == 100) {
                                ProgressManager.getInstance().removeProgressByMsgid(message.getMsgId());
                                vLoadingDownload.setVisibility(View.GONE);
                                imIconFile.setVisibility(View.VISIBLE);
                                // set message downloaded
                                imIconFile.setImageResource(R.drawable.emma_ic_file);
                                try {
                                    message.setIsDownloadFile(1);
                                    Common.messageDb.updateFileDownloadState(message);
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }

                                if (timer != null) {
                                    timer.cancel();
                                    timer.purge();
                                }

                                File file = new File(Utils.getAppSubDirectory(Common.context, Constant.FILE), message.getText());
                                Utils.reportMessage(getBaseContext(), getString(R.string.chatsdk_done_download, file.getAbsolutePath()));
                                tvStorage.setText(file.getAbsolutePath());
                                tvStorage.setVisibility(View.VISIBLE);
                            }
                        } else {
                            vLoadingDownload.setVisibility(View.GONE);
                            imIconFile.setVisibility(View.VISIBLE);
                        }
                    }
                });
            }
        };
        timer.schedule(timerTask, 0, 100);
    }

    private void getAllFile() {
        Object[] params = new Object[2];
        params[0] = ACTION_GET_ALL_FILE;
        DataHandler dataHandler = new DataHandler(this, this);
        dataHandler.execute(params);
    }

    private void doGetAllFile() {
        List<IMFile> allMessages = Common.messageDb.getAllFile();
        for (int i = 0; i < allMessages.size(); i++) {
            if (allMessages.get(i).getType() == Constant.TYPE_PICTURE_SENT ||
                    allMessages.get(i).getType() == Constant.TYPE_PICTURE_INCOME ||
                    allMessages.get(i).getType() == Constant.TYPE_PICTURE_URL) {
                lstMessagePhoto.add(allMessages.get(i));
            }
        }
    }

    @Override
    public void doWork(Object... params) {
        String action = (String) params[0];
        if (action.equals(ACTION_GET_ALL_FILE)) {
            doGetAllFile();
        }
    }

    @Override
    public void end(Object[] params) {
    }
}
