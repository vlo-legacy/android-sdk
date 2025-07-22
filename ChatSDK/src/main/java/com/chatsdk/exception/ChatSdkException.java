package com.chatsdk.exception;

import com.chatsdk.common.Common;

public class ChatSdkException extends RuntimeException {
	static final long serialVersionUID = 1;

	/**
	 * Constructs a new ChatSdkException.
	 */
	public ChatSdkException() {
		super();
	}

	/**
	 * Constructs a new ChatSdkException.
	 * 
	 * @param message
	 *            the detail message of this exception
	 */
	public ChatSdkException(String message) {
		super(message);
	}

	/**
	 * Constructs a new ChatSdkException.
	 * 
	 *            the detail message of this exception
	 */
	public ChatSdkException(int ridMessage) {
		super(Common.context.getString(ridMessage));
	}

	/**
	 * Constructs a new ChatSdkException.
	 * 
	 * @param message
	 *            the detail message of this exception
	 * @param throwable
	 *            the cause of this exception
	 */
	public ChatSdkException(String message, Throwable throwable) {
		super(message, throwable);
	}

	/**
	 * Constructs a new ChatSdkException.
	 * 
	 * @param throwable
	 *            the cause of this exception
	 */
	public ChatSdkException(Throwable throwable) {
		super(throwable);
	}
}
