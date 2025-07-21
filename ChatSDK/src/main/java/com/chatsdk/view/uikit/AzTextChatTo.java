package com.chatsdk.view.uikit;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.widget.TextView;

import com.chatsdk.AzUI;
import com.chatsdk.view.CusTextViewRegular;

/**
 * Created by tantn5 on 10/9/2015.
 */
public class AzTextChatTo extends TextView {
    public AzTextChatTo(Context context) {
        super(context);
        init();
    }

    public AzTextChatTo(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public AzTextChatTo(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        init();
    }

    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
    }

    private void init() {
        Typeface font = Typeface.createFromAsset(getContext().getAssets(), CusTextViewRegular.ttfName);
        setTypeface(font);
        setTextSize(AzUI.getInstance(getContext()).getTextChatSize());
        setTextColor(AzUI.getInstance(getContext()).getTextChatToColor());
    }
}
