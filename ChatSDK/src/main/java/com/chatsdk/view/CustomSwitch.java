package com.chatsdk.view;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.widget.ImageView;

import com.chatsdk.R;

public class CustomSwitch extends ImageView {
	public interface OnClickSwitch {
		public void onClick();
	}

	private boolean isCheck = true;
	private OnClickSwitch lis;
	private boolean enable = true;

	public CustomSwitch(Context context) {
		super(context);
		// TODO Auto-generated constructor stub
	}

	public void setOnClickSwitch(OnClickSwitch lis) {
		this.lis = lis;
	}

	public CustomSwitch(Context context, AttributeSet attrs) {
		super(context, attrs);
	}

	public CustomSwitch(Context context, AttributeSet attrs, int defStyleAttr) {
		super(context, attrs, defStyleAttr);
	}

	public void switchCheck() {
		setCheck(!isCheck);
	}

	public void setCheck(boolean pIsCheck) {
		if (enable) {
			isCheck = pIsCheck;
			if (isCheck) {
				this.setImageResource(R.drawable.chatsdk_switch_on);
			} else {
				this.setImageResource(R.drawable.chatsdk_switch_off);
			}
		}
	}

	public boolean getIsCheck() {
		return isCheck;
	}

	public boolean isEnable() {
		return enable;
	}

	public void setEnable(boolean enable) {
		this.enable = enable;
	}

	@Override
	public boolean onTouchEvent(MotionEvent event) {
		int maskedAction = event.getActionMasked();
		switch (maskedAction) {

		case MotionEvent.ACTION_DOWN:
		case MotionEvent.ACTION_POINTER_DOWN: {
			switchCheck();
			this.lis.onClick();
			break;
		}
		case MotionEvent.ACTION_MOVE: {
			break;
		}
		case MotionEvent.ACTION_UP:
		case MotionEvent.ACTION_POINTER_UP:
		case MotionEvent.ACTION_CANCEL: {
			break;
		}
		}
		return true;
	}
}
