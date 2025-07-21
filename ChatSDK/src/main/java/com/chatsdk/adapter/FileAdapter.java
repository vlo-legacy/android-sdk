package com.chatsdk.adapter;

import java.util.List;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;

import com.chatsdk.R;
import com.chatsdk.common.Utils;
import com.chatsdk.database.model.CusFile;

public class FileAdapter extends BaseAdapter {

	private Context mContext;
	private LayoutInflater mInflater;
	private List<CusFile> files;

	public FileAdapter(Context context, List<CusFile> files) {
		mContext = context;
		mInflater = (LayoutInflater) mContext.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
		this.files = files;
	}

	@Override
	public int getCount() {
		return files.size();
	}

	@Override
	public Object getItem(int position) {
		return files.get(position);
	}

	@Override
	public long getItemId(int position) {
		return position;
	}

	public void setFiles(List<CusFile> files) {
		this.files = files;
		notifyDataSetChanged();
	}

	@SuppressLint("ViewHolder")
	@Override
	public View getView(int position, View convertView, ViewGroup viewGroup) {
		ViewHolder holder;
		convertView = mInflater.inflate(R.layout.azstack_row_cusfile, null);
		holder = new ViewHolder();
		holder.tvFileName = (TextView) convertView.findViewById(R.id.tv_file_name);
		holder.tvFileSum = (TextView) convertView.findViewById(R.id.tv_file_sum);
		holder.imFileType = (ImageView) convertView.findViewById(R.id.im_type_file);
		holder.cbSelect = (CheckBox) convertView.findViewById(R.id.cb_select);
		holder.imFile = (ImageView) convertView.findViewById(R.id.im_file);

		CusFile cusFile = files.get(position);
		holder.tvFileName.setText(cusFile.getName());
		if (cusFile.getSize() > 0) {
			holder.tvFileSum.setText(cusFile.getSum());
			holder.tvFileSum.setVisibility(View.VISIBLE);
		} else {
			holder.tvFileSum.setVisibility(View.GONE);
		}

		holder.cbSelect.setChecked(cusFile.isChecked());

		switch (cusFile.getType()) {
		case CusFile.TYPE_BACK: {
			holder.imFileType.setImageResource(R.drawable.azstack_type_back);
		}
			break;
		case CusFile.TYPE_DIRECTORY: {
			holder.imFileType.setImageResource(R.drawable.azstack_type_folder);
		}
			break;
		case CusFile.TYPE_DOCUMENT: {
			holder.imFileType.setImageResource(R.drawable.azstack_type_document);
		}
			break;
		case CusFile.TYPE_IMAGE: {
			// holder.imFileType.setImageResource(R.drawable.type_image);
			holder.imFileType.setVisibility(View.GONE);
			holder.imFile.setVisibility(View.VISIBLE);
			Utils.displaySmallImageExplorer(mContext, "file:///" + cusFile.getPath(), holder.imFile);
		}
			break;
		case CusFile.TYPE_VIDEO: {
			holder.imFileType.setImageResource(R.drawable.azstack_type_image);
		}
			break;
		case CusFile.TYPE_MEDIA: {
			holder.imFileType.setImageResource(R.drawable.azstack_type_audio);
		}
			break;
		case CusFile.TYPE_ZIP: {
			holder.imFileType.setImageResource(R.drawable.azstack_type_zip);
		}
			break;
		default: {
			holder.imFileType.setImageResource(R.drawable.azstack_type_other);
		}
			break;
		}
		return convertView;
	}

	private class ViewHolder {
		TextView tvFileName;
		TextView tvFileSum;
		ImageView imFileType;
		CheckBox cbSelect;
		ImageView imFile;
	}

}
