package com.chatsdk.view.dialog;

import android.app.Dialog;
import android.content.Context;

import com.chatsdk.R;

/**
 * Created by Zaider
 */
public class AzLoadInfoProgressDialog extends Dialog {

    public AzLoadInfoProgressDialog(Context context) {
        super(context, R.style.ChatSdk_Theme_Dialog);
        setContentView(R.layout.chatsdk_load_info_progress);
    }
}
