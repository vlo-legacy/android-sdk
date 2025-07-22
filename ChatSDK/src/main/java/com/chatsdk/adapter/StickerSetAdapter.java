package com.chatsdk.adapter;

import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.appcompat.app.AlertDialog;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import com.chatsdk.R;
import com.chatsdk.activity.StickerDetailActivity;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.Notify;
import com.chatsdk.common.Utils;
import com.chatsdk.database.model.StickerSet;

import java.io.File;
import java.util.List;

public class StickerSetAdapter extends BaseAdapter {

    private LayoutInflater mInflater;
    private List<StickerSet> stickerSets;
    private Context mContext;

    public StickerSetAdapter(Context context, List<StickerSet> stickerSets) {
        mInflater = (LayoutInflater) context
                .getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        this.stickerSets = stickerSets;
        mContext = context;
    }

    @Override
    public int getCount() {
        return stickerSets.size();
    }

    @Override
    public Object getItem(int position) {
        return stickerSets.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    public void setStickerSets(List<StickerSet> stickerSets) {
        this.stickerSets = stickerSets;
        notifyDataSetChanged();
    }

    @Override
    public View getView(final int position, View convertView, ViewGroup arg2) {
        ViewHolder holder;
        if (convertView == null) {
            holder = new ViewHolder();
            convertView = mInflater.inflate(R.layout.chatsdk_sticker_set_row, null);
            holder.imMiniCover = (ImageView) convertView
                    .findViewById(R.id.im_mini_cover);
            holder.tvName = (TextView) convertView.findViewById(R.id.tv_name);
            holder.btnDownload = (Button) convertView
                    .findViewById(R.id.btn_download);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        final StickerSet stickerSet = stickerSets.get(position);
        String miniCover = stickerSet.getMiniCover();
        if (miniCover != null) {
            Utils.displayPhoto(mContext, miniCover, holder.imMiniCover);
        }

        String name = stickerSet.getName();
        if (name != null) {
            holder.tvName.setText(name);
        }

        if (stickerSet.isDownloaded()) {
            holder.btnDownload.setText(R.string.chatsdk_delete);
            holder.btnDownload.setVisibility(View.VISIBLE);
        } else {
            holder.btnDownload.setText(R.string.chatsdk_download);
            holder.btnDownload.setVisibility(View.GONE);
        }

        holder.btnDownload.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View view) {
                if (!stickerSet.isDownloaded()) {
                    gotoStickerDetail(mContext, stickerSet);
                } else {
                    // Delete sticker
                    AlertDialog.Builder builder = new AlertDialog.Builder(mContext);
                    builder.setMessage(R.string.chatsdk_delete_sticker_set);
                    builder.setNegativeButton(R.string.chatsdk_cancel, null);
                    builder.setPositiveButton(R.string.chatsdk_ok, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            String path = Common.stickerPath + "/" + stickerSet.getId();
                            if (Utils.deleteDirectory(new File(path))) {
                                Common.modifiedStickerDone = true;
                                Intent intent = new Intent(Notify.DONE_DELETE_STICKER.getValue());
                                intent.putExtra(Constant.ID, stickerSet.getId());
                                LocalBroadcastManager.getInstance(mContext).sendBroadcast(intent);
                            } else {
                                Utils.reportMessage(mContext, mContext.getString(R.string.chatsdk_del_sticker_fail));
                            }
                        }
                    });
                    AlertDialog dialog = builder.create();
                    dialog.show();
                }
            }
        });

        convertView.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                gotoStickerDetail(mContext, stickerSet);
            }
        });

        return convertView;
    }

    private class ViewHolder {
        ImageView imMiniCover;
        TextView tvName;
        Button btnDownload;
    }

    private void gotoStickerDetail(Context context, StickerSet stickerSet) {
        Intent intent = new Intent(context, StickerDetailActivity.class);
        intent.putExtra(Constant.STICKER_SET, stickerSet);
        context.startActivity(intent);
    }
}
