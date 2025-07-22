package com.chatsdk.view.holder;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.chatsdk.ChatSdkClient;
import com.chatsdk.R;
import com.chatsdk.common.Constant;
import com.chatsdk.common.OnOneClickListener;
import com.chatsdk.common.Utils;
import com.chatsdk.database.model.AzContact;
import com.chatsdk.database.model.AzRecent;

public class RecentHolder extends BaseHolder {
    private Context context;
    private TextView tvName, tvDate;
    private ImageView imAvatar, imState;
    private View vCall, vDilivery, vDiliveryEmma;

    public RecentHolder(Context context, LayoutInflater inflater) {
        this.context = context;
        view = inflater.inflate(R.layout.chatsdk_row_recent, null);
        tvName = (TextView) view.findViewById(R.id.tv_name);
        tvDate = (TextView) view.findViewById(R.id.tv_date);
        imAvatar = (ImageView) view.findViewById(R.id.im_avatar);
        imState = (ImageView) view.findViewById(R.id.im_state);
        vDilivery = view.findViewById(R.id.v_dilivery);
        vDiliveryEmma = view.findViewById(R.id.v_dilivery_emma);
        vCall = view.findViewById(R.id.v_call);
        view.setTag(this);
    }

    @SuppressLint("SetTextI18n")
    @SuppressWarnings("deprecation")
    public void setRecent(final AzRecent recent) {
        if(recent.getName() == null || recent.getName().equalsIgnoreCase("null")){
            tvName.setText(recent.getPhoneNumber() + " (" + recent.getNumCall() + ")");
        }else {
            tvName.setText(recent.getName() + " (" + recent.getNumCall() + ")");
        }
        tvDate.setText(recent.getShortDate());

        AzContact contact = new AzContact();
        contact.setName(recent.getName());
        contact.setNameAscii(recent.getNameAscii());
        contact.setAvatar(recent.getAvatar());
        Utils.displayAvatar(context, contact, imAvatar);

        switch (recent.getType()) {
            case Constant.TYPE_CALL_OUT:
                imState.setImageResource(R.drawable.chatsdk_ic_callout);
                break;
            case Constant.TYPE_CALL_IN:
                imState.setImageResource(R.drawable.chatsdk_ic_call_to);
                break;
            case Constant.TYPE_CALL_SENT:
                imState.setImageResource(R.drawable.chatsdk_ic_call_sent);
                break;
            case Constant.TYPE_CALL_TO:
                if (recent.getState() == Constant.MESSAGE_CALL_MISSED) {
                    imState.setImageResource(R.drawable.chatsdk_ic_call_miss);
                } else {
                    imState.setImageResource(R.drawable.chatsdk_ic_call_to);
                }
                break;
            default:
                break;
        }

        vCall.setOnClickListener(new OnOneClickListener() {
            @Override
            public void onOneClick(View v) {
                //call
                if (recent.getType() == Constant.TYPE_CALL_OUT
                        || recent.getType() == Constant.TYPE_CALL_IN) {
                    if (recent.getPhoneNumber() == null)
                        recent.setPhoneNumber(recent.getName());
                    ChatSdkClient.getInstance().startNewCallOut(context, recent.getAppUserId(),
                            recent.getName(), recent.getAvatar(), recent.getPhoneNumber(), "");
                } else {
                    ChatSdkClient.getInstance().startCall(context, recent.getAppUserId(), recent.getName(), recent.getAvatar());
                }
            }
        });
    }

    @Override
    public View getView() {
        return view;
    }
}
