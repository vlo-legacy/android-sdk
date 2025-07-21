package com.chatsdk.network.connect;

import com.chatsdk.AzStackClient;
import com.chatsdk.common.Common;
import com.chatsdk.common.NetworkCommon;
import com.chatsdk.common.Utils;
import com.chatsdk.exception.AzStackException;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.packet.ServiceType;
import com.chatsdk.service.NotifyService;

import org.json.JSONException;

import java.util.Random;
import java.util.concurrent.CountDownLatch;

/**
 * @author Zaider
 */
public class MasterIoHandler extends HandlerBase {
    /**
     * So lan thu ket noi den MasterServer
     */
    private static int retry = 1;
    /**
     * true = tu dong connect va dang nhap khi nhan dc dia chi slave server
     */
    private boolean autoConnectAndLoginToSlaveServer = true;
    /**
     * Neu bien nay khac NULL, thi` co tien trinh khac dang cho` ket qua tra ve
     */
    private CountDownLatch countDownLatch = null;
    /**
     * true = sau khi thu ket noi den tat ca cac master server, van khong lay dc
     * slave server addr thi thu ket noi lai sau 1 khoang thoi gian:
     * currentDelayReconnect
     */
    private boolean needReconnectIfCanNotGetSlaveServer = true;
    private int currentDelayReconnect = 2000;// 2 giay
    private int maxDelayReconnect = 45000;// 45 giay

    public boolean isAutoConnectAndLoginToSlaveServer() {
        return autoConnectAndLoginToSlaveServer;
    }

    public void setAutoConnectAndLoginToSlaveServer(boolean autoConnectAndLoginToSlaveServer) {
        this.autoConnectAndLoginToSlaveServer = autoConnectAndLoginToSlaveServer;
    }

    public CountDownLatch getCountDownLatch() {
        return countDownLatch;
    }

    public void setCountDownLatch(CountDownLatch countDownLatch) {
        this.countDownLatch = countDownLatch;
    }

    @Override
    protected void onMessageReceived(Packet packet, TcpClient tcpClient) {
        Utils.log("From master server: " + packet);
        if (packet.getService() == ServiceType.GET_NONCE.getValue()) {
            packet.decodeJson();
            try {
                int slavePort = packet.getFieldInt("port");
                String slaveIp = packet.getFieldString("ip");
//                String nonce = packet.getFieldString("nonce");
                ConnectionManager.slaveAzStackServerIp = slaveIp;
                ConnectionManager.slaveAzStackServerPort = slavePort;
                if (Common.useSsl) {
                    ConnectionManager.slaveAzStackServerPort += 1;//ssl
                }

                AzStackClient.getInstance().answerAuthenticationChallenge();

                //notify connect
                NotifyService.notifyConnected();
            } catch (JSONException e) {
//                System.out.println("MasterServer tra ve loi");

                AzStackClient.getInstance().getConnectListener()
                        .onConnectionError(AzStackClient.getInstance(), new AzStackException());
            }

            if (countDownLatch != null) {
                countDownLatch.countDown();
            }
        }
    }

    @Override
    protected void onConnected(TcpClient tcpClient) {
        // Reset delay connec time
        currentDelayReconnect = 200;
        AzStackClient.getInstance().setConnected(true);
        if (!AzStackClient.getInstance().isAuthenticated()) {
            AzStackClient.getInstance().authenticate();
        }
    }

    @Override
    protected void onDisconnected(TcpClient tcpClient) {
//        System.out.println("---------------------------Disconnected master server: "
//                + ConnectionManager.currentMasterServerIndex);
        if (ConnectionManager.slaveAzStackServerPort == 0) {
            if (retry < NetworkCommon.listMasterAzStackServer.size()) {
                // Neu chua lay dc SlaveServer Addr, va chua qua' so lan thu lai
                retry++;
                // thu ket noi den MasterServer khac
                ConnectionManager.currentMasterServerIndex++;
                if (ConnectionManager.currentMasterServerIndex >= NetworkCommon.listMasterAzStackServer.size()) {
                    ConnectionManager.currentMasterServerIndex = 0;
                }
                ConnectionManager.tryConnectToMasterServer(
                        NetworkCommon.listMasterAzStackServer.get(ConnectionManager.currentMasterServerIndex), this);
            } else {
                // Neu qua so lan thu ma ko lay dc slave addr
//                System.out.println("khong den noi dc den master server nao: " + new Date());
                if (countDownLatch != null) {
                    countDownLatch.countDown();
                }

                // thu lai sau 1 khoang thoi gian
                if (needReconnectIfCanNotGetSlaveServer) {
                    try {
                        Thread.sleep(currentDelayReconnect);
                    } catch (InterruptedException ex) {
                    }
                    currentDelayReconnect = (int) (currentDelayReconnect * 1.5);
                    if (currentDelayReconnect > maxDelayReconnect) {
                        currentDelayReconnect = maxDelayReconnect;
                    }
                    retry = 1;
                    NetworkCommon.initAddr();// goi ham nay de resolve lai DNS
                    // Connect to master server
                    Random randomGenerator = new Random();
                    ConnectionManager.currentMasterServerIndex = randomGenerator
                            .nextInt(NetworkCommon.listMasterAzStackServer.size());
                    ConnectionManager
                            .tryConnectToMasterServer(NetworkCommon.listMasterAzStackServer
                                    .get(ConnectionManager.currentMasterServerIndex), this);
                }
            }
        }
    }

    @Override
    protected void onWriteCompleted(Packet packet, TcpClient tcpClient) {
    }

    public static int getRetry() {
        return retry;
    }

    public static void setRetry(int retry) {
        MasterIoHandler.retry = retry;
    }

    public boolean isNeedReconnectIfCanNotGetSlaveServer() {
        return needReconnectIfCanNotGetSlaveServer;
    }

    public void setNeedReconnectIfCanNotGetSlaveServer(boolean needReconnectIfCanNotGetSlaveServer) {
        this.needReconnectIfCanNotGetSlaveServer = needReconnectIfCanNotGetSlaveServer;
    }

    public int getCurrentDelayReconnect() {
        return currentDelayReconnect;
    }

    public void setCurrentDelayReconnect(int currentDelayReconnect) {
        this.currentDelayReconnect = currentDelayReconnect;
    }

    public int getMaxDelayReconnect() {
        return maxDelayReconnect;
    }

    public void setMaxDelayReconnect(int maxDelayReconnect) {
        this.maxDelayReconnect = maxDelayReconnect;
    }
}
