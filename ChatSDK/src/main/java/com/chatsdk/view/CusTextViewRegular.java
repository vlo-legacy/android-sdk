package com.chatsdk.view;

import android.content.Context;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.widget.TextView;

public class CusTextViewRegular extends TextView {

	Context context;
	public static String ttfName = "fonts/AzRoboto-Regular.ttf";

	String TAG = getClass().getName();

	public CusTextViewRegular(Context context, AttributeSet attrs) {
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