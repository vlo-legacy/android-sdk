package com.chatsdk.view.holder;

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

public class CallToHolder extends BaseHolder {
    private TextView tvTime, tvMessage, tvName;
    private ImageView imCall;

    public CallToHolder(Context context, LayoutInflater inflater) {
        if (AzOptions.CODE_TYPE == 0) {
            view = inflater.inflate(R.layout.azstack_row_call_to, null);
        }
        if (AzOptions.CODE_TYPE == 1)
            view = inflater.inflate(R.layout.emma_row_call_to, null);
        tvMessage = (TextView) view.findViewById(R.id.tv_message);
        tvName = (TextView) view.findViewById(R.id.tv_name);
        tvTime = (TextView) view.findViewById(R.id.tv_time);
        imCall = (ImageView) view.findViewById(R.id.im_call);
        tvMessage.setMaxWidth(Common.maxWidthBubbleChatMessage);
        view.setTag(this);
    }

    public void setMessage(IMMessage imMessage) {
        if (AzOptions.CODE_TYPE == 0) {
            int userId = imMessage.getFromUserId();
            if (imMessage.getChatType() == Constant.CHAT_TYPE_GROUP || imMessage.getChatType() == Constant.CHAT_TYPE_ROOM)
                userId = imMessage.getSenderId();
            AzContact contact = UserManager.getInstance().getContactUserId(userId);
            if (contact != null) {
                tvName.setText(contact.getName());
                tvName.setTextColor(ColorGenerator.DEFAULT.getColorByIndex(userId));
            }
        } else if (AzOptions.CODE_TYPE == 1) {
            int userId = imMessage.getFromUserId();
            if (imMessage.getChatType() == Constant.CHAT_TYPE_GROUP || imMessage.getChatType() == Constant.CHAT_TYPE_ROOM)
                userId = imMessage.getSenderId();
            AzContact contact = UserManager.getInstance().getContactUserId(userId);
            if (contact != null) {
                tvName.setText(contact.getName());
                tvName.setTextColor(ColorGenerator.DEFAULT.getColorByIndex(userId));
            }
        }

        tvMessage.setText(imMessage.getText());
        tvTime.setText(imMessage.getShortDate());

        if (imMessage.getState() == Constant.MESSAGE_CALL_MISSED) {
            imCall.setImageResource(R.drawable.azstack_ic_call_miss);
        } else {
            imCall.setImageResource(R.drawable.azstack_ic_call_to);
        }
    }

    @Override
    public View getView() {
        return view;
    }
}
