package com.chatsdk.view.holder;

import android.view.View;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;

import com.chatsdk.R;
import com.chatsdk.database.model.IMMessage;

@SuppressWarnings("unused")
public class BaseHolder {
    protected View view;

    public View getView() {
        return view;
    }

    private IMMessage message;

    public void setMessage(IMMessage message) {
        this.message = message;
    }

    public View getContent() {
        return view.findViewById(R.id.v_content);
    }

    public ImageView getAvatar() {
        return (ImageView) view.findViewById(R.id.imv_avatar);
    }

    public TextView getTextViewName() {
        return (TextView) view.findViewById(R.id.tv_name);
    }

    public View getBtnResend() {
        return view.findViewById(R.id.btn_resend);
    }

    public TextView getTextViewTime() {
        return (TextView) view.findViewById(R.id.tv_time);
    }

    public CheckBox getCheckbox() {
        return (CheckBox) view.findViewById(R.id.cb_select);
    }

    public View getViewAvatar() {
        return view.findViewById(R.id.v_avatar);
    }

    public View getMessageView() {
        return view.findViewById(R.id.tv_message);
    }
}
