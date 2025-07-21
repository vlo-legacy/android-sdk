package com.chatsdk.listener;

import java.util.List;

public interface AzStackBlockListListener {
	/**
	 * 
	 * @param azStackUserIds
	 *            : list azStackUserId của contact bị block
	 */
	public void onListBlockReceiver(List<String> azStackUserIds);
}
