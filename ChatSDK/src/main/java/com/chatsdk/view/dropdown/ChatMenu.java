package com.chatsdk.view.dropdown;

import android.content.Context;

import com.chatsdk.R;

public class ChatMenu extends QuickAction {
	public static final int ACTION_VIEW_INFO = 0;
	public static final int ACTION_CLEAR_HISTORY = 1;
	public static final int ACTION_NOTIFICATION = 2;

	public ChatMenu(Context context, final ChatMenuListener chatMenuListener) {
		super(context);

		ActionItem itemViewInfo = new ActionItem(ACTION_VIEW_INFO, context.getString(R.string.chatsdk_contact_info));
		ActionItem itemClearHistory = new ActionItem(ACTION_NOTIFICATION,
				context.getString(R.string.chatsdk_clear_history));
		ActionItem itemMuteNotifications = new ActionItem(ACTION_NOTIFICATION,
				context.getString(R.string.chatsdk_mute_notifications));
		addActionItem(itemViewInfo);
		// addActionItem(itemClearHistory);
		// addActionItem(itemMuteNotifications);
		setOnActionItemClickListener(new OnActionItemClickListener() {

			@Override
			public void onItemClick(QuickAction source, int pos, int actionId) {
				ActionItem item = getActionItem(pos);
				switch (item.getActionId()) {
				case ACTION_VIEW_INFO: {
					chatMenuListener.chatMenuViewInfoClick();
				}
					break;
				case ACTION_CLEAR_HISTORY: {
					chatMenuListener.chatMenuClearChatClick();
				}
					break;
				case ACTION_NOTIFICATION: {
					chatMenuListener.chatMenuNotificationClick();
				}
					break;
				default:
					break;
				}
			}
		});
	}

	public interface ChatMenuListener {
		public void chatMenuViewInfoClick();

		public void chatMenuClearChatClick();

		public void chatMenuNotificationClick();
	}
}
