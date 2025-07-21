package com.chatsdk.network.packet;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.UnsupportedEncodingException;

public class Packet {

    /**
     * ------------------PACKET--------------------------- -->
     */
    /**
     * 2 bytes
     */
    public static final byte[] magic = "BC".getBytes();

    /**
     * 2 bytes
     */
    private short length = 0;
    /**
     * 2 bytes
     */
    private short service = 0;

    /**
     * Packet DATA
     */
    private byte[] data = new byte[0];
    /**
     * ------------------PACKET--------------------------- <--
     */
    /**
     * Du lieu truoc khi encode o day
     */
    JSONObject jsonData = null;

    // phuc vu viec gui tin nhan di
    private int numberOfResend = 0;
    // private TimerTask timerTask;
    private int msgId;
    private int userId;

    public Packet() {
    }

    public Packet(Packet packet) {
        setService(packet.getService());
        setUserId(packet.getUserId());
    }

    public Packet(ServiceType st) {
        service = st.getValue();
    }

    public Packet(short type) {
        service = type;
    }

    public Packet(int type) {
        service = (short) type;
    }

    public void setJsonData(JSONObject job) {
        this.jsonData = job;
    }

    public JSONObject getJsonData() {
        return jsonData;
    }

    public JSONObject optFieldJson(String key, JSONObject opt) {
        if (jsonData != null) {
            return jsonData.optJSONObject(key);
        }
        return null;
    }

    public Object getField(String key) {
        JSONObject json = getJsonData();
        try {
            return json.get(key);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return null;
    }

    public void setField(String key, Object value) {
        if (jsonData == null) {
            jsonData = new JSONObject();
        }
        try {
            jsonData.put(key, value);
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    @Override
    public String toString() {
        String dataString = null;
        if (jsonData == null) {
            dataString = new String(this.getData());
        } else {
            dataString = jsonData.toString();
        }
        if (ServiceType.getServiceType(this.getService()) != null) {
            return "Service=" + ServiceType.getServiceType(this.getService()) + " | " + "DATA=" + dataString;
        }
        return "Service=" + this.getService() + " (UNKNOW_PACKET) | " + "DATA=" + dataString;
    }

    public byte[] getData() {
        return data;
    }

    public void setData(byte[] data) {
        this.data = data;
        length = (short) data.length;
    }

    public void setLength(short aShort) {
        length = aShort;
    }

    public short getLength() {
        return length;
    }

    public short getService() {
        return service;
    }

    public void setService(short service) {
        this.service = service;
    }

    public void setService(int service) {
        this.service = (short) service;
    }

    public void setService(ServiceType serviceType) {
        this.service = serviceType.getValue();
    }

    public Integer optFieldInt(String key, Integer opt) {
        if (jsonData != null) {
            return jsonData.optInt(key, opt);
        }
        return null;
    }

    public Long optFieldLong(String key, Long opt) {
        if (jsonData != null) {
            return jsonData.optLong(key, opt);
        }
        return null;
    }

    public JSONArray optFieldArray(String key) {
        if (jsonData != null) {
            return jsonData.optJSONArray(key);
        }
        return null;
    }

    public String optFieldString(String key, String opt) {
        if (jsonData != null) {
            return jsonData.optString(key, opt);
        }
        return null;
    }

    public Double optFieldDouble(String key, Double opt) {
        if (jsonData != null) {
            return jsonData.optDouble(key, opt);
        }
        return null;
    }

    /**
     * Goi ham nay neu goi tin den' la` dinh dang JSON
     */
    public void decodeJson() {
        if (length > 0) {
            try {
                jsonData = new JSONObject(new String(data, "UTF-8"));
            } catch (UnsupportedEncodingException ex) {
                try {
                    jsonData = new JSONObject(new String(data));
                } catch (JSONException e) {
                    e.printStackTrace();
                }
                ex.printStackTrace();
            } catch (JSONException ex) {
                ex.printStackTrace();
            }
        }
    }

    public String getFieldString(String key) throws JSONException {
        if (jsonData != null) {
            if (jsonData.has(key))
                return jsonData.getString(key);
            else return "";
        }
        return null;
    }

    public Integer getFieldInt(String key) throws JSONException {
        if (jsonData != null) {
            return jsonData.getInt(key);
        }
        return null;
    }

    public boolean getBoolean(String key) throws JSONException {
        if (jsonData != null) {
            return jsonData.getBoolean(key);
        }
        return false;
    }

    public void setJsonData(JSONArray jsonArray) {
        data = jsonArray.toString().getBytes();
        length = (short) data.length;
    }

    public int getNumberOfResend() {
        return numberOfResend;
    }

    public void setNumberOfResend(int numberOfResend) {
        this.numberOfResend = numberOfResend;
    }

    public int getMsgId() {
        return msgId;
    }

    public void setMsgId(int msgId) {
        this.msgId = msgId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    private int id;//de luu vao db

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }
}
