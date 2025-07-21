package com.chatsdk.view;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.util.AttributeSet;
import android.widget.ImageView;

public class FitWidthImageView extends ImageView {

	public FitWidthImageView(Context context) {
		super(context);
	}

	public FitWidthImageView(Context context, AttributeSet attrs) {
		super(context, attrs);
	}

	public FitWidthImageView(Context context, AttributeSet attrs, int defStyle) {
		super(context, attrs, defStyle);
	}

	@Override
	protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
		super.onMeasure(widthMeasureSpec, heightMeasureSpec);
		int width = getMeasuredWidth() - getPaddingLeft() - getPaddingRight();
		Bitmap bitmap = ((BitmapDrawable) getDrawable()).getBitmap();
		int bitmapWidth = bitmap.getWidth();
		int bitmapHeight = bitmap.getHeight();
		float scale = ((float) width) / bitmapWidth;
		int height = (int) (scale * bitmapHeight);

		setMeasuredDimension(width, height);
	}
}
