package com.chatsdk.listener;

import android.view.View;

/**
 * Created by Zaider
 */
public class ICusKeyboard {
	public interface InitKeyboardListener {
		public View onInitLayoutVoiceListener();

		public View onInitLayoutEmotionsListener();

		public View onInitLayoutOptionListener();
	}

	public interface ChangeListMessageSizeListener {
		public void onChangeListMessageSize(int sizeListMessage);
	}

	public interface OpenCusKeyboarListener {
		public void onOpenCusKeyboard();
	}

	public interface CloseCusKeyboarListener {
		public void onCloseCusKeyboard();
	}

	public interface SendSmsClickListener {
		public void onSendSmsClick();
	}

	public interface SendReengClickListener {
		public void onSendReengClick();
	}

}
