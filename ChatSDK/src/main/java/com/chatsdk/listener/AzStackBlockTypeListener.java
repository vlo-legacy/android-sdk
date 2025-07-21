package com.chatsdk.listener;

public interface AzStackBlockTypeListener {
	/**
	 * 
	 * @param azStackUserId
	 *            : client identity
	 * @param blockType
	 *            : =0: unblock, =1: block
	 */
	public void onBlockTypeReceiver(String azStackUserId, int blockType);
}
