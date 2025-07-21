package com.chatsdk.view.dialog;

import android.app.Dialog;
import android.content.Context;

import com.chatsdk.R;

/**
 * Created by luannguyen on 12/8/2015.
 */
public class AzLoadInfoProgressDialog extends Dialog {

    public AzLoadInfoProgressDialog(Context context) {
        super(context, R.style.AzStack_Theme_Dialog);
        setContentView(R.layout.azstack_load_info_progress);
    }
}
