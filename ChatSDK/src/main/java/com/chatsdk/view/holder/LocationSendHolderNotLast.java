package com.chatsdk.view.holder;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.chatsdk.AzOptions;
import com.chatsdk.R;
import com.chatsdk.activity.ShowLocationActivity;
import com.chatsdk.business.UserManager;
import com.chatsdk.common.ColorGenerator;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.Utils;
import com.chatsdk.database.model.AzContact;
import com.chatsdk.database.model.IMMessage;

public class LocationSendHolderNotLast extends BaseHolder {
    private Context mContext;
    private View vContent;
    private TextView tvTime, tvAddress, tvName;
    private ImageView imvStatusSend, imvBroadcast;
    private View btnResend;

    public LocationSendHolderNotLast(Context context, LayoutInflater inflater) {
        mContext = context;
        if (AzOptions.CODE_TYPE == 0) {
            view = inflater.inflate(R.layout.chatsdk_row_location_send_not_last, null);
        } else if (AzOptions.CODE_TYPE == 1) {
            view = inflater.inflate(R.layout.emma_row_location_send, null);
            imvBroadcast = (ImageView) view.findViewById(R.id.imv_broadcast);
        }
        vContent = view.findViewById(R.id.v_content);
        tvName = (TextView) view.findViewById(R.id.tv_name);
        tvAddress = (TextView) view.findViewById(R.id.tv_address);
        tvTime = (TextView) view.findViewById(R.id.tv_time);
        imvStatusSend = (ImageView) view.findViewById(R.id.im_status_sent);
        tvAddress.setMaxWidth(6 * Common.screenSize.x / 10);
        btnResend = view.findViewById(R.id.btn_resend);
        view.setTag(this);
    }

    @Override
    public void setMessage(final IMMessage message) {
        if (AzOptions.CODE_TYPE == 1) {
            AzContact contact = UserManager.getInstance().getContactUserId(Common.userId);
            if (contact != null)
                tvName.setText(contact.getName());
            tvName.setTextColor(ColorGenerator.DEFAULT.getColorByIndex(Common.userId));

            if (message.getBroadcastId() > 0) {
                imvBroadcast.setVisibility(View.VISIBLE);
            } else {
                imvBroadcast.setVisibility(View.GONE);
            }
        }
        tvAddress.setText(message.getText());
        tvTime.setText(message.getShortDate());
        if (message.getAddress() != null) {
            tvAddress.setText(message.getAddress());
        }

        vContent.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                if (Utils.checkNetwork(mContext)) {
                    Intent intent = new Intent(mContext, ShowLocationActivity.class);
                    intent.putExtra(Constant.LATITUDE, message.getLatitude());
                    intent.putExtra(Constant.LONGITUDE, message.getLongitude());
                    intent.putExtra(Constant.ADDRESS, message.getAddress());
                    mContext.startActivity(intent);
                } else {
                    Toast.makeText(mContext, R.string.chatsdk_no_connection, Toast.LENGTH_LONG).show();
                }
            }
        });

        setStatusSend(message);
    }

    private void setStatusSend(IMMessage message) {
        btnResend.setVisibility(View.GONE);

        switch (message.getState()) {
            case Constant.MESSAGE_SENDING: {
                imvStatusSend.setImageResource(R.drawable.chatsdk_message_sending);
            }
            break;
            case Constant.MESSAGE_SENT: {
                if (message.getChatType() == Constant.CHAT_TYPE_BROADCAST || message.getChatType() == Constant.CHAT_TYPE_ROOM)
                    imvStatusSend.setVisibility(View.GONE);
                imvStatusSend.setImageResource(R.drawable.chatsdk_message_sent);
            }
            break;
            case Constant.MESSAGE_DELIVERED: {
                imvStatusSend.setImageResource(R.drawable.chatsdk_message_delivered);
            }
            break;
            case Constant.MESSAGE_BLOCK: {
                imvStatusSend.setImageResource(R.drawable.chatsdk_message_block);
            }
            break;
            case Constant.MESSAGE_SEND_ERROR: {
                imvStatusSend.setImageResource(R.drawable.chatsdk_message_error);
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

    @Override
    public View getView() {
        return view;
    }
}
