package com.chatsdk.view;

import com.chatsdk.R;
import android.content.Context;
import android.graphics.drawable.BitmapDrawable;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.PopupWindow;

public class CusPopupWindow {
	private View anchor;
	private PopupWindow window;
	private View root;

	public void setWindow(PopupWindow window) {
		this.window = window;
	}

	/**
	 * @param anchor
	 *            the view that the BetterPopupWindow will be displaying 'from'
	 */
	public CusPopupWindow(View anchor) {
		this.anchor = anchor;
	}

	/**
	 * Anything you want to have happen when created. Probably should create a
	 * view and setup the event listeners on child views.
	 */
	protected void onCreate() {
	}

	@SuppressWarnings("deprecation")
	private void preShow() {
		onCreate();
		this.window.setBackgroundDrawable(new BitmapDrawable());
		this.window.setTouchable(true);
		this.window.setFocusable(true);
		this.window.setOutsideTouchable(true);
		this.window.setContentView(this.root);
	}

	/**
	 * Sets the content view. Probably should be called from {@link onCreate}
	 * 
	 * @param root
	 *            the view the popup will display
	 */
	public void setContentView(View root) {
		this.root = root;
		this.window.setContentView(root);
	}

	/**
	 * Will inflate and set the view from a resource id
	 * 
	 * @param layoutResID
	 */
	public void setContentView(int layoutResID) {
		LayoutInflater inflator = (LayoutInflater) this.anchor.getContext()
				.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
		this.setContentView(inflator.inflate(layoutResID, null));
	}

	/**
	 * If you want to do anything when {@link dismiss} is called
	 * 
	 * @param listener
	 */
	public void setOnDismissListener(PopupWindow.OnDismissListener listener) {
		this.window.setOnDismissListener(listener);
	}

	public void show() {
		this.show(0, 0);
	}

	public void show(int xOffset, int yOffset) {
		this.preShow();
		int[] location = new int[2];
		this.anchor.getLocationOnScreen(location);
		int xPos = location[0] + xOffset;
		int yPos = location[1] + yOffset;
		this.window.setAnimationStyle(R.style.AzStack_PopupWindowAnimation);
		this.window.showAtLocation(this.anchor, Gravity.NO_GRAVITY, xPos, yPos);
	}

	public void dismiss() {
		this.window.dismiss();
	}
}
