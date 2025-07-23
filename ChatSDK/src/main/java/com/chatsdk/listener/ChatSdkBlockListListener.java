package com.chatsdk.listener;

import java.util.List;

public interface ChatSdkBlockListListener {
	/**
	 * 
	 * @param chatSdkUserIds
	 *            : list chatSdkUserId của contact bị block
	 */
	public void onListBlockReceiver(List<String> chatSdkUserIds);
}
