package com.chatsdk.view.holder;

import android.content.Context;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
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
import com.chatsdk.common.Utils;
import com.chatsdk.database.model.AzContact;
import com.chatsdk.database.model.IMMessage;

public class MessageToHolderNotLast extends BaseHolder {
    private Context context;
    private TextView tvTime, tvMessage, tvName;
    private ImageView imvAvatar, imvBroadcast;

    public MessageToHolderNotLast(Context context, LayoutInflater inflater) {
        this.context = context;
        if (AzOptions.CODE_TYPE == 0) {
            view = inflater.inflate(R.layout.azstack_row_message_to_new, null);
            tvMessage = (TextView) view.findViewById(R.id.tv_message);
        }
        if (AzOptions.CODE_TYPE == 1) {
            view = inflater.inflate(R.layout.emma_row_message_to, null);
            tvMessage = (TextView) view.findViewById(R.id.tv_message);
            imvBroadcast = (ImageView) view.findViewById(R.id.imv_broadcast);
        }
        tvMessage.setMaxWidth(Common.maxWidthBubbleChatMessage);
        tvTime = (TextView) view.findViewById(R.id.tv_time);
        tvName = (TextView) view.findViewById(R.id.tv_name);
        imvAvatar = (ImageView) view.findViewById(R.id.imv_avatar);

        view.setTag(this);
    }

    @Override
    public void setMessage(IMMessage message) {
//        tvMessage.setText(message.getText());
        tvTime.setText(message.getShortDate());

        if (AzOptions.CODE_TYPE == 0) {
            Utils.setTextLinks(tvMessage, message.getText());
            int userId = message.getFromUserId();
            if (message.getChatType() == Constant.CHAT_TYPE_GROUP || message.getChatType() == Constant.CHAT_TYPE_ROOM)
                userId = message.getSenderId();
            AzContact contact = UserManager.getInstance().getContactUserId(userId);
            if (contact != null) {
                tvName.setText(contact.getName());
                tvName.setTextColor(ColorGenerator.DEFAULT.getColorByIndex(userId));
            }

        } else if (AzOptions.CODE_TYPE == 1) {
            int userId = message.getFromUserId();
            if (message.getChatType() == Constant.CHAT_TYPE_GROUP || message.getChatType() == Constant.CHAT_TYPE_ROOM)
                userId = message.getSenderId();
            AzContact contact = UserManager.getInstance().getContactUserId(userId);
            if (contact != null) {
                tvName.setText(contact.getName());
                tvName.setTextColor(ColorGenerator.DEFAULT.getColorByIndex(userId));
            }

            String text = message.getText() + "\t\t" + message.getShortDate() + "  ";
//            ImageSpan spanImageTransparent = new ImageSpan(context, R.drawable.ic_emma_transparent);
            SpannableString spanTextHelp = new SpannableString(text);
//            spanTextHelp.setSpan(spanImageTransparent, message.getText().length(), message.getText().length() + 1, 0);
            spanTextHelp.setSpan(new ForegroundColorSpan(0xffa4a5a4), message.getText().length() + 1, text.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
            spanTextHelp.setSpan(new RelativeSizeSpan(0.7f), message.getText().length() + 1, text.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
//            tvMessage.setText(spanTextHelp);
            Utils.setTextLinks(tvMessage, text, spanTextHelp);

            tvTime.setVisibility(View.GONE);
        }

        if (message.getState() == Constant.MESSAGE_DELETED) {
            tvMessage.setTextColor(0xffa5a5a5);
        } else {
            tvMessage.setTextColor(0xff666666);
        }
    }

    @Override
    public View getView() {
        return view;
    }
}
