package com.chatsdk.view;

import android.content.Context;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.widget.EditText;

public class CusEditTextLight extends EditText {

    Context context;
    String ttfName = "fonts/AzRoboto-Light.ttf";

    String TAG = getClass().getName();

    public CusEditTextLight(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.context = context;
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