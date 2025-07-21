package com.chatsdk.activity;

import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.WindowManager;

import com.chatsdk.AzStackClient;
import com.chatsdk.AzUI;
import com.chatsdk.R;
import com.chatsdk.common.CallBack;
import com.chatsdk.common.Common;
import com.chatsdk.common.DataHandler;
import com.chatsdk.common.Utils;
import com.chatsdk.fragment.ProgressDialogFragment;
import com.chatsdk.service.Notification;

public class CusActionbarActivity extends AppCompatActivity implements OnClickListener, CallBack {
    private static String OVER_TIME = "over_time";
    private ProgressDialogFragment progressDialogFragment;
    private static int timer;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
        ActionBar mActionBar = getSupportActionBar();
        if (mActionBar != null) {
            mActionBar.setDisplayHomeAsUpEnabled(true);
            mActionBar.setDisplayShowHomeEnabled(false);
            mActionBar.setElevation(Utils.dpToPx(this, 10));
            mActionBar.setBackgroundDrawable(new ColorDrawable(AzUI.getInstance(this).getHeaderColor()));
        }

        //check connect chatsdkclient
        if (AzStackClient.getInstance() != null)
            AzStackClient.getInstance().connectIfDiconnect();
    }

    @Override
    public void onResume() {
        super.onResume();
        Common.isInActivity = true;
//        CheckTimeOutThread.checkNetwork();
    }

    @Override
    public void onPause() {
        super.onPause();
        Common.isInActivity = false;

        Notification.clearBadgeNumber();
    }

    @Override
    protected void onStart() {
        super.onStart();
    }

    @Override
    protected void onStop() {
        super.onStop();
    }

    @Override
    public void onBackPressed() {
        finish();
    }

    public void showProgressDialog(int id, boolean cancelAble) {
        String text = getString(id);
        showProgressDialog(text);
        progressDialogFragment.setCancelable(cancelAble);
    }

    public void showProgressDialog(int id) {
        String text = getString(id);
        showProgressDialog(text);
    }

    public void showProgressDialog(int id, int timer) {
        String text = getString(id);
        showProgressDialog(text);
        startTimer();
    }

    protected void showProgressDialog(String str) {
        try {
            progressDialogFragment = ProgressDialogFragment.newInstance(null, str);
            progressDialogFragment.show(getSupportFragmentManager(), AzStackClient.getInstance().getAppName());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    protected void dismissProgressDialog() {
        try {
            if (progressDialogFragment != null)
                progressDialogFragment.dismiss();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onClick(View arg0) {

    }

    public void startTimer() {
        Object[] params = new Object[1];
        params[0] = OVER_TIME;
        DataHandler dataHandler = new DataHandler(this, this);
        dataHandler.execute(params);
    }

    public void doTimer() {
        try {
            Thread.sleep(timer);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    public void doneTimer() {
        if (progressDialogFragment.isVisible()) {
            progressDialogFragment.dismiss();
            Utils.reportMessage(getApplicationContext(), getString(R.string.chatsdk_overtime));
        }
    }

    @Override
    public void start() {
    }

    @Override
    public void doWork(Object... params) {
        String strAction = (String) params[0];
        if (strAction.equals(OVER_TIME)) {
            doTimer();
        }
    }

    @Override
    public void end(Object[] params) {
        String strAction = (String) params[0];
        if (strAction.equals(OVER_TIME)) {
            doneTimer();
        }
    }
}
