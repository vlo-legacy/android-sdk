package com.chatsdk.view.holder;

import android.content.Context;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.text.style.ImageSpan;
import android.text.style.RelativeSizeSpan;
import android.util.Log;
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

public class MessageSendNotLastHolder extends BaseHolder {
    private Context context;
    private TextView tvTime, tvMessage, tvName;
    private ImageView imvStatusSend, imvAvatar, imvBroadcast;
    private View btnResend;

    public MessageSendNotLastHolder(Context context, LayoutInflater inflater) {
        this.context = context;
        if (AzOptions.CODE_TYPE == 0) {
            view = inflater.inflate(R.layout.azstack_row_message_send_not_last, null);
            tvMessage = (TextView) view.findViewById(R.id.tv_message);
        } else if (AzOptions.CODE_TYPE == 1) {
            view = inflater.inflate(R.layout.emma_row_message_send, null);
            tvMessage = (TextView) view.findViewById(R.id.tv_message);
            imvBroadcast = (ImageView) view.findViewById(R.id.imv_broadcast);
        }
        tvMessage.setMaxWidth(Common.maxWidthBubbleChatMessage);
        tvTime = (TextView) view.findViewById(R.id.tv_time);
        tvName = (TextView) view.findViewById(R.id.tv_name);
        imvStatusSend = (ImageView) view.findViewById(R.id.im_status_sent);
        btnResend = view.findViewById(R.id.btn_resend);
        imvAvatar = (ImageView) view.findViewById(R.id.imv_avatar);

        view.setTag(this);
    }

    public void setMessage(IMMessage imMessage) {
        if (AzOptions.CODE_TYPE == 0) {
//            tvMessage.setText(imMessage.getText());
            Utils.setTextLinks(tvMessage, imMessage.getText());
            tvTime.setText(imMessage.getShortDate());
            setStatusSend(imMessage.getState());
        } else if (AzOptions.CODE_TYPE == 1) {
            AzContact contact = UserManager.getInstance().getContactUserId(Common.userId);
            if (contact != null)
                tvName.setText(contact.getName());
            tvName.setTextColor(ColorGenerator.DEFAULT.getColorByIndex(Common.userId));

            String text = imMessage.getText() + "\t\t" + imMessage.getShortDate() + "  ";
            ImageSpan spanImage = new ImageSpan(context,
                    getStatusSend(imMessage.getState()));
//            ImageSpan spanImageTransparent = new ImageSpan(context, R.drawable.ic_emma_transparent);
            SpannableString spanTextHelp = new SpannableString(text);
//            spanTextHelp.setSpan(spanImageTransparent, imMessage.getText().length(), imMessage.getText().length() + 1, 0);
            spanTextHelp.setSpan(new ForegroundColorSpan(0xffa4a5a4), imMessage.getText().length() + 1, text.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
            spanTextHelp.setSpan(new RelativeSizeSpan(0.7f), imMessage.getText().length() + 1, text.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
            if (!((imMessage.getChatType() == Constant.CHAT_TYPE_BROADCAST || imMessage.getChatType() == Constant.CHAT_TYPE_ROOM) && imMessage.getState() == Constant.MESSAGE_SENT))
                spanTextHelp.setSpan(spanImage, text.length() - 1, text.length(), 0);

//            tvMessage.setText(spanTextHelp);
            Utils.setTextLinks(tvMessage, text, spanTextHelp);

            tvTime.setVisibility(View.GONE);
            imvStatusSend.setVisibility(View.GONE);

            if (imMessage.getBroadcastId() > 0) {
                Log.e("id bc", imMessage.getBroadcastId() + "");
                imvBroadcast.setVisibility(View.VISIBLE);
            } else {
                imvBroadcast.setVisibility(View.GONE);
            }
        }

        if (imMessage.getState() == Constant.MESSAGE_DELETED) {
            tvMessage.setTextColor(0xffa5a5a5);
        } else {
            tvMessage.setTextColor(0xff666666);
        }
    }

    private void setStatusSend(int state) {
        imvStatusSend.setVisibility(View.VISIBLE);
        btnResend.setVisibility(View.GONE);
        switch (state) {
            case Constant.MESSAGE_SENDING: {
                imvStatusSend.setImageResource(R.drawable.azstack_message_sending);
            }
            break;
            case Constant.MESSAGE_SENT: {
                imvStatusSend.setImageResource(R.drawable.azstack_message_sent);
            }
            break;
            case Constant.MESSAGE_DELIVERED: {
                imvStatusSend.setImageResource(R.drawable.azstack_message_delivered);
            }
            break;
            case Constant.MESSAGE_BLOCK: {
                imvStatusSend.setImageResource(R.drawable.azstack_message_block);
            }
            break;
            case Constant.MESSAGE_SCHEDULE: {
                imvStatusSend.setImageResource(R.drawable.azstack_msg_alarm);
            }
            break;
            case Constant.MESSAGE_SEND_ERROR: {
                imvStatusSend.setImageResource(R.drawable.azstack_message_error);
                btnResend.setVisibility(View.VISIBLE);
            }
            break;
            case Constant.MESSAGE_DELETED: {
                imvStatusSend.setVisibility(View.GONE);
            }
            break;
            default:
                break;
        }
    }

    private int getStatusSend(int state) {
        imvStatusSend.setVisibility(View.VISIBLE);
        btnResend.setVisibility(View.GONE);
        switch (state) {
            case Constant.MESSAGE_SENDING: {
                return R.drawable.emma_message_sending;
            }
            case Constant.MESSAGE_SENT: {
                return R.drawable.emma_message_sent;
            }
            case Constant.MESSAGE_DELIVERED: {
                return R.drawable.emma_message_delivered;
            }
            case Constant.MESSAGE_BLOCK: {
                return R.drawable.emma_message_block;
            }
            case Constant.MESSAGE_SCHEDULE: {
                return R.drawable.azstack_msg_alarm;
            }
            case Constant.MESSAGE_SEND_ERROR: {
                btnResend.setVisibility(View.VISIBLE);
                return R.drawable.emma_message_error;
            }
            case Constant.MESSAGE_DELETED: {
                imvStatusSend.setVisibility(View.GONE);
            }
        }
        return R.drawable.emma_message_delivered;
    }

    @Override
    public View getView() {
        return view;
    }
}
