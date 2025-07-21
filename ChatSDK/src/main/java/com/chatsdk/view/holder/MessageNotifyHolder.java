package com.chatsdk.view.holder;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;

import com.chatsdk.AzOptions;
import com.chatsdk.R;
import com.chatsdk.database.model.IMMessage;

public class MessageNotifyHolder extends BaseHolder {
    private TextView tvMessage;

    public MessageNotifyHolder(Context context, LayoutInflater inflater) {
        if (AzOptions.CODE_TYPE == 0)
            view = inflater.inflate(R.layout.azstack_row_chat_notify, null);
        if (AzOptions.CODE_TYPE == 1)
            view = inflater.inflate(R.layout.emma_row_chat_notify, null);
        tvMessage = (TextView) view.findViewById(R.id.tv_message);
        view.setTag(this);
    }

    public void setMessage(IMMessage imMessage) {
        tvMessage.setText(imMessage.getText());
        // Linkify.addLinks(tvMessage, Linkify.ALL);
    }

    @Override
    public View getView() {
        return view;
    }
}
