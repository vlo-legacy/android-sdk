package com.chatsdk.activity;

import java.util.ArrayList;
import java.util.List;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Shader;
import android.graphics.drawable.BitmapDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.ImageView;

import com.chatsdk.R;
import com.chatsdk.adapter.ListThemeAdapter;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.DataHandler;
import com.chatsdk.common.LocalImageLoader;
import com.chatsdk.common.Utils;
import com.chatsdk.sephiroth.widget.HListView;
import com.chatsdk.universalimageloader.core.assist.FailReason;
import com.chatsdk.universalimageloader.core.listener.ImageLoadingListener;

public class BackGroundActivity extends CusActionbarActivity implements ListThemeAdapter.ThemeClickListener {
    private HListView mListView;
    private ListThemeAdapter mAdapter;
    private static String LOAD_THEME = "load_theme";
    private List<String> backgrounds;
    private String backgroundSelected;
    private int mUserId = 0, chatType = 0;
    private ImageView imvBackground;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.chatsdk_activity_background);

        imvBackground = (ImageView) findViewById(R.id.imv_background);

        getSupportActionBar().setTitle(R.string.chatsdk_background);

        initListenerView();

        mUserId = getIntent().getIntExtra("userId", 0);
        chatType = getIntent().getIntExtra("chatType", Constant.CHAT_TYPE_PRIVATE);


        backgroundSelected = Utils.getBackground(mUserId, chatType);
        setBackground(backgroundSelected);
        loadTheme();
    }

    private void initListenerView() {
        findViewById(R.id.btn_set_theme).setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View arg0) {
                // save to db
                if (backgroundSelected != null) {
                    Utils.setBackground(mUserId, chatType, backgroundSelected);
                }
                Intent returnIntent = new Intent();
                setResult(RESULT_OK, returnIntent);
                finish();
            }
        });
    }

    private void loadTheme() {
        Object[] params = new Object[1];
        params[0] = LOAD_THEME;
        DataHandler dataHandler = new DataHandler(this, this);
        dataHandler.execute(params);
    }

    private void doLoadTheme() {
        backgrounds = new ArrayList<>();
        for (int i = 0; i <= Constant.Backgrounds.backgroundDefault.length - 1; i++) {
            String theme = "drawable://" + Constant.Backgrounds.backgroundDefault[i];
            backgrounds.add(theme);
        }
    }

    private void doneLoadTheme() {
        mListView = (HListView) findViewById(R.id.lv_background);
        mListView.setOverScrollMode(HListView.OVER_SCROLL_ALWAYS);
        mAdapter = new ListThemeAdapter(getBaseContext(), backgrounds, this);
        mListView.setAdapter(mAdapter);
        setSelection();
    }

    @Override
    public void start() {

    }

    @Override
    public void doWork(Object... params) {
        String strAction = (String) params[0];
        if (strAction.equals(LOAD_THEME)) {
            doLoadTheme();
        }
    }

    @Override
    public void end(Object[] params) {
        String strAction = (String) params[0];
        if (strAction.equals(LOAD_THEME)) {
            doneLoadTheme();
        }
    }

    @Override
    public void onThemeSelect(String theme) {
        backgroundSelected = theme;
        if (imvBackground != null)
            setBackground(theme);
    }

    public void setBackground(String theme) {
        LocalImageLoader.getInstance().loadImage(theme, new ImageLoadingListener() {

            @Override
            public void onLoadingStarted(String imageUri, View view) {
            }

            @Override
            public void onLoadingFailed(String imageUri, View view, FailReason failReason) {
            }

            @Override
            public void onLoadingComplete(String imageUri, View view, Bitmap loadedImage) {
                if (loadedImage == null)
                    return;
                Log.i("TAG", "set theme successfully");
                BitmapDrawable tileBitmap = new BitmapDrawable(getResources(), Bitmap.createScaledBitmap(loadedImage,
                        Common.screenSize.x, Common.screenSize.y, false));
                tileBitmap.setTileModeXY(Shader.TileMode.REPEAT, Shader.TileMode.REPEAT);
                imvBackground.setImageDrawable(tileBitmap);
            }

            @Override
            public void onLoadingCancelled(String imageUri, View view) {
            }
        });
    }

    private void setSelection() {
        try {
            for (final String theme : backgrounds) {
                if (backgroundSelected.equals(theme)) {
                    mListView.postDelayed(new Runnable() {

                        @Override
                        public void run() {
                            mAdapter.setItemSelected(backgrounds.indexOf(theme));
                            mListView.requestFocusFromTouch();
                            mListView.setSelection(backgrounds.indexOf(theme));
                            return;
                        }
                    }, 200);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int menuItemId = item.getItemId();
        if (menuItemId == android.R.id.home) {
            onBackPressed();
        }

        return true;
    }
}
