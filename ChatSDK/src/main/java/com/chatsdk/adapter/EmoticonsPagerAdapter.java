package com.chatsdk.adapter;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import android.content.Context;
import androidx.viewpager.widget.PagerAdapter;
import androidx.viewpager.widget.ViewPager;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.GridView;

import com.chatsdk.R;
import com.chatsdk.adapter.StickerAdapter.EmotionClickListener;
import com.chatsdk.database.model.Sticker;

public class EmoticonsPagerAdapter extends PagerAdapter {

	private Context mContext;
	private EmotionClickListener mListener;
	private Map<Integer, List<Sticker>> emotions = new HashMap<Integer, List<Sticker>>();

	public EmoticonsPagerAdapter(Context context, Map<Integer, List<Sticker>> emoticons, EmotionClickListener listener) {
		this.mContext = context;
		this.mListener = listener;
		this.emotions = emoticons;
	}

	public void setEmotions(Map<Integer, List<Sticker>> emotions) {
		this.emotions = emotions;
		notifyDataSetChanged();
	}

	@Override
	public int getCount() {
		return emotions.size();
	}

	@Override
	public Object instantiateItem(View collection, int position) {
		View layout = ((LayoutInflater) mContext.getSystemService(Context.LAYOUT_INFLATER_SERVICE)).inflate(
				R.layout.chatsdk_emotions_grid, null);

		GridView gridView = (GridView) layout.findViewById(R.id.emotions_grid);
		StickerAdapter adapter = new StickerAdapter(mContext, emotions.get(position), mListener);
		gridView.setAdapter(adapter);

		((ViewPager) collection).addView(layout);

		return layout;
	}

	@Override
	public void destroyItem(View collection, int position, Object view) {
		((ViewPager) collection).removeView((View) view);
	}

	@Override
	public boolean isViewFromObject(View view, Object object) {
		return view == object;
	}
}