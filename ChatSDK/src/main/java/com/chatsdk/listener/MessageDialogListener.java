package com.chatsdk.listener;

public interface MessageDialogListener {
	public void onClickMessageDelivery(int position);

	public void onClickCopyMessage(int position);

	public void onClickDeleteMessage(int position);

	public void onClickCancelMessage(int position);

	public void onClickForwardMessage(int position);

	public void onClickEditMessage(int position);
}
