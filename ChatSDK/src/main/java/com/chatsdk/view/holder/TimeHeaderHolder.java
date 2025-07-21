package com.chatsdk.view.holder;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;

import com.chatsdk.AzOptions;
import com.chatsdk.R;
import com.chatsdk.database.model.IMMessage;

public class TimeHeaderHolder extends BaseHolder {
    private TextView tvDate;

    @SuppressLint("InflateParams")
    public TimeHeaderHolder(Context context, LayoutInflater inflater) {
        if (AzOptions.CODE_TYPE == 0)
            view = inflater.inflate(R.layout.azstack_row_date_header, null);
        else if (AzOptions.CODE_TYPE == 1)
            view = inflater.inflate(R.layout.emma_row_date_header, null);
        tvDate = (TextView) view.findViewById(R.id.tv_date);
        view.setTag(this);
    }

    @Override
    public void setMessage(IMMessage message) {
        tvDate.setText(message.getShortDate());
    }

    @Override
    public View getView() {
        return view;
    }
}
