package com.chatsdk.network.connect;

import com.chatsdk.common.Utils;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.packet.ServiceType;

import java.util.Iterator;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * @author Zaider
 */
public class PacketSenderThread extends Thread {

    private PacketSenderThread() {
        super("PacketSenderThread");
    }

    public static PacketSenderThread getInstance() {
        return PacketSenderThreadHolder.INSTANCE;
    }

    private static class PacketSenderThreadHolder {

        private static final PacketSenderThread INSTANCE = new PacketSenderThread();
    }

    @SuppressWarnings("rawtypes")
    private final LinkedBlockingQueue packetQueue = new LinkedBlockingQueue();
//    private final Timer sendMsgTimer = new Timer();
//    public final static Map<Integer, TimerTask> timerTasks = new HashMap<Integer, TimerTask>();
    /**
     * neu chua dang nhap thi day vao queue nay` (onChat server)
     */
    @SuppressWarnings("rawtypes")
    private final LinkedBlockingQueue queueNotLogin = new LinkedBlockingQueue();
    private boolean running = false;

    /**
     * Gui goi tin vao queue, neu da dang nhap thi gui luon, neu chua dang nhap
     * thi tu dong gui luc dang nhap thanh cong.
     *
     * @param packet
     */
    @SuppressWarnings("unchecked")
    public void send(Packet packet) {
        Utils.log(packet.toString());
        try {
            packetQueue.put(packet);
        } catch (InterruptedException ex) {
            ex.printStackTrace();
        }

    }

    @SuppressWarnings({"unchecked", "unused"})
    @Override
    public void run() {
        if (running) {
            return;
        }
        running = true;
        while (running) {
            try {
                Object packet = packetQueue.take();
                if (packet instanceof Packet) {
                    if (ConnectionManager.loggedInSlaveServer) {
                        final Packet p = (Packet) packet;
                        // da dang nhap thanh cong onChat
                        // neu la tin nhan thi kiem tra xem co bao cao gui sau 1
                        // khoang thoi gian ko
//                        if (p.getService() == ServiceType.MESSAGE.getValue()
//                                || p.getService() == ServiceType.MESSAGE_STICKER.getValue()
//                                || p.getService() == ServiceType.SEND_LOCATION.getValue()) {
//                            TimerTask task = new TimerTask() {
//
//                                @Override
//                                public void run() {
//                                    if (p.getNumberOfResend() >= 2) {
//                                        if (ConnectionManager.slaveClient != null) {
//                                            ConnectionManager.slaveClient.disconnect();
//                                        }
//                                        // diconnect va bao loi khong gui dc tin
//                                        System.out.println("+++++khong gui tin tin nhan qua 3 lan thu lai ++");
//                                        // Thong bao loi
//                                        IMMessage imMessage = Common.messageDb.getSendMessageByMsgId(p.getMsgId(),
//                                                Common.userId);
//                                        if (imMessage != null) {
//                                            imMessage.setState(Constant.MESSAGE_SEND_ERROR);
//                                            Common.messageDb.updateMessageState(imMessage);
//
//                                            // Update conversation delivered
//                                            Conversation conversation = Common.messageDb.getConversationByUserId(
//                                                    p.getUserId(), imMessage.getChatType());
//                                            if (conversation != null) {
//                                                String msgTime = imMessage.getDatetime();
//                                                String conTime = conversation.getDatetime();
//                                                if (msgTime.compareTo(conTime) >= 0) {
//                                                    conversation.setState(Constant.MESSAGE_SEND_ERROR);
//                                                    Common.messageDb.updateConversationState(conversation);
//                                                }
//                                            }
//                                            NotifyService.notifyMessageSent(-4, p.getMsgId(), p.getUserId(),
//                                                    Constant.MESSAGE_SEND_ERROR);
//                                        }
//                                        return;
//                                    }
//                                    send(p);
//                                }
//                            };
//                            timerTasks.put(p.getMsgId(), task);
//                            p.setNumberOfResend(p.getNumberOfResend() + 1);
//                            sendMsgTimer.schedule(task, 15000);
//                        }
                        boolean r = ConnectionManager.slaveClient.send(p);
                    } else {
                        // chua dang nhap, day vao queue onChat
                        queueNotLogin.put(packet);
                    }
                }
            } catch (InterruptedException ex) {
                ex.printStackTrace();
            }
        }
    }

    /**
     * Dang nhap thanh cong thi gui toan bo cac goi tin dang cho` di
     */
    @SuppressWarnings("unchecked")
    public void sendAllPacketInQueue() {
        if (ConnectionManager.loggedInSlaveServer) {
            while (!queueNotLogin.isEmpty()) {
                try {
                    Packet packet = (Packet) queueNotLogin.take();
                    packetQueue.put(packet);
                } catch (InterruptedException ex) {
                    ex.printStackTrace();
                }
            }
        }
    }

    public void clearAll() {
        packetQueue.clear();
    }

    //clear het cac queue call invite
    public void clearAllCallInvite() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    Iterator iterator = queueNotLogin.iterator();
                    while (iterator.hasNext()) {
                        Packet packet = (Packet) iterator.next();
                        if (packet.getService() == ServiceType.CALLOUT_FREESWITCH_START.getValue() || packet.getService() == ServiceType.CALLOUT_FREESWITCH_START.getValue()) {
                            queueNotLogin.remove(packet);
                        }
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                }

            }
        }).start();
    }

    public boolean isRunning() {
        return running;
    }

    public void setRunning(boolean running) {
        this.running = running;
    }
}
