package com.chatsdk.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.chatsdk.R;
import com.chatsdk.business.UserManager;
import com.chatsdk.common.Constant;
import com.chatsdk.common.Utils;
import com.chatsdk.database.model.AzContact;
import com.chatsdk.database.model.IMFile;

import java.util.List;


/**
 * Created by VuVan on 27/12/2015.
 */
public class FileFolderAdapter extends BaseAdapter {

    private LayoutInflater mInflate;
    private Context context;
    private List<IMFile> messages;

    public FileFolderAdapter(Context context, List<IMFile> messages) {
        this.messages = messages;
        this.context = context;
        this.mInflate = (LayoutInflater) context
                .getSystemService(Context.LAYOUT_INFLATER_SERVICE);
    }

    @Override
    public int getCount() {
        return messages.size();
    }

    @Override
    public Object getItem(int position) {
        return position;
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    public void setMessage(List<IMFile> msgs) {
        this.messages = msgs;
        notifyDataSetChanged();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        final HolderView holder;
        if (convertView == null) {
            holder = new HolderView();
            convertView = mInflate.inflate(R.layout.azstack_row_work_file, null);
            holder.tvFileName = (TextView) convertView.findViewById(R.id.tv_file_name);
            holder.tvDate = (TextView) convertView.findViewById(R.id.tv_date);
            holder.tvFileSum = (TextView) convertView.findViewById(R.id.tv_file_sum);
            holder.imFile = (ImageView) convertView.findViewById(R.id.im_file);
            holder.imTypeFile = (ImageView) convertView.findViewById(R.id.im_type_file);
            convertView.setTag(holder);
        } else {
            holder = (HolderView) convertView.getTag();
        }
        IMFile message = messages.get(position);
        holder.tvDate.setText(message.getShortDate());

        int fromId = message.getFromUserId();
        if (message.getChatType() == Constant.CHAT_TYPE_GROUP)
            fromId = message.getSenderId();
        AzContact contact = UserManager.getInstance().getContactUserId(fromId);
        if (contact != null) {
            holder.tvFileSum.setText(contact.getName());
        }

        switch (message.getType()) {
            case Constant.TYPE_AUDIO_INCOME:
            case Constant.TYPE_AUDIO_URL:
            case Constant.TYPE_AUDIO_SENT:
                holder.imTypeFile.setVisibility(View.VISIBLE);
                holder.imFile.setVisibility(View.GONE);
                holder.imTypeFile.setImageResource(R.drawable.azstack_ic_file_audio);
                holder.tvFileName.setText(R.string.chatsdk_audio);
                break;
//            case Constant.TYPE_VIDEO_SEND:
//            case Constant.TYPE_VIDEO_INCOME:
            case Constant.TYPE_FILE_INCOME:
            case Constant.TYPE_FILE_SENT:
                holder.imTypeFile.setVisibility(View.VISIBLE);
                holder.imFile.setVisibility(View.GONE);
                holder.imTypeFile.setImageResource(R.drawable.azstack_ic_file);
                holder.tvFileName.setText(message.getText());
                break;
            case Constant.TYPE_PICTURE_URL:
            case Constant.TYPE_PICTURE_INCOME:
            case Constant.TYPE_PICTURE_SENT:
                holder.imTypeFile.setVisibility(View.GONE);
                holder.imFile.setVisibility(View.VISIBLE);
                holder.imFile.setImageResource(R.drawable.azstack_ic_file_jpg);
                holder.tvFileName.setText(message.getText());
                Utils.displaySmallImageExplorer(context, message.getFileUrl(), holder.imFile);
                break;
        }
        return convertView;
    }

    public class HolderView {
        ImageView imFile, imTypeFile;
        TextView tvFileName, tvDate, tvFileSum;
    }
}
