package com.chatsdk.common;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Dialog;
import android.app.KeyguardManager;
import android.app.NotificationManager;
import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.SharedPreferences.Editor;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.Bitmap.Config;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Point;
import android.graphics.PorterDuff.Mode;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.location.LocationManager;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.PowerManager;
import android.os.PowerManager.WakeLock;
import android.provider.ContactsContract;
import android.provider.DocumentsContract;
import android.provider.MediaStore;
import androidx.fragment.app.FragmentActivity;
import android.text.SpannableString;
import android.text.method.LinkMovementMethod;
import android.util.DisplayMetrics;
import android.util.Log;
import android.util.Patterns;
import android.view.Display;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.view.animation.Transformation;
import android.view.inputmethod.InputMethodManager;
import android.webkit.MimeTypeMap;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RelativeLayout.LayoutParams;
import android.widget.TextView;
import android.widget.Toast;

import com.chatsdk.ChatSdkClient;
import com.chatsdk.ChatSdkContact;
import com.chatsdk.ChatSdkConversation;
import com.chatsdk.ChatSdkMessage;
import com.chatsdk.R;
import com.chatsdk.activity.CallFromActivity;
import com.chatsdk.activity.ChatActivity;
import com.chatsdk.activity.ChatGroupActivity;
import com.chatsdk.activity.CusActionbarActivity;
import com.chatsdk.activity.ViewPhotoActivity;
import com.chatsdk.adapter.ContactAdapter;
import com.chatsdk.business.AsyncTaskProgressManager;
import com.chatsdk.business.ConversationManager;
import com.chatsdk.business.FileMessageManager;
import com.chatsdk.business.GroupManager;
import com.chatsdk.business.ProgressManager;
import com.chatsdk.business.UserManager;
import com.chatsdk.database.handler.MessageHandler;
import com.chatsdk.database.model.AzContact;
import com.chatsdk.database.model.AzRecent;
import com.chatsdk.database.model.AzRoom;
import com.chatsdk.database.model.Conversation;
import com.chatsdk.database.model.Group;
import com.chatsdk.database.model.IMFile;
import com.chatsdk.database.model.IMMessage;
import com.chatsdk.database.model.ObjectMessage;
import com.chatsdk.extralibs.gallery.GunGBitmapMemCacheManager;
import com.chatsdk.extralibs.gallery.GunGBitmapWorkerTask;
import com.chatsdk.extralibs.gallery.GunGPhoto;
import com.chatsdk.listener.ChatSdkUserListener;
import com.chatsdk.network.connect.ConnectionManager;
import com.chatsdk.network.connect.PacketSenderThread;
import com.chatsdk.network.connect.SlaveIoHandler;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.packet.ServiceType;
import com.chatsdk.network.worker.ListConversation;
import com.chatsdk.network.worker.ListMessage;
import com.chatsdk.universalimageloader.core.DisplayImageOptions;
import com.chatsdk.universalimageloader.core.ImageLoader;
import com.chatsdk.universalimageloader.utils.L;
import com.chatsdk.util.AccentRemover;
import com.chatsdk.util.HttpUtil;
import com.chatsdk.view.TextDrawable;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.net.MalformedURLException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.ByteBuffer;
import java.security.NoSuchAlgorithmException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TimeZone;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Utils {
    public static void log(String msg) {
        Log.e("CHATSDK", msg);
    }

    public static boolean contains(int[] arr, int item) {
        for (int n : arr) {
            if (item == n) {
                return true;
            }
        }
        return false;
    }

    public static String getBackground(int userId, int chatType) {
        return PrefUtils.getString(Constant.PREF_THEME_BASE + chatType + userId, "drawable://" + Constant.Backgrounds.backgroundDefault[0]);
    }

    public static void setBackground(int userId, int chatType, String background) {
        PrefUtils.putString(Constant.PREF_THEME_BASE + chatType + userId, background);
    }

    public static void setMuteNotification(int userId, int chatType, int mute) {
        PrefUtils.putInt(Constant.PREF_MUTE_NOTIFICATION_BASE + chatType + userId, mute);
    }

    public static int getMuteNotificationApp() {
        return PrefUtils.getInt(Constant.PREF_MUTE_MESSAGE_NOTIFICATION, 0);
    }

    public static int getMuteNotification(int userId, int chatType) {
        return PrefUtils.getInt(Constant.PREF_MUTE_NOTIFICATION_BASE + chatType + userId, Constant.NotificationSetting.UN_MUTE);
    }

    public static List<AzContact> softContact(List<AzContact> contacts) {
        Collections.sort(contacts, new Comparator<AzContact>() {

            @Override
            public int compare(AzContact lhs, AzContact rhs) {
                String name1 = lhs.getNameAscii();
                if (name1 == null) {
                    name1 = "";
                }
                name1 = name1.toLowerCase();

                String name2 = rhs.getNameAscii();
                if (name2 == null) {
                    name2 = "";
                }
                name2 = name2.toLowerCase();
                return name1.compareTo(name2);
            }
        });
        return contacts;
    }

    public static List<Conversation> softConversation(List<Conversation> conversations) {
        Collections.sort(conversations, new Comparator<Conversation>() {

            @Override
            public int compare(Conversation lhs, Conversation rhs) {
                return rhs.getDatetime().compareTo(lhs.getDatetime());
            }
        });
        return conversations;
    }

    public static List<IMMessage> sortMessage(List<IMMessage> messages) {
        Collections.sort(messages, new Comparator<IMMessage>() {

            @Override
            public int compare(IMMessage lhs, IMMessage rhs) {
                return lhs.getDatetime().compareTo(rhs.getDatetime());
            }
        });
        return messages;
    }

    public static List<IMFile> sortFile(List<IMFile> messages) {
        Collections.sort(messages, new Comparator<IMFile>() {

            @Override
            public int compare(IMFile lhs, IMFile rhs) {
                return rhs.getDatetime().compareTo(lhs.getDatetime());
            }
        });
        return messages;
    }
    // Check network available

    public static boolean checkNetwork(Context context) {

        NetworkInfo info = (NetworkInfo) ((ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE))
                .getActiveNetworkInfo();

        if (info == null || !info.isConnected()) {
            return false;
        }
        if (info.isRoaming()) {
            return false;
        }
        return true;
    }

    public static boolean isWifiConnected(Context context) {
        ConnectivityManager connManager = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo netInfo = connManager.getNetworkInfo(ConnectivityManager.TYPE_WIFI);
        return ((netInfo != null) && netInfo.isConnected());
    }

    public static boolean isMobileConnected(Context context) {
        ConnectivityManager connManager = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo netInfo = connManager.getNetworkInfo(ConnectivityManager.TYPE_MOBILE);
        return ((netInfo != null) && netInfo.isConnected());
    }

    private static final byte[] SP = {(byte) 0xC1, (byte) 0x81};

    public static byte[] createBodyToSendFile(String toUsername, String fileId, byte[] data, int dataLength) {
        int usernameLength = toUsername.length();
        int fileIdLength = fileId.length();
        int packetLength = usernameLength + fileIdLength + dataLength + 4;
        byte[] body = new byte[packetLength];

        System.arraycopy(toUsername.getBytes(), 0, body, 0, usernameLength);

        body[usernameLength] = SP[0];
        body[usernameLength + 1] = SP[1];

        System.arraycopy(fileId.getBytes(), 0, body, usernameLength + 2, fileIdLength);

        body[usernameLength + fileIdLength + 2] = SP[0];
        body[usernameLength + fileIdLength + 3] = SP[1];

        System.arraycopy(data, 0, body, usernameLength + fileIdLength + 4, dataLength);

        return body;
    }

    public static void CopyStream(InputStream is, OutputStream os) {
        final int buffer_size = 1024;
        try {
            byte[] bytes = new byte[buffer_size];
            for (; ; ) {
                int count = is.read(bytes, 0, buffer_size);
                if (count == -1)
                    break;
                os.write(bytes, 0, count);
            }
        } catch (Exception ex) {
        }
    }

    /**
     * param datetime
     * param context
     *
     * @return datetime for message header
     */
    public static String getMessageHeaderTime(String datetime, Context context) {
        String result = "";
        try {
            SimpleDateFormat format = new SimpleDateFormat(Constant.DATETIME_FORMAT);
            Date lastDate = format.parse(datetime);
            Date currentDate = new Date();
            if (DateTimeUtils.isSameDay(currentDate, lastDate)) {
                result = context.getString(R.string.chatsdk_today);
            } else if (DateTimeUtils.isYesterday(currentDate, lastDate)) {
                result = context.getString(R.string.chatsdk_yesterday);
            } else if (DateTimeUtils.checkDateInWeek(currentDate, lastDate)) {
                result = DateTimeUtils.getDay(lastDate, context);
            } else if (DateTimeUtils.isSameYear(currentDate, lastDate)) {
                result = DateTimeUtils.formatDate(lastDate.getTime(), "dd/MM");
            } else {
                result = DateTimeUtils.formatDate(lastDate.getTime(), "dd/MM/yyyy");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;

    }

    /**
     * param datetime
     * param context
     *
     * @return datetime for conversation to display in list conversations
     */
    public static String getConversationTime(String datetime, Context context) {
        String result = "";
        try {
            Date currentDate = new Date();
            SimpleDateFormat format = new SimpleDateFormat(Constant.DATETIME_FORMAT);
            Date lastDate = format.parse(datetime);
            if (DateTimeUtils.isSameDay(currentDate, lastDate)) {
                result = DateTimeUtils.getTime(lastDate);
            } else if (DateTimeUtils.isYesterday(currentDate, lastDate)) {
                result = context.getString(R.string.chatsdk_yesterday);
            } else if (DateTimeUtils.checkDateInWeek(currentDate, lastDate)) {
                result = DateTimeUtils.getDay(lastDate, context);
            } else if (DateTimeUtils.isSameYear(currentDate, lastDate)) {
                result = DateTimeUtils.formatDate(lastDate.getTime(), "dd/MM");
            } else {
                result = DateTimeUtils.formatDate(lastDate.getTime(), "dd/MM/yyyy");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }

    /**
     * Add time header to list messages
     * <p>
     * param lstMessages
     *
     * @return
     */
    public static List<IMMessage> addSectionHeader(List<IMMessage> lstMessages, long lastMsgUnread) {
        if (lstMessages == null || lstMessages.size() == 0) {
            return new ArrayList<>();
        }
        //check xem co unread chua
        for (IMMessage message : lstMessages) {
            if (message.getType() == Constant.TYPE_READ_UNREAD) {
                lstMessages.remove(message);
                break;
            }
        }
        for (int i = lstMessages.size() - 1; i > 0; i--) {
            IMMessage message1 = lstMessages.get(i);
            if (message1 == null || message1.getType() == Constant.TYPE_TIME_HEADER || message1.getType() == Constant.TYPE_READ_UNREAD) {
                continue;
            }

            IMMessage message2 = lstMessages.get(i - 1);
            String datetime1 = message1.getDatetime();
            String datetime2 = message2.getDatetime();
            // if date of 2 continuos message different, add time header
            if (!(DateTimeUtils.isSameDay(datetime1, datetime2))) {
                IMMessage message = new IMMessage();
                message.setType(Constant.TYPE_TIME_HEADER);
                message.setDatetime(datetime1);
                message.setShortDate(getMessageHeaderTime(datetime1, Common.context));
                message.setCreated(message1.getCreated());
                lstMessages.add(i, message);
            }

            if (lstMessages.size() > 5 && message1.getCreated() == lastMsgUnread && lastMsgUnread > 0) {
                //add them thang readunread
                IMMessage message = new IMMessage();
                message.setType(Constant.TYPE_READ_UNREAD);
                message.setDatetime(message1.getDatetime());
                message.setShortDate(getMessageHeaderTime(message1.getDatetime(), Common.context));
                message.setCreated(message1.getCreated());
                lstMessages.add(i, message);
            }
        }

        IMMessage message0 = lstMessages.get(0);
        // if the fist message is not time header, add time header to top
        if (message0 != null && message0.getType() != Constant.TYPE_TIME_HEADER) {
            IMMessage message = new IMMessage();
            message.setType(Constant.TYPE_TIME_HEADER);
            message.setDatetime(message0.getDatetime());
            message.setShortDate(getMessageHeaderTime(message0.getDatetime(), Common.context));
            message.setCreated(message0.getCreated());
            lstMessages.add(0, message);
        }
        return lstMessages;
    }

    public static void setLastMessageFromUsers(List<IMMessage> lstMessages) {
        for (int i = 0; i < lstMessages.size(); i++) {
            IMMessage message1 = lstMessages.get(i);
            // set last message from same user
            if (i == lstMessages.size() - 1) {
                message1.setLast(true);
            } else {
                int index = i + 1;
                for (int j = i + 1; j < lstMessages.size(); j++) {
                    if (lstMessages.get(j).getFromUserId() == 0) {
                        index++;
                    } else {
                        break;
                    }
                }
                IMMessage message2 = lstMessages.get(index);
                if (message1.getFromUserId() != message2.getFromUserId()) {
                    message1.setLast(true);
                } else {
                    message1.setLast(false);
                }
            }
        }
    }

    public static List<AzContact> addContactStatus(List<AzContact> contacts) {
        for (AzContact contact : contacts) {
            if (!(contact.getLastVisitDate() > 0)) {
                AzContact contact2 = UserManager.getInstance().getContactUserId(contact.getUserId());
                if (contact2 != null) {
                    contact.setStatus(contact2.getStatus());
                    contact.setLastVisitDate(contact2.getLastVisitDate());
                    contact.setStrLastVisitDate(Utils.getTimeStringShort(contact.getLastVisitDate(), Common.context));
                }
            }
        }
        return contacts;
    }

    public static List<AzContact> addContactHeader(List<AzContact> contacts) {
        if (contacts == null || contacts.size() == 0) {
            return new ArrayList<AzContact>();
        }
        for (int i = contacts.size() - 1; i > 0; i--) {
            AzContact contact1 = contacts.get(i);
            if (contact1.getType() == Constant.VIEW_TYPE_HEADER) {
                continue;
            }

            AzContact contact2 = contacts.get(i - 1);
            String name1 = contact1.getNameAscii();
            String name2 = contact2.getNameAscii();

            String c1 = "";
            String c2 = "";
            char ch1 = 0, ch2 = 0;
            if (name1 != null && name1.trim().length() > 0) {
                c1 = name1.trim().substring(0, 1).toUpperCase();
                ch1 = c1.charAt(0);
            }
            if (name2 != null && name2.trim().length() > 0) {
                c2 = name2.trim().substring(0, 1).toUpperCase();
                ch2 = c2.charAt(0);
            }
            if (ch1 != ch2) {
                if (!Character.isLetter(ch1) && !Character.isLetter(ch2)) {

                } else {
                    AzContact contact = new AzContact();
                    contact.setType(Constant.VIEW_TYPE_HEADER);
                    if (!Character.isLetter(ch1))
                        contact.setName(String.valueOf("#"));
                    else
                        contact.setName(String.valueOf(ch1));
                    contacts.add(i, contact);
                }
            }
        }

        AzContact c = contacts.get(0);
        if (c.getType() != Constant.VIEW_TYPE_HEADER) {
            String name = c.getName();

            AzContact contact = new AzContact();
            contact.setType(Constant.VIEW_TYPE_HEADER);
            if (name != null && name.trim().length() > 0) {
                name = name.trim().substring(0, 1).toUpperCase();
                char ch = name.charAt(0);
                if (!Character.isLetter(ch))
                    contact.setName(String.valueOf("#"));
                else
                    contact.setName(String.valueOf(ch));
            }
            contacts.add(0, contact);
        }
        return contacts;
    }

    @SuppressWarnings("deprecation")
    public static Point getDisplaySize(Display display) {
        Point point = new Point();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.HONEYCOMB_MR2) {
            display.getSize(point);
        } else {
            point.x = display.getWidth();
            point.y = display.getHeight();
        }
        return point;
    }

    public static Point getDisplaySize(Context context) {
        Display display = ((WindowManager) context.getSystemService(Context.WINDOW_SERVICE)).getDefaultDisplay();
        Point size = new Point();
        size = Utils.getDisplaySize(display);
        return size;
    }

    public static String md5(String str) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("MD5");
            byte[] array = md.digest(str.getBytes());
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < array.length; ++i) {
                sb.append(Integer.toHexString((array[i] & 0xFF) | 0x100).substring(1, 3));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException ex) {
            return "";
        }
    }

    public static Bitmap getRoundedCornerBitmap(Bitmap bitmap, int pixels) {
        Bitmap output = Bitmap.createBitmap(bitmap.getWidth(), bitmap.getHeight(), Config.ARGB_8888);
        Canvas canvas = new Canvas(output);

        final int color = 0xff424242;
        final Paint paint = new Paint();
        final Rect rect = new Rect(0, 0, bitmap.getWidth(), bitmap.getHeight());
        final RectF rectF = new RectF(rect);
        final float roundPx = pixels;

        paint.setAntiAlias(true);
        canvas.drawARGB(0, 0, 0, 0);
        paint.setColor(color);
        canvas.drawRoundRect(rectF, roundPx, roundPx, paint);

        paint.setXfermode(new PorterDuffXfermode(Mode.SRC_IN));
        canvas.drawBitmap(bitmap, rect, rect, paint);

        return output;
    }

    public static Bitmap getRoundedCornerBitmap(Context context, Bitmap input, int pixels, int w, int h,
                                                boolean squareTL, boolean squareTR, boolean squareBL, boolean squareBR) {

        Bitmap output = Bitmap.createBitmap(w, h, Config.ARGB_8888);
        Canvas canvas = new Canvas(output);
        final float densityMultiplier = context.getResources().getDisplayMetrics().density;

        final int color = 0xff424242;
        final Paint paint = new Paint();
        final Rect rect = new Rect(0, 0, w, h);
        final RectF rectF = new RectF(rect);

        // make sure that our rounded corner is scaled appropriately
        final float roundPx = pixels * densityMultiplier;

        paint.setAntiAlias(true);
        canvas.drawARGB(0, 0, 0, 0);
        paint.setColor(color);
        canvas.drawRoundRect(rectF, roundPx, roundPx, paint);

        // draw rectangles over the corners we want to be square
        if (squareTL) {
            canvas.drawRect(0, 0, w / 2, h / 2, paint);
        }
        if (squareTR) {
            canvas.drawRect(w / 2, 0, w, h / 2, paint);
        }
        if (squareBL) {
            canvas.drawRect(0, h / 2, w / 2, h, paint);
        }
        if (squareBR) {
            canvas.drawRect(w / 2, h / 2, w, h, paint);
        }

        paint.setXfermode(new PorterDuffXfermode(Mode.SRC_IN));
        canvas.drawBitmap(input, 0, 0, paint);

        return output;
    }

    public static byte[] read(File file) throws IOException {
        ByteArrayOutputStream ous = null;
        InputStream ios = null;
        try {
            byte[] buffer = new byte[4096];
            ous = new ByteArrayOutputStream();
            ios = new FileInputStream(file);
            int read = 0;
            while ((read = ios.read(buffer)) != -1) {
                ous.write(buffer, 0, read);
            }
        } finally {
            try {
                if (ous != null)
                    ous.close();
            } catch (IOException e) {
            }

            try {
                if (ios != null)
                    ios.close();
            } catch (IOException e) {
            }
        }
        return ous.toByteArray();
    }

    /**
     * Tra ve 1 mang cac photo, phan tu cuoi cung cua mang la messageStatus da
     * loc bo #...# Cac phan` tu dau tien la key cua photo:
     * http://media.kaspee.com/view.jpg?q=0.9vaw=200vac=++++++++++KEY++++++++++++
     * <p>
     * param messageStatus
     * return
     */
    public static ArrayList<String> messageStatusFilter(String messageStatus) {
        String pattern = "#([^#]*)#";
        Pattern r = Pattern.compile(pattern);

        ArrayList<String> list = new ArrayList<String>();

        Matcher m = r.matcher(messageStatus);
        while (m.find()) {
            String fulltext = m.group(0);
            String full = m.group(1);
            if (full.length() > 10) {
                full = full.substring(1);
                list.add(full);
                messageStatus = messageStatus.replaceAll(fulltext, "");

                System.out.println(full);
            }
        }
        list.add(messageStatus);

        return list;
    }

    public static String getTimeStringShort(long time, Context context) {
        Date currentDate = new Date();
        long diff = currentDate.getTime() - time;
        long count = (int) (diff / (1000L * 60 * 60 * 24));
        if (count > 0) {
            return "";
        }
        count = (int) (diff / (1000L * 60 * 60));
        if (count > 0) {
            if (count == 1) {
                return "1h";
            }
            return String.format("%1$sh", count);
        } else {
            count = (int) (diff / (1000L * 60));
            if (count > 0) {
                if (count == 1) {
                    return "1m";
                }
                return String.format("%1$sm", count);
            } else {
                count = (int) (diff / 1000L);
                if (count > 0) {
                    return String.format("%1$ss", count);
                } else {
                    return context.getString(R.string.chatsdk_time_just_now);
                }
            }
        }
    }

    public static String getTimeString(long time, Context context) {
        Date currentDate = new Date();
        Date lastDate = new Date(time);
        long diff = currentDate.getTime() - time;
        long count = (int) (diff / (1000L * 60 * 60 * 24));
        if (count > 0) {
            if (count == 1) {
                return DateTimeUtils.getHourMinuteTime(time) + " " + context.getString(R.string.chatsdk_yesterday);
            } else if (DateTimeUtils.checkDateInWeek(currentDate, lastDate)) {
                return DateTimeUtils.getHourMinuteTime(time) + " " + DateTimeUtils.getDay(lastDate, context);
            } else if (DateTimeUtils.isSameYear(currentDate, lastDate)) {
                return DateTimeUtils.formatDate(time, "HH:mm dd/MM");
            } else {
                return DateTimeUtils.formatDate(time, "HH:mm dd/MM/yyyy");
            }
        } else {
            count = (int) (diff / (1000L * 60 * 60));
            if (count > 0) {
                if (count == 1) {
                    return context.getString(R.string.chatsdk_time_an_hour);
                }
                return String.format(context.getString(R.string.chatsdk_time_hour), count);
            } else {
                count = (int) (diff / (1000L * 60));
                if (count > 0) {
                    if (count == 1) {
                        return context.getString(R.string.chatsdk_time_a_minute);
                    }
                    return String.format(context.getString(R.string.chatsdk_time_minute), count);
                } else {
                    count = (int) (diff / 1000L);
                    if (count > 0) {
                        return String.format(context.getString(R.string.chatsdk_time_second), count);
                    } else {
                        return context.getString(R.string.chatsdk_time_just_now);
                    }
                }
            }
        }
    }

    public static Packet createMsgPacket(int msgId, int userId, String msg) {
        // MESSAGE BODY = 4byte msgId (int); 4byte toUserId (int); message
        // (string)
        byte[] msgBytes;
        try {
            msgBytes = msg.getBytes("UTF-8");
        } catch (UnsupportedEncodingException ex) {
            msgBytes = new byte[0];
        }

        ByteBuffer buffer = ByteBuffer.allocate(8 + msgBytes.length);
        buffer.putInt(msgId);
        buffer.putInt(userId);
        buffer.put(msgBytes);

        Packet packet = new Packet(ServiceType.MESSAGE);
        packet.setData(buffer.array());
        packet.setMsgId(msgId);
        packet.setUserId(userId);
        return packet;
    }

    /**
     * Get file path from uri
     * <p>
     * param
     * param uri
     *
     * @return
     */
    public static String getPath(Context context, Uri uri) {
        String selectedImagePath;
        String[] projection = {MediaStore.Images.Media.DATA};
        Cursor cursor = context.getContentResolver().query(uri, projection, null, null, null);
        if (cursor != null) {
            int column_index = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA);
            cursor.moveToFirst();
            selectedImagePath = cursor.getString(column_index);
        } else {
            selectedImagePath = null;
        }

        if (selectedImagePath == null) {
            // 2:OI FILE Manager --- call method: uri.getPath()
            selectedImagePath = uri.getPath();
        }
        return selectedImagePath;
    }

    /**
     * Get free call time
     * <p>
     * param currentTime
     * param startTime
     *
     * @return
     */
    public static String getCallTime(long currentTime, long startTime) {
        long time = currentTime - startTime;
        SimpleDateFormat format = new SimpleDateFormat("mm:ss");
        format.setTimeZone(TimeZone.getTimeZone("GMT"));
        return format.format(new Date(time));
    }

    /**
     * Get free call time from duration
     * <p>
     * param duration
     *
     * @return
     */
    public static String getCallTime(long duration) {
        SimpleDateFormat format = new SimpleDateFormat("mm:ss");
        format.setTimeZone(TimeZone.getTimeZone("GMT"));
        String res = format.format(new Date(duration));
        return res == null ? "00:00" : res;
    }

    public static void hideKeyboard(Activity activity) {
        try {
            InputMethodManager imm = (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.hideSoftInputFromWindow(activity.getCurrentFocus().getWindowToken(), InputMethodManager.HIDE_NOT_ALWAYS);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public static void hideKeyboard(CusActionbarActivity activity) {
        try {
            InputMethodManager imm = (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.hideSoftInputFromWindow(activity.getCurrentFocus().getWindowToken(), InputMethodManager.HIDE_NOT_ALWAYS);
            }
        } catch (Exception ex) {
        }
    }

    public static void hideKeyboardDialog(Dialog dialog) {
        try {
            InputMethodManager imm = (InputMethodManager) dialog.getContext().getSystemService(
                    Context.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(dialog.getCurrentFocus().getWindowToken(), InputMethodManager.HIDE_NOT_ALWAYS);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public static void hideKeyboard2(FragmentActivity activity) {
        try {
            InputMethodManager imm = (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(activity.getCurrentFocus().getWindowToken(), InputMethodManager.HIDE_NOT_ALWAYS);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public static void hideSoftKeyboardWithEditText(Context context, EditText editText) {
        InputMethodManager imm = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
        imm.hideSoftInputFromWindow(editText.getWindowToken(), 0);
    }

    public static void hideSoftKeyboard(CusActionbarActivity activity) {
        try {
            InputMethodManager inputMethodManager = (InputMethodManager) activity
                    .getSystemService(CusActionbarActivity.INPUT_METHOD_SERVICE);
            inputMethodManager.hideSoftInputFromWindow(activity.getCurrentFocus().getWindowToken(), 0);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public static void showSoftKeyboard(Context context, View view) {
        InputMethodManager imm = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
        imm.showSoftInput(view, InputMethodManager.SHOW_IMPLICIT);
    }

    /**
     * Get app directory
     */
    public static File getAppDirectory(Context context) {
        File picDir = null;
        if (Environment.getExternalStorageState().equals(android.os.Environment.MEDIA_MOUNTED)) {
            String appName = context.getApplicationInfo().loadLabel(context.getPackageManager()).toString();
            if (appName == null || appName.isEmpty()) {
                appName = ChatSdkClient.getInstance().getAppName();
            }
            picDir = new File(Environment.getExternalStorageDirectory(), appName);
            if (!picDir.exists()) {
                if (!picDir.mkdirs()) {
                    L.w("Unable to create external cache directory");
                    return context.getCacheDir();
                }
            }
        }
        if (picDir == null) {
            picDir = context.getCacheDir();
        }
        return picDir;
    }

    /**
     * Get picture dir
     */
    public static File getAppSubDirectory(Context context, String subName) {
        File picDir = null;
        if (Environment.getExternalStorageState().equals(android.os.Environment.MEDIA_MOUNTED)) {
            picDir = new File(getAppDirectory(context), subName);
            if (!picDir.exists()) {
                if (!picDir.mkdirs()) {
                    L.w("Unable to create external cache directory");
                    return context.getCacheDir();
                }
                if (!subName.equals(Constant.PICTURES)) {
                    File noMediaFile = new File(picDir, ".nomedia");
                    try {
                        noMediaFile.createNewFile();
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }
        }
        if (picDir == null) {
            picDir = context.getCacheDir();
        }
        return picDir;
    }

    private static final Pattern USERNAME_PATTERN = Pattern.compile("[a-zA-Z0-9\\._\\-]{5,}");

    public static boolean isValidUserName(String username) {
        return USERNAME_PATTERN.matcher(username).matches();
    }

    private static final Pattern EMAIL_ADDRESS_PATTERN = Pattern
            .compile("[A-Z0-9a-z\\._%+-]+@([A-Za-z0-9-]+\\.)+[A-Za-z]{2,4}");

    public static boolean isValidEmail(String email) {
        return EMAIL_ADDRESS_PATTERN.matcher(email).matches();
    }

    /**
     * Send message report
     * <p>
     * param id
     * param from
     */
    public static void sendReport(int id, int from) {
        Packet reportPacket = new Packet(ServiceType.MESSAGE_REPORT);
        ByteBuffer bufferReport = ByteBuffer.allocate(8);
        bufferReport.putInt(id);
        bufferReport.putInt(from);
        reportPacket.setData(bufferReport.array());
        PacketSenderThread.getInstance().send(reportPacket);
    }

    public static void sendFileReport(int id, int from) {
        Packet reportPacket = new Packet(ServiceType.MESSAGE_REPORT);
        ByteBuffer bufferReport = ByteBuffer.allocate(10);
        bufferReport.putInt(id);
        bufferReport.putInt(from);
        bufferReport.putShort(ServiceType.MESSAGE_FILE_URL.getValue());
        reportPacket.setData(bufferReport.array());
        PacketSenderThread.getInstance().send(reportPacket);
    }

    /**
     * Delete friend or cancel friend request that has been sent
     * <p>
     * param targetUserId
     * param type         1: cancel request 2: delete friend
     */
    public static void unFriend(int targetUserId, int type) {
        Packet packet = new Packet(ServiceType.UNFRIEND);
        packet.setField("targetUser", targetUserId);
        packet.setField("type", type);
        PacketSenderThread.getInstance().send(packet);
    }

    /**
     * Delete file by path
     * <p>
     * param filepath
     *
     * @return
     */
    public static boolean deleteFile(String filepath) {
        try {
            if (filepath != null) {
                File file = new File(filepath);
                file.delete();
                return true;
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            return false;
        }
        return false;
    }

    /**
     * Delete file by path
     * <p>
     * param filepath
     *
     * @return
     */
    public static boolean deleteFile(Context context, String filepath) {
        try {
            if (filepath != null) {
                File file = new File(filepath);
                file.delete();

                String[] args = {filepath};
                String where = MediaStore.Images.Media.DATA + " = ?";
                context.getContentResolver().delete(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, where, args);
                return true;
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            return false;
        }
        return false;
    }

    /**
     * Delete folder
     * <p>
     * param dir
     */
    public static boolean deleteDirectory(File dir) {
        try {
            if (dir.isDirectory()) {
                String[] children = dir.list();
                for (int i = 0; i < children.length; i++) {
                    File child = new File(dir, children[i]);
                    if (child.isDirectory()) {
                        deleteDirectory(child);
                        child.delete();
                    } else {
                        child.delete();

                    }
                }
                dir.delete();
            }
            return true;
        } catch (Exception ex) {
            return false;
        }
    }

    public static void reportMessage(Context context, String message) {
        Toast toast = Toast.makeText(context, message, Toast.LENGTH_LONG);
        toast.setGravity(Gravity.CENTER, 0, 0);
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            TextView v = (TextView) toast.getView().findViewById(android.R.id.message);
            if (v != null)
                v.setGravity(Gravity.CENTER);
        }
        toast.show();
    }

    public static void reportMessage(Context context, String message, int time) {
        Toast toast = Toast.makeText(context, message, time);
        toast.setGravity(Gravity.CENTER, 0, 0);
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            TextView v = (TextView) toast.getView().findViewById(android.R.id.message);
            if (v != null)
                v.setGravity(Gravity.CENTER);
        }
        toast.show();
    }

    public static String getNotificationTime(long time, Context context) {
        Date currentDate = new Date();
        Date lastDate = new Date(time);
        long diff = currentDate.getTime() - time;
        // long count = (int) (diff / (1000L * 60 * 60 * 24));
        if (!DateTimeUtils.isSameDay(currentDate, lastDate)) {
            if (DateTimeUtils.isYesterday(currentDate, lastDate)) {
                return context.getString(R.string.chatsdk_yesterday);
            } else if (DateTimeUtils.checkDateInWeek(currentDate, lastDate)) {
                return DateTimeUtils.getDay(lastDate, context);
            } else if (DateTimeUtils.isSameYear(currentDate, lastDate)) {
                return DateTimeUtils.formatDate(time, "dd/MM");
            } else {
                return DateTimeUtils.formatDate(time, "dd/MM/yyyy");
            }
        } else {
            int count = (int) (diff / (1000L * 60 * 60));
            if (count > 0) {
                if (count == 1) {
                    return context.getString(R.string.chatsdk_time_an_hour);
                }
                return String.format(context.getString(R.string.chatsdk_time_hour), count);
            } else {
                count = (int) (diff / (1000L * 60));
                if (count > 0) {
                    if (count == 1) {
                        return context.getString(R.string.chatsdk_time_a_minute);
                    }
                    return String.format(context.getString(R.string.chatsdk_time_minute), count);
                } else {
                    count = (int) (diff / 1000L);
                    if (count > 0) {
                        return String.format(context.getString(R.string.chatsdk_time_second), count);
                    } else {
                        return context.getString(R.string.chatsdk_time_just_now);
                    }
                }
            }
        }
    }

    /**
     * Generate intent for chat
     * <p>
     * param context
     * param userId
     *
     * @return
     */
    public static Intent getChatIntent(Context context, int userId) {
        Intent intent = new Intent();
        intent.setClass(context, ChatActivity.class);
        intent.putExtra(Constant.USER_ID, userId);
        return intent;
    }

    public static Intent getChatGroupIntent(Context context, int userId, int publicChat) {
        Intent intent = new Intent();
        intent.setClass(context, ChatGroupActivity.class);
        intent.putExtra(Constant.USER_ID, userId);
        if (publicChat == 1) {
            intent.putExtra(Constant.MODE, ContactAdapter.MODE_CHOOSE_PUBLIC_CHAT);
        }
        return intent;
    }

    public static Intent getCallIntent(Context context, String chatsdkUserId, String fullname, String avatar) {
        Intent intent = new Intent(context, CallFromActivity.class);
        intent.putExtra("chatSdkUserId", chatsdkUserId);
        intent.putExtra("name", fullname);
        intent.putExtra("avatar", avatar);
        intent.putExtra("mediaType", 1);
        return intent;
    }

    /**
     * Get user info
     * <p>
     * param userId
     */
    public static void getUserInfoFromServerForChatting(int userId) {
        if (userId == 0)
            return;
        // get user info from ChatSDK user id
        Packet packet2 = new Packet(ServiceType.LIST_USERINFO_BY_USERID);
        packet2.setField("purpose", Constant.GET_USER_INFO_HAVE_MSG);
        packet2.setField("appId", ChatSdkClient.getAppId());
        JSONArray jsonArray = new JSONArray();
        jsonArray.put(userId);
        packet2.setField("userIdList", jsonArray);
        PacketSenderThread.getInstance().send(packet2);
        Utils.log("getUserInfoFromServerForChatting: jsonArray=" + jsonArray.toString());
    }

    /**
     * Check whether sticker exists or not
     * <p>
     * param catId
     *
     * @return
     */
    public static boolean isStickerExists(int catId) {
        File file = new File(new File(new File(Environment.getExternalStorageDirectory(), ChatSdkClient.getInstance().getAppName()),
                Constant.STICKER), String.valueOf(catId));
        if (file.exists()) {
            return true;
        }
        return false;
    }

    /**
     * Find contact by name
     * <p>
     * param name
     *
     * @return
     */
    public static List<AzContact> findContactByName(List<AzContact> contacts, String name) {
        name = AccentRemover.removeAccent(name);
        List<AzContact> result = new ArrayList<AzContact>();
        if (contacts == null || contacts.size() == 0 || name == null || name.trim().length() == 0)
            return result;
        for (int i = 0; i < contacts.size(); i++) {
            AzContact contact = contacts.get(i);
            String fullname = contact.getName();
            String fullnameAscii = contact.getNameAscii();
            fullname = AccentRemover.removeAccent(fullname);
            fullnameAscii = AccentRemover.removeAccent(fullnameAscii);
            if (contact.getType() != Constant.VIEW_TYPE_HEADER) {
                if (fullname != null && fullname.length() > 0) {
                    if (fullname.toLowerCase().contains(name.toLowerCase())
                            || (fullnameAscii != null && fullnameAscii.toLowerCase().contains(name.toLowerCase()))) {
                        result.add(contact);
                    }
                }
            }
        }
        return result;
    }

    public static List<Group> findGroupByName(List<Group> groups, String name) {
        name = AccentRemover.removeAccent(name);
        List<Group> result = new ArrayList<>();
        if (groups == null || groups.size() == 0 || name == null || name.trim().length() == 0)
            return result;
        for (int i = 0; i < groups.size(); i++) {
            Group group = groups.get(i);
            String fullname = group.getGroupName();
            if (fullname != null && fullname.length() > 0) {
                if (fullname.toLowerCase().contains(name.toLowerCase())) {
                    result.add(group);
                }
            }
        }
        return result;
    }

    /**
     * Find conversation by name
     * <p>
     * param name
     *
     * @return
     */
    public static List<String> findConversationByName(List<Conversation> conversations, String name) {
        name = AccentRemover.removeAccent(name);
        List<String> result = new ArrayList<String>();
        if (conversations == null || conversations.size() == 0 || name == null || name.trim().length() == 0)
            return result;
        for (int i = 0; i < conversations.size(); i++) {
            Conversation conversation = conversations.get(i);
            String conName = conversation.getName();
            String conText = conversation.getText();
            conName = AccentRemover.removeAccent(conName);
            conText = AccentRemover.removeAccent(conText);
            if ((conName != null && conName.toLowerCase().contains(name.toLowerCase()))) {
                result.add(conversation.getName());
            } else {
                result.add("");
            }
        }
        return result;
    }

    /**
     * Find conversation by message
     * <p>
     * param message
     *
     * @return
     */
    public static List<IMMessage> findConversationByMessage(List<Conversation> conversations, String message) {
        message = AccentRemover.removeAccent(message);
        List<IMMessage> result = new ArrayList<IMMessage>();
        if (conversations == null || conversations.size() == 0 || message == null || message.trim().length() == 0)
            return result;
        for (int i = 0; i < conversations.size(); i++) {
            Conversation conversation = conversations.get(i);
            int userId = conversation.getUserId();
            IMMessage immessage = MessageHandler.getInstance(Common.context).getSearchMessages(message, userId);
            if (immessage != null) {
                result.add(immessage);
            } else {
                immessage = new IMMessage();
                immessage.setText("");
                result.add(immessage);
            }
        }
        return result;
    }

    /**
     * Merge 2 List Conversation
     * <p>
     * param
     *
     * @return
     */
    public static List<Conversation> mergeListConversation(List<Conversation> lstChat, List<String> conver1,
                                                           List<IMMessage> conver2) {
        List<Conversation> result = new ArrayList<Conversation>();
        try {
            for (int i = 0; i < lstChat.size(); i++) {
                Conversation conversation = lstChat.get(i);
                Conversation temp = new Conversation(conversation);
                String conName = conver1.get(i);
                IMMessage conMess = conver2.get(i);
                if (conName.equals("")) {
                    if (conMess.getText().equals("")) {
                    } else {
                        temp.setText(conMess.getText());
                        temp.setState(conMess.getState());
                        temp.setDatetime(conMess.getDatetime());
                        temp.setType(conMess.getType());
                        temp.setChatType(Constant.CHAT_TYPE_PRIVATE);
                        temp.setLastMsgId(conMess.getId());
                        temp.setMsgType(conMess.getFromUserId() == Common.userId ? Constant.CON_MSG_SEND
                                : Constant.CON_MSG_RECEIVE);
                        temp.setShortDate(Utils.getConversationTime(conMess.getDatetime(), Common.context));
                        result.add(temp);
                    }
                } else {
                    if (conMess.getText().equals("")) {
                        result.add(temp);
                    } else {
                        temp.setText(conMess.getText());
                        temp.setState(conMess.getState());
                        temp.setDatetime(conMess.getDatetime());
                        temp.setType(conMess.getType());
                        temp.setChatType(Constant.CHAT_TYPE_PRIVATE);
                        temp.setLastMsgId(conMess.getId());
                        temp.setMsgType(conMess.getFromUserId() == Common.userId ? Constant.CON_MSG_SEND
                                : Constant.CON_MSG_RECEIVE);
                        temp.setShortDate(Utils.getConversationTime(conMess.getDatetime(), Common.context));
                        result.add(temp);
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }

    public static void clearData(Context context) {
        // backupdata
        // Common.messageDb.backupData(Common.userId);

        // Clear all data of user
        Common.mapGetMessages.clear();
        Common.messageDb.clearData();
        Common.userDb.clearData();
        Common.callLogDb.clearData();// for azphone

        ListMessage.mapLastModifiedGroupInfo.clear();
        ListMessage.mapPacketMessage.clear();
        ListConversation.mapPacketConversation.clear();
        ConversationManager.getInstance().clearAll();
        UserManager.getInstance().clearAll();
        AsyncTaskProgressManager.getInstance().clearAll();
        FileMessageManager.getInstance().clearAll();
        GroupManager.getInstance().clearAll();
        ProgressManager.getInstance().clearAll();
        ImageLoader.getInstance().clearMemoryCache();
        ImageLoader.getInstance().clearDiskCache();

        SharedPreferences preferences =
                context.getSharedPreferences(Constant.PREF_APP,
                        Context.MODE_PRIVATE);
        Editor editor = preferences.edit();
        editor.clear();
        editor.commit();

        // Clear all notification
        NotificationManager nMgr = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        nMgr.cancelAll();

        WaitForUserInfoPacket.clearQueues();
    }

    public static void downloadFile(final String filepath, final String url) {
        BufferedInputStream in = null;
        FileOutputStream fout = null;
        try {
            in = new BufferedInputStream(new URL(url).openStream());
            fout = new FileOutputStream(filepath);

            final byte data[] = new byte[1024];
            int count;
            while ((count = in.read(data, 0, 1024)) != -1) {
                fout.write(data, 0, count);
            }
        } catch (MalformedURLException ex) {
            ex.printStackTrace();
        } catch (IOException ex) {
            ex.printStackTrace();
        } finally {
            try {
                if (in != null) {
                    in.close();
                }
                if (fout != null) {
                    fout.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * Sends a broadcast to have the media scanner scan a file
     * <p>
     * param path the file to scan
     */
    public static void scanMedia(String path, Context context) {
        File file = new File(path);
        Uri uri = Uri.fromFile(file);
        Intent scanFileIntent = new Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE, uri);
        context.sendBroadcast(scanFileIntent);
    }

    public static void sendContactDone() {
        Packet packet = new Packet(ServiceType.FACEBOOK_CONTACT_DONE);
        PacketSenderThread.getInstance().send(packet);
    }

    public static void sendContactList(JSONArray friends) {
        Packet packet = new Packet(ServiceType.FACEBOOK_CONTACT);
        packet.setJsonData(friends);
        PacketSenderThread.getInstance().send(packet);
    }

    public static String getLastImagePath(Context context) {
        final String[] imageColumns = {MediaStore.Images.Media._ID, MediaStore.Images.Media.DATA};
        final String imageOrderBy = MediaStore.Images.Media._ID + " DESC";
        Cursor imageCursor = context.getContentResolver().query(MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                imageColumns, null, null, imageOrderBy);
        if (imageCursor.moveToFirst()) {
            String fullPath = imageCursor.getString(imageCursor.getColumnIndex(MediaStore.Images.Media.DATA));
            imageCursor.close();
            return fullPath;
        }
        return "";
    }

    /**
     * Check phone number valid
     * <p>
     * param phoneNo
     *
     * @return
     */
    public static boolean isValidPhoneNo(String phoneNo) {
        // return PHONE_NO_PATTERN.matcher(phoneNo).matches();
        if (phoneNo.length() > Constant.Param.MIN_PHONENUMBER && isNumeric(phoneNo)) {
            return true;
        } else {
            return false;
        }
    }

    @SuppressWarnings("unused")
    public static boolean isNumeric(String str) {
        try {
            double d = Double.parseDouble(str);
        } catch (NumberFormatException nfe) {
            return false;
        }
        return true;
    }

    /**
     * Kiem tra kich hoat qua 3 lan trong 12 tieng
     * <p>
     * param context
     *
     * @return
     */
    public static boolean isMaxActivate(Context context) {
        SharedPreferences preferences = context.getSharedPreferences(Constant.PREF_APP, Context.MODE_PRIVATE);
        long activeTime = preferences.getLong(Constant.PREF_ACTIVATE_TIME, 0);
        long currentTime = System.currentTimeMillis();
        long time = currentTime - activeTime;
        if (time < 12 * 60 * 60 * 1000) {
            int totalActive = preferences.getInt(Constant.PREF_TOTAL_ACTIVATE, 0);
            if (totalActive >= 3) {
                return true;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    /**
     * Format phone number string
     * <p>
     * param phone
     *
     * @return
     */
    public static String formatPhone(String countryCode, String phone) {
        String reversePhone = new StringBuilder(phone).reverse().toString();
        int length = reversePhone.length();
        String formatReverse = "";
        if (length == 9 || length == 10) {
            formatReverse = reversePhone.subSequence(0, 3) + "-" + reversePhone.substring(3, 6) + "-"
                    + reversePhone.substring(6);
        } else if (length == 11) {
            formatReverse = reversePhone.subSequence(0, 4) + "-" + reversePhone.substring(4, 7) + "-"
                    + reversePhone.substring(7);
        } else if (length == 8) {
            formatReverse = reversePhone.subSequence(0, 2) + "-" + reversePhone.substring(2, 5) + "-"
                    + reversePhone.substring(5);
        }
        formatReverse = new StringBuilder(formatReverse).reverse().toString();
        return "(+" + countryCode + ") " + formatReverse;
    }

    public static boolean comparePhoneNumber(String appPhone, String devicePhone) {
        if (appPhone.length() < 6 || devicePhone.length() < 6) {
            return false;
        }
        if (!appPhone.substring(appPhone.length() - 5, appPhone.length()).equals(
                devicePhone.substring(devicePhone.length() - 5, devicePhone.length()))) {
            return false;
        }
        String formatPhone = checkPhone(Common.context, devicePhone);
        Log.i("comparePhoneNumber", "comparePhoneNumber: appPhone=" + appPhone + " devicePhone" + devicePhone);
        if (formatPhone.equals(appPhone))
            return true;
        else
            return false;
    }

    public static String checkPhone(Context context, String phoneNo) {
        SharedPreferences preferences = context.getSharedPreferences(Constant.PREF_APP, Context.MODE_PRIVATE);
        String code = preferences.getString("countryCode", "");
        String strPhone = "";
        if (phoneNo != null) {
            if (phoneNo.length() > 7) {
                if (code.startsWith("+")) {
                    code = code.substring(1);
                }
                if (phoneNo.startsWith("00")) {
                    phoneNo = phoneNo.substring(2);// bo so 0 di
                } else if (phoneNo.startsWith("+")) {
                    phoneNo = phoneNo.substring(1);
                } else {
                    if (phoneNo.startsWith("0")) {
                        phoneNo = phoneNo.substring(1);
                    }
                    phoneNo = code + phoneNo;
                }

                for (int i = 0; i < phoneNo.length(); i++) {
                    char c = phoneNo.charAt(i);
                    if (c >= '0' && c <= '9') {
                        strPhone += c;
                    }
                }
            }
        }
        return strPhone;
    }

    public static void scanPhonebook(final Context context) {
        Thread thread = new Thread(new Runnable() {

            @Override
            public void run() {
                Log.i("scanPhonebook", "scanPhonebook time start = " + System.currentTimeMillis());
                SharedPreferences preferences = context.getSharedPreferences(Constant.PREF_APP, Context.MODE_PRIVATE);
                long scanTime = preferences.getLong(Constant.PREF_SCAN_CONTACT_TIME, 0);
                long time = System.currentTimeMillis() - scanTime;
                ConnectivityManager connManager = (ConnectivityManager) context
                        .getSystemService(Context.CONNECTIVITY_SERVICE);
                NetworkInfo mWifi = connManager.getNetworkInfo(ConnectivityManager.TYPE_WIFI);
                boolean isScan = false;
                if (mWifi.isConnected()) {
                    if (time >= 2 * 24 * 60 * 60 * 1000) {
                        isScan = true;
                    }
                } else {
                    if (time >= 7 * 24 * 60 * 60 * 1000) {
                        isScan = true;
                    }
                }
                if (isScan) {
                    ContentResolver cr = context.getContentResolver();
                    Cursor cur = cr.query(ContactsContract.CommonDataKinds.Phone.CONTENT_URI, null, null, null,
                            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " ASC");
                    if (cur != null) {
                        int nameIndex = cur.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME);
                        int phoneIndex = cur.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER);
                        int count = 0;
                        JSONArray jsonArray = null;
                        boolean isEnd = false;
                        while (cur.moveToNext()) {
                            isEnd = false;
                            count++;
                            if (count % 50 == 1) {
                                jsonArray = new JSONArray();
                            }
                            String phoneNo = cur.getString(phoneIndex);
                            String name = cur.getString(nameIndex);
                            String strPhone = checkPhone(context, phoneNo);

                            JSONObject jsonObject = new JSONObject();
                            try {
                                jsonObject.put("p", strPhone);
                                jsonObject.put("l", name);
                            } catch (JSONException e) {
                                e.printStackTrace();
                            }

                            jsonArray.put(jsonObject);
                            if (count % 50 == 0 && jsonArray != null) {
                                isEnd = true;
                                Packet packet = new Packet(ServiceType.USER_ADD_BOOK);
                                packet.setJsonData(jsonArray);
                                PacketSenderThread.getInstance().send(packet);
                            }
                        }
                        cur.close();

                        if (!isEnd && jsonArray != null) {
                            Packet packet = new Packet(ServiceType.USER_ADD_BOOK);
                            packet.setJsonData(jsonArray);
                            PacketSenderThread.getInstance().send(packet);
                        }

                        PacketSenderThread.getInstance().send(new Packet(ServiceType.USER_ADD_BOOK_DONE));
                    }
                    Editor editor = preferences.edit();
                    editor.putLong(Constant.PREF_SCAN_CONTACT_TIME, System.currentTimeMillis());
                    editor.commit();
                }
                Log.i("scanPhonebook", "scanPhonebook time stop = " + System.currentTimeMillis());
            }
        });
        thread.start();
    }

    public static String getCountryCode(String countryCode, Context context) {
        if (countryCode == null || countryCode.length() == 0) {
            return "";
        }
        String json = null;
        try {
            InputStream is = context.getAssets().open("countries.json");
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();
            json = new String(buffer, "UTF-8");
        } catch (IOException ex) {
            ex.printStackTrace();
        }
        if (json != null) {
            try {
                JSONArray jsonArray = new JSONArray(json);
                if (jsonArray != null && jsonArray.length() > 0) {
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject jsonObject = jsonArray.getJSONObject(i);
                        String dialCode = jsonObject.getString("dial_code");
                        String code = jsonObject.getString("code");
                        if (code.equalsIgnoreCase(countryCode)) {
                            return dialCode;
                        }
                    }
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        return "";
    }

    public static String doRegister(String countryCode, String tel, int forgotPass, String lang) {
        String url = Constant.URL_REGISTER_VIA_PHONE;
        Map<String, String> params = new HashMap<String, String>();
        params.put("phone", tel);
        params.put("countryCode", countryCode);
        Random r = new Random();
        String strChar = "abcdefghijklmopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
        char c1 = strChar.charAt(r.nextInt(51));
        char c2 = strChar.charAt(r.nextInt(51));
        char c3 = strChar.charAt(r.nextInt(51));
        String strRan = countryCode + tel + "_" + System.currentTimeMillis() + "_" + c1 + c2 + c3;
        params.put("ran", strRan);
        String token = Utils
                .md5(("dd356sf...dmmfdbnvfdf$$$r$$$111##^&dvdd8934dadad_gdsgldsgpp[[lsgjdpoutecvbn,gjdl;++ggj^&^*^&*^&&*^&*^(((("
                        + tel + "_+_" + countryCode + '_' + strRan));
        params.put("token", token);
        if (forgotPass == 1) {
            params.put("forgotPass", "1");
        }
        params.put("lang", lang);
        return HttpUtil.httpMultipartPost(url, null, params);
    }

    public static void forceShowKeyboard(Context context) {
        ((InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE)).toggleSoftInput(
                InputMethodManager.SHOW_FORCED, InputMethodManager.HIDE_IMPLICIT_ONLY);
    }

    public static void blockUser(CusActionbarActivity mActivity, int targetUser, int type) {
        mActivity.showProgressDialog(R.string.chatsdk_loading);
        Packet packet = new Packet(ServiceType.BLOCK_USER);
        packet.setField("targetUser", targetUser);
        packet.setField("type", type);
        PacketSenderThread.getInstance().send(packet);
    }

    public static void unBlockUser(CusActionbarActivity mActivity, int targetUser) {
        mActivity.showProgressDialog(R.string.chatsdk_loading);
        Packet packet = new Packet(ServiceType.UNBLOCK_USER);
        packet.setField("targetUser", targetUser);
        PacketSenderThread.getInstance().send(packet);
    }

    public static void sendTyping(int targetUser) {
        // check co mang moi send
        if (Utils.checkNetwork(Common.context)) {
            Log.i("sendTyping", "sendTyping: send new typing to " + targetUser);
            Packet packet = new Packet(ServiceType.TYPING);
            packet.setField("to", targetUser);
            PacketSenderThread.getInstance().send(packet);
        }
    }

    // public static Bitmap createBitmapByName(String name, int pos) {
    // ColorGenerator generator = ColorGenerator.DEFAULT;
    // String character = name.substring(0, 1);
    // if (character.equals(" "))
    // character = name.substring(1, 2);
    // TextDrawable textDrawable =
    // TextDrawable.builder().beginConfig().fontSize(36).bold().endConfig()
    // .buildRound(character, generator.getColorByIndex(pos));
    // return drawableToBitmap(textDrawable);
    // }
    public static Bitmap createBitmapByCharacter(String character, int textColor, int backgroundColor) {
        TextDrawable textDrawable = TextDrawable.builder().beginConfig().fontSize(80)
                .textColor(textColor).endConfig()
                .buildRound(character, backgroundColor);
        return drawableToBitmap(textDrawable, true);
    }

    public static Bitmap createBitmapByCharacter(String character, int index) {
        ColorGenerator generator = ColorGenerator.DEFAULT;
        TextDrawable textDrawable = TextDrawable.builder().beginConfig().fontSize(40)
                .textColor(Common.context.getResources().getColor(R.color.chatsdk_white)).endConfig()
                .buildRound(character, generator.getColorByIndex(index));
        return drawableToBitmap(textDrawable);
    }

    public static Bitmap createBitmapByCharacter(String character, int index, boolean isHighresolution) {
        ColorGenerator generator = ColorGenerator.DEFAULT;
        TextDrawable textDrawable = TextDrawable.builder().beginConfig().fontSize(80)
                .textColor(Common.context.getResources().getColor(R.color.chatsdk_white)).endConfig()
                .buildRound(character, generator.getColorByIndex(index));
        return drawableToBitmap(textDrawable, isHighresolution);
    }

    public static Bitmap drawableToBitmap(Drawable drawable) {

        if (drawable instanceof BitmapDrawable) {
            return ((BitmapDrawable) drawable).getBitmap();
        }

        Bitmap bitmap = Bitmap.createBitmap(80, 80, Config.ARGB_4444);
        Canvas canvas = new Canvas(bitmap);
        drawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
        drawable.draw(canvas);
        return bitmap;
    }

    public static Bitmap drawableToBitmap(Drawable drawable, boolean isHighresolution) {

        if (drawable instanceof BitmapDrawable) {
            return ((BitmapDrawable) drawable).getBitmap();
        }

        Bitmap bitmap = Bitmap.createBitmap(160, 160, Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        drawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
        drawable.draw(canvas);

        return bitmap;
    }

    // public static void displayAvatar(ImageView imAvatar, String avatar) {
    // DisplayImageOptions options = new
    // DisplayImageOptions.Builder().cacheInMemory(true).cacheOnDisk(true)
    // .showImageOnLoading(R.drawable.chatsdk_avatar_default)
    // .showImageForEmptyUri(R.drawable.chatsdk_avatar_default)
    // .showImageOnFail(R.drawable.chatsdk_avatar_default).resetViewBeforeLoading(false).build();
    // Common.imageLoader.displayImage(avatar, imAvatar, options);
    // }
    public static void displayPhotoChat(Context context, String photo, ImageView avatar) {
        DisplayImageOptions options = new DisplayImageOptions.Builder().cacheInMemory(true).cacheOnDisk(true)
                .resetViewBeforeLoading(true).showImageOnLoading(R.drawable.chatsdk_photo_loading).showImageForEmptyUri(R.drawable.chatsdk_photo_loading)
                .showImageOnFail(R.drawable.chatsdk_photo_loading).resetViewBeforeLoading(true).build();
        ImageLoader.getInstance().displayImage(photo, avatar, options);
    }

    public static void displayAvatar(Context context, AzContact contact, ImageView avatar) {
        if (contact == null)
            return;
        String character = getCharacterOfContact(contact);
        Bitmap bitmap = Utils.createBitmapByCharacter(character, contact.getUserId());
        if (contact.getAvatar() == null || contact.getAvatar().equals("")) {
            avatar.setImageBitmap(bitmap);
        } else {
            BitmapDrawable bitmapDrawable = new BitmapDrawable(context.getResources(), bitmap);
            DisplayImageOptions options = new DisplayImageOptions.Builder().cacheInMemory(true).cacheOnDisk(true)
                    .resetViewBeforeLoading(true).showImageOnLoading(bitmapDrawable).showImageForEmptyUri(bitmapDrawable)
                    .showImageOnFail(bitmapDrawable).resetViewBeforeLoading(true).build();
            ImageLoader.getInstance().displayImage(contact.getAvatar(), avatar, options);
        }
    }

    public static void displayAvatar(Context context, AzContact contact, ImageView avatar, boolean isHighResolution) {
        if (contact == null)
            return;
        String character = getCharacterOfContact(contact);
        Bitmap bitmap = Utils.createBitmapByCharacter(character, contact.getUserId(), isHighResolution);
        if (contact.getAvatar() == null || contact.getAvatar().equals("")) {
            avatar.setImageBitmap(bitmap);
        } else {
            BitmapDrawable bitmapDrawable = new BitmapDrawable(context.getResources(), bitmap);
            DisplayImageOptions options = new DisplayImageOptions.Builder().cacheInMemory(true).cacheOnDisk(true)
                    .resetViewBeforeLoading(true).showImageOnLoading(bitmapDrawable).showImageForEmptyUri(bitmapDrawable)
                    .showImageOnFail(bitmapDrawable).resetViewBeforeLoading(true).build();
            ImageLoader.getInstance().displayImage(contact.getAvatar(), avatar, options);
        }
    }

    public static void displayAvatarGroup(Context context, Group group, ImageView avatar) {
        if (group == null)
            return;
        String character = "";
        if (group.getGroupName() != null && group.getGroupName().length() >= 2) {
            character = group.getGroupName().substring(0, 2).toUpperCase();
        }
        Bitmap bitmap = Utils.createBitmapByCharacter(character, group.getGroupId());
        if (group.getAvatarSmall() != null && group.getAvatarSmall().equals("")) {
            avatar.setImageBitmap(bitmap);
        } else {
            BitmapDrawable bitmapDrawable = new BitmapDrawable(context.getResources(), bitmap);
            DisplayImageOptions options = new DisplayImageOptions.Builder().cacheInMemory(true).cacheOnDisk(true)
                    .resetViewBeforeLoading(true).showImageOnLoading(bitmapDrawable).showImageForEmptyUri(bitmapDrawable)
                    .showImageOnFail(bitmapDrawable).resetViewBeforeLoading(true).build();
            ImageLoader.getInstance().displayImage(group.getAvatarSmall(), avatar, options);
        }
    }

    public static void displayAvatarGroup(Context context, Group group, ImageView avatar, boolean isHighResolution) {
        if (group == null)
            return;
        String character = "";
        if (group.getGroupName() != null && group.getGroupName().length() >= 0) {
            String[] nameArray = group.getGroupName().split("\\s+");
            if (nameArray.length > 1) {
                character = nameArray[0].substring(0, 1) + nameArray[nameArray.length - 1].substring(0, 1).toUpperCase();
            } else {
                if (group.getGroupName().length() >= 2)
                    character = group.getGroupName().substring(0, 2).toUpperCase();
                else if (group.getGroupName().length() >= 1)
                    character = group.getGroupName().substring(0, 1).toUpperCase();
            }
        }
        Bitmap bitmap = Utils.createBitmapByCharacter(character, group.getGroupId(), isHighResolution);
        if (group.getAvatarSmall() != null && group.getAvatarSmall().equals("")) {
            avatar.setImageBitmap(bitmap);
        } else {
            BitmapDrawable bitmapDrawable = new BitmapDrawable(context.getResources(), bitmap);
            DisplayImageOptions options = new DisplayImageOptions.Builder().cacheInMemory(true).cacheOnDisk(true)
                    .resetViewBeforeLoading(true).showImageOnLoading(bitmapDrawable).showImageForEmptyUri(bitmapDrawable)
                    .showImageOnFail(bitmapDrawable).resetViewBeforeLoading(true).build();
            ImageLoader.getInstance().displayImage(group.getAvatarSmall(), avatar, options);
        }
    }

    public static void displayAvatarChannel(Context context, Group group, ImageView avatar) {
        String character = "#";
        Bitmap bitmap = Utils.createBitmapByCharacter(character, 0xff8b8a8a, 0xffffffff);
        if (group.getAvatarSmall() != null && group.getAvatarSmall().equals("")) {
            avatar.setImageBitmap(bitmap);
        } else {
            BitmapDrawable bitmapDrawable = new BitmapDrawable(context.getResources(), bitmap);
            DisplayImageOptions options = new DisplayImageOptions.Builder().cacheInMemory(true).cacheOnDisk(true)
                    .resetViewBeforeLoading(true).showImageOnLoading(bitmapDrawable).showImageForEmptyUri(bitmapDrawable)
                    .showImageOnFail(bitmapDrawable).resetViewBeforeLoading(true).build();
            ImageLoader.getInstance().displayImage(group.getAvatarSmall(), avatar, options);
        }
    }

    public static void displayAvatarRoom(Context context, AzRoom room, ImageView avatar, boolean isHighResolution) {
        if (room == null)
            return;
        String character = "";
        if (room.getRoomName() != null && room.getRoomName().length() >= 0) {
            String[] nameArray = room.getRoomName().split("\\s+");
            if (nameArray.length > 1) {
                character = nameArray[0].substring(0, 1) + nameArray[nameArray.length - 1].substring(0, 1).toUpperCase();
            } else {
                if (room.getRoomName().length() >= 2)
                    character = room.getRoomName().substring(0, 2).toUpperCase();
                else if (room.getRoomName().length() >= 1)
                    character = room.getRoomName().substring(0, 1).toUpperCase();
            }
        }
        Bitmap bitmap = Utils.createBitmapByCharacter(character, room.getRoomId(), isHighResolution);
        if (room.getAvatar() != null && room.getAvatar().equals("")) {
            avatar.setImageBitmap(bitmap);
        } else {
            BitmapDrawable bitmapDrawable = new BitmapDrawable(context.getResources(), bitmap);
            DisplayImageOptions options = new DisplayImageOptions.Builder().cacheInMemory(true).cacheOnDisk(true)
                    .resetViewBeforeLoading(true).showImageOnLoading(bitmapDrawable).showImageForEmptyUri(bitmapDrawable)
                    .showImageOnFail(bitmapDrawable).resetViewBeforeLoading(true).build();
            ImageLoader.getInstance().displayImage(room.getAvatar(), avatar, options);
        }
    }

    public static void displayPhoto(Context context, GunGPhoto image, ImageView imvPhoto) {
        try {
            String fileName = image.getName();
            File file = new File(Utils.getAppSubDirectory(context, Constant.GALLERY_CACHE), fileName + ".jpg");
            String cacheFilePath = file.getPath();

            Bitmap bm = GunGBitmapMemCacheManager.getInstance(context).getBitmapFromMemCache(cacheFilePath);

            if (bm == null) { // neu anh tuong ung filePath da duoc cache
                GunGBitmapWorkerTask task = new GunGBitmapWorkerTask(context, imvPhoto);
                task.setInputType(image.getInputType());
                task.setGenCacheFile(true);
                task.execute(image.getPath());
            } else {
                imvPhoto.setImageBitmap(bm);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void displaySmallImageExplorer(Context context, String path, ImageView avatar) {
        DisplayImageOptions options = new DisplayImageOptions.Builder().cacheInMemory(true).cacheOnDisk(true)
                .showImageOnLoading(R.drawable.chatsdk_ic_file_jpg).showImageForEmptyUri(R.drawable.chatsdk_ic_file_jpg)
                .showImageOnFail(R.drawable.chatsdk_ic_file_jpg).resetViewBeforeLoading(true).build();
        ImageLoader.getInstance().displayImage(path, avatar, options);
    }

    public static void displayPhoto(Context context, String path, ImageView avatar) {
        DisplayImageOptions options = new DisplayImageOptions.Builder().cacheInMemory(true).cacheOnDisk(true)
                .showImageOnLoading(R.color.chatsdk_white).showImageForEmptyUri(R.color.chatsdk_white)
                .showImageOnFail(R.color.chatsdk_white).resetViewBeforeLoading(true).build();
        ImageLoader.getInstance().displayImage(path, avatar, options);
    }

    public static void displayAvatarName(Context context, String name, ImageView avatar) {
        if (name == null)
            return;
        String character = "";
        if (name.length() >= 2) {
            character = name.substring(0, 2).toUpperCase();
        }
        Random random = new Random();
        int index = random.nextInt(10);
        Bitmap bitmap = Utils.createBitmapByCharacter(character, index);
        avatar.setImageBitmap(bitmap);
    }

    // public static int getColorFromString(String str) {
    // if (str.length() >= 2) {
    // str = str.substring(0, 2).toUpperCase();
    // ColorGenerator colorGenerator = ColorGenerator.DEFAULT;
    // return colorGenerator.getColorByIndex((int) str.charAt(str.length() -
    // 1));
    // } else {
    // return 0;
    // }
    // }

    public static String getCharacterOfContact(AzContact contact) {
        String name = null;
        String character = "";
        if (contact.getNameAscii() != null) {
            name = contact.getNameAscii().trim();
        } else if (contact.getName() != null) {
            name = contact.getName().trim();
        }
        if (name != null) {
            String[] nameArray = name.split("\\s+");
            if (nameArray.length > 1) {
                character = nameArray[0].substring(0, 1) + nameArray[nameArray.length - 1].substring(0, 1);
            } else {
                if (name.length() >= 2)
                    character = name.substring(0, 2);
                else if (name.length() >= 1)
                    character = name.substring(0, 1);
            }
        }
        return character.toUpperCase();
    }

    public static int pxToDp(Context context, int px) {
        DisplayMetrics displayMetrics = context.getResources().getDisplayMetrics();
        int dp = Math.round(px / (displayMetrics.xdpi / DisplayMetrics.DENSITY_DEFAULT));
        return dp;
    }

    public static int dpToPx(Context context, int dp) {
        DisplayMetrics displayMetrics = context.getResources().getDisplayMetrics();
        int px = Math.round(dp * (displayMetrics.xdpi / DisplayMetrics.DENSITY_DEFAULT));
        return px;
    }

    public static void expand(final View v) {
        if (v.getVisibility() == View.VISIBLE)
            return;
        v.measure(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        final int targetHeight = v.getMeasuredHeight();

        v.getLayoutParams().height = 0;
        v.setVisibility(View.VISIBLE);
        Animation a = new Animation() {
            @Override
            protected void applyTransformation(float interpolatedTime, Transformation t) {
                v.getLayoutParams().height = interpolatedTime == 1 ? LayoutParams.WRAP_CONTENT
                        : (int) (targetHeight * interpolatedTime);
                v.requestLayout();
            }

            @Override
            public boolean willChangeBounds() {
                return true;
            }
        };

        // 1dp/5ms
        a.setDuration((int) (targetHeight / v.getContext().getResources().getDisplayMetrics().density) * 5);
        v.startAnimation(a);
    }

    public static void collapse(final View v) {
        if (v.getVisibility() == View.GONE)
            return;
        final int initialHeight = v.getMeasuredHeight();

        Animation a = new Animation() {
            @Override
            protected void applyTransformation(float interpolatedTime, Transformation t) {
                if (interpolatedTime == 1) {
                    v.setVisibility(View.GONE);
                } else {
                    v.getLayoutParams().height = initialHeight - (int) (initialHeight * interpolatedTime);
                    v.requestLayout();
                }
            }

            @Override
            public boolean willChangeBounds() {
                return true;
            }
        };

        // 1dp/5ms
        a.setDuration((int) (initialHeight / v.getContext().getResources().getDisplayMetrics().density) * 5);
        v.startAnimation(a);
    }

    public static void displayImageMesage(Context context, String imagePath) {
        if (imagePath == null)
            return;
        Intent intentViewInfo = new Intent(context, ViewPhotoActivity.class);
        intentViewInfo.putExtra(Constant.PHOTO_PATH, imagePath);
        intentViewInfo.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intentViewInfo);
    }

    /**
     * Check turn on location access
     *
     * @return
     */
    public static boolean isLocationAccessAvailable() {
        LocationManager lm = null;
        boolean gps_enabled = false;
        boolean network_enabled = false;
        if (lm == null)
            lm = (LocationManager) Common.context.getSystemService(Context.LOCATION_SERVICE);
        try {
            gps_enabled = lm.isProviderEnabled(LocationManager.GPS_PROVIDER);
        } catch (Exception ex) {
        }
        try {
            network_enabled = lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER);
        } catch (Exception ex) {
        }
        return gps_enabled || network_enabled;
    }

    public static int booleanToInt(boolean value) {
        if (value)
            return 1;
        else
            return 0;
    }

    public static boolean intToBoolean(int value) {
        if (value == 1)
            return true;
        else
            return false;
    }

    public static String getPathFile(Context context, Uri uri) throws URISyntaxException {
        final boolean isKitKat = Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT;

        // DocumentProvider
        if (isKitKat && DocumentsContract.isDocumentUri(context, uri)) {
            // ExternalStorageProvider
            if (isExternalStorageDocument(uri)) {
                final String docId = DocumentsContract.getDocumentId(uri);
                final String[] split = docId.split(":");
                final String type = split[0];

                if ("primary".equalsIgnoreCase(type)) {
                    return Environment.getExternalStorageDirectory() + "/" + split[1];
                }

            }
            // DownloadsProvider
            else if (isDownloadsDocument(uri)) {

                final String id = DocumentsContract.getDocumentId(uri);
                final Uri contentUri = ContentUris.withAppendedId(Uri.parse("content://downloads/public_downloads"),
                        Long.valueOf(id));

                return getDataColumn(context, contentUri, null, null);
            }
            // MediaProvider
            else if (isMediaDocument(uri)) {
                final String docId = DocumentsContract.getDocumentId(uri);
                final String[] split = docId.split(":");
                final String type = split[0];

                Uri contentUri = null;
                if ("image".equals(type)) {
                    contentUri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
                } else if ("video".equals(type)) {
                    contentUri = MediaStore.Video.Media.EXTERNAL_CONTENT_URI;
                } else if ("audio".equals(type)) {
                    contentUri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
                }

                final String selection = "_id=?";
                final String[] selectionArgs = new String[]{split[1]};

                return getDataColumn(context, contentUri, selection, selectionArgs);
            }
        }
        // MediaStore (and general)
        else if ("content".equalsIgnoreCase(uri.getScheme())) {
            return getDataColumn(context, uri, null, null);
        }
        // File
        else if ("file".equalsIgnoreCase(uri.getScheme())) {
            return uri.getPath();
        }

        return null;
    }

    public static String getDataColumn(Context context, Uri uri, String selection, String[] selectionArgs) {

        Cursor cursor = null;
        final String column = "_data";
        final String[] projection = {column};

        try {
            cursor = context.getContentResolver().query(uri, projection, selection, selectionArgs, null);
            if (cursor != null && cursor.moveToFirst()) {
                final int column_index = cursor.getColumnIndexOrThrow(column);
                return cursor.getString(column_index);
            }
        } finally {
            if (cursor != null)
                cursor.close();
        }
        return null;
    }

    /**
     * param uri The Uri to check.
     *
     * @return Whether the Uri authority is ExternalStorageProvider.
     */
    public static boolean isExternalStorageDocument(Uri uri) {
        return "com.android.externalstorage.documents".equals(uri.getAuthority());
    }

    /**
     * param uri The Uri to check.
     *
     * @return Whether the Uri authority is DownloadsProvider.
     */
    public static boolean isDownloadsDocument(Uri uri) {
        return "com.android.providers.downloads.documents".equals(uri.getAuthority());
    }

    /**
     * param uri The Uri to check.
     *
     * @return Whether the Uri authority is MediaProvider.
     */
    public static boolean isMediaDocument(Uri uri) {
        return "com.android.providers.media.documents".equals(uri.getAuthority());
    }

    public static void openFile(String path) {
        try {
            File file = new File(path);
            MimeTypeMap myMime = MimeTypeMap.getSingleton();
            Intent intent = new Intent();
            intent.setAction(Intent.ACTION_VIEW);
            String mimeType = myMime.getMimeTypeFromExtension(fileExt(file.toString()).substring(1));
            intent.setDataAndType(Uri.fromFile(file), mimeType);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            Common.context.startActivity(intent);
        } catch (android.content.ActivityNotFoundException e) {
            reportMessage(Common.context, Common.context.getString(R.string.chatsdk_no_handle_for_file));
            // File file = new File(path);
            // Intent intent = new Intent();
            // intent.setAction(Intent.ACTION_VIEW);
            // intent.setDataAndType(Uri.fromFile(file), "*/*");
        } catch (Exception e) {
            reportMessage(Common.context, Common.context.getString(R.string.chatsdk_no_handle_for_file));
        }
    }

    public static String getMimeType(String path) {
        String type = null;
        try {
            String extension = MimeTypeMap.getFileExtensionFromUrl(path);
            if (extension != null) {
                MimeTypeMap mime = MimeTypeMap.getSingleton();
                type = mime.getMimeTypeFromExtension(extension);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return type;
    }

    private static String fileExt(String url) {
        if (url.indexOf("?") > -1) {
            url = url.substring(0, url.indexOf("?"));
        }
        if (url.lastIndexOf(".") == -1) {
            return null;
        } else {
            String ext = url.substring(url.lastIndexOf("."));
            if (ext.indexOf("%") > -1) {
                ext = ext.substring(0, ext.indexOf("%"));
            }
            if (ext.indexOf("/") > -1) {
                ext = ext.substring(0, ext.indexOf("/"));
            }
            return ext.toLowerCase();

        }
    }

    /**
     * Force turn screen on
     * <p>
     * param context
     */
    @SuppressLint("Wakelock")
    @SuppressWarnings("deprecation")
    public static void turnOnScreen(Context context) {
        try {
            KeyguardManager km = (KeyguardManager) context.getSystemService(Context.KEYGUARD_SERVICE);
            final KeyguardManager.KeyguardLock kl = km.newKeyguardLock("MyKeyguardLock");
            kl.disableKeyguard();
            PowerManager pm = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
            WakeLock mWakeLock = pm.newWakeLock(PowerManager.FULL_WAKE_LOCK | PowerManager.ACQUIRE_CAUSES_WAKEUP
                    | PowerManager.ON_AFTER_RELEASE, "MyWakeLock");
            if (!mWakeLock.isHeld()) {
                mWakeLock.acquire();
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public static List<AzContact> getListContactFromApp() {
        List<AzContact> contacts = new ArrayList<AzContact>();
        ChatSdkClient chatSdkClient = ChatSdkClient.getInstance();
        if (chatSdkClient != null) {
            ChatSdkUserListener userListener = chatSdkClient.getUserListener();
            if (userListener != null) {
                JSONArray jsonRawContacts = ChatSdkClient.getInstance().getUserListener().getListFriend();
                try {
                    for (int i = 0; i < jsonRawContacts.length(); i++) {
                        JSONObject jsonObject = jsonRawContacts.getJSONObject(i);
                        String name = jsonObject.getString("name");
                        String chatSdkUserId = jsonObject.getString("chatSdkUserId");
                        String avatar = jsonObject.optString("avatar");
                        long lastVisitDate = jsonObject.optLong("lastVisitDate");
                        AzContact azContact = new AzContact();
                        azContact.setChatSdkUserId(chatSdkUserId);
                        azContact.setName(name);
                        azContact.setAvatar(avatar);
                        azContact.setLastVisitDate(lastVisitDate);
                        contacts.add(azContact);
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        }
        return contacts;
    }


    /**
     * Find conversation by name
     * <p>
     * param name
     *
     * @return
     */
    public static List<Conversation> findConversationsByName(
            List<Conversation> conversations, String name) {
        List<Conversation> result = new ArrayList<Conversation>();
        if (conversations == null || conversations.size() == 0 || name == null
                || name.trim().length() == 0) {
            return result;
        }
        for (int i = 0; i < conversations.size(); i++) {
            Conversation conversation = conversations.get(i);
            String convName = conversation.getName();
            String text = conversation.getText();
            convName = AccentRemover.removeAccent(convName);
            text = AccentRemover.removeAccent(text);
            name = AccentRemover.removeAccent(name);

            if ((convName != null && convName.toLowerCase().contains(
                    name.toLowerCase()))
                    || (text != null && text.toLowerCase().contains(
                    name.toLowerCase()))) {
                result.add(conversation);
            }

        }
        return result;
    }

    public static List<AzRecent> findRecentsByName(
            List<AzRecent> recents, String name) {
        List<AzRecent> result = new ArrayList<>();
        if (recents == null || recents.size() == 0 || name == null
                || name.trim().length() == 0) {
            return result;
        }
        for (int i = 0; i < recents.size(); i++) {
            AzRecent conversation = recents.get(i);
            String convName = conversation.getName();
            convName = AccentRemover.removeAccent(convName);
            name = AccentRemover.removeAccent(name);

            if (convName != null && convName.toLowerCase().contains(
                    name.toLowerCase())) {
                result.add(conversation);
            }

        }
        return result;
    }

    public static List<IMFile> findFileByName(
            List<IMFile> messages, String name) {
        List<IMFile> result = new ArrayList<>();
        if (messages == null || messages.size() == 0 || name == null
                || name.trim().length() == 0) {
            return result;
        }
        for (int i = 0; i < messages.size(); i++) {
            IMFile message = messages.get(i);
            String convName = message.getText();
            convName = AccentRemover.removeAccent(convName);
            name = AccentRemover.removeAccent(name);

            if (convName != null && convName.toLowerCase().contains(
                    name.toLowerCase())) {
                result.add(message);
            }

        }
        return result;
    }

    public static void logout() {
        if (ConnectionManager.slaveClient != null) {
            SlaveIoHandler slaveIoHandler = (SlaveIoHandler) ConnectionManager.slaveClient.getHandler();
            if (slaveIoHandler != null) {
                slaveIoHandler.setNeedReconnect(false);
            }
            ConnectionManager.slaveClient.disconnect();
            ChatSdkClient.getInstance().getConnectListener().onConnectionDisconnected(ChatSdkClient.getInstance());
        }

        ChatSdkClient.getInstance().setConnected(false);
        ChatSdkClient.getInstance().setAuthenticated(false);
        ConnectionManager.slaveChatSdkServerPort = 0;
        ConnectionManager.slaveChatSdkServerIp = null;
        PacketSenderThread.getInstance().clearAll();

        clearData(Common.context);
    }

    public static ChatSdkConversation gen(Conversation conversation) {
        ChatSdkConversation chatSdkConversation = new ChatSdkConversation();
        chatSdkConversation.setLastMessageState(conversation.getState());
        chatSdkConversation.setId(conversation.getId());
        chatSdkConversation.setGroupId(conversation.getUserId());
        chatSdkConversation.setName(conversation.getName());
        chatSdkConversation.setText(conversation.getText());
        chatSdkConversation.setModified(conversation.getModified());
        chatSdkConversation.setTotalUnreadMessage(conversation.getTotalUnread());
        chatSdkConversation.setLastMessageState(conversation.getState());
        chatSdkConversation.setLastMessageType(conversation.getType());
        return chatSdkConversation;
    }

    public static ChatSdkMessage gen(IMMessage imMessage) {
        ChatSdkMessage chatSdkMessage = new ChatSdkMessage();
        chatSdkMessage.setText(imMessage.getText());
        chatSdkMessage.setState(imMessage.getState());
        chatSdkMessage.setId(imMessage.getMsgId());
        chatSdkMessage.setRead(imMessage.getIsRead());
        chatSdkMessage.setCreated(imMessage.getCreated());
        chatSdkMessage.setConversationId(imMessage.getConversationId());
        chatSdkMessage.setType(imMessage.getType());
        chatSdkMessage.setStickerCatId(imMessage.getStickerCategory());
        chatSdkMessage.setStickerName(imMessage.getStickerName());
        chatSdkMessage.setFileUrl(imMessage.getFileUrl());
        chatSdkMessage.setFilePath(imMessage.getPath());
        chatSdkMessage.setFileSize(imMessage.getFileSize());
        chatSdkMessage.setAudioDuration(imMessage.getDuration());
        chatSdkMessage.setLocationLat(imMessage.getLatitude());
        chatSdkMessage.setLocationLng(imMessage.getLongitude());
        return chatSdkMessage;
    }

    public static ChatSdkContact gen(AzContact azContact) {
        ChatSdkContact chatSdkContact = new ChatSdkContact();
        chatSdkContact.setChatSdkUserId(azContact.getChatSdkUserId());
        chatSdkContact.setUserId(azContact.getUserId());
        chatSdkContact.setName(azContact.getName());
        chatSdkContact.setAvatar(azContact.getAvatar());
        return chatSdkContact;
    }

    public static void sendObjectMessage(ObjectMessage objectMessage, int chatType) {
        int type = objectMessage.message.getType();
        if (type == Constant.TYPE_MESSAGE_SENT || type == Constant.TYPE_MESSAGE_SENT_L || type == Constant.TYPE_MESSAGE_INCOME || type == Constant.TYPE_MESSAGE_INCOME_L) {
            if (chatType == Constant.CHAT_TYPE_PRIVATE)
                ChatSdkClient.getInstance().sendTextToUser(objectMessage.chatSdkUserId, objectMessage.message.getText(), objectMessage.message.getCreated());
            else
                ChatSdkClient.getInstance().sendTextToGroup(objectMessage.groupId, objectMessage.message.getText(), objectMessage.message.getCreated());
        } else if (type == Constant.TYPE_STICKER_SENT || type == Constant.TYPE_STICKER_INCOME) {
            if (chatType == Constant.CHAT_TYPE_PRIVATE)
                ChatSdkClient.getInstance().sendStickerToUser(objectMessage.chatSdkUserId, objectMessage.message.getStickerCatId(), objectMessage.message.getStickerName());
            else
                ChatSdkClient.getInstance().sendStickerToGroup(objectMessage.groupId, objectMessage.message.getStickerCatId(), objectMessage.message.getStickerName());
        } else if (type == Constant.TYPE_PICTURE_INCOME || type == Constant.TYPE_PICTURE_SENT || type == Constant.TYPE_PICTURE_URL || type == Constant.TYPE_FILE_SENT || type == Constant.TYPE_FILE_INCOME) {
            if (chatType == Constant.CHAT_TYPE_PRIVATE)
                ChatSdkClient.getInstance().sendFileToUser(objectMessage.chatSdkUserId, objectMessage.message.getText(), objectMessage.message.getFilePath());
            else
                ChatSdkClient.getInstance().sendFileToGroup(objectMessage.groupId, objectMessage.message.getText(), objectMessage.message.getFilePath());
        } else if (type == Constant.TYPE_AUDIO_INCOME || type == Constant.TYPE_AUDIO_SENT || type == Constant.TYPE_AUDIO_URL) {
            if (chatType == Constant.CHAT_TYPE_PRIVATE)
                ChatSdkClient.getInstance().sendAudioToUser(objectMessage.chatSdkUserId, objectMessage.message.getAudioDuration(), objectMessage.message.getFilePath());
            else
                ChatSdkClient.getInstance().sendAudioToGroup(objectMessage.groupId, objectMessage.message.getAudioDuration(), objectMessage.message.getFilePath());
        } else if (type == Constant.TYPE_LOCATION_SENT || type == Constant.TYPE_LOCATION_INCOME) {
            if (chatType == Constant.CHAT_TYPE_PRIVATE)
                ChatSdkClient.getInstance().sendLocationToUser(objectMessage.chatSdkUserId, objectMessage.message.getText(), objectMessage.message.getLocationLat(), objectMessage.message.getLocationLng());
            else
                ChatSdkClient.getInstance().sendLocationToGroup(objectMessage.groupId, objectMessage.message.getText(), objectMessage.message.getLocationLat(), objectMessage.message.getLocationLng());
        }
    }

    public static void setTextLinks(TextView tvText, String text) {
        SpannableString spannableString = new SpannableString(text);
        Matcher urlMatcher = Patterns.WEB_URL.matcher(text);

        while (urlMatcher.find()) {
            int x = urlMatcher.start(0);
            int y = urlMatcher.end(0);
            InternalURLSpan span = new InternalURLSpan(text.substring(x, y));
            spannableString.setSpan(span, x, y,
                    android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        tvText.setLinksClickable(true);
        tvText.setMovementMethod(LinkMovementMethod.getInstance());
        tvText.setFocusable(false);
        tvText.setText(spannableString);
    }

    public static void setTextLinks(TextView tvText, String text, SpannableString spannableString) {
        Matcher urlMatcher = Patterns.WEB_URL.matcher(text);

        while (urlMatcher.find()) {
            int x = urlMatcher.start(0);
            int y = urlMatcher.end(0);
            InternalURLSpan span = new InternalURLSpan(text.substring(x, y));
            spannableString.setSpan(span, x, y,
                    android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        tvText.setLinksClickable(true);
        tvText.setMovementMethod(LinkMovementMethod.getInstance());
        tvText.setFocusable(false);
        tvText.setText(spannableString);
    }

    public static void forward(IMMessage forwardMessage, int to, int chatType) {
        ++Common.messageId;
        Date date = new Date();
        SimpleDateFormat format = new SimpleDateFormat(Constant.DATETIME_FORMAT);
        String strTime = format.format(date);

        int type = forwardMessage.getType();
        if (type == Constant.TYPE_AUDIO_URL || type == Constant.TYPE_AUDIO_INCOME || type == Constant.TYPE_AUDIO_SENT) {
            forwardMessage.setType(Constant.TYPE_AUDIO_SENT);
        } else if (type == Constant.TYPE_FILE_SENT || type == Constant.TYPE_FILE_INCOME) {
            forwardMessage.setType(Constant.TYPE_FILE_SENT);
        } else if (type == Constant.TYPE_STICKER_SENT || type == Constant.TYPE_STICKER_INCOME) {
            forwardMessage.setType(Constant.TYPE_STICKER_SENT);
        } else if (type == Constant.TYPE_PICTURE_URL || type == Constant.TYPE_PICTURE_SENT || type == Constant.TYPE_PICTURE_INCOME) {
            forwardMessage.setType(Constant.TYPE_PICTURE_SENT);
        } else if (type == Constant.TYPE_LOCATION_SENT || type == Constant.TYPE_LOCATION_INCOME) {
            forwardMessage.setType(Constant.TYPE_LOCATION_SENT);
        }

        forwardMessage.setFromUserId(Common.userId);
        forwardMessage.setChatType(chatType);
        forwardMessage.setForwardFromId(Common.userId);
        forwardMessage.setToUserId(to);
        forwardMessage.setDatetime(strTime);
        forwardMessage.setMsgId(Common.messageId);
        forwardMessage.setState(Constant.MESSAGE_SENDING);
        forwardMessage.setIsRead(Constant.MESSAGE_READ);
        forwardMessage.setPath(forwardMessage.getPath());
        forwardMessage.setIsDownloadFile(2);
        forwardMessage.setShortDate(DateTimeUtils.getTime(date));
        forwardMessage.setSenderId(Common.userId);
        forwardMessage.setCreated(date.getTime());
        forwardMessage.setLatitude(forwardMessage.getLatitude());
        forwardMessage.setLongitude(forwardMessage.getLongitude());
        forwardMessage.setThumbnail(forwardMessage.getThumbnail());
        forwardMessage.setFileSize(forwardMessage.getFileSize());
        forwardMessage.setFileUrl(forwardMessage.getFileUrl());
        forwardMessage.setText(forwardMessage.getText());

        Conversation conversation = Common.messageDb.getConversationByUserId(to, chatType);
        int conId = 0;
        boolean isExist;
        if (conversation != null) {
            conId = conversation.getId();
            isExist = true;
        } else {
            isExist = false;
            conversation = new Conversation();
        }
        conversation.setUserId(forwardMessage.getToUserId());
        conversation.setText(forwardMessage.getText());
        conversation.setDatetime(forwardMessage.getDatetime());
        conversation.setType(forwardMessage.getType());
        conversation.setChatType(chatType);
        conversation.setLastMsgId(forwardMessage.getMsgId());
        conversation.setMsgType(Constant.CON_MSG_SEND);
        conversation.setShortDate(Utils.getConversationTime(forwardMessage.getDatetime(), Common.context));
//        conversation.setName(fullname);
//        conversation.setAvatar(avatar);
        conversation.setState(forwardMessage.getState());
        if (isExist) {
            Common.messageDb.updateConversation(conversation);
        } else {
            conId = Common.messageDb.insertConversation(conversation);
        }

        forwardMessage.setConversationId(conId);
        Common.messageDb.insertMessage(forwardMessage);

        if (forwardMessage.getType() == Constant.TYPE_MESSAGE_SENT) {
            if (chatType == Constant.CHAT_TYPE_PRIVATE) {
                Common.mSendPacketBusiness.sendMessageToUser(forwardMessage);
            } else if (chatType == Constant.CHAT_TYPE_GROUP) {
                Common.mSendPacketBusiness.sendMessageToGroup(forwardMessage, "");
            } else if (chatType == Constant.CHAT_TYPE_ROOM) {

            }
        } else if (forwardMessage.getType() == Constant.TYPE_PICTURE_SENT) {
            if (chatType == Constant.CHAT_TYPE_PRIVATE) {
                Common.mSendPacketBusiness.sendFileToUser(forwardMessage, forwardMessage.getText(), forwardMessage.getFileSize(),
                        forwardMessage.getFileUrl(), 1);
            } else if (chatType == Constant.CHAT_TYPE_GROUP) {
                Common.mSendPacketBusiness.sendFileToGroup(forwardMessage, forwardMessage.getText(), forwardMessage.getFileSize(),
                        forwardMessage.getFileUrl(), 1, "");
            } else if (chatType == Constant.CHAT_TYPE_ROOM) {
                Common.mSendPacketBusiness.sendMessageRoom(forwardMessage, to);
            }
        } else if (forwardMessage.getType() == Constant.TYPE_AUDIO_SENT) {
            if (chatType == Constant.CHAT_TYPE_PRIVATE) {
                Common.mSendPacketBusiness.sendFileToUser(forwardMessage, forwardMessage.getText(), forwardMessage.getFileSize(),
                        forwardMessage.getFileUrl(), 2);
            } else if (chatType == Constant.CHAT_TYPE_GROUP) {
                Common.mSendPacketBusiness.sendFileToGroup(forwardMessage, forwardMessage.getText(), forwardMessage.getFileSize(),
                        forwardMessage.getFileUrl(), 2, "");
            } else if (chatType == Constant.CHAT_TYPE_ROOM) {
                Common.mSendPacketBusiness.sendMessageRoom(forwardMessage, to);
            }
        } else if (forwardMessage.getType() == Constant.TYPE_FILE_SENT) {
            if (chatType == Constant.CHAT_TYPE_PRIVATE) {
                Common.mSendPacketBusiness.sendFileToUser(forwardMessage, forwardMessage.getText(), forwardMessage.getFileSize(),
                        forwardMessage.getFileUrl(), 8);
            } else if (chatType == Constant.CHAT_TYPE_GROUP) {
                Common.mSendPacketBusiness.sendFileToGroup(forwardMessage, forwardMessage.getText(), forwardMessage.getFileSize(),
                        forwardMessage.getFileUrl(), 8, "");
            } else if (chatType == Constant.CHAT_TYPE_ROOM) {
                Common.mSendPacketBusiness.sendMessageRoom(forwardMessage, to);
            }
        } else if (forwardMessage.getType() == Constant.TYPE_STICKER_SENT) {
            if (chatType == Constant.CHAT_TYPE_PRIVATE) {
                Common.mSendPacketBusiness.sendStickerToUser(forwardMessage, forwardMessage.getStickerCategory(), forwardMessage.getStickerName(), 0, 0);
            } else if (chatType == Constant.CHAT_TYPE_GROUP) {
                Common.mSendPacketBusiness.sendStickerToGroup(forwardMessage, forwardMessage.getStickerCategory(), forwardMessage.getStickerName(), "", 0, 0);
            } else if (chatType == Constant.CHAT_TYPE_ROOM) {

            }
        } else if (forwardMessage.getType() == Constant.TYPE_LOCATION_SENT) {
            if (chatType == Constant.CHAT_TYPE_PRIVATE) {
                Common.mSendPacketBusiness.sendLocationToUser(forwardMessage);
            } else if (chatType == Constant.CHAT_TYPE_GROUP) {
                Common.mSendPacketBusiness.sendLocationToGroup(forwardMessage, "");
            } else if (chatType == Constant.CHAT_TYPE_ROOM) {
                Common.mSendPacketBusiness.sendMessageRoom(forwardMessage, to);
            }
        }
    }

    public static IMFile messageToFile(IMMessage imMessage) {
        IMFile imFile = new IMFile();
        imFile.setId(imMessage.getId());
        imFile.setConversationId(imMessage.getConversationId());
        imFile.setFromUserId(imMessage.getFromUserId());
        imFile.setToUserId(imMessage.getToUserId());
        imFile.setType(imMessage.getType());
        imFile.setMsgId(imMessage.getMsgId());
        imFile.setIsRead(imMessage.getIsRead());
        imFile.setAttachment(imMessage.getAttachment());
        imFile.setDatetime(imMessage.getDatetime());
        imFile.setStateDate(imMessage.getStateDate());
        imFile.setText(imMessage.getText());
        imFile.setState(imMessage.getState());
        imFile.setPath(imMessage.getPath());
        imFile.setShortDate(imMessage.getShortDate());
        imFile.setUsername(imMessage.getUsername());
        imFile.setLatitude(imMessage.getLatitude());
        imFile.setLongitude(imMessage.getLongitude());
        imFile.setAddress(imMessage.getAddress());
        imFile.setDuration(imMessage.getDuration());
        imFile.setPlayed(imMessage.isPlayed());
        imFile.setFullname(imMessage.getFullname());
        imFile.setStickerCategory(imMessage.getStickerCategory());
        imFile.setStickerName(imMessage.getStickerName());
        imFile.setAvatarSmall(imMessage.getAvatarSmall());
        imFile.setStrDate(imMessage.getStrDate());
        imFile.setStrHour(imMessage.getStrHour());
        imFile.setSent(imMessage.isSent());
        imFile.setScheduleTime(imMessage.getScheduleTime());
        imFile.setStrScheduleTime(imMessage.getStrScheduleTime());
        imFile.setGroupSendId(imMessage.getGroupSendId());
        imFile.setGroupDiliveryId(imMessage.getGroupDiliveryId());
        imFile.setSenderId(imMessage.getSenderId());
        imFile.setChatType(imMessage.getChatType());
        imFile.setGroupNumDilivery(imMessage.getGroupNumDilivery());
        imFile.setIsDownloadFile(imMessage.getIsDownloadFile());
        imFile.setFileSize(imMessage.getFileSize());
        imFile.setTextAscii(imMessage.getTextAscii());
        imFile.setForwardFromId(imMessage.getForwardFromId());
        imFile.setForwardFromName(imMessage.getForwardFromName());
        imFile.setFileUrl(imMessage.getFileUrl());
        imFile.setPhoneNumber(imMessage.getPhoneNumber());
        imFile.setCreated(imMessage.getCreated());
        imFile.setFileType(imMessage.getFileType());
        imFile.setThumbnail(imMessage.getThumbnail());
        imFile.setThumbnailUrl(imMessage.getThumbnailUrl());
        imFile.setBroadcastId(imMessage.getBroadcastId());
        imFile.setUploadFile(imMessage.isUploadFile());
        imFile.setForwardMessage(imMessage.isForwardMessage());

        return imFile;
    }
}