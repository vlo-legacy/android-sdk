package com.chatsdk.view;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.ListView;

import com.chatsdk.common.Utils;

public class CusListView extends ListView {

    public CusListView(Context context) {
        super(context);
    }

    public CusListView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public CusListView(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
    }

    @Override
    protected void onSizeChanged(int xNew, int yNew, int xOld, int yOld) {
        super.onSizeChanged(xNew, yNew, xOld, yOld);
        setSelection(getCount());
    }

    @Override
    public void setSelection(int position) {
        super.setSelection(position);
        Utils.log("setSelection = " + position);
    }
}
