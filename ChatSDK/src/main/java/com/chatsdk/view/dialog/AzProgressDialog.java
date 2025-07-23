package com.chatsdk.view.dialog;

import com.chatsdk.R;

import android.app.ProgressDialog;
import android.content.Context;
import android.widget.TextView;

public class AzProgressDialog extends ProgressDialog {

	public AzProgressDialog(Context context, String message) {
		super(context);
		setContentView(R.layout.chatsdk_progress_dialog);
		setCancelable(true);
		TextView tvMessage = (TextView)findViewById(R.id.tv_message);
		tvMessage.setText(message);
	}

	@Override
	public void show() {
		super.show();
	}
}
