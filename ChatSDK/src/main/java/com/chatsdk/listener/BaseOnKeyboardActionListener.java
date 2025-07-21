package com.chatsdk.listener;

import android.app.Activity;
import android.inputmethodservice.KeyboardView.OnKeyboardActionListener;
import android.view.KeyEvent;

public class BaseOnKeyboardActionListener implements OnKeyboardActionListener {
	private Activity mActivity;

	public BaseOnKeyboardActionListener(Activity activity) {
		mActivity = activity;
	}

	@Override
	public void onKey(int primaryCode, int[] arg1) {
		long eventTime = System.currentTimeMillis();
		KeyEvent event = new KeyEvent(eventTime, eventTime, KeyEvent.ACTION_DOWN, primaryCode, 0, 0, 0, 0,
				KeyEvent.FLAG_SOFT_KEYBOARD | KeyEvent.FLAG_KEEP_TOUCH_MODE);
		mActivity.dispatchKeyEvent(event);
	}

	@Override
	public void onPress(int arg0) {

	}

	@Override
	public void onRelease(int arg0) {

	}

	@Override
	public void onText(CharSequence arg0) {
	}

	@Override
	public void swipeDown() {
	}

	@Override
	public void swipeLeft() {
	}

	@Override
	public void swipeRight() {
	}

	@Override
	public void swipeUp() {
	}
}
