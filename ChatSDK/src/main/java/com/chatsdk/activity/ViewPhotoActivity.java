package com.chatsdk.activity;

import com.chatsdk.ChatSdkClient;
import com.chatsdk.sephiroth.imagezoom.ImageViewTouch;
import com.chatsdk.sephiroth.imagezoom.ImageViewTouch.OnImageViewTouchSingleTapListener;
import com.chatsdk.sephiroth.imagezoom.ImageViewTouchBase.DisplayType;

import java.io.File;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.ProgressBar;

import com.chatsdk.R;
import com.chatsdk.common.CallBack;
import com.chatsdk.common.Constant;
import com.chatsdk.common.DataHandler;
import com.chatsdk.common.Utils;
import com.chatsdk.universalimageloader.core.DisplayImageOptions;
import com.chatsdk.universalimageloader.core.ImageLoader;
import com.chatsdk.universalimageloader.core.assist.FailReason;
import com.chatsdk.universalimageloader.core.listener.ImageLoadingListener;

public class ViewPhotoActivity extends CusActionbarActivity implements CallBack {

    private ImageViewTouch imPhoto;
    private String filePath = "";
    private boolean isClicked = false;
    private DisplayImageOptions options = new DisplayImageOptions.Builder().cacheInMemory(true).cacheOnDisk(true)
            .resetViewBeforeLoading(true).showImageOnLoading(R.drawable.chatsdk_photo_loading).showImageForEmptyUri(R.drawable.chatsdk_photo_loading)
            .showImageOnFail(R.drawable.chatsdk_photo_loading).resetViewBeforeLoading(true).build();
    private String localPath = "";
    private ProgressBar progressBar;
    private View vHeader;
    private boolean downloadAble = true;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.chatsdk_view_photo);
        progressBar = (ProgressBar) findViewById(R.id.pr_loading);
        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            filePath = extras.getString(Constant.PHOTO_PATH);
        } else if (savedInstanceState != null) {
            filePath = savedInstanceState.getString(Constant.PHOTO_PATH);
        }

        vHeader = findViewById(R.id.v_header);
        View btnBack = findViewById(R.id.btn_home);
        btnBack.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View arg0) {
                finish();
            }
        });
        View btnDownload = findViewById(R.id.btn_download);
        btnDownload.setVisibility(View.VISIBLE);
        btnDownload.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View arg0) {
                if (downloadAble) {
                    if (Utils.checkNetwork(getBaseContext())) {
                        downloadFile();
                    } else {
                        Utils.reportMessage(getBaseContext(), getString(R.string.chatsdk_no_connection));
                    }
                }
            }
        });

        imPhoto = (ImageViewTouch) findViewById(R.id.im_photo);
        imPhoto.setDisplayType(DisplayType.FIT_TO_SCREEN);
        imPhoto.setSingleTapListener(new OnImageViewTouchSingleTapListener() {

            @Override
            public void onSingleTapConfirmed() {
                if (vHeader.getVisibility() == View.VISIBLE) {
                    vHeader.setVisibility(View.GONE);
                } else {
                    vHeader.setVisibility(View.VISIBLE);
                }
            }
        });

        ImageLoader.getInstance().displayImage(filePath, imPhoto, options, new ImageLoadingListener() {

            @Override
            public void onLoadingStarted(String imageUri, View view) {
                // TODO Auto-generated method stub
                progressBar.setVisibility(View.VISIBLE);
            }

            @Override
            public void onLoadingFailed(String imageUri, View view, FailReason failReason) {
                // TODO Auto-generated method stub
                downloadAble = false;
                progressBar.setVisibility(View.GONE);
                finish();
            }

            @Override
            public void onLoadingComplete(String imageUri, View view, Bitmap loadedImage) {
                // TODO Auto-generated method stub
                progressBar.setVisibility(View.GONE);
            }

            @Override
            public void onLoadingCancelled(String imageUri, View view) {
                // TODO Auto-generated method stub
                progressBar.setVisibility(View.GONE);
            }
        });

        CountDownTimer timer = new CountDownTimer(2000, 1000) {

            @Override
            public void onTick(long millisUntilFinished) {

            }

            @Override
            public void onFinish() {
                if (!isClicked) {
                    vHeader.setVisibility(View.GONE);
                }
            }
        };
        timer.start();
    }

    @Override
    public void onSaveInstanceState(Bundle outState) {
        outState.putString(Constant.PHOTO_PATH, filePath);
    }

    public static Intent createShareIntent(String filepath) {
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("image/*");
        Uri uri = Uri.fromFile(new File(filepath));
        shareIntent.putExtra(Intent.EXTRA_STREAM, uri);
        return shareIntent;
    }

    private void downloadFile() {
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
                context.getString(R.string.chatsdk_done_download, ChatSdkClient.getInstance().getAppName() + "/"
                        + Constant.PICTURES));
        Utils.scanMedia(localPath, context);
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
