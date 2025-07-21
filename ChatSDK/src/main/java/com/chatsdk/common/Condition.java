package com.chatsdk.common;

public class Condition {

	public synchronized void _notify() throws InterruptedException {
		notifyAll();
	}

	public synchronized void _wait() throws InterruptedException {
		wait();
	}
}
