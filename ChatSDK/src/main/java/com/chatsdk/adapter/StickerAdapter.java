package com.chatsdk.adapter;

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
import com.chatsdk.database.model.Sticker;
import com.chatsdk.universalimageloader.core.DisplayImageOptions;

public class StickerAdapter extends BaseAdapter {

	private List<Sticker> lstStickers;
	private LayoutInflater mInflater;
	private DisplayImageOptions options = new DisplayImageOptions.Builder().resetViewBeforeLoading(true)
			.bitmapConfig(Config.ARGB_8888).showImageForEmptyUri(R.drawable.chatsdk_sticker_emoticon)
			.showImageOnFail(R.drawable.chatsdk_sticker_emoticon).showImageOnLoading(R.drawable.chatsdk_sticker_emoticon)
			.cacheInMemory(true).build();
	private EmotionClickListener mListener;

	public StickerAdapter(Context context, List<Sticker> stickers, EmotionClickListener listener) {
		mInflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
		lstStickers = stickers;
		mListener = listener;
	}

	@Override
	public int getCount() {
		return lstStickers.size();
	}

	@Override
	public Object getItem(int position) {
		return lstStickers.get(position);
	}

	@Override
	public long getItemId(int position) {
		return position;
	}

	public Sticker getSticker(int position) {
		return lstStickers.get(position);
	}

	@Override
	public View getView(int position, View convertView, ViewGroup arg2) {
		ViewHolder holder;
		if (convertView == null) {
			convertView = mInflater.inflate(R.layout.chatsdk_sticker_cell, null);
			holder = new ViewHolder();
			holder.imSticker = (ImageView) convertView.findViewById(R.id.im_sticker);
			convertView.setTag(holder);
		} else {
			holder = (ViewHolder) convertView.getTag();
		}

		final Sticker sticker = lstStickers.get(position);
		LocalImageLoader.getInstance().displayImage(sticker.getPath(), holder.imSticker, options);

		convertView.setOnClickListener(new OnClickListener() {

			@Override
			public void onClick(View arg0) {
				mListener.onEmotionSelect(sticker);
			}
		});
		return convertView;
	}

	private class ViewHolder {
		ImageView imSticker;
	}

	public interface EmotionClickListener {

		public void onEmotionSelect(Sticker sticker);

	}

}
