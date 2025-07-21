package com.chatsdk.common;

import android.content.Intent;
import android.net.Uri;
import android.text.style.ClickableSpan;
import android.view.View;
import android.webkit.URLUtil;

/**
 * Created by luannguyen on 6/14/2016.
 */
public class InternalURLSpan extends ClickableSpan {

    private String link;

    public InternalURLSpan() {

    }

    public InternalURLSpan(String text) {
        this.link = text;
    }

    @Override
    public void onClick(View widget) {
        String url = Constant.CYRADAR_CHECK_BASE_URL + URLUtil.guessUrl(link);
        Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
        widget.getContext().startActivity(i);
    }

}
