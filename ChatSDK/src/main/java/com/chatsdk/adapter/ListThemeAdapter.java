package com.chatsdk.adapter;

import java.util.ArrayList;
import java.util.List;

import android.content.Context;
import android.graphics.Bitmap.Config;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;

import com.chatsdk.R;
import com.chatsdk.common.LocalImageLoader;
import com.chatsdk.universalimageloader.core.DisplayImageOptions;

public class ListThemeAdapter extends BaseAdapter {
    private DisplayImageOptions options = new DisplayImageOptions.Builder().resetViewBeforeLoading(true)
            .bitmapConfig(Config.ARGB_8888).cacheInMemory(true).build();
    private ArrayList<String> themeList;
    private ThemeClickListener mListener;
    private LayoutInflater mInflater;
    private int index;

    public ListThemeAdapter(Context context, List<String> themeList, ThemeClickListener listener) {
        mInflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        this.themeList = (ArrayList<String>) themeList;
        this.mListener = listener;
    }

    @Override
    public int getCount() {
        return themeList.size();
    }

    @Override
    public Object getItem(int pos) {
        return themeList.get(pos);
    }

    @Override
    public long getItemId(int id) {
        return 0;
    }

    public void setItemSelected(int index) {
        this.index = index;
        this.notifyDataSetChanged();
    }

    @Override
    public View getView(final int pos, View convertView, ViewGroup parent) {
        convertView = mInflater.inflate(R.layout.chatsdk_theme_item, parent, false);
        ViewHolder viewHolder = new ViewHolder();
        viewHolder.imvTheme = (ImageView) convertView.findViewById(R.id.imv_theme);

        final String theme = themeList.get(pos);
        if (pos == 0)
            viewHolder.imvTheme.setImageResource(R.drawable.chatsdk_bg_chat_0_small);
        else
            LocalImageLoader.getInstance().displayImage(theme, viewHolder.imvTheme, options);

        if (index == pos) {
            convertView.findViewById(R.id.v_theme_item).setBackgroundResource(
                    R.drawable.chatsdk_shape_background_items_threadlist);
        } else {
            convertView.findViewById(R.id.v_theme_item).setBackgroundResource(R.drawable.chatsdk_shape_background);
        }

        convertView.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View arg0) {
                mListener.onThemeSelect(theme);
                setItemSelected(pos);
            }
        });

        return convertView;

    }

    private static class ViewHolder {
        ImageView imvTheme;
    }

    public interface ThemeClickListener {
        public void onThemeSelect(String theme);
    }
}
