package com.chatsdk.network.connect;

public class CheckTimeOutThread extends Thread {

	private static CheckTimeOutThread mThread = null;
	private boolean isRunning = false;

	public static CheckTimeOutThread getInstance() {
		if (mThread == null) {
			mThread = new CheckTimeOutThread();
		}

		return mThread;
	}

	@Override
	public void run() {
		isRunning = true;
		while (true) {
			checkNetwork();
			try {
				Thread.sleep(150000);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
		}
	}

	/**
	 * 
	 * @return false if connection error else return true
	 */
	public static boolean checkNetwork() {
		if (ConnectionManager.slaveClient != null
				&& ConnectionManager.slaveClient.isConnected()) {
			long time = System.currentTimeMillis()
					- ConnectionManager.slaveClient.getLastPacketReceivedTime();
			if (time > 305000) {
				ConnectionManager.slaveClient.disconnect();
				return false;
			}
		}
		return true;
	}

	public boolean isRunning() {
		return isRunning;
	}

	public void setRunning(boolean isRunning) {
		this.isRunning = isRunning;
	}

}
