package com.chatsdk.view.holder;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.chatsdk.AzOptions;
import com.chatsdk.R;
import com.chatsdk.business.UserManager;
import com.chatsdk.common.ColorGenerator;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.database.model.AzContact;
import com.chatsdk.database.model.IMMessage;

public class CallSendHolderNotLast extends BaseHolder {
    private TextView tvTime, tvMessage, tvName;
    private ImageView imCall;

    @SuppressLint("InflateParams")
    public CallSendHolderNotLast(Context context, LayoutInflater inflater) {
        if (AzOptions.CODE_TYPE == 0) {
            view = inflater.inflate(R.layout.chatsdk_row_call_send_not_last, null);
        } else if (AzOptions.CODE_TYPE == 1) {
            view = inflater.inflate(R.layout.emma_row_call_send, null);
        }
        tvTime = (TextView) view.findViewById(R.id.tv_time);
        tvName = (TextView) view.findViewById(R.id.tv_name);
        tvMessage = (TextView) view.findViewById(R.id.tv_message);
        imCall = (ImageView) view.findViewById(R.id.im_call);
        tvMessage.setMaxWidth(Common.maxWidthBubbleChatSticker);
        view.setTag(this);
    }

    @Override
    public void setMessage(final IMMessage message) {
        if (AzOptions.CODE_TYPE == 1) {
            AzContact contact = UserManager.getInstance().getContactUserId(Common.userId);
            if (contact != null)
                tvName.setText(contact.getName());
            tvName.setTextColor(ColorGenerator.DEFAULT.getColorByIndex(Common.userId));
        }
        tvTime.setText(message.getShortDate());
        tvMessage.setText(message.getText());

        if (message.getState() == Constant.MESSAGE_CALL_MISSED) {
            imCall.setImageResource(R.drawable.chatsdk_ic_call_miss);
        } else {
            imCall.setImageResource(R.drawable.chatsdk_ic_call_sent);
        }
    }

    @Override
    public View getView() {
        return view;
    }
}
