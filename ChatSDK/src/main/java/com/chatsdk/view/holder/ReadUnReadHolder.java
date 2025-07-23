package com.chatsdk.view.holder;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;

import com.chatsdk.R;
import com.chatsdk.database.model.IMMessage;

public class ReadUnReadHolder extends BaseHolder {
    private TextView tvMessage;

    public ReadUnReadHolder(Context context, LayoutInflater inflater) {
        view = inflater.inflate(R.layout.chatsdk_row_read_unread, null);
        tvMessage = (TextView) view.findViewById(R.id.tv_message);
        view.setTag(this);
    }

    public void setMessage(IMMessage imMessage) {
//		tvMessage.setText(imMessage.getText());
        // Linkify.addLinks(tvMessage, Linkify.ALL);
    }

    @Override
    public View getView() {
        return view;
    }
}
