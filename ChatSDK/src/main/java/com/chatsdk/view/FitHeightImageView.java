package com.chatsdk.view;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.util.AttributeSet;
import android.widget.ImageView;

public class FitHeightImageView extends ImageView {

	public FitHeightImageView(Context context) {
		super(context);
	}

	public FitHeightImageView(Context context, AttributeSet attrs) {
		super(context, attrs);
	}

	public FitHeightImageView(Context context, AttributeSet attrs, int defStyle) {
		super(context, attrs, defStyle);
	}

	@Override
	protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
		super.onMeasure(widthMeasureSpec, heightMeasureSpec);
		int height = getMeasuredHeight() - getPaddingTop() - getPaddingBottom();
		Bitmap bitmap = ((BitmapDrawable) getDrawable()).getBitmap();
		int bitmapWidth = bitmap.getWidth();
		int bitmapHeight = bitmap.getHeight();
		float scale = ((float) height) / bitmapHeight;
		int width = (int) (scale * bitmapWidth);

		setMeasuredDimension(width, height);
	}
}
