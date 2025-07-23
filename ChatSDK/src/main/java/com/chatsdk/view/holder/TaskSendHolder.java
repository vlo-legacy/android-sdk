package com.chatsdk.view.holder;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.chatsdk.AzOptions;
import com.chatsdk.R;
import com.chatsdk.common.Constant;
import com.chatsdk.database.model.IMMessage;

public class TaskSendHolder extends BaseHolder {
    private Context mContext;
    private View vContent;
    private TextView tvTime, tvNameAssign, tvName, tvNameAssigned, tvDueDate, tvTitleTask, tvStatus;
    private ImageView imvStatusSend, imvCheckStatus;
    private LinearLayout viewCheckStatus;
    private View btnResend;

    public TaskSendHolder(Context context, LayoutInflater inflater) {
        mContext = context;
        if (AzOptions.CODE_TYPE == 0)
            view = inflater.inflate(R.layout.emma_row_task_send, null);
        else if (AzOptions.CODE_TYPE == 1)
            view = inflater.inflate(R.layout.emma_row_task_send, null);
        vContent = view.findViewById(R.id.v_content);
        tvName = (TextView) view.findViewById(R.id.tv_name);
        tvNameAssign = (TextView) view.findViewById(R.id.tv_name_assign);
        tvNameAssigned = (TextView) view.findViewById(R.id.tv_name_assigned);
        tvDueDate = (TextView) view.findViewById(R.id.tv_due_date);
        tvTitleTask = (TextView) view.findViewById(R.id.tv_title_task);
        tvStatus = (TextView) view.findViewById(R.id.tv_status);
        tvTime = (TextView) view.findViewById(R.id.tv_time);
        imvStatusSend = (ImageView) view.findViewById(R.id.im_status_sent);
        imvCheckStatus = (ImageView) view.findViewById(R.id.imv_status_task);
        btnResend = view.findViewById(R.id.btn_resend);
        viewCheckStatus = (LinearLayout)view.findViewById(R.id.v_status);
        viewCheckStatus.setVisibility(View.GONE);
        view.setTag(this);
    }

    @Override
    public void setMessage(final IMMessage message) {
//        if (AzOptions.CODE_TYPE == 1) {
//            AzContact contact = UserManager.getInstance().getContactUserId(Common.userId);
//            if (contact != null)
//                tvName.setText(contact.getName());
//            tvName.setTextColor(ColorGenerator.DEFAULT.getColorByIndex(Common.userId));
//        }
//        tvAddress.setText(message.getText());
//        tvTime.setText(message.getShortDate());
//        if (message.getAddress() != null) {
//            tvAddress.setText(message.getAddress());
//        }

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
                if (message.getChatType() == Constant.CHAT_TYPE_ROOM)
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
