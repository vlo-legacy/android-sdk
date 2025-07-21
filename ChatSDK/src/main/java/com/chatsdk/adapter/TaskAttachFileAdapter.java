package com.chatsdk.adapter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.chatsdk.R;
import com.chatsdk.common.Utils;
import com.chatsdk.database.model.CusFile;

import java.util.List;

public class TaskAttachFileAdapter extends BaseAdapter {

    private Context mContext;
    private LayoutInflater mInflater;
    private List<CusFile> files;
    private TaskAttachFileAdapterListener taskAttachFileAdapterListener;

    public TaskAttachFileAdapter(Context context, List<CusFile> files, TaskAttachFileAdapterListener taskAttachFileAdapterListener) {
        mContext = context;
        mInflater = (LayoutInflater) mContext.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        this.files = files;
        this.taskAttachFileAdapterListener = taskAttachFileAdapterListener;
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

    @Override
    public int getViewTypeCount() {
        return 3;
    }

    @SuppressLint("ViewHolder")
    @Override
    public View getView(final int position, View convertView, ViewGroup viewGroup) {
        ViewHolder holder;
        if (convertView == null) {
            holder = new ViewHolder();
            convertView = mInflater.inflate(R.layout.azstack_row_task_file_attach, null);
            holder.imPhoto = (ImageView) convertView.findViewById(R.id.im_photo);
            holder.tvName = (TextView) convertView.findViewById(R.id.tv_name);
            holder.imAddNew = (ImageView) convertView.findViewById(R.id.im_add_new);
            holder.imRemove = (ImageView) convertView.findViewById(R.id.im_remove);
            holder.vContent = convertView.findViewById(R.id.v_content);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        CusFile cusFile = files.get(position);
        switch (cusFile.getType()) {
            case CusFile.TYPE_IMAGE:
                holder.imRemove.setVisibility(View.VISIBLE);
                holder.tvName.setVisibility(View.GONE);
                holder.imPhoto.setVisibility(View.VISIBLE);
                holder.imAddNew.setVisibility(View.GONE);
                Utils.displaySmallImageExplorer(mContext, "file:///" + cusFile.getPath(), holder.imPhoto);
                break;
            case CusFile.TYPE_ADD_NEW:
                holder.imRemove.setVisibility(View.GONE);
                holder.tvName.setVisibility(View.GONE);
                holder.imPhoto.setVisibility(View.GONE);
                holder.imAddNew.setVisibility(View.VISIBLE);
                break;
            default:
                holder.imRemove.setVisibility(View.VISIBLE);
                holder.tvName.setVisibility(View.VISIBLE);
                holder.imPhoto.setVisibility(View.GONE);
                holder.imAddNew.setVisibility(View.VISIBLE);
                holder.tvName.setText(cusFile.getName());
                break;
        }

        holder.imRemove.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                taskAttachFileAdapterListener.onRemove(position);
            }
        });

        return convertView;
    }

    private class ViewHolder {
        TextView tvName;
        ImageView imPhoto;
        ImageView imAddNew;
        ImageView imRemove;
        View vContent;
    }

    public interface TaskAttachFileAdapterListener {
        public void onRemove(int position);
    }
}
