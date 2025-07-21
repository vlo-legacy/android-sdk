package com.chatsdk.network.worker;

import com.chatsdk.network.connect.ConnectionManager;
import com.chatsdk.network.connect.SlaveIoHandler;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.service.NotifyService;

/**
 * 
 * @author Zaider
 */
public class LoggedOtherDevice extends ProcessorBase {

	@Override
	public void process(Packet packet) {
		// thiet lap khong reconnect, ngat ket noi voi SlaveServer
		SlaveIoHandler slaveIoHandler = (SlaveIoHandler) ConnectionManager.slaveClient
				.getHandler();
		slaveIoHandler.setNeedReconnect(false);
		ConnectionManager.slaveClient.disconnect();

		NotifyService.notifyLoginOtherDevice();
	}
}
