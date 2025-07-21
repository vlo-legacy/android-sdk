package com.chatsdk.view.uikit;

import android.content.Context;
import android.graphics.Canvas;
import android.util.AttributeSet;
import android.widget.RelativeLayout;

import com.chatsdk.AzUI;

/**
 * Created by ChatSDK on 10/9/2015.
 */
public class AzActionbarRelativeLayout extends RelativeLayout {
    public AzActionbarRelativeLayout(Context context) {
        super(context);
        init();
    }

    public AzActionbarRelativeLayout(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public AzActionbarRelativeLayout(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        init();
    }

    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
    }

    private void init() {
        setBackgroundColor(AzUI.getInstance(getContext()).getHeaderColor());
    }
}
