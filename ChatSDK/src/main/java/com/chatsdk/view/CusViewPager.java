package com.chatsdk.view;

import android.annotation.SuppressLint;
import android.content.Context;
import androidx.viewpager.widget.ViewPager;
import android.util.AttributeSet;
import android.view.MotionEvent;

public class CusViewPager extends ViewPager {

	private boolean isEnabled = true;

	public CusViewPager(Context context, AttributeSet attrs) {
		super(context, attrs);
	}

	@SuppressLint("ClickableViewAccessibility")
	@Override
	public boolean onTouchEvent(MotionEvent event) {
		return this.isEnabled && super.onTouchEvent(event);
	}

	@Override
	public boolean onInterceptTouchEvent(MotionEvent event) {
		return isEnabled && super.onInterceptTouchEvent(event);
	}

	public void setPagingEnabled(boolean isEnabled) {
		this.isEnabled = isEnabled;
	}

}
