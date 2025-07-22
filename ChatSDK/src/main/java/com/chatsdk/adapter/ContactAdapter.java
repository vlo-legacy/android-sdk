package com.chatsdk.adapter;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.graphics.drawable.TransitionDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;

import com.chatsdk.R;
import com.chatsdk.common.Constant;
import com.chatsdk.common.Utils;
import com.chatsdk.database.model.AzContact;

public class ContactAdapter extends BaseAdapter {
    private List<AzContact> contacts;
    private LayoutInflater inflater;
    private Context context;

    private int mode = MODE_VIEWER;
    public static final int MODE_VIEWER = 0;
    public static final int MODE_CHOOSE_SINGLE = 1;
    public static final int MODE_CHOOSE_MULTI = 2;
    public static final int MODE_CHOOSE_BROADCAST = 3;
    public static final int MODE_CHOOSE_PUBLIC_CHAT = 4;
    //	public static final int MODE_NON = 3;
    private int highlightPosition = -1;
    private int action;

    private Map<Integer, AzContact> mapSelected = new LinkedHashMap<Integer, AzContact>();
    private Map<Integer, AzContact> mapMemberInGroup = new LinkedHashMap<Integer, AzContact>();

    public ContactAdapter(Context ctx, List<AzContact> contacts, int mode) {
        this.context = ctx;
        this.contacts = contacts;
        this.mode = mode;
        inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
    }

    public int getMode() {
        return mode;
    }

    public void setMode(int mode) {
        this.mode = mode;
    }

    public int getCount() {
        return contacts.size();
    }

    public Object getItem(int position) {
        return position;
    }

    public long getItemId(int position) {
        return position;
    }

    public AzContact get(int position) {
        return contacts.get(position);
    }

    public void highlightRow(int position) {
        highlightPosition = position;
        notifyDataSetChanged();
    }

    public void removeHighLight() {
        highlightPosition = -1;
    }

    public void remove(int position) {
        if ((position == contacts.size() - 1 && position > 0 && contacts.get(position - 1).getType() == Constant.VIEW_TYPE_HEADER)
                || (position > 0 && position < contacts.size() - 1
                && contacts.get(position + 1).getType() == Constant.VIEW_TYPE_HEADER && contacts.get(
                position - 1).getType() == Constant.VIEW_TYPE_HEADER)) {
            contacts.remove(position - 1);
            position--;
        }
        contacts.remove(position);
    }

    public void selectContact(int position) {
        if (position < 0)
            return;
        AzContact contact = get(position);
        if (contact.getType() == Constant.VIEW_TYPE_HEADER)
            return;
        if (mapSelected.get(contact.getUserId()) == null) {
            mapSelected.put(contact.getUserId(), contact);
        } else {
            mapSelected.remove(contact.getUserId());
        }
        notifyDataSetChanged();
    }

    public boolean isContactSelected(int position) {
        if (position < 0)
            return false;
        AzContact contact = get(position);
        if (mapSelected.get(contact.getUserId()) == null) {
            return false;
        } else {
            return true;
        }
    }

    public void setMapMemberInGroup(Map<Integer, AzContact> mapMemberInGroup) {
        this.mapMemberInGroup = mapMemberInGroup;
        this.mapSelected.putAll(mapMemberInGroup);
    }

    public void setMapSelected(Map<Integer, AzContact> mapSelected) {
        this.mapSelected = mapSelected;
    }

    public Map<Integer, AzContact> getMapSelected() {
        return mapSelected;
    }

    public void setContacts(List<AzContact> contacts) {
        this.contacts = contacts;
        notifyDataSetChanged();
    }

    public List<AzContact> getContacts() {
        return contacts;
    }

    @SuppressLint({"ViewHolder", "InflateParams"})
    public View getView(final int position, View convertView, ViewGroup parent) {
        ViewHolder holder = new ViewHolder();
        AzContact contact = contacts.get(position);
        int type = contact.getType();
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.chatsdk_row_contact, null);
            holder.tvName = (TextView) convertView.findViewById(R.id.contactName);
            holder.tv_mind = (TextView) convertView.findViewById(R.id.tv_mind);
            holder.imAvatar = (ImageView) convertView.findViewById(R.id.im_avatar);
            holder.tvHeader = (TextView) convertView.findViewById(R.id.tv_header);
            holder.vContactRow = convertView.findViewById(R.id.v_contact_row);
            holder.vHeader = convertView.findViewById(R.id.v_header);
            holder.cbSelect = (CheckBox) convertView.findViewById(R.id.cb_select);
            holder.tvStatus = (TextView) convertView.findViewById(R.id.tv_status);
            holder.imStatus = (ImageView) convertView.findViewById(R.id.im_status);
            holder.vDilivery = convertView.findViewById(R.id.v_dilivery);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        if (position > 0) {
            if (contacts.get(position - 1) != null) {
                AzContact preContact = contacts.get(position - 1);
                if (preContact.getType() == Constant.VIEW_TYPE_HEADER) {
                    holder.tvHeader.setVisibility(View.VISIBLE);
                    holder.tvHeader.setText(preContact.getName());
                } else {
                    holder.tvHeader.setVisibility(View.INVISIBLE);
                    holder.tvHeader.setText("");
                }
            }
        }

        String name = contact.getName();

        if (type == Constant.VIEW_TYPE_HEADER) {
            holder.vHeader.setVisibility(View.GONE);
            holder.vContactRow.setVisibility(View.GONE);
            holder.tvHeader.setText(name);
            holder.vDilivery.setVisibility(View.GONE);
        } else {
            holder.vDilivery.setVisibility(View.VISIBLE);
            holder.vHeader.setVisibility(View.GONE);
            holder.vContactRow.setVisibility(View.VISIBLE);
            holder.tvName.setText(name);

            Utils.displayAvatar(context, contact, holder.imAvatar);
            action = ((Activity) context).getIntent().getIntExtra(Constant.ACTION, 0);

            if (mode == MODE_CHOOSE_MULTI || mode == MODE_CHOOSE_PUBLIC_CHAT || mode == MODE_CHOOSE_BROADCAST) {
                holder.cbSelect.setVisibility(View.VISIBLE);
                if (mapSelected.get(contact.getUserId()) != null)
                    holder.cbSelect.setChecked(true);
                else
                    holder.cbSelect.setChecked(false);

                if (mapMemberInGroup.containsKey(contact.getUserId())) {
                    holder.tv_mind.setVisibility(View.VISIBLE);
                    if (mode == MODE_CHOOSE_MULTI) {
                        holder.tv_mind.setText(R.string.chatsdk_member_of_group);
                    } else if (mode == MODE_CHOOSE_BROADCAST) {
                        holder.tv_mind.setText(R.string.chatsdk_member_of_broadcast);
                    } else if (mode == MODE_CHOOSE_PUBLIC_CHAT) {
                        holder.tv_mind.setText(R.string.chatsdk_member_of_channel);
                    }
                    holder.tv_mind.setTextColor(context.getResources().getColor(R.color.chatsdk_status_highlight));
                    holder.cbSelect.setVisibility(View.GONE);
                } else {
                    holder.tv_mind.setVisibility(View.GONE);
                    holder.tv_mind.setText("");
                    holder.cbSelect.setVisibility(View.VISIBLE);
                }
            } else if (mode == MODE_CHOOSE_SINGLE) {
                holder.tv_mind.setVisibility(View.GONE);
            }

            if (mode == MODE_VIEWER) {
                if (contact.getStatus() != Constant.STATUS_OFFLINE) {
                    // holder.tvStatus.setText(R.string.online);
                    // holder.tvStatus.setTextColor(context.getResources().getColor(R.color.status_highlight));
                    holder.tvStatus.setVisibility(View.GONE);
                    holder.imStatus.setVisibility(View.VISIBLE);
                } else {
                    holder.tvStatus.setText(contact.getStrLastVisitDate());
                    holder.tvStatus.setTextColor(context.getResources().getColor(R.color.chatsdk_dark_light));
                    holder.tvStatus.setVisibility(View.VISIBLE);
                    holder.imStatus.setVisibility(View.GONE);
                }
            }

            if (position == highlightPosition) {
                // highlightPosition = -1;
                holder.vContactRow.setBackgroundResource(R.drawable.chatsdk_highlight_row);
                TransitionDrawable transition = (TransitionDrawable) holder.vContactRow.getBackground();
                transition.startTransition(5000);
            } else {
                holder.vContactRow.setBackgroundResource(R.drawable.chatsdk_btn_white_selector);
            }
        }

        return convertView;
    }

    private static class ViewHolder {
        TextView tvName;
        TextView tv_mind;
        ImageView imAvatar;
        TextView tvHeader;
        View vContactRow, vDilivery;
        View vHeader;
        CheckBox cbSelect;
        TextView tvStatus;
        ImageView imStatus;
    }
}
