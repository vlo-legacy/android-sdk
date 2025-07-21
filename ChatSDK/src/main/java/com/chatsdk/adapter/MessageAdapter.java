package com.chatsdk.adapter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.util.SparseBooleanArray;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.View.OnLongClickListener;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;

import com.chatsdk.AzOptions;
import com.chatsdk.AzUI;
import com.chatsdk.R;
import com.chatsdk.business.UserManager;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.Utils;
import com.chatsdk.database.model.AzContact;
import com.chatsdk.database.model.IMMessage;
import com.chatsdk.view.holder.AudioSendHolder;
import com.chatsdk.view.holder.AudioSendHolderNotLast;
import com.chatsdk.view.holder.AudioToHolder;
import com.chatsdk.view.holder.AudioToHolderNotLast;
import com.chatsdk.view.holder.BaseHolder;
import com.chatsdk.view.holder.CallOutSendHolder;
import com.chatsdk.view.holder.CallSendHolder;
import com.chatsdk.view.holder.CallSendHolderNotLast;
import com.chatsdk.view.holder.CallToHolder;
import com.chatsdk.view.holder.CallToHolderNotLast;
import com.chatsdk.view.holder.FileSendHolder;
import com.chatsdk.view.holder.FileSendHolderNotLast;
import com.chatsdk.view.holder.FileToHolder;
import com.chatsdk.view.holder.FileToHolderNotLast;
import com.chatsdk.view.holder.LocationSendHolder;
import com.chatsdk.view.holder.LocationSendHolderNotLast;
import com.chatsdk.view.holder.LocationToHolder;
import com.chatsdk.view.holder.LocationToHolderNotLast;
import com.chatsdk.view.holder.MessageNotifyHolder;
import com.chatsdk.view.holder.MessageSendHolder;
import com.chatsdk.view.holder.MessageSendHolder2;
import com.chatsdk.view.holder.MessageSendHolder2NotLast;
import com.chatsdk.view.holder.MessageSendNotLastHolder;
import com.chatsdk.view.holder.MessageToHolder;
import com.chatsdk.view.holder.MessageToHolder2;
import com.chatsdk.view.holder.MessageToHolder2NotLast;
import com.chatsdk.view.holder.MessageToHolderNotLast;
import com.chatsdk.view.holder.PhotoSendHolder;
import com.chatsdk.view.holder.PhotoSendHolderNotLast;
import com.chatsdk.view.holder.PhotoToHolder;
import com.chatsdk.view.holder.PhotoToHolderNotLast;
import com.chatsdk.view.holder.ReadUnReadHolder;
import com.chatsdk.view.holder.StickerSendHolder;
import com.chatsdk.view.holder.StickerToHolder;
import com.chatsdk.view.holder.TimeHeaderHolder;

import java.util.List;

@SuppressLint("UseValueOf")
public class MessageAdapter extends BaseAdapter {
    private Context context;
    private List<IMMessage> messages;
    private LayoutInflater inflater;
    private SparseBooleanArray mSelectedItemsIds;

    public MessageAdapter(Context ctx, List<IMMessage> messages) {
        context = ctx;
        this.messages = messages;
        inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        mSelectedItemsIds = new SparseBooleanArray();
    }

    public void setMessages(List<IMMessage> messages) {
        this.messages = messages;
        Utils.setLastMessageFromUsers(this.messages);
        notifyDataSetChanged();
    }

    @Override
    public void notifyDataSetChanged() {
        super.notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return messages.size();
    }

    @Override
    public Object getItem(int position) {
        if (messages.size() <= position || position < 0)
            return null;
        return messages.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public int getViewTypeCount() {
        return 38;
    }

    @Override
    public int getItemViewType(int position) {
        IMMessage imMessage = messages.get(position);
        if (!imMessage.isLast()) {
            switch (imMessage.getType()) {
                case Constant.TYPE_MESSAGE_SENT:
                    return Constant.TYPE_MESSAGE_SENT_NOT_LAST;
                case Constant.TYPE_MESSAGE_SENT_L:
                    return Constant.TYPE_MESSAGE_SENT_L_NOT_LAST;
                case Constant.TYPE_MESSAGE_INCOME:
                    return Constant.TYPE_MESSAGE_INCOME_NOT_LAST;
                case Constant.TYPE_MESSAGE_INCOME_L:
                    return Constant.TYPE_MESSAGE_INCOME_L_NOT_LAST;
                case Constant.TYPE_PICTURE_SENT:
                    return Constant.TYPE_PICTURE_SENT_NOT_LAST;
                case Constant.TYPE_PICTURE_URL:
                    return Constant.TYPE_PICTURE_URL_NOT_LAST;
                case Constant.TYPE_AUDIO_SENT:
                    return Constant.TYPE_AUDIO_SENT_NOT_LAST;
                case Constant.TYPE_AUDIO_INCOME:
                case Constant.TYPE_AUDIO_URL:
                    return Constant.TYPE_AUDIO_INCOME_NOT_LAST;
                case Constant.TYPE_LOCATION_SENT:
                    return Constant.TYPE_LOCATION_SENT_NOT_LAST;
                case Constant.TYPE_LOCATION_INCOME:
                    return Constant.TYPE_LOCATION_INCOME_NOT_LAST;
                case Constant.TYPE_FILE_SENT:
                    return Constant.TYPE_FILE_SENT_NOT_LAST;
                case Constant.TYPE_FILE_INCOME:
                    return Constant.TYPE_FILE_INCOME_NOT_LAST;
                case Constant.TYPE_CALL_SENT:
                case Constant.TYPE_CALL_OUT:
                    return Constant.TYPE_CALL_SENT_NOT_LAST;
                case Constant.TYPE_CALL_TO:
                    return Constant.TYPE_CALL_TO_NOT_LAST;
            }
        }
        return imMessage.getType();
    }

    public void toggleSelection(int position) {
        selectView(position, !mSelectedItemsIds.get(position));
    }

    public void removeSelection() {
        mSelectedItemsIds = new SparseBooleanArray();
        notifyDataSetChanged();
    }

    public void selectView(int position, boolean value) {
        if (value)
            mSelectedItemsIds.put(position, value);
        else
            mSelectedItemsIds.delete(position);

        notifyDataSetChanged();
    }

    public int getSelectedCount() {
        return mSelectedItemsIds.size();// mSelectedCount;
    }

    public SparseBooleanArray getSelectedIds() {
        return mSelectedItemsIds;
    }

    @Override
    public View getView(final int position, View convertView, ViewGroup parent) {
        final IMMessage imMessage = messages.get(position);
        BaseHolder holder = null;
        int msgType = imMessage.getType();
        int itemType = getItemViewType(position);
        switch (itemType) {
            case Constant.TYPE_MESSAGE_SENT: {
                if (convertView == null) {
                    holder = new MessageSendHolder(context, inflater);
                } else {
                    holder = (MessageSendHolder) convertView.getTag();
                }

                holder.getBtnResend().setOnClickListener(new OnClickListener() {

                    @Override
                    public void onClick(View arg0) {
                        ((OnMessageLongClick) (context)).onResendMessage(imMessage, position);
                    }
                });
            }
            break;
            case Constant.TYPE_MESSAGE_SENT_NOT_LAST: {
                if (convertView == null) {
                    holder = new MessageSendNotLastHolder(context, inflater);
                } else {
                    holder = (MessageSendNotLastHolder) convertView.getTag();
                }

                holder.getBtnResend().setOnClickListener(new OnClickListener() {

                    @Override
                    public void onClick(View arg0) {
                        ((OnMessageLongClick) (context)).onResendMessage(imMessage, position);
                    }
                });
            }
            break;
            case Constant.TYPE_MESSAGE_SENT_L: {
                if (convertView == null) {
                    holder = new MessageSendHolder2(context, inflater);
                } else {
                    holder = (MessageSendHolder2) convertView.getTag();
                }

                holder.getBtnResend().setOnClickListener(new OnClickListener() {

                    @Override
                    public void onClick(View arg0) {
                        ((OnMessageLongClick) (context)).onResendMessage(imMessage, position);
                    }
                });
            }
            break;
            case Constant.TYPE_MESSAGE_SENT_L_NOT_LAST: {
                if (convertView == null) {
                    holder = new MessageSendHolder2NotLast(context, inflater);
                } else {
                    holder = (MessageSendHolder2NotLast) convertView.getTag();
                }

                holder.getBtnResend().setOnClickListener(new OnClickListener() {

                    @Override
                    public void onClick(View arg0) {
                        ((OnMessageLongClick) (context)).onResendMessage(imMessage, position);
                    }
                });
            }
            break;
            case Constant.TYPE_MESSAGE_INCOME: {
                if (convertView == null) {
                    holder = new MessageToHolder(context, inflater);
                } else {
                    holder = (MessageToHolder) convertView.getTag();
                }
            }
            break;
            case Constant.TYPE_MESSAGE_INCOME_NOT_LAST: {
                if (convertView == null) {
                    holder = new MessageToHolderNotLast(context, inflater);
                } else {
                    holder = (MessageToHolderNotLast) convertView.getTag();
                }
            }
            break;
            case Constant.TYPE_MESSAGE_INCOME_L: {
                if (convertView == null) {
                    holder = new MessageToHolder2(context, inflater);
                } else {
                    holder = (MessageToHolder2) convertView.getTag();
                }
            }
            break;
            case Constant.TYPE_MESSAGE_INCOME_L_NOT_LAST: {
                if (convertView == null) {
                    holder = new MessageToHolder2NotLast(context, inflater);
                } else {
                    holder = (MessageToHolder2NotLast) convertView.getTag();
                }
            }
            break;
            case Constant.TYPE_STICKER_SENT: {
                if (convertView == null) {
                    holder = new StickerSendHolder(context, inflater);
                } else {
                    holder = (StickerSendHolder) convertView.getTag();
                }

                holder.getBtnResend().setOnClickListener(new OnClickListener() {

                    @Override
                    public void onClick(View arg0) {
                        ((OnMessageLongClick) (context)).onResendSticker(imMessage, position);
                    }
                });
            }
            break;
            case Constant.TYPE_STICKER_INCOME: {
                if (convertView == null) {
                    holder = new StickerToHolder(context, inflater);
                } else {
                    holder = (StickerToHolder) convertView.getTag();
                }
            }
            break;
            case Constant.TYPE_PICTURE_SENT: {
                if (convertView == null) {
                    holder = new PhotoSendHolder(context, inflater);
                } else {
                    holder = (PhotoSendHolder) convertView.getTag();
                }

                holder.getBtnResend().setOnClickListener(new OnClickListener() {

                    @Override
                    public void onClick(View arg0) {
                        ((OnMessageLongClick) (context)).onResendImage(imMessage, position);
                    }
                });
            }
            break;
            case Constant.TYPE_PICTURE_SENT_NOT_LAST: {
                if (convertView == null) {
                    holder = new PhotoSendHolderNotLast(context, inflater);
                } else {
                    holder = (PhotoSendHolderNotLast) convertView.getTag();
                }

                holder.getBtnResend().setOnClickListener(new OnClickListener() {

                    @Override
                    public void onClick(View arg0) {
                        ((OnMessageLongClick) (context)).onResendImage(imMessage, position);
                    }
                });
            }
            break;
            case Constant.TYPE_PICTURE_URL: {
                if (convertView == null) {
                    holder = new PhotoToHolder(context, inflater);
                } else {
                    holder = (PhotoToHolder) convertView.getTag();
                }
            }
            break;
            case Constant.TYPE_PICTURE_URL_NOT_LAST: {
                if (convertView == null) {
                    holder = new PhotoToHolderNotLast(context, inflater);
                } else {
                    holder = (PhotoToHolderNotLast) convertView.getTag();
                }
            }
            break;
            case Constant.TYPE_TIME_HEADER: {
                if (convertView == null) {
                    holder = new TimeHeaderHolder(context, inflater);
                } else {
                    holder = (TimeHeaderHolder) convertView.getTag();
                }
            }
            break;
            case Constant.TYPE_AUDIO_SENT: {
                if (convertView == null) {
                    holder = new AudioSendHolder(context, inflater);
                } else {
                    holder = (AudioSendHolder) convertView.getTag();
                }

                holder.getBtnResend().setOnClickListener(new OnClickListener() {

                    @Override
                    public void onClick(View arg0) {
                        ((OnMessageLongClick) (context)).onResendAudio(imMessage, position);
                    }
                });
            }
            break;
            case Constant.TYPE_AUDIO_SENT_NOT_LAST: {
                if (convertView == null) {
                    holder = new AudioSendHolderNotLast(context, inflater);
                } else {
                    holder = (AudioSendHolderNotLast) convertView.getTag();
                }

                holder.getBtnResend().setOnClickListener(new OnClickListener() {

                    @Override
                    public void onClick(View arg0) {
                        ((OnMessageLongClick) (context)).onResendAudio(imMessage, position);
                    }
                });
            }
            break;
            case Constant.TYPE_AUDIO_INCOME:
            case Constant.TYPE_AUDIO_URL: {
                if (convertView == null) {
                    holder = new AudioToHolder(context, inflater);
                } else {
                    holder = (AudioToHolder) convertView.getTag();
                }
            }
            break;
            case Constant.TYPE_AUDIO_INCOME_NOT_LAST: {
                if (convertView == null) {
                    holder = new AudioToHolderNotLast(context, inflater);
                } else {
                    holder = (AudioToHolderNotLast) convertView.getTag();
                }
            }
            break;
            case Constant.TYPE_LOCATION_SENT: {
                if (convertView == null) {
                    holder = new LocationSendHolder(context, inflater);
                } else {
                    holder = (LocationSendHolder) convertView.getTag();
                }

                holder.getBtnResend().setOnClickListener(new OnClickListener() {

                    @Override
                    public void onClick(View arg0) {
                        ((OnMessageLongClick) (context)).onResendLocation(imMessage, position);
                    }
                });
            }
            break;
            case Constant.TYPE_LOCATION_SENT_NOT_LAST: {
                if (convertView == null) {
                    holder = new LocationSendHolderNotLast(context, inflater);
                } else {
                    holder = (LocationSendHolderNotLast) convertView.getTag();
                }

                holder.getBtnResend().setOnClickListener(new OnClickListener() {

                    @Override
                    public void onClick(View arg0) {
                        ((OnMessageLongClick) (context)).onResendLocation(imMessage, position);
                    }
                });
            }
            break;
            case Constant.TYPE_LOCATION_INCOME: {
                if (convertView == null) {
                    holder = new LocationToHolder(context, inflater);
                } else {
                    holder = (LocationToHolder) convertView.getTag();
                }
            }
            break;
            case Constant.TYPE_LOCATION_INCOME_NOT_LAST: {
                if (convertView == null) {
                    holder = new LocationToHolderNotLast(context, inflater);
                } else {
                    holder = (LocationToHolderNotLast) convertView.getTag();
                }
            }
            break;
            case Constant.TYPE_FILE_SENT: {
                if (convertView == null) {
                    holder = new FileSendHolder(context, inflater);
                } else {
                    holder = (FileSendHolder) convertView.getTag();
                }

                holder.getBtnResend().setOnClickListener(new OnClickListener() {

                    @Override
                    public void onClick(View arg0) {
                        ((OnMessageLongClick) (context)).onResendFile(imMessage, position);
                    }
                });
            }
            break;
            case Constant.TYPE_FILE_SENT_NOT_LAST: {
                if (convertView == null) {
                    holder = new FileSendHolderNotLast(context, inflater);
                } else {
                    holder = (FileSendHolderNotLast) convertView.getTag();
                }

                holder.getBtnResend().setOnClickListener(new OnClickListener() {

                    @Override
                    public void onClick(View arg0) {
                        ((OnMessageLongClick) (context)).onResendFile(imMessage, position);
                    }
                });
            }
            break;
            case Constant.TYPE_FILE_INCOME: {
                if (convertView == null) {
                    holder = new FileToHolder(context, inflater);
                } else {
                    holder = (FileToHolder) convertView.getTag();
                }
            }
            break;
            case Constant.TYPE_FILE_INCOME_NOT_LAST: {
                if (convertView == null) {
                    holder = new FileToHolderNotLast(context, inflater);
                } else {
                    holder = (FileToHolderNotLast) convertView.getTag();
                }
            }
            break;
            case Constant.TYPE_CALL_SENT: {
                if (convertView == null) {
                    holder = new CallSendHolder(context, inflater);
                } else {
                    holder = (CallSendHolder) convertView.getTag();
                }
            }
            break;
            case Constant.TYPE_CALL_SENT_NOT_LAST: {
                if (convertView == null) {
                    holder = new CallSendHolderNotLast(context, inflater);
                } else {
                    holder = (CallSendHolderNotLast) convertView.getTag();
                }
            }
            break;
            case Constant.TYPE_CALL_OUT: {
                if (convertView == null) {
                    holder = new CallOutSendHolder(context, inflater);
                } else {
                    holder = (CallOutSendHolder) convertView.getTag();
                }
            }
            break;
            case Constant.TYPE_CALL_TO: {
                if (convertView == null) {
                    holder = new CallToHolder(context, inflater);
                } else {
                    holder = (CallToHolder) convertView.getTag();
                }
            }
            break;
            case Constant.TYPE_CALL_TO_NOT_LAST: {
                if (convertView == null) {
                    holder = new CallToHolderNotLast(context, inflater);
                } else {
                    holder = (CallToHolderNotLast) convertView.getTag();
                }
            }
            break;
            case Constant.TYPE_NOTIFICATION: {
                if (convertView == null) {
                    holder = new MessageNotifyHolder(context, inflater);
                } else {
                    holder = (MessageNotifyHolder) convertView.getTag();
                }
            }
            break;
            case Constant.TYPE_READ_UNREAD: {
                if (convertView == null) {
                    holder = new ReadUnReadHolder(context, inflater);
                } else {
                    holder = (ReadUnReadHolder) convertView.getTag();
                }
            }
            break;
//            case Constant.TYPE_VIDEO_SEND: {
//                if (convertView == null) {
//                    holder = new VideoSendHolder(context, inflater);
//                } else {
//                    holder = (VideoSendHolder) convertView.getTag();
//                }
//            }
//            break;
//            case Constant.TYPE_VIDEO_INCOME: {
//                if (convertView == null) {
//                    holder = new VideoToHolder(context, inflater);
//                } else {
//                    holder = (VideoToHolder) convertView.getTag();
//                }
//            }
//            break;

//            default: {
//                if (convertView == null) {
//                    holder = new MessageSendHolder(context, inflater, imMessage.isLast());
//                } else {
//                    holder = (MessageSendHolder) convertView.getTag();
//                }
//                holder.setMessage(imMessage);
//            }
//            break;
        }

        holder.setMessage(imMessage);

        holder.getView().setOnLongClickListener(new OnLongClickListener() {

            @Override
            public boolean onLongClick(View v) {
                if (imMessage.getType() != Constant.TYPE_TIME_HEADER && imMessage.getType() !=
                        Constant.TYPE_READ_UNREAD) {
                    ((OnMessageLongClick) (context)).onMessageLongClick(position, imMessage
                                    .getType(),
                            imMessage.getText(), imMessage.getState());
                }
                return true;
            }
        });

        holder.getView().setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                if (imMessage.getType() != Constant.TYPE_TIME_HEADER && imMessage.getType() !=
                        Constant.TYPE_READ_UNREAD) {
                    ((OnMessageClick) (context)).onMessageClick(position, imMessage.getType(),
                            imMessage.getText(), imMessage.getState());
                }
            }
        });

        final View content = holder.getContent();
        if (content != null) {
            content.setOnLongClickListener(new OnLongClickListener() {

                @Override
                public boolean onLongClick(View v) {
                    if (imMessage.getType() != Constant.TYPE_TIME_HEADER && imMessage.getType()
                            != Constant.TYPE_READ_UNREAD) {
                        ((OnMessageLongClick) (context)).onMessageLongClick(position, imMessage
                                        .getType(),
                                imMessage.getText(), imMessage.getState());
                    }
                    return true;
                }
            });
            if (mSelectedItemsIds.size() > 0) {
                content.setOnClickListener(new OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (imMessage.getType() != Constant.TYPE_TIME_HEADER && imMessage.getType
                                () != Constant.TYPE_READ_UNREAD) {
                            ((OnMessageClick) (context)).onMessageClick(position, imMessage
                                            .getType(),
                                    imMessage.getText(), imMessage.getState());
                        }
                    }
                });
            }
        }

        View tvMessage = holder.getMessageView();
        if (tvMessage != null) {
            tvMessage.setOnLongClickListener(new OnLongClickListener() {

                @Override
                public boolean onLongClick(View v) {
                    if (imMessage.getType() != Constant.TYPE_TIME_HEADER && imMessage.getType()
                            != Constant.TYPE_READ_UNREAD) {
                        ((OnMessageLongClick) (context)).onMessageLongClick(position, imMessage
                                        .getType(),
                                imMessage.getText(), imMessage.getState());
                    }
                    return true;
                }
            });

            if (mSelectedItemsIds.size() > 0) {
                tvMessage.setOnClickListener(new OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (imMessage.getType() != Constant.TYPE_TIME_HEADER && imMessage.getType
                                () != Constant.TYPE_READ_UNREAD) {
                            ((OnMessageClick) (context)).onMessageClick(position, imMessage
                                            .getType(),
                                    imMessage.getText(), imMessage.getState());
                        }
                    }
                });
            }
        }
        holder.getView().setBackgroundColor(mSelectedItemsIds.get(position) ? context
                .getResources().getColor(R.color.chatsdk_item_selected)
                : Color.TRANSPARENT);

        if (content != null && msgType != Constant.TYPE_NOTIFICATION && msgType != Constant
                .TYPE_READ_UNREAD) {
            if (imMessage.getFromUserId() == Common.userId) {
                if (content.getBackground() != null)
                    content.getBackground().setColorFilter(AzUI.getInstance(context)
                                    .getBubbleSentColor(),
                            PorterDuff.Mode.MULTIPLY);
            } else {
                if (content.getBackground() != null)
                    content.getBackground().setColorFilter(AzUI.getInstance(context)
                            .getBubbleToColor(), PorterDuff.Mode.MULTIPLY);
            }
            content.setOnLongClickListener(new OnLongClickListener() {

                @Override
                public boolean onLongClick(View v) {
                    ((OnMessageLongClick) (context)).onMessageLongClick(position, imMessage
                                    .getType(),
                            imMessage.getText(), imMessage.getState());
                    return false;
                }
            });
        }

        ImageView imvAvatar = holder.getAvatar();
        if (imvAvatar != null) {
            imvAvatar.setVisibility(View.INVISIBLE);
            boolean isDisplayAvatar;

            if (AzOptions.CODE_TYPE == 0) {
                if (imMessage.getFromUserId() == Common.userId) {
                    isDisplayAvatar = false;
                    imvAvatar.setVisibility(View.GONE);
                } else {
                    isDisplayAvatar = true;
                    imvAvatar.setVisibility(View.VISIBLE);
                }

                if (isDisplayAvatar) {
                    if (position > 0) {
                        IMMessage preMessage = messages.get(position - 1);
                        if (preMessage != null) {
                            if (preMessage.getFromUserId() != imMessage.getFromUserId()) {
                                if (imMessage.getChatType() == Constant.CHAT_TYPE_PRIVATE) {
                                    int userId = imMessage.getFromUserId();
                                    AzContact user = UserManager.getInstance().getContactUserId
                                            (userId);
                                    Utils.displayAvatar(context, user, imvAvatar);
                                    imvAvatar.setVisibility(View.VISIBLE);
                                } else if (imMessage.getChatType() == Constant.CHAT_TYPE_GROUP ||
                                        imMessage.getChatType() == Constant.CHAT_TYPE_ROOM ||
                                        imMessage.getChatType() == Constant.CHAT_TYPE_BROADCAST) {
                                    int userId = imMessage.getSenderId();
                                    if (imMessage.getFromUserId() == Common.userId) {
                                        userId = imMessage.getFromUserId();
                                    }
                                    AzContact user = UserManager.getInstance().getContactUserId
                                            (userId);
                                    Utils.displayAvatar(context, user, imvAvatar);
                                    imvAvatar.setVisibility(View.VISIBLE);
                                }
                            } else {
                                if (preMessage.getSenderId() != imMessage.getSenderId()) {
                                    int userId = imMessage.getSenderId();
                                    if (imMessage.getFromUserId() == Common.userId) {
                                        userId = imMessage.getFromUserId();
                                    }
                                    AzContact user = UserManager.getInstance().getContactUserId
                                            (userId);
                                    Utils.displayAvatar(context, user, imvAvatar);
                                    imvAvatar.setVisibility(View.VISIBLE);
                                } else {
                                    imvAvatar.setVisibility(View.INVISIBLE);
                                }
                            }
                        }
                    } else if (position == messages.size() - 1) {
                        if (imMessage.getChatType() == Constant.CHAT_TYPE_PRIVATE) {
                            int userId = imMessage.getFromUserId();
                            AzContact user = UserManager.getInstance().getContactUserId(userId);
                            Utils.displayAvatar(context, user, imvAvatar);
                            imvAvatar.setVisibility(View.VISIBLE);
                        } else if (imMessage.getChatType() == Constant.CHAT_TYPE_GROUP ||
                                imMessage.getChatType() == Constant.CHAT_TYPE_ROOM ||
                                imMessage.getChatType() == Constant.CHAT_TYPE_BROADCAST) {
                            int userId = imMessage.getSenderId();
                            if (imMessage.getFromUserId() == Common.userId) {
                                userId = imMessage.getFromUserId();
                            }
                            AzContact user = UserManager.getInstance().getContactUserId(userId);
                            Utils.displayAvatar(context, user, imvAvatar);
                            imvAvatar.setVisibility(View.VISIBLE);
                        }
                    }
                }
            } else if (AzOptions.CODE_TYPE == 1) {
                if (imMessage.getType() == Constant.TYPE_MESSAGE_INCOME || imMessage.getType() ==
                        Constant.TYPE_MESSAGE_INCOME_L
                        || imMessage.getType() == Constant.TYPE_MESSAGE_SENT || imMessage.getType
                        () == Constant.TYPE_MESSAGE_SENT_L) {
                    if (position > 0) {
                        IMMessage preMessage = messages.get(position - 1);
                        if (preMessage != null && preMessage.getType() != Constant
                                .TYPE_NOTIFICATION) {
                            if (preMessage.getFromUserId() != imMessage.getFromUserId()) {
                                if (imMessage.getChatType() == Constant.CHAT_TYPE_PRIVATE) {
                                    AzContact user = UserManager.getInstance().getContactUserId
                                            (imMessage.getFromUserId());
                                    Utils.displayAvatar(context, user, imvAvatar);
                                    imvAvatar.setVisibility(View.VISIBLE);
                                } else if (imMessage.getChatType() == Constant.CHAT_TYPE_GROUP ||
                                        imMessage.getChatType() == Constant.CHAT_TYPE_ROOM ||
                                        imMessage.getChatType() == Constant.CHAT_TYPE_BROADCAST) {
                                    int userId = imMessage.getSenderId();
                                    if (imMessage.getFromUserId() == Common.userId) {
                                        userId = imMessage.getFromUserId();
                                    }
                                    AzContact user = UserManager.getInstance().getContactUserId
                                            (userId);
                                    Utils.displayAvatar(context, user, imvAvatar);
                                    imvAvatar.setVisibility(View.VISIBLE);
                                }
                            } else {
                                if (preMessage.getSenderId() != imMessage.getSenderId()) {
                                    int userId = imMessage.getSenderId();
                                    if (imMessage.getFromUserId() == Common.userId) {
                                        userId = imMessage.getFromUserId();
                                    }
                                    AzContact user = UserManager.getInstance().getContactUserId
                                            (userId);
                                    Utils.displayAvatar(context, user, imvAvatar);
                                    imvAvatar.setVisibility(View.VISIBLE);
                                } else {
                                    imvAvatar.setVisibility(View.GONE);
                                }
                            }
                        } else {
                            if (imMessage.getChatType() == Constant.CHAT_TYPE_PRIVATE) {
                                AzContact user = UserManager.getInstance().getContactUserId
                                        (imMessage.getFromUserId());
                                Utils.displayAvatar(context, user, imvAvatar);
                                imvAvatar.setVisibility(View.VISIBLE);
                            } else if (imMessage.getChatType() == Constant.CHAT_TYPE_GROUP ||
                                    imMessage.getChatType() == Constant.CHAT_TYPE_ROOM ||
                                    imMessage.getChatType() == Constant.CHAT_TYPE_BROADCAST) {
                                int userId = imMessage.getSenderId();
                                if (imMessage.getFromUserId() == Common.userId) {
                                    userId = imMessage.getFromUserId();
                                }
                                AzContact user = UserManager.getInstance().getContactUserId(userId);
                                if (user.getAvatar() == null || user.getAvatar().length() == 0) {
                                    user = Common.userDb.getContactByUserId(userId);
                                }
                                Utils.displayAvatar(context, user, imvAvatar);
                                imvAvatar.setVisibility(View.VISIBLE);
                            }
                        }
                    } else {
                        if (imMessage.getChatType() == Constant.CHAT_TYPE_BROADCAST) {
                            int userId = imMessage.getSenderId();
                            if (imMessage.getFromUserId() == Common.userId) {
                                userId = imMessage.getFromUserId();
                            }
                            AzContact user = UserManager.getInstance().getContactUserId(userId);
                            Utils.displayAvatar(context, user, imvAvatar);
                            imvAvatar.setVisibility(View.VISIBLE);
                        } else {
                            imvAvatar.setVisibility(View.VISIBLE);
                        }
                    }
                } else {
                    imvAvatar.setVisibility(View.VISIBLE);
                    if (imMessage.getChatType() == Constant.CHAT_TYPE_PRIVATE) {
                        int userId = imMessage.getFromUserId();
                        AzContact user = UserManager.getInstance().getContactUserId(userId);
                        Utils.displayAvatar(context, user, imvAvatar);
                    } else if (imMessage.getChatType() == Constant.CHAT_TYPE_GROUP ||
                            imMessage.getChatType() == Constant.CHAT_TYPE_ROOM ||
                            imMessage.getChatType() == Constant.CHAT_TYPE_BROADCAST) {
                        int userId = imMessage.getSenderId();
                        if (imMessage.getFromUserId() == Common.userId) {
                            userId = imMessage.getFromUserId();
                        }
                        AzContact user = UserManager.getInstance().getContactUserId(userId);
                        if (user.getAvatar() == null || user.getAvatar().length() == 0) {
                            user = Common.userDb.getContactByUserId(userId);
                        }
                        Utils.displayAvatar(context, user, imvAvatar);
                    }
                }
            }
        }

        TextView tvName = holder.getTextViewName();
        if (imvAvatar != null && tvName != null) {
            if (imvAvatar.getVisibility() == View.VISIBLE) {
                tvName.setVisibility(View.VISIBLE);
                tvName.setOnClickListener(new OnClickListener() {

                    @Override
                    public void onClick(View v) {
                        // goto contact info
                        if (imMessage.getChatType() == Constant.CHAT_TYPE_GROUP ||
                                imMessage.getChatType() == Constant.CHAT_TYPE_ROOM ||
                                imMessage.getChatType() == Constant.CHAT_TYPE_BROADCAST) {
                            ((OnMessageLongClick) (context)).onGotoContactInfo(imMessage
                                    .getSenderId());
                        } else {
                            ((OnMessageLongClick) (context)).onGotoContactInfo(imMessage
                                    .getFromUserId());
                        }
                    }
                });
                imvAvatar.setOnClickListener(new OnClickListener() {

                    @Override
                    public void onClick(View arg0) {
                        // goto contact info
                        if (imMessage.getChatType() == Constant.CHAT_TYPE_GROUP ||
                                imMessage.getChatType() == Constant.CHAT_TYPE_ROOM ||
                                imMessage.getChatType() == Constant.CHAT_TYPE_BROADCAST) {
                            ((OnMessageLongClick) (context)).onGotoContactInfo(imMessage
                                    .getSenderId());
                        } else {
                            ((OnMessageLongClick) (context)).onGotoContactInfo(imMessage
                                    .getFromUserId());
                        }
                    }
                });
            } else {
                tvName.setVisibility(View.GONE);
            }
        }

        CheckBox cbSelect = holder.getCheckbox();
        if (cbSelect != null)
            cbSelect.setVisibility(View.GONE);

        convertView = holder.getView();
        return convertView;
    }

    public interface OnMessageLongClick {
        public void onMessageLongClick(int position, int type, String title, int state);

        public void onResendMessage(IMMessage imMessage, int position);

        public void onResendImage(IMMessage imMessage, int position);

        public void onResendFile(IMMessage imMessage, int position);

        public void onResendAudio(IMMessage imMessage, int position);

        public void onResendSticker(IMMessage imMessage, int position);

        public void onResendLocation(IMMessage imMessage, int position);

        public void onResendVideo(IMMessage imMessage, int position);

        public void onGotoContactInfo(int userId);

//        public void onCheckboxClick();
    }

    public interface OnMessageClick {
        public void onMessageClick(int position, int type, String title, int state);
    }
}
