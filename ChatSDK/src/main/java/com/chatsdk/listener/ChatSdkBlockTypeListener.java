package com.chatsdk.listener;

public interface ChatSdkBlockTypeListener {
	/**
	 * 
	 * @param chatSdkUserId
	 *            : client identity
	 * @param blockType
	 *            : =0: unblock, =1: block
	 */
	public void onBlockTypeReceiver(String chatSdkUserId, int blockType);
}
