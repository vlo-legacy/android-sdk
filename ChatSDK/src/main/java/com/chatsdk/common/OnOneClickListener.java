package com.chatsdk.common;

import android.os.Handler;
import android.view.View;
import android.view.View.OnClickListener;

public abstract class OnOneClickListener implements OnClickListener {
	boolean clickable = true;
	private Handler handler = new Handler();
	private final int CLICK_DELAY_TIME = 500;

	public void onClick(View v) {
		if (clickable) {
			clickable = false;
			handler.postDelayed(new Runnable() {

				@Override
				public void run() {
					clickable = true;
				}
			}, CLICK_DELAY_TIME);
			onOneClick(v);
		}
	}

	public abstract void onOneClick(View v);

}
