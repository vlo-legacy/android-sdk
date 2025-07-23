package com.chatsdk.view.dialog;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import com.chatsdk.R;
import com.chatsdk.common.Constant;
import com.chatsdk.listener.MessageDialogListener;

/**
 * 
 * @author Zaider
 * 
 */
public class AzMessageDialog extends Dialog {
	private MessageDialogListener mListener;
	private int position;
	private View vDetail, vCopy, vDelete, vCancel, vForward, vEdit;

	public AzMessageDialog(Context context, int type, int position, String title, int state,
			MessageDialogListener listener, boolean isChatGroup) {
		super(context, R.style.ChatSdk_Theme_Dialog);
		setContentView(R.layout.chatsdk_message_dialog);
		this.getWindow().getAttributes().windowAnimations = android.R.style.Animation_Dialog;

		setCanceledOnTouchOutside(true);

		this.mListener = listener;
		this.position = position;
		vDetail = findViewById(R.id.v_detail);
		vCopy = findViewById(R.id.v_copy);
		vDelete = findViewById(R.id.v_delete);
		vCancel = findViewById(R.id.v_cancel);
		vForward = findViewById(R.id.v_forward);
		vEdit = findViewById(R.id.v_edit);

		TextView tvTitle = (TextView) findViewById(R.id.tv_title);
		tvTitle.setText(title);
		if (type == Constant.TYPE_MESSAGE_SENT || type == Constant.TYPE_MESSAGE_SENT_L
				|| type == Constant.TYPE_PICTURE_SENT || type == Constant.TYPE_LOCATION_SENT
				|| type == Constant.TYPE_AUDIO_SENT || type == Constant.TYPE_STICKER_SENT
				|| type == Constant.TYPE_FILE_SENT) {
			if (type == Constant.TYPE_MESSAGE_SENT || type == Constant.TYPE_MESSAGE_SENT_L) {
				vCopy.setVisibility(View.VISIBLE);
			} else {
				vCopy.setVisibility(View.GONE);
			}
			vCancel.setVisibility(View.VISIBLE);
			if (state == Constant.MESSAGE_BLOCK) {
				vCancel.setVisibility(View.GONE);
			} else if (state == Constant.MESSAGE_DELETED) {
				vCopy.setVisibility(View.GONE);
				vCancel.setVisibility(View.GONE);
			} else if (state == Constant.MESSAGE_SEND_ERROR) {
				vCancel.setVisibility(View.GONE);
				vDetail.setVisibility(View.GONE);
			}
		} else {
			vCancel.setVisibility(View.GONE);
			if (type != Constant.TYPE_MESSAGE_INCOME && type != Constant.TYPE_MESSAGE_INCOME_L) {
				vCopy.setVisibility(View.GONE);
			} else if (state == Constant.MESSAGE_DELETED) {
				vCopy.setVisibility(View.GONE);
			} else if (state == Constant.MESSAGE_SEND_ERROR) {
				vCancel.setVisibility(View.GONE);
				vDetail.setVisibility(View.GONE);
			}
		}
		if (isChatGroup
				&& (type == Constant.TYPE_MESSAGE_SENT || type == Constant.TYPE_MESSAGE_SENT_L
						|| type == Constant.TYPE_PICTURE_SENT || type == Constant.TYPE_LOCATION_SENT
						|| type == Constant.TYPE_AUDIO_SENT || type == Constant.TYPE_STICKER_SENT || type == Constant.TYPE_FILE_SENT)
				&& (state != Constant.MESSAGE_SEND_ERROR)) {
			vDetail.setVisibility(View.VISIBLE);
		} else {
			vDetail.setVisibility(View.GONE);
		}

		if ((type == Constant.TYPE_AUDIO_SENT || type == Constant.TYPE_FILE_SENT || type == Constant.TYPE_FILE_SENT
				|| type == Constant.TYPE_AUDIO_URL || type == Constant.TYPE_FILE_INCOME
				|| type == Constant.TYPE_PICTURE_URL || type == Constant.TYPE_PICTURE_INCOME || type == Constant.TYPE_PICTURE_SENT)
				&& (state != Constant.MESSAGE_BLOCK || state != Constant.MESSAGE_SEND_ERROR)) {
			vForward.setVisibility(View.VISIBLE);
		} else {
			vForward.setVisibility(View.GONE);
		}

		vEdit.setVisibility(View.VISIBLE);

		initClick();
	}

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
	}

	private void initClick() {
		vDetail.setOnClickListener(new android.view.View.OnClickListener() {

			@Override
			public void onClick(View arg0) {
				mListener.onClickMessageDelivery(position);
				dismiss();
			}
		});
		vCopy.setOnClickListener(new android.view.View.OnClickListener() {

			@Override
			public void onClick(View arg0) {
				mListener.onClickCopyMessage(position);
				dismiss();
			}
		});
		vDelete.setOnClickListener(new android.view.View.OnClickListener() {

			@Override
			public void onClick(View arg0) {
				mListener.onClickDeleteMessage(position);
				dismiss();
			}
		});
		vCancel.setOnClickListener(new android.view.View.OnClickListener() {

			@Override
			public void onClick(View arg0) {
				mListener.onClickCancelMessage(position);
				dismiss();
			}
		});
		vForward.setOnClickListener(new android.view.View.OnClickListener() {

			@Override
			public void onClick(View arg0) {
				mListener.onClickForwardMessage(position);
				dismiss();
			}
		});
		vEdit.setOnClickListener(new android.view.View.OnClickListener() {

			@Override
			public void onClick(View arg0) {
				mListener.onClickEditMessage(position);
				dismiss();
			}
		});
	}
}
