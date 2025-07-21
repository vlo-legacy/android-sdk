package com.chatsdk.view.dialog;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import com.chatsdk.R;
import com.chatsdk.common.Constant;

/**
 * @author Zaider
 */
public class AzConversationDialog extends Dialog {

    private ConversationDialogListener mListener;
    private View vContactInfo, vDelete, vEdit;

    public AzConversationDialog(Context context, int position, String title, ConversationDialogListener listener, int chatType) {
        super(context, R.style.AzStack_Theme_Dialog);
        setContentView(R.layout.azstack_dialog_conversation);
        this.getWindow().getAttributes().windowAnimations = android.R.style.Animation_Dialog;
        setCanceledOnTouchOutside(true);

        this.mListener = listener;

        vContactInfo = findViewById(R.id.v_contact_info);
        vDelete = findViewById(R.id.v_delete);
        vEdit = findViewById(R.id.v_edit);
        vContactInfo.setVisibility(View.GONE);

        TextView tvContactInfo = (TextView) findViewById(R.id.tv_contact_info);
        if (chatType == Constant.CHAT_TYPE_GROUP)
            tvContactInfo.setText(R.string.chatsdk_group_info);

        TextView tvTitle = (TextView) findViewById(R.id.tv_title);
        tvTitle.setText(title);

        initClick();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    private void initClick() {
        vContactInfo.setOnClickListener(new android.view.View.OnClickListener() {

            @Override
            public void onClick(View arg0) {
                mListener.onConversationDialogContactInfoClick();
                dismiss();
            }
        });
        vDelete.setOnClickListener(new android.view.View.OnClickListener() {

            @Override
            public void onClick(View arg0) {
                mListener.onDeleteConversation();
                dismiss();
            }
        });
        vEdit.setOnClickListener(new android.view.View.OnClickListener() {

            @Override
            public void onClick(View arg0) {
                mListener.onEditConversation();
                dismiss();
            }
        });
    }

    public interface ConversationDialogListener {
        public void onConversationDialogContactInfoClick();

        public void onDeleteConversation();

        public void onEditConversation();
    }
}
