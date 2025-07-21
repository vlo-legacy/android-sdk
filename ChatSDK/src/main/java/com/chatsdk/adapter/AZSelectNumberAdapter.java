package com.chatsdk.adapter;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.chatsdk.R;
import com.chatsdk.database.model.NumberPhone;
import com.chatsdk.listener.AZOnClickItemListener;

import java.util.List;

public class AZSelectNumberAdapter extends RecyclerView.Adapter<AZSelectNumberAdapter.ViewHolder> {

    private LayoutInflater mInflater;
    private Context mContext;
    private List<NumberPhone> lstContact;
    private AZOnClickItemListener clickItemListener;

    // Constructor of the class
    public AZSelectNumberAdapter(Context context, List<NumberPhone> lstData,
                                 AZOnClickItemListener clickItemListener) {
        this.mContext = context;
        this.lstContact = lstData;
        this.clickItemListener = clickItemListener;
        this.mInflater = LayoutInflater.from(mContext);
    }

    public void setNotify(List<NumberPhone> channels) {
        this.lstContact = channels;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = mInflater.inflate(R.layout.az_item_info_contact, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder viewHolder, int position) {
        NumberPhone numberPhone = lstContact.get(position);
        viewHolder.tvNumberPhone.setText(numberPhone.number);
    }

    @Override
    public int getItemCount() {
        return lstContact.size();
    }

    // Static inner class to initialize the views of rows
    public class ViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        TextView tvNumberPhone;

        public ViewHolder(View itemView) {
            super(itemView);
            itemView.setOnClickListener(this);
            tvNumberPhone = itemView.findViewById(R.id.tv_number_phone);
        }

        @Override
        public void onClick(View view) {
            clickItemListener.onClick(getLayoutPosition(), lstContact.get(getLayoutPosition()));
        }
    }
}
