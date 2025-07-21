package com.chatsdk.network.connect;

import android.util.Log;

import com.chatsdk.AzStackClient;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.worker.ProcessorBase;
import com.chatsdk.service.NotifyService;

/**
 * @author Zaider
 */
public class SlaveIoHandler extends HandlerBase {

    /**
     * Co can ket noi lai sau khi bi mat ket noi ko?
     */
    private boolean needReconnect = true;
    /**
     * true = Tu dong gui goi tin login khi ket noi thanh cong
     */
    private boolean autoSendLoginPacketWhenConnected = true;
    /**
     * thoi gian nghi nho nhat truoc khi thu ket noi lai, sau khi bi mat ket noi
     * (ms)
     */
    private int minDelayReconnect = 500;
    /**
     * thoi gian nghi lon nhat truoc khi thu ket noi lai, sau khi bi mat ket noi
     * (ms)
     */
    private int maxDelayReconnect = 30000;
    private int currentDelayReconnect;

    public SlaveIoHandler() {
        currentDelayReconnect = minDelayReconnect;
    }

    @Override
    protected void onMessageReceived(Packet packet, TcpClient tcpClient) {
        tcpClient.setLastPacketReceivedTime(System.currentTimeMillis());
        Log.i("onMessageReceived", packet.toString());
        ProcessorBase p = ProcessorBase.mapProcessors.get(packet.getService());
        if (p != null) {
            try {
                p.process(packet);
            } catch (Exception ex) {
                ex.printStackTrace();
                Log.i("Error in processor", p.toString());
            }
        } else {
            Log.i("Processor not found", packet.toString());
        }
    }

    @Override
    protected void onConnected(TcpClient tcpClient) {
        currentDelayReconnect = minDelayReconnect;
        if (autoSendLoginPacketWhenConnected) {
            ConnectionManager.loginToSlaveServer();
        }
    }

    @Override
    protected void onDisconnected(TcpClient tcpClient) {
        NotifyService.notifyDiconnected();

        ConnectionManager.loggedInSlaveServer = false;
        if (needReconnect) {
            try {
                Thread.sleep(currentDelayReconnect);
                currentDelayReconnect = (int) (currentDelayReconnect * 1.5);
                if (currentDelayReconnect > maxDelayReconnect) {
                    currentDelayReconnect = maxDelayReconnect;
                }
            } catch (InterruptedException ex) {
            }

            // Reconnect
            AzStackClient.getInstance().connect(AzStackClient.getAzStackUserId(), AzStackClient.getUserCredentials(), AzStackClient.getFullName());
        } else {
            AzStackClient.getInstance().setConnected(false);
            AzStackClient.getInstance().setAuthenticated(false);
            AzStackClient.getInstance().getConnectListener().onConnectionDisconnected(AzStackClient.getInstance());
        }
    }

    public boolean isNeedReconnect() {
        return needReconnect;
    }

    public void setNeedReconnect(boolean needReconnect) {
        this.needReconnect = needReconnect;
    }

    public int getMinDelayReconnect() {
        return minDelayReconnect;
    }

    public void setMinDelayReconnect(int minDelayReconnect) {
        this.minDelayReconnect = minDelayReconnect;
    }

    public int getMaxDelayReconnect() {
        return maxDelayReconnect;
    }

    public void setMaxDelayReconnect(int maxDelayReconnect) {
        this.maxDelayReconnect = maxDelayReconnect;
    }

    public boolean isAutoSendLoginPacketWhenConnected() {
        return autoSendLoginPacketWhenConnected;
    }

    public void setAutoSendLoginPacketWhenConnected(boolean autoSendLoginPacketWhenConnected) {
        this.autoSendLoginPacketWhenConnected = autoSendLoginPacketWhenConnected;
    }

    @Override
    protected void onWriteCompleted(Packet packet, TcpClient tcpClient) {
    }
}
