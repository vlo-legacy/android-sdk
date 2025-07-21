package com.chatsdk.common;

import com.chatsdk.AzOptions;

import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.List;

/**
 * @author Zaider
 */
public class NetworkCommon {
    public static ArrayList<InetSocketAddress> listMasterAzStackServer = new ArrayList<>();
    public static final String UPLOAD_BASE_URL = Constant.BASE_URL + "uploadphototmp/";
    private static List<String> addr = new ArrayList<>();
    private static List<Integer> port = new ArrayList<>();
    private static String server_1 = "192.168.24.103";
    private static String server_2 = "192.168.24.103";

    public static void initAddr() {
        listMasterAzStackServer.clear();
        if (addr.size() == 0) {
            addr.add(server_1);
            if (Common.useSsl) {
                port.add(8689);
            } else {
                port.add(8688);
            }
            addr.add(server_2);
            if (Common.useSsl) {
                port.add(8689);
            } else {
                port.add(8688);
            }
        }
        for (int i = 0; i < addr.size(); i++) {
            listMasterAzStackServer.add(new InetSocketAddress(addr.get(i), port.get(i)));
        }
    }

    public static void setAzStackServerType(int type) {
        listMasterAzStackServer.clear();
        addr.clear();
        port.clear();
        if (type == AzOptions.TYPE_AZSTACK_SERVER_TEST) {
            addr.add("192.168.24.103");
            port.add(8688);

            addr.add("192.168.24.103");
            port.add(8688);
        } else if (type == AzOptions.TYPE_AZSTACK_SERVER_PRODUCTION) {
            addr.add(server_1);
            if (Common.useSsl) {
                port.add(8689);
            } else {
                port.add(8688);
            }
            addr.add(server_2);
            if (Common.useSsl) {
                port.add(8689);
            } else {
                port.add(8688);
            }
        } else if (type == 999) {//burudi
            addr.add("192.168.24.103");
            port.add(8688);
        } else if (type == 29) {//tingting
            addr.add("192.168.24.103");
            port.add(8691);
        }
    }
}
