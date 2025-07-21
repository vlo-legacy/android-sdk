package com.chatsdk.view;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.RelativeLayout;

public class CusRelativeLayout extends RelativeLayout {

	public CusRelativeLayout(Context context) {
		super(context);
	}

	public CusRelativeLayout(Context context, AttributeSet attrs) {
		super(context, attrs);
	}

	public CusRelativeLayout(Context context, AttributeSet attrs, int defStyle) {
		super(context, attrs, defStyle);
	}

	@Override
	protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
		super.onMeasure(widthMeasureSpec, heightMeasureSpec);
		int width = getMeasuredWidth();
		int height = width / 2;
		setMeasuredDimension(width, height);
	}

}
