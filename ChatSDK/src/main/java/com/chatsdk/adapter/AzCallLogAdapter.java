package com.chatsdk.adapter;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.chatsdk.R;
import com.chatsdk.common.Utils;
import com.chatsdk.database.model.AzCallLog;
import com.chatsdk.listener.AZOnClickItemListener;

import java.util.List;

public class AzCallLogAdapter extends RecyclerView.Adapter<AzCallLogAdapter.ViewHolder> {

    private LayoutInflater mInflater;
    private Context mContext;
    private List<AzCallLog> lstData;
    private AZOnClickItemListener clickItemListener;

    // Constructor of the class
    public AzCallLogAdapter(Context context, List<AzCallLog> lstData, AZOnClickItemListener clickItemListener) {
        this.mContext = context;
        this.lstData = lstData;
        this.clickItemListener = clickItemListener;
        this.mInflater = LayoutInflater.from(mContext);
    }

    public void setNotify(List<AzCallLog> channels) {
        this.lstData = channels;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = mInflater.inflate(R.layout.az_item_call_log, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder viewHolder, int position) {
        AzCallLog azCallLog = lstData.get(position);
        viewHolder.tvName.setText(azCallLog.from);

        int min = azCallLog.duration / 60;
        int sec = azCallLog.duration % 60;
        String stringMin = String.valueOf(min), stringSec = String.valueOf(sec);
        if (min < 10)
            stringMin = "0" + min;
        if (sec < 10)
            stringSec = "0" + sec;
        String time = stringMin + ":" + stringSec;

        viewHolder.tvTime.setText(time);
        if (azCallLog.status == 0) {
            viewHolder.tvStatus.setText(mContext.getString(R.string.support_success));
            viewHolder.tvStatus.setTextColor(mContext.getColor(R.color.chatsdk_green));
        } else if (azCallLog.status == 1) {
            viewHolder.tvStatus.setText(mContext.getString(R.string.chatsdk_reject));
            viewHolder.tvStatus.setTextColor(mContext.getColor(R.color.chatsdk_orange));
        } else {
            viewHolder.tvStatus.setText(mContext.getString(R.string.chatsdk_miss_call));
            viewHolder.tvStatus.setTextColor(mContext.getColor(R.color.chatsdk_red_color));
        }
        String date = Utils.getTimeString(azCallLog.recordTime, mContext);
        viewHolder.tvDate.setText(date);
        Utils.displayAvatarName(mContext, azCallLog.from, viewHolder.imvAvatar);
    }

    @Override
    public int getItemCount() {
        return lstData.size();
    }

    // Static inner class to initialize the views of rows
    public class ViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        TextView tvName, tvTime, tvDate, tvStatus;
        ImageView imvAvatar;

        public ViewHolder(View itemView) {
            super(itemView);
            itemView.setOnClickListener(this);
            tvName = itemView.findViewById(R.id.tv_name);
            tvTime = itemView.findViewById(R.id.tv_time);
            tvDate = itemView.findViewById(R.id.tv_date);
            tvStatus = itemView.findViewById(R.id.tv_status);
            imvAvatar = itemView.findViewById(R.id.imv_avatar);
        }

        @Override
        public void onClick(View view) {
            clickItemListener.onClick(getLayoutPosition(), lstData.get(getLayoutPosition()));
        }
    }
}
