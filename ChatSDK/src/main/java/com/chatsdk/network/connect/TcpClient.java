package com.chatsdk.network.connect;

import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.ssl.MyHostnameVerifier;
import com.chatsdk.network.ssl.SslUtil;

import org.json.JSONObject;

import java.io.InputStream;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketAddress;
import java.nio.ByteBuffer;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.net.ssl.HandshakeCompletedEvent;
import javax.net.ssl.HandshakeCompletedListener;
import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;

/**
 * @author Zaider
 */
public class TcpClient extends Thread {

    private SocketAddress address;
    private Socket socket;
    private InputStream inputStream;
    private OutputStream outputStream;
    private int connectTimeout = 10000;// 10s
    private HandlerBase handler;
    private static final int READ_BUFFER_SIZE = 0x100000;// 1MB
    private final ByteBuffer readBuffer = ByteBuffer
            .allocateDirect(READ_BUFFER_SIZE);
    /**
     * La loai ket noi den onChat master server, onChat slave server or ola
     * server
     */
    protected int connectionType;
    private long lastPacketReceivedTime = System.currentTimeMillis();

    //SSL
    private static SSLSocketFactory socketFactory = null;
    private boolean useSsl;
    private String sslAcceptedHostname;
    private static HostnameVerifier hostnameVerifier;
    public static boolean isAndroid = true;
    public static boolean sslDevelopementMode;

    public static void sslInit() {
        if (!sslDevelopementMode) {
            socketFactory = (SSLSocketFactory) SSLSocketFactory.getDefault();
        } else {
            try {
                socketFactory = SslUtil.trueEveryone();
            } catch (NoSuchAlgorithmException ex) {
                Logger.getLogger(TcpClient.class.getName()).log(Level.SEVERE, null, ex);
            } catch (KeyManagementException ex) {
                Logger.getLogger(TcpClient.class.getName()).log(Level.SEVERE, null, ex);
            }
        }

        if (isAndroid) {
            hostnameVerifier = HttpsURLConnection.getDefaultHostnameVerifier();
        } else {
            hostnameVerifier = new MyHostnameVerifier(sslDevelopementMode);
        }
    }

    public TcpClient(HandlerBase handler, String hostname, int port, boolean useSsl, String sslAcceptedHostname) {
        this(handler, new InetSocketAddress(hostname, port), useSsl, sslAcceptedHostname);
    }

    public TcpClient(HandlerBase handler, InetSocketAddress address, boolean useSsl, String sslAcceptedHostname) {
        super("io-thread");
        this.address = address;
        this.handler = handler;
        this.useSsl = useSsl;
        this.sslAcceptedHostname = sslAcceptedHostname;

        if (useSsl) {
            if (socketFactory == null) {
                sslInit();
            }

            try {
                socket = socketFactory.createSocket();
            } catch (Exception ex) {
                Logger.getLogger(TcpClient.class.getName()).log(Level.SEVERE, null, ex);
            }
        } else {
            socket = new Socket();
        }
    }

//    public TcpClient(HandlerBase handler, String hostname, int port) {
//        this(handler, new InetSocketAddress(hostname, port));
//    }
//
//    public TcpClient(HandlerBase handler, InetSocketAddress address) {
//        super("io-thread");
//        this.address = address;
//        this.handler = handler;
//
//        socket = new Socket();
//    }

    /**
     * Ket noi den server
     *
     * @param timeout
     * @return true: connected; false: NOT connected
     */
    public boolean connect(int timeout) {
        connectTimeout = timeout;

        try {
            System.out.println("+++++++Connecting SDK Server...");
            socket.connect(address, timeout);

            if (useSsl) {
                SSLSocket sslSocket = (SSLSocket) socket;
                sslSocket.addHandshakeCompletedListener(new HandshakeCompletedListener() {
                    @Override
                    public void handshakeCompleted(HandshakeCompletedEvent hce) {
                        System.out.println("++++++++++++++++handshakeCompleted");
                    }
                });
                sslSocket.startHandshake();

                //check hostname
                System.out.println("PeerPrincipal" + sslSocket.getSession().getPeerPrincipal());
                boolean hostnameOk = hostnameVerifier.verify(sslAcceptedHostname, sslSocket.getSession());
//                if (!hostnameOk) {
//                    //close
//                    if (socket.isConnected() && !socket.isClosed()) {
//                        try {
//                            socket.close();
//                        } catch (Exception ex1) {
//                            Logger.getLogger(TcpClient.class.getName()).log(Level.SEVERE, null, ex1);
//                        }
//                    }
//
//                    //throw
//                    throw new Exception("SSL/TLS - Hostname not valid: " + sslAcceptedHostname + "; PeerPrincipal: " + sslSocket.getSession().getPeerPrincipal());
//                }
            }

            inputStream = socket.getInputStream();
            outputStream = socket.getOutputStream();

            return true;
        } catch (Exception ex) {
            System.out.println("+++++++Error 1: " + ex.getMessage());
        }

        return false;
    }

    @Override
    public void run() {
        // Neu chua ket noi thi thuc hien ket noi
        if (!socket.isConnected()) {
            connect(connectTimeout);
        }

        if (socket.isConnected()) {// ket noi thanh cong
            handler.onConnected(this);

            // Da ket noi thanh cong: doc du~ lieu den tu socket
            while (socket.isConnected()) {
                try {
                    byte[] buffer = new byte[4096];
                    int read = inputStream.read(buffer);
                    if (read > 0) {
                        // Co du lieu
                        readBuffer.put(buffer, 0, read);

                        readBuffer.flip();
                        handler.onRead(this, readBuffer);
                        readBuffer.compact();
                    } else if (read < 0) {
                        // end of the stream has been reached
                        // System.out.println("--------end of the stream has been reached (server close socket)-----");
                        break;
                    }
                } catch (Exception ex) {
                    // System.out.println("InputStream is closed: " +
                    // ex.getMessage());
                    // Logger.getLogger(TcpClient.class.getName()).log(Level.SEVERE,
                    // null, ex);
                    break;
                }
            }
        }

        // Giai phong tai nguyen
        disconnect();
        handler.onDisconnected(this);
    }

    /**
     * Ngat ket noi (neu dang ket noi) va giai phong tai nguyen (neu da khoi tao
     * tai nguyen)
     */
    public void disconnect() {
        if (socket.isConnected() && !socket.isClosed()) {
            try {
                socket.close();
            } catch (Exception ex1) {
                Logger.getLogger(TcpClient.class.getName()).log(Level.SEVERE,
                        null, ex1);
            }
        }
        if (inputStream != null) {
            try {
                inputStream.close();
            } catch (Exception ex) {
                Logger.getLogger(TcpClient.class.getName()).log(Level.SEVERE,
                        null, ex);
            }
        }
        if (outputStream != null) {
            try {
                outputStream.close();
            } catch (Exception ex) {
                Logger.getLogger(TcpClient.class.getName()).log(Level.SEVERE,
                        null, ex);
            }
        }
    }

    public int getConnectTimeout() {
        return connectTimeout;
    }

    public void setConnectTimeout(int connectTimeout) {
        this.connectTimeout = connectTimeout;
    }

    public boolean send(byte[] bytes, int offset, int length) {
        if (socket.isConnected()) {
            try {
                outputStream.write(bytes, offset, length);
                return true;
            } catch (Exception ex) {
                Logger.getLogger(TcpClient.class.getName()).log(Level.SEVERE,
                        null, ex);
            }
        }

        return false;
    }

    public boolean send(Packet packet) {
        // Neu chua dong bo du lieu giua json va data
        if (packet.getJsonData() != null && packet.getLength() == 0) {
            JSONObject json = packet.getJsonData();
            try {
                packet.setData(json.toString().getBytes("UTF-8"));
            } catch (UnsupportedEncodingException ex) {
                return false;
            }
        }

        ByteBuffer buff = ByteBuffer.allocate(packet.getLength() + 6);// 6 =
        // HEADER_LENGTH
        buff.put(Packet.magic);
        buff.putShort(packet.getLength());
        buff.putShort(packet.getService());
        buff.put(packet.getData());
        buff.flip();

        boolean sent = send(buff.array(), 0, buff.remaining());
        if (sent) {
            handler.onWriteCompleted(packet, this);
        }
        return sent;
    }

    public int getConnectionType() {
        return connectionType;
    }

    public void setConnectionType(int connectionType) {
        this.connectionType = connectionType;
    }

    public boolean isConnected() {
        return socket.isConnected() && !socket.isClosed();
    }

    public Socket getSocket() {
        return socket;
    }

    public HandlerBase getHandler() {
        return handler;
    }

    public void setHandler(HandlerBase handler) {
        this.handler = handler;
    }

    public long getLastPacketReceivedTime() {
        return lastPacketReceivedTime;
    }

    public void setLastPacketReceivedTime(long lastPacketReceivedTime) {
        this.lastPacketReceivedTime = lastPacketReceivedTime;
    }

    public String getLocalIp() {
        return socket.getLocalAddress().getHostAddress();
    }
}
