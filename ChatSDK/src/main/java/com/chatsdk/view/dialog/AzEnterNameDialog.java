package com.chatsdk.view.dialog;

import android.app.Dialog;
import android.content.Context;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MotionEvent;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import com.chatsdk.R;
import com.chatsdk.common.Constant;
import com.chatsdk.common.Utils;

public class AzEnterNameDialog extends Dialog {
	private TextView btnNegative;
	private TextView btnPositive;
	private EditText etName;
	private TextView tvTitle;
	private TextView tvHelp;

	private String oldName = "";

	public AzEnterNameDialog(Context context) {
		super(context, R.style.AzStack_Theme_Dialog);
		setContentView(R.layout.azstack_dialog_enter_group_name);

		btnNegative = (TextView) findViewById(R.id.btn_negative);
		btnPositive = (TextView) findViewById(R.id.btn_positive);
		etName = (EditText) findViewById(R.id.et_name);
		tvTitle = (TextView) findViewById(R.id.tv_title);
		tvHelp = (TextView) findViewById(R.id.tv_help);
		btnPositive.setEnabled(false);
		btnPositive.setTextColor(getContext().getResources().getColor(R.color.chatsdk_gray_dark));

		etName.addTextChangedListener(new TextWatcher() {

			@Override
			public void onTextChanged(CharSequence s, int start, int before, int count) {
			}

			@Override
			public void beforeTextChanged(CharSequence s, int start, int count, int after) {
			}

			@Override
			public void afterTextChanged(Editable arg0) {
				String text = etName.getText().toString().trim();
				if (text.length() < Constant.Param.MIN_LENGHT_NAME || text.equals(oldName)) {
					btnPositive.setEnabled(false);
					btnPositive.setTextColor(getContext().getResources().getColor(R.color.chatsdk_gray_dark));
				} else {
					btnPositive.setEnabled(true);
					btnPositive.setTextColor(getContext().getResources().getColor(R.color.chatsdk_text_button_dialog));
				}
			}
		});
	}

	@Override
	public boolean dispatchTouchEvent(MotionEvent event) {
		boolean ret = super.dispatchTouchEvent(event);
		if (event.getAction() == MotionEvent.ACTION_DOWN) {
			int[] scoord = new int[2];
			etName.getLocationOnScreen(scoord);
			if (!(event.getX() > scoord[0] && event.getX() < scoord[0] + etName.getWidth() && event.getY() > scoord[1] && event
					.getY() < scoord[1] + etName.getHeight())) {
				Utils.hideKeyboardDialog(AzEnterNameDialog.this);
			}
		}
		return ret;
	}

	public void setTitle(int rid) {
		tvTitle.setText(getContext().getString(rid));
	}

	public void setTitle(String title) {
		tvTitle.setText(title);
	}

	public void setHelp(int rid) {
		tvHelp.setText(getContext().getString(rid));
	}

	public void setHintName(int hint) {
		etName.setHint(getContext().getString(hint));
	}

	public void setModeRename(String name) {
		oldName = name;
		tvTitle.setText(R.string.chatsdk_rename_group);
		etName.setText(name);
		etName.setSelection(name.length());
	}

	public void setRename(String name) {
		oldName = name;
		etName.setText(name);
		etName.setSelection(name.length());
	}

	public String getName() {
		return etName.getText().toString().trim();
	}

	public void setNegative(String label, final BtnCreateGroupDialogListener listener) {
		btnNegative.setText(label);
		btnNegative.setOnClickListener(new android.view.View.OnClickListener() {

			@Override
			public void onClick(View v) {
				if (listener != null) {
					listener.onClick();
				}
				if (!noDismiss)
					dismiss();
			}
		});
	}

	public void setPositive(String label, final BtnCreateGroupDialogListener listener) {
		btnPositive.setText(label);
		btnPositive.setOnClickListener(new android.view.View.OnClickListener() {

			@Override
			public void onClick(View v) {
				if (!Utils.checkNetwork(getContext())) {
					Utils.reportMessage(getContext(), getContext().getString(R.string.chatsdk_no_connection));
					return;
				}

				if (listener != null) {
					listener.onClick();
				}
				if (!noDismiss)
					dismiss();
			}
		});
	}

	private boolean noDismiss = false;

	public void setNoDismiss() {
		noDismiss = true;
	}

	public interface BtnCreateGroupDialogListener {
		public void onClick();
	}
}
