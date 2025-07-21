package com.chatsdk.adapter;

import java.util.List;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;

import com.chatsdk.database.model.AzRecent;
import com.chatsdk.view.holder.RecentHolder;

public class RecentAdapter extends BaseAdapter {
	private List<AzRecent> recents;
	private Context context;
	private LayoutInflater inflater;

	public RecentAdapter(Context context, List<AzRecent> recents) {
		this.context = context;
		this.recents = recents;
		this.inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
	}

	@Override
	public int getCount() {
		return recents.size();
	}

	@Override
	public Object getItem(int pos) {
		return recents.get(pos);
	}

	@Override
	public long getItemId(int pos) {
		return pos;
	}

	public void setRecents(List<AzRecent> recents) {
		this.recents = recents;
		notifyDataSetChanged();
	}

	@Override
	public View getView(int pos, View view, ViewGroup arg2) {
		RecentHolder recentHolder;
		if (view == null) {
			recentHolder = new RecentHolder(context, inflater);
		} else {
			recentHolder = (RecentHolder) view.getTag();
		}

		AzRecent recent = recents.get(pos);
		recentHolder.setRecent(recent);

		return recentHolder.getView();
	}
}
