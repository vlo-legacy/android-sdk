package com.chatsdk.activity;

import com.chatsdk.sephiroth.imagezoom.ImageViewTouch;
import com.chatsdk.sephiroth.imagezoom.ImageViewTouch.OnImageViewTouchSingleTapListener;
import com.chatsdk.sephiroth.imagezoom.ImageViewTouchBase.DisplayType;

import java.io.File;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Bitmap.Config;
import android.net.Uri;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.ProgressBar;

import com.chatsdk.R;
import com.chatsdk.common.CallBack;
import com.chatsdk.common.Constant;
import com.chatsdk.universalimageloader.core.DisplayImageOptions;
import com.chatsdk.universalimageloader.core.ImageLoader;
import com.chatsdk.universalimageloader.core.assist.FailReason;
import com.chatsdk.universalimageloader.core.listener.ImageLoadingListener;

public class ReviewPhotoActivity extends CusActionbarActivity implements CallBack {

    private ImageViewTouch imPhoto;
    private String path = "";
    private String pathExt = "";
    private boolean isClicked = false;
    private DisplayImageOptions options = new DisplayImageOptions.Builder().bitmapConfig(Config.RGB_565)
            .cacheInMemory(true).cacheOnDisk(true).build();
    private ProgressBar progressBar;
    private View vHeader;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        // requestWindowFeature(Window.FEATURE_ACTION_BAR_OVERLAY);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.chatsdk_view_photo);
        progressBar = (ProgressBar) findViewById(R.id.pr_loading);
        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            path = extras.getString("path");
            pathExt = extras.getString("path_ext");
        } else if (savedInstanceState != null) {
            path = savedInstanceState.getString(Constant.PHOTO_PATH);
            pathExt = savedInstanceState.getString("path_ext");
        }

        View btnBack = findViewById(R.id.btn_home);
        btnBack.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View arg0) {
                finish();
            }
        });
        vHeader = findViewById(R.id.v_header);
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

        ImageLoader.getInstance().displayImage(pathExt, imPhoto, options, new ImageLoadingListener() {

            @Override
            public void onLoadingStarted(String imageUri, View view) {
                progressBar.setVisibility(View.VISIBLE);
            }

            @Override
            public void onLoadingFailed(String imageUri, View view, FailReason failReason) {
                progressBar.setVisibility(View.GONE);
                finish();
            }

            @Override
            public void onLoadingComplete(String imageUri, View view, Bitmap loadedImage) {
                progressBar.setVisibility(View.GONE);
            }

            @Override
            public void onLoadingCancelled(String imageUri, View view) {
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
        outState.putString("path", path);
        outState.putString("path_ext", pathExt);
    }

    public static Intent createShareIntent(String filepath) {
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("image/*");
        Uri uri = Uri.fromFile(new File(filepath));
        shareIntent.putExtra(Intent.EXTRA_STREAM, uri);
        return shareIntent;
    }
}
