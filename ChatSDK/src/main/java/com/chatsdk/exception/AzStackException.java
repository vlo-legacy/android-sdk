package com.chatsdk.exception;

import com.chatsdk.common.Common;

public class AzStackException extends RuntimeException {
	static final long serialVersionUID = 1;

	/**
	 * Constructs a new AzStackException.
	 */
	public AzStackException() {
		super();
	}

	/**
	 * Constructs a new AzStackException.
	 * 
	 * @param message
	 *            the detail message of this exception
	 */
	public AzStackException(String message) {
		super(message);
	}

	/**
	 * Constructs a new AzStackException.
	 * 
	 *            the detail message of this exception
	 */
	public AzStackException(int ridMessage) {
		super(Common.context.getString(ridMessage));
	}

	/**
	 * Constructs a new AzStackException.
	 * 
	 * @param message
	 *            the detail message of this exception
	 * @param throwable
	 *            the cause of this exception
	 */
	public AzStackException(String message, Throwable throwable) {
		super(message, throwable);
	}

	/**
	 * Constructs a new AzStackException.
	 * 
	 * @param throwable
	 *            the cause of this exception
	 */
	public AzStackException(Throwable throwable) {
		super(throwable);
	}
}
