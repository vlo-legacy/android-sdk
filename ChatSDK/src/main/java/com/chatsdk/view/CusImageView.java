package com.chatsdk.view;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.Drawable.ConstantState;
import android.graphics.drawable.DrawableContainer.DrawableContainerState;
import android.graphics.drawable.StateListDrawable;
import android.util.AttributeSet;
import android.util.StateSet;
import android.widget.ImageView;

public class CusImageView extends ImageView {

	public CusImageView(Context context) {
		super(context);
	}

	public CusImageView(Context context, AttributeSet attrs) {
		super(context, attrs);
	}

	public CusImageView(Context context, AttributeSet attrs, int defStyle) {
		super(context, attrs, defStyle);
	}

	@Override
	protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
		super.onMeasure(widthMeasureSpec, heightMeasureSpec);
		int width = getMeasuredWidth();
		Drawable drawable = getDrawable();
		BitmapDrawable bmDrawable = null;

		if (drawable instanceof BitmapDrawable) {
			bmDrawable = (BitmapDrawable) getDrawable();
		} else if (drawable instanceof StateListDrawable) {
			StateListDrawable stateDrwbl = (StateListDrawable) drawable;
			int[] currentState = stateDrwbl.getState();
			ConstantState constantState = stateDrwbl.getConstantState();
			if (constantState instanceof DrawableContainerState) {
				DrawableContainerState drwblContainerState = (DrawableContainerState) constantState;
				final Drawable[] drawables = drwblContainerState.getChildren();

				if (drawables != null && drawables.length > 0) {
					for (int i = 0; i < drawables.length; i++) {
						Drawable d = drawables[i];
						if (d == null) {
							continue;
						}
						int[] state = d.getState();
						if (StateSet.stateSetMatches(state, currentState)
								&& state.length > 0) {
							bmDrawable = (BitmapDrawable) d;
							break;
						}
					}
				}
			}

		}

		if (bmDrawable == null) {
			return;
		}

		Bitmap bitmap = bmDrawable.getBitmap();
		int bitmapWidth = bitmap.getWidth();
		int bitmapHeight = bitmap.getHeight();
		float scale = ((float) width) / bitmapWidth;
		int height = (int) (scale * bitmapHeight);

		setMeasuredDimension(width, height);
	}

	@SuppressLint("DrawAllocation")
	@Override
	public void onDraw(Canvas canvas) {
		Drawable drawable = getDrawable();
		BitmapDrawable bmDrawable = null;
		if (drawable instanceof BitmapDrawable) {
			bmDrawable = (BitmapDrawable) getDrawable();
		} else if (drawable instanceof StateListDrawable) {
			StateListDrawable stateDrwbl = (StateListDrawable) drawable;
			int[] currentState = stateDrwbl.getState();
			ConstantState constantState = stateDrwbl.getConstantState();
			if (constantState instanceof DrawableContainerState) {
				DrawableContainerState drwblContainerState = (DrawableContainerState) constantState;
				final Drawable[] drawables = drwblContainerState.getChildren();

				if (drawables != null && drawables.length > 0) {
					for (int i = 0; i < drawables.length; i++) {
						Drawable d = drawables[i];
						if (d == null) {
							continue;
						}
						int[] state = d.getState();
						if (StateSet.stateSetMatches(state, currentState)
								&& state.length > 0) {
							bmDrawable = (BitmapDrawable) d;
							break;
						}
					}
				}
			}
		}

		if (bmDrawable == null) {
			return;
		}

		if (getWidth() == 0 || getHeight() == 0) {
			return;
		}

		Bitmap fullSizeBitmap = bmDrawable.getBitmap();

		int width = fullSizeBitmap.getWidth();
		int height = fullSizeBitmap.getHeight();

		int scaledWidth = getMeasuredWidth();

		float scale = ((float) scaledWidth) / width;

		Matrix matrix = new Matrix();
		matrix.postScale(scale, scale);

		// Create a new bitmap and convert it to a format understood by the
		// ImageView
		Bitmap scaledBitmap = Bitmap.createBitmap(fullSizeBitmap, 0, 0, width,
				height, matrix, true);
		canvas.drawBitmap(scaledBitmap, 0, 0, null);

	}

}
