package com.chatsdk.extralibs.draw;

import java.util.List;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.RelativeLayout.LayoutParams;

import com.chatsdk.R;
import com.chatsdk.common.Common;

@SuppressLint("ViewHolder")
public class GunDrawGirdViewColorAdapter extends BaseAdapter {
	private List<Integer> listColor = GunDrawColorConstant.listColor;
	private Context context;
	private int width = 0;
	private LayoutParams params;
	private GunDrawOnColorSelect listener;
	private int colorSelected;

	public GunDrawGirdViewColorAdapter(Context context, GunDrawOnColorSelect listener, int colorSelected) {
		this.context = context;
		this.listener = listener;
		this.colorSelected = colorSelected;
		width = Common.screenSize.x / 9;
		params = new LayoutParams(width, width);
	}

	@Override
	public int getCount() {
		return listColor.size();
	}

	@Override
	public Object getItem(int pos) {
		return listColor.get(pos);
	}

	@Override
	public long getItemId(int pos) {
		return 0;
	}

	@Override
	public View getView(final int pos, View convertView, ViewGroup container) {
		LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);

		View view = inflater.inflate(R.layout.chatsdk_gun_draw_color_item, null);
		ImageView imvColor = (ImageView) view.findViewById(R.id.im_color);
		imvColor.setBackgroundColor(listColor.get(pos));
		LayoutParams pr = (LayoutParams) imvColor.getLayoutParams();
		pr.width = params.width * 9 / 10;
		pr.height = params.height * 9 / 10;
		imvColor.setLayoutParams(pr);

		if (colorSelected == listColor.get(pos)) {
			view.setBackgroundResource(R.color.chatsdk_app_color);
		} else {
			view.setBackgroundResource(R.color.chatsdk_transparent);
		}

		view.setOnClickListener(new OnClickListener() {

			@Override
			public void onClick(View arg0) {
				colorSelected = listColor.get(pos);
				listener.colorSelect(listColor.get(pos));
				notifyDataSetChanged();
			}
		});

		return view;
	}
}
