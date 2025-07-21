package com.chatsdk.view;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.BitmapDrawable;
import android.util.AttributeSet;
import android.widget.ImageView;

import com.chatsdk.common.Utils;

public class RoundImageViewMessage extends ImageView {

	public RoundImageViewMessage(Context context) {
		super(context);
	}

	public RoundImageViewMessage(Context context, AttributeSet attrs) {
		super(context, attrs);
	}

	public RoundImageViewMessage(Context context, AttributeSet attrs, int defStyle) {
		super(context, attrs, defStyle);
	}

	@SuppressLint("DrawAllocation")
	@Override
	public void onDraw(Canvas canvas) {
		BitmapDrawable drawable = (BitmapDrawable) getDrawable();

		if (drawable == null) {
			return;
		}

		if (getWidth() == 0 || getHeight() == 0) {
			return;
		}

		Bitmap fullSizeBitmap = drawable.getBitmap();

		int scaledWidth = getMeasuredWidth();
		int scaledHeight = getMeasuredHeight();

		Bitmap scaleBm;

		if (fullSizeBitmap.getWidth() >= fullSizeBitmap.getHeight()) {

			scaleBm = Bitmap.createBitmap(fullSizeBitmap, fullSizeBitmap.getWidth() / 2 - fullSizeBitmap.getHeight()
					/ 2, 0, fullSizeBitmap.getHeight(), fullSizeBitmap.getHeight());

		} else {

			scaleBm = Bitmap.createBitmap(fullSizeBitmap, 0, fullSizeBitmap.getHeight() / 2 - fullSizeBitmap.getWidth()
					/ 2, fullSizeBitmap.getWidth(), fullSizeBitmap.getWidth());
		}
		Bitmap mScaledBitmap;
		if (scaledWidth == fullSizeBitmap.getWidth() && scaledHeight == fullSizeBitmap.getWidth()) {
			mScaledBitmap = fullSizeBitmap;
		} else {
			mScaledBitmap = Bitmap.createScaledBitmap(scaleBm, scaledWidth, scaledWidth, true /* filter */);
		}
		Bitmap roundBitmap = Utils.getRoundedCornerBitmap(getContext(), mScaledBitmap, 60, scaledWidth, scaledWidth,
				false, false, false, false);
		canvas.drawBitmap(roundBitmap, 0, 0, null);
		roundBitmap.recycle();
		// scaleBm.recycle();
		// mScaledBitmap.recycle();
	}

}
