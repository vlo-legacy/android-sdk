package com.chatsdk.view.dialog;

import android.app.Dialog;
import android.content.Context;
import android.view.View;
import android.widget.TextView;

import com.chatsdk.R;
import com.chatsdk.view.dialog.AzDialog.BtnDialogListener;

public class AzOkDialog extends Dialog {

	private TextView tvContent;
	private View btnOk;

	public AzOkDialog(Context context) {
		super(context, android.R.style.Theme_Translucent_NoTitleBar);
		setContentView(R.layout.chatsdk_dialog_ok);

		tvContent = (TextView) findViewById(R.id.tv_content);
		btnOk = findViewById(R.id.btn_ok);
	}

	public AzOkDialog(Context context, String content) {
		this(context);
		setContent(content);
	}

	public void setContent(String content) {
		tvContent.setText(content);
	}

	public void setOkListener(final BtnDialogListener listener) {
		btnOk.setOnClickListener(new android.view.View.OnClickListener() {

			@Override
			public void onClick(View v) {
				if (listener != null) {
					listener.onClick();
				}
				dismiss();
			}
		});
	}

}
