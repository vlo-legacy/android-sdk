package com.chatsdk.view.chat;

import android.content.Context;
import android.util.AttributeSet;
import android.view.KeyEvent;
import android.widget.EditText;

public class CusEdittextChat extends EditText {
	CusEdittextChatListener listener;

	public CusEdittextChat(Context context) {
		super(context);
	}

	public CusEdittextChat(Context context, AttributeSet attrs) {
		super(context, attrs);
	}

	public CusEdittextChat(Context context, AttributeSet attrs, int defStyle) {
		super(context, attrs, defStyle);
	}

	@Override
	public boolean onKeyPreIme(int keyCode, KeyEvent event) {
		if (event.getKeyCode() == KeyEvent.KEYCODE_BACK && event.getAction() == KeyEvent.ACTION_UP) {
			if (listener != null)
				listener.onImeBack();
		}
		return super.dispatchKeyEvent(event);
	}

	public void setOnEditTextImeBackListener(CusEdittextChatListener listener) {
		this.listener = listener;
	}

	public interface CusEdittextChatListener {
		public void onImeBack();
	}
}
