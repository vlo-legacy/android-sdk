package com.chatsdk.activity;

import java.io.File;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.os.Bundle;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentTransaction;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.ImageView;

import com.chatsdk.AzUI;
import com.chatsdk.R;
import com.chatsdk.common.Constant;
import com.chatsdk.common.Utils;
import com.chatsdk.extralibs.draw.GunDrawFragment;
import com.chatsdk.extralibs.draw.GunDrawImage;
import com.chatsdk.extralibs.draw.GunDrawSessionCommon;

public class GunDrawActivity extends FragmentActivity {
    private GunDrawFragment drawFragment;
    private View btnSend, btnUndo, btnRedo, btnClear;
    private ImageView imColor;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.azstack_gun_draw_activity);

        initActionbar();
        initComponentView();
        initListenerView();

        GunDrawSessionCommon.name = String.valueOf(System.currentTimeMillis());
        GunDrawSessionCommon.file = new File(Utils.getAppSubDirectory(getBaseContext(), Constant.DRAWS),
                GunDrawSessionCommon.name + ".jpg");

        drawFragment = new GunDrawFragment();
        FragmentTransaction mTransaction = getSupportFragmentManager().beginTransaction();
        mTransaction.add(R.id.content_frame, drawFragment).commit();
    }

    private void initActionbar() {
        View btnHome = findViewById(R.id.btn_home);
        btnHome.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                setResult(RESULT_CANCELED);
                finish();
            }
        });
        btnSend = findViewById(R.id.btn_send);
        btnSend.setVisibility(View.VISIBLE);
        btnSend.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View arg0) {
                String path = drawFragment.saveImage();
                if (path == null)
                    return;
                GunDrawImage image = new GunDrawImage();
                image.setName(GunDrawSessionCommon.name);
                image.setPath(path);
                Intent intent = new Intent();
                intent.putExtra("image", image);
                setResult(RESULT_OK, intent);
                finish();
            }
        });
    }

    public void showButtonSend(boolean isShow) {
        if (isShow)
            btnSend.setVisibility(View.VISIBLE);
        else
            btnSend.setVisibility(View.VISIBLE);
    }

    private void initComponentView() {
        btnUndo = findViewById(R.id.btn_undo);
        btnRedo = findViewById(R.id.btn_redo);
        btnClear = findViewById(R.id.btn_clear);
        imColor = (ImageView) findViewById(R.id.im_color);

        ImageView imBack = (ImageView) findViewById(R.id.im_back);
        ImageView imClear = (ImageView) findViewById(R.id.im_clear);
        ImageView imUndo = (ImageView) findViewById(R.id.im_undo);
        ImageView imRedo = (ImageView) findViewById(R.id.im_redo);
        ImageView imSend = (ImageView) findViewById(R.id.im_send);
        View vActionbar = findViewById(R.id.v_actionbar);

        PorterDuffColorFilter greyFilter = new PorterDuffColorFilter(AzUI.getInstance(this).getIconColor(), PorterDuff.Mode.MULTIPLY);
        imBack.setColorFilter(greyFilter);
        imClear.setColorFilter(greyFilter);
        imUndo.setColorFilter(greyFilter);
        imRedo.setColorFilter(greyFilter);
        imSend.setColorFilter(greyFilter);
        vActionbar.setBackgroundColor(AzUI.getInstance(this).getHeaderColor());
    }

    private void initListenerView() {
        btnUndo.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                drawFragment.undo();
            }
        });
        btnRedo.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                drawFragment.redo();
            }
        });
        btnClear.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                drawFragment = new GunDrawFragment();
                FragmentTransaction mTransaction = getSupportFragmentManager().beginTransaction();
                mTransaction.add(R.id.content_frame, drawFragment).commit();
            }
        });
    }

    public void colorSelect(int color) {
        Bitmap image = Bitmap.createBitmap(30, 30, Bitmap.Config.RGB_565);
        image.eraseColor(color);
        imColor.setImageBitmap(image);
    }
}
