package com.chatsdk.activity;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;

import com.chatsdk.AzStackClient;
import com.chatsdk.R;
import com.chatsdk.adapter.ViewPagerAdapter;
import com.chatsdk.common.CallBack;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.DataHandler;
import com.chatsdk.common.Utils;
import com.chatsdk.database.model.IMMessage;
import com.chatsdk.sephiroth.imagezoom.ImageViewTouch;
import com.chatsdk.view.CusViewPager;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Created by VuVan on 05/05/2016.
 */
public class ViewPagerPhotoActivity extends CusActionbarActivity implements CallBack {
    private CusViewPager viewPagerPhoto;
    private ArrayList<IMMessage> lstPhoto;
    private ViewPagerAdapter viewPagerAdapter;
    private FrameLayout btnBack, btnDownload;
    private View headerView;

    private int msgPhotoId;
    private String filePath = "";
    private String localPath = "";
    private int chatType = 0;
    private int userId;
    private CountDownTimer countDownTimer;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.azstack_activity_view_pager_photo);

        Intent intent = getIntent();

        chatType = intent.getIntExtra("chatType", 0);
        userId = intent.getIntExtra("userId", 0);
        msgPhotoId = intent.getIntExtra("currentPhoto", 0);
        if (chatType == 1) {
            lstPhoto = (ArrayList<IMMessage>) Common.messageDb.
                    getPhotoByUserId(userId, Constant.CHAT_TYPE_PRIVATE);

        } else if (chatType == 2) {
            lstPhoto = (ArrayList<IMMessage>) Common.messageDb.
                    getPhotoByUserId(userId, Constant.CHAT_TYPE_GROUP);
        } else if (chatType == 3) {
            for (int i = 0; i < ChatRoomActivity.lstMessages.size(); i++) {
                if (ChatRoomActivity.lstMessages.get(i).getType() == Constant.TYPE_PICTURE_SENT ||
                        ChatRoomActivity.lstMessages.get(i).getType() == Constant.TYPE_PICTURE_INCOME ||
                        ChatRoomActivity.lstMessages.get(i).getType() == Constant.TYPE_PICTURE_URL) {
                    lstPhoto.add(ChatRoomActivity.lstMessages.get(i));
                }
            }

        } else if (chatType == 4) {
            lstPhoto = (ArrayList<IMMessage>) Common.messageDb.
                    getPhotoByUserId(userId, Constant.CHAT_TYPE_BROADCAST);
        } else {
            lstPhoto = intent.getParcelableArrayListExtra("listPhoto");
        }

        initControl();
        startTimerHideHeaderView();
    }

    private void startTimerHideHeaderView() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        countDownTimer = new CountDownTimer(2000, 1000) {

            @Override
            public void onTick(long millisUntilFinished) {

            }

            @Override
            public void onFinish() {
                headerView.setVisibility(View.GONE);
            }
        };
        countDownTimer.start();
    }

    private void initControl() {
        headerView = findViewById(R.id.v_header);
        viewPagerPhoto = (CusViewPager) findViewById(R.id.view_pager);
        viewPagerAdapter = new ViewPagerAdapter(this, lstPhoto, new ViewPagerAdapter.DownloadListener() {
            @Override
            public void downloadClick(int position, String filePaths) {
                filePath = filePaths;
                downloadFile();
            }

            @Override
            public void disEnableViewPager(final ImageViewTouch image) {
                image.setOnTouchListener(new View.OnTouchListener() {
                    @Override
                    public boolean onTouch(View v, MotionEvent event) {
                        image.onTouch(event, viewPagerPhoto);
                        return true;
                    }
                });
            }

            @Override
            public void tabHintHeader() {
                if (headerView.getVisibility() == View.VISIBLE) {
                    headerView.setVisibility(View.GONE);
                } else {
                    headerView.setVisibility(View.VISIBLE);
                    startTimerHideHeaderView();
                }
            }

        });
        viewPagerPhoto.setAdapter(viewPagerAdapter);

        for (int i = 0; i < lstPhoto.size(); i++) {
            if (lstPhoto.get(i).getMsgId() == msgPhotoId) {
                viewPagerPhoto.setCurrentItem(i);
            }
        }

        btnBack = (FrameLayout) findViewById(R.id.btn_home);
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        btnDownload = (FrameLayout) findViewById(R.id.btn_download);
        btnDownload.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (Utils.checkNetwork(getBaseContext())) {
                    try {
                        filePath = lstPhoto.get(viewPagerPhoto.getCurrentItem()).getPath();
                        downloadFile();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } else {
                    Utils.reportMessage(getBaseContext(), getString(R.string.chatsdk_no_connection));
                }
            }
        });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           String permissions[], int[] grantResults) {
        boolean isGranted = false;
        if (grantResults.length > 0) {
            for (int i = 0; i < grantResults.length; i++) {
                if (grantResults[i] != PackageManager.PERMISSION_GRANTED) {
                    isGranted = false;
                    break;
                } else {
                    isGranted = true;
                }
            }
        }
        switch (requestCode) {
            case 100:
                if (isGranted) {
                    downloadFile();
                }
                break;
        }
    }

    private void downloadFile() {
        //check permission
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            List<String> lstPermissions = new ArrayList<>();
            if (ContextCompat.checkSelfPermission(this,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                lstPermissions.add(Manifest.permission.WRITE_EXTERNAL_STORAGE);
            }

            if (lstPermissions.size() > 0) {
                String[] permissions = new String[lstPermissions.size()];
                for (int i = 0; i < lstPermissions.size(); i++) {
                    permissions[i] = lstPermissions.get(i);
                }
                ActivityCompat.requestPermissions(this, permissions, 100);
                return;
            }
        }

        if (filePath != null && filePath.length() > 0) {
            String filename = System.currentTimeMillis() + ".jpg";
            String[] s = filePath.split("/");
            if (s.length > 0) {
                filename = s[s.length - 1];
            }
            if (!filename.endsWith(".jpg")) {
                filename += ".jpg";
            }
            localPath = Utils.getAppSubDirectory(this, Constant.PICTURES) + "/" + filename;
            DataHandler handler = new DataHandler(this, this);
            handler.execute(new Object[]{});
        }
    }

    public static void doDownloadFile(Context context, String filepath, String localPath) {
        File file = new File(localPath);
        if (!file.exists()) {
            Utils.downloadFile(localPath, filepath);
        }
    }

    public static void doneDownloadFile(Context context, String filepath, String localPath) {
        Utils.reportMessage(
                context,
                context.getString(R.string.chatsdk_done_download, AzStackClient.getInstance().getAppName() + "/"
                        + Constant.PICTURES));
        Utils.scanMedia(localPath, context);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
    }

    @Override
    public void start() {
        showProgressDialog(R.string.chatsdk_loading);
    }

    @Override
    public void doWork(Object... params) {
        doDownloadFile(this, filePath, localPath);
    }

    @Override
    public void end(Object[] params) {
        dismissProgressDialog();
        doneDownloadFile(this, filePath, localPath);
    }
}
