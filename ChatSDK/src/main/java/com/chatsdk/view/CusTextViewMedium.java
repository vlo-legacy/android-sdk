package com.chatsdk.view;

import android.content.Context;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.widget.TextView;

public class CusTextViewMedium extends TextView {

	Context context;
	String ttfName = "fonts/AzRoboto-Medium.ttf";

	String TAG = getClass().getName();

	public CusTextViewMedium(Context context, AttributeSet attrs) {
		super(context, attrs);
		this.context = context;
//		initFont();
	}

	private void initFont() {
		Typeface font = Typeface.createFromAsset(context.getAssets(), ttfName);
		setTypeface(font);
	}

	@Override
	public void setTypeface(Typeface tf) {
		super.setTypeface(tf);
	}
}