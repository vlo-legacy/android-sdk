package com.chatsdk.listener;

public interface ButtonChatListener {
	public void onButtonSendClick();

	public void onButtonVoiceClick();

	public void onButtonAttachClick();

	public void onButtonEmojiClick();

	public void onAttachLocationClick();

	public void onAttachVoiceClick();

	public void onAttachDrawClick();

	public void onAttachPhotoClick();

	public void onAttachCameraClick();
	
	public void onAttachFileClick();

	public void onButtonDownloadStickerClick();

	public void onAttachVideoClick();

	public void onAttachTaskClick();
}
