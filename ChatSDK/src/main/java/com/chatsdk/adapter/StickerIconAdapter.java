package com.chatsdk.adapter;

import java.util.List;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;

import com.chatsdk.R;
import com.chatsdk.common.LocalImageLoader;
import com.chatsdk.universalimageloader.core.DisplayImageOptions;

public class StickerIconAdapter extends BaseAdapter {

	private List<String> lstIcons;
	private boolean[] selected;
	private LayoutInflater mInflater;
	private DisplayImageOptions options = new DisplayImageOptions.Builder()
			.showImageOnLoading(R.drawable.azstack_sticker_emoticon).showImageForEmptyUri(R.drawable.azstack_sticker_emoticon)
			.showImageOnFail(R.drawable.azstack_sticker_emoticon).cacheInMemory(true).build();
	private OnStickerChangeListener mListener;

	public StickerIconAdapter(Context context, List<String> icons, OnStickerChangeListener listener) {
		mInflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
		lstIcons = icons;
		selected = new boolean[lstIcons.size()];
		for (int i = 0; i < selected.length; i++) {
			selected[i] = false;
		}
		selected[0] = true;
		mListener = listener;
	}

	public void setIcons(List<String> lstIcons) {
		this.lstIcons = lstIcons;
		notifyDataSetChanged();
	}

	@Override
	public int getCount() {
		return lstIcons.size();
	}

	@Override
	public Object getItem(int position) {
		return lstIcons.get(position);
	}

	@Override
	public long getItemId(int position) {
		return position;
	}

	public void setSelected(int position) {
		for (int i = 0; i < selected.length; i++) {
			selected[i] = false;
		}
		selected[position] = true;
	}

	public boolean isSelected(int position) {
		return selected[position];
	}

	@Override
	public View getView(final int position, View convertView, ViewGroup arg2) {
		ViewHolder holder;
		if (convertView == null) {
			convertView = mInflater.inflate(R.layout.azstack_sticker_column, null);
			holder = new ViewHolder();
			holder.imSticker = (ImageView) convertView.findViewById(R.id.im_sticker_icon);
			convertView.setTag(holder);
		} else {
			holder = (ViewHolder) convertView.getTag();
		}

		String url = lstIcons.get(position);
		LocalImageLoader.getInstance().displayImage(url, holder.imSticker, options);

		if (selected[position]) {
			convertView.setBackgroundResource(R.color.chatsdk_item_selected);
		} else {
			convertView.setBackgroundResource(android.R.color.transparent);
		}

		convertView.setOnClickListener(new OnClickListener() {

			@Override
			public void onClick(View v) {
				if (!isSelected(position)) {
					mListener.onStickerChange(position);
				}
			}
		});

		return convertView;
	}

	private class ViewHolder {
		ImageView imSticker;
	}

	public interface OnStickerChangeListener {
		public void onStickerChange(int position);
	}

}
