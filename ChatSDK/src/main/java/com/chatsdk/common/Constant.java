package com.chatsdk.common;

import com.chatsdk.R;

public class Constant {
    public static final String SDK_VERSION = "2.2.3";
    public static final String APP_PACKAGE = "com.chatsdk";
    public static final int SERVICE_ID = 1;
    //    public static String BASE_URL = "https://test.chatsdk.com/hieutd/az1.bomchat.com/public_html/";
    public static String BASE_URL = "http://az1.chatsdk.com/"; //chatsdk
    public static final String PREF_BASE = "com.chatsdk";
    public static final String sslAcceptedHostname = "azhub.xyz";

    public static String URL_FORGOT_PASSWORD = BASE_URL + "user/forgotpassword";
    public static String URL_REGISTER_VIA_FB = BASE_URL + "registerviafacebook";
    public static String URL_CHECK_REGISTER_VIA_FB = BASE_URL + "registerviafacebook/check";
    public static String URL_GET_FACEBOOK_AVATAR = BASE_URL + "registerviafacebook/saveavatar";
    public static String URL_STICKER = BASE_URL + "sticker/";
    public static String TERM_USAGE_URL = BASE_URL + "dieukhoan/";
    public static String URL_REGISTER_VIA_PHONE = BASE_URL + "registerviaphone";
    public static String URL_ACTIVE_VIA_PHONE = BASE_URL + "registerviaphone/active";
    public static String URL_FORGOT_PASSWORD_VIA_PHONE = BASE_URL + "forgotpassviaphone";
    public static String URL_RESET_PASSWORD_VIA_PHONE = BASE_URL + "forgotpassviaphone/changepass";
    public static String URL_UPLOAD_FILE_IMAGE = BASE_URL + "api/uploadimg";
    public static String URL_UPLOAD_FILE = BASE_URL + "api/uploadmessagefile";

    public static void initUrl() {
        URL_FORGOT_PASSWORD = BASE_URL + "user/forgotpassword";
        URL_REGISTER_VIA_FB = BASE_URL + "registerviafacebook";
        URL_CHECK_REGISTER_VIA_FB = BASE_URL + "registerviafacebook/check";
        URL_GET_FACEBOOK_AVATAR = BASE_URL + "registerviafacebook/saveavatar";
        URL_STICKER = BASE_URL + "sticker/";
        TERM_USAGE_URL = BASE_URL + "dieukhoan/";
        URL_REGISTER_VIA_PHONE = BASE_URL + "registerviaphone";
        URL_ACTIVE_VIA_PHONE = BASE_URL + "registerviaphone/active";
        URL_FORGOT_PASSWORD_VIA_PHONE = BASE_URL + "forgotpassviaphone";
        URL_RESET_PASSWORD_VIA_PHONE = BASE_URL + "forgotpassviaphone/changepass";
        URL_UPLOAD_FILE_IMAGE = BASE_URL + "api/uploadimg";
        URL_UPLOAD_FILE = BASE_URL + "api/uploadMessageFile";
    }

    public static final String HASH = "abc_d123_##$$";

    public static final String PREF_APP = PREF_BASE + ".preference";
    public static final String PREF_USER_ID = PREF_BASE + ".userid";
    public static final String PREF_PASSWORD = PREF_BASE + ".password";
    public static final String PREF_LOGIN = PREF_BASE + ".login";
    public static final String PREF_NEW_MSG_SOUND = PREF_BASE + ".new_msg_sound";
    public static final String PREF_NEW_MSG_VIBRATE = PREF_BASE + ".new_msg_vibrate";
    public static final String PREF_NEW_MSG_PREVIEW = PREF_BASE + ".new_msg_preview";
    public static final String PREF_SENT_MSG_SOUND = PREF_BASE + ".sent_msg_sound";
    public static final String PREF_FB_NAME = PREF_BASE + ".fb_name";
    public static final String PREF_EMAIL = PREF_BASE + ".email";
    public static final String PREF_ACTIVATE_TIME = PREF_BASE + ".activate_time";
    public static final String PREF_TOTAL_ACTIVATE = PREF_BASE + ".total_activate";
    public static final String PREF_PHONE_TOKEN = PREF_BASE + ".phone_token";
    public static final String PREF_IS_UPDATE_NAME = PREF_BASE + ".is_update_name";
    public static final String PREF_PHONE_NUMBER = PREF_BASE + ".phone_number";
    public static final String PREF_PHONE_NUMBER_EXTRA = PREF_BASE + ".phone_number_extra";
    public static final String PREF_SCAN_CONTACT_TIME = PREF_BASE + ".scan_contact_time";
    public static final String PREF_IS_NEW_FRIEND = PREF_BASE + ".is_new_friend";
    public static final String PREF_IS_RESET_PASSWORD = PREF_BASE + ".is_reset_password";
    public static final String PREF_COUNTRY_CODE = PREF_BASE + ".country_code";
    public static final String PREF_TEL = PREF_BASE + ".tel";
    public static final String PREF_IS_VERIFY = PREF_BASE + ".is_verify";
    public static final String PREF_IS_FORGOT_PASSWORD = PREF_BASE + ".is_forgot_password";
    public static final String PREF_CURRENT_PASSWORD = PREF_BASE + ".current_password";
    public static final String PREF_FIRST_START = PREF_BASE + ".first_start";
    public static final String PREF_SEX_FILTER = PREF_BASE + ".sex_filter";
    public static final String PREF_BUBBLE_SEND_ID = PREF_BASE + ".bubble_send_id";
    public static final String PREF_BUBBLE_TO_ID = PREF_BASE + ".bubble_to_id";
    public static final String PREF_DISPLAY_MY_AVATAR_ON_CHAT = PREF_BASE + ".display_my_avatar_on_chat";
    public static final String PREF_DISPLAY_FRIEND_AVATAR_ON_CHAT_SOLO = PREF_BASE
            + ".display_friend_avatar_on_chat_solo";
    public static final String PREF_DISPLAY_FRIEND_AVATAR_ON_CHAT_GROUP = PREF_BASE
            + ".display_friend_avatar_on_chat_group";
    public static final String PREF_CHAT_TOP_OFFSET = "chat_top_offset";
    public static final String PREF_GCM_SENDER_ID = "gcm_sender_id";
    public static final String PREF_APP_ID = PREF_BASE + ".app_id";
    public static final String PREF_GCM_REGISTERED_APP_SERVER = PREF_BASE + ".gcm.appserver.registered";
    public static final String PREF_APP_TOKEN = PREF_BASE + ".apptoken";
    public static final String PREF_GCM_TOKEN = PREF_BASE + ".gcm.token";
    public static final String PREF_LAST_UPDATE_CONVERSATION = PREF_BASE + ".last_update_conversation_v2";
    public static final String PREF_LAST_UPDATE_FILE = PREF_BASE + ".last_update_file";
    public static final String PREF_LAST_UPDATE_BROADCAST_LIST = PREF_BASE + ".last_update_broadcast_list";
    public static final String PREF_SESSION_TOKEN = PREF_BASE + ".session_token";
    public static final String PREF_SESSION_ID = PREF_BASE + ".session_id";
    public static final String PREF_THEME_BASE = PREF_BASE + ".theme_base";
    public static final String PREF_MUTE_NOTIFICATION_BASE = PREF_BASE + ".notification_mute";
    public static final String PREF_ICE_SERVER = PREF_BASE + ".ice_server";
    public static final String PREF_IS_NOTIFICATION_DISPLAY = PREF_BASE + ".is_notification_cancel";
    public static final String PREF_CURRENT_CHATSDK_USER_ID = PREF_BASE + ".current.chatsdk.userid";
    public static final String PREF_CURRENT_USER_CREDENTIALS = PREF_BASE + ".current.user.credentials";
    public static final String PREF_CURRENT_FULL_NAME = PREF_BASE + ".current.fullname";
    public static final String PREF_MUTE_MESSAGE_NOTIFICATION = PREF_BASE + "mute.message.notification";//notification app
    public static final String PREF_OLDEST_LOADED_FILE = PREF_BASE + ".oldest_loaded_file";
    public static final String PREF_NEWEST_LOADED_FILE = PREF_BASE + ".newest_loaded_file";
    public static final String PREF_URL_HOT_LINE = PREF_BASE + ".url_hot_line";

    public class NotificationSetting {
        public static final int MUTE = 1;
        public static final int UN_MUTE = 0;
    }

    public class Time {
        public static final long NERVER = 1000000000;
        public static final long NOW = 0;
        public static final long THIRTY_SECOND = 30000;
        public static final long ONE_MINUTE = 60000;
        public static final long FIVE_MINUTE = 300000;// default
        public static final long FIFFTEEN_MINUTE = 900000;
    }

    public class Param {
        public static final int MIN_LENGHT_NAME = 2;
        public static final int MAX_LENGHT_NAME = 32;
        public static final int MAX_CONTACT_OF_GROUP = 100;
        public static final int MAX_CONTACT_OF_SMS = 20;
        public static final int MIN_PASSWORD = 6;
        public static final int MIN_PHONENUMBER = 7;
        public static final float BASE_STICKER_SIZE = 720.0f;
        public static final String THEME_DEFAULT = "assets://theme_fullscreens/bg_00.jpg";
        public static final int FILE_SIZE_MAX = 10240;
        public static final int FILE_SIZE_MAX_WIFI = 10240;
        public static final int TIME_RECORD_MAX = 30000;
        public static final String TIME_RECORD_MAX_STRING = "00:30";
        public static final int APP_COLOR = 0xff3598DC;
        public static final int TEXT_COLOR = 0xff666666;
        public static final int TEXT_SUM = 0xff8b8a8a;
        public static final int RED_COLOR = 0xffff0000;
    }

    public static int APP_STATUS_UPDATING = 3;
    public static int APP_STATUS_UPDATING_COMPLETE = 4;
    public static int APP_STATUS_LOAD_FILES_COMPLETE = 10;

    public class ChatGroup {
        public static final int ACTION_CREATE_GROUP = 0;
        public static final int ACTION_INVITE_MEMBER = 1;
        public static final int ACTION_CREATE_BROADCAST = 2;
        public static final int ACTION_BROADCAST = 3;
        public static final int ACTION_CREATE_PUBLIC_CHAT = 4;

        // create group
        public class Create {
            public static final int RESULT_NEW_GROUP = 1;
            public static final int RESULT_EXIST_GROUP = 2;
        }

        // invite group
        public class Invite {
            public static final int RESULT_OK = 0;
            public static final int RESULT_NOT_EXIST_GROUP = 1;
            public static final int RESULT_NOT_PERMISSION = 2;// admin
            public static final int RESULT_EXIST_USER_IN_GROUP = 1;
        }

        // leave group
        public class Leave {
            public static final int RESULT_OK = 0;
            public static final int RESULT_NOT_EXIST_GROUP = 1;
            public static final int RESULT_NOT_PERMISSION = 2;// admin
            public static final int RESULT_OK_AND_DELETE_GROUP = 3;
            public static final int RESULT_NOT_USER_IN_GROUP = 4;
            // thieu truong admin, trong truong hop admin roi nhom
            public static final int RESULT_CANCEL = 5;
            // admin khong co trong nhom
            public static final int RESULT_NOT_ADMIN_IN_GROUP = 6;
        }

        public class Message {
            public static final int RESULT_OK = 0;
            public static final int RESULT_NOT_EXIST_GROUP = 1;
            public static final int RESULT_NOT_PERMISSION = 2;// admin
        }

        public class MessageReport {

        }

        // cac truong du lieu cua ban tin tra ve
        public class Data {
            public static final String RESULT = "r";
            public static final String GROUP_NAME = "name";
            public static final String GROUP_ADMIN = "admin";
            public static final String GROUP_ID = "group";
            public static final String GROUP_MEMBER = "members";
            public static final String GROUP_INVITE_RESULT = "inviteResult";
            public static final String GROUP_INVITED = "invited";
            public static final String GROUP_USER = "user";
            public static final String GROUP_NEW_ADMIN = "newAdmin";
            public static final String GROUP_LEAVE_USER = "leaveUser";
            public static final String GROUP_LEAVE_USER_ID = "leaveUser";
            public static final String GROUP_FROM = "from";
            public static final String GROUP_SENDER = "msgSender";// nguoi send
            public static final String GROUP_TAG = "tag";//
            // msg
            public static final String GROUP_MSG = "msg";
            public static final String GROUP_MSG_ID = "msgId";
            public static final String GROUP_TYPE = "type";
            public static final String GROUP_IMGNAME = "imgName";
            public static final String GROUP_FILENAME = "name";
            public static final String GROUP_CATID = "catId";
            public static final String GROUP_URL = "url";
            public static final String GROUP_LAT = "lat";
            public static final String GROUP_LONG = "long";
            public static final String GROUP_ADDR = "addr";
            public static final String GROUP_VOICE_LENGTH = "length";

            public static final String USER_ID = "userId";
            public static final String FULL_NAME = "fullname";
            public static final String FULL_NAME_ASCII = "fullnameAscii";
            public static final String AVATAR_SMALL = "avatar90";
            public static final String ONLINE = "online";
            public static final String LAST_VISIT_DATE = "lastVisitDate";
            public static final String SEX = "sex";
        }
    }

    public static final String ACTIVITY_LOGIN = "ACTIVITY_LOGIN";
    public static final String ACTIVITY_MAIN = "ACTIVITY_MAIN_CHAT";
    public static final String ACTIVITY_CHAT = "ACTIVITY_CHAT";
    public static final String ONLINE = "Online";
    public static final String OFFLINE = "Offline";
    public static final String SERVICE_NOTIFY = "SERVICE_NOTIFY";
    public static final int TIME_OUT = 5;
    public static final int USER_LISTENER_PORT = 8686;
    public static final int MESSAGE_UP_DOWNLOAD = 6;
    public static final int MESSAGE_SENDING = 1;
    public static final int MESSAGE_SENT = 2;
    public static final int MESSAGE_DELIVERED = 3;
    public static final int MESSAGE_NOT_SHOW = 4;
    public static final int MESSAGE_SCHEDULE = 5;
    public static final int MESSAGE_CALL_MISSED = 7;
    public static final int MESSAGE_CALL = 8;
    public static final int MESSAGE_BLOCK = -1;
    public static final int MESSAGE_DELETED = -2;
    public static final int MESSAGE_SEND_ERROR = -3;
    public static final int MESSAGE_DRAFT = -4;
    public static final String IMAGE_FILE_PREFIX = "IMG_";
    public static final String PHOTO_PATH = "photo_path";
    public static final long VIBRATE_LONG = 300;
    public static final long VIBRATE_DELAY = 1000;
    // public static final int IMAGE_MAX_SIZE = 512;
    public static final int IMAGE_DISPLAY_MAX_SIZE = 200;
    public static final int BUFFER_SIZE = 1000;
    public static final int SEX_MALE = 2;
    public static final int SEX_FEMALE = 1;
    public static final int SEX_ALL = -1;
    public static final int STATUS_AVAIABLE = -1;
    public static final int STATUS_ONLINE = 1;
    public static final int STATUS_OFFLINE = 0;
    // public static final String USER_NAME = "username";

    // group
    public static final String GROUP_NAME = "groupName";
    public static final String GROUP_ID = "groupId";
    public static final String GROUP_ADMIN_ID = "groupAdminId";
    public static final String GROUP_NUM_DILIVERY = "groupNumDilivery";

    //Broadcast
    public static final String BROADCAST_ID = "broadcast_id";

    public static final String ACTION = "action";
    public static final String MODE = "mode";
    public static final String USER_ID = "userId";
    public static final String ADMIN_ID = "adminId";
    public static final String FULL_NAME = "fullname";
    public static final String FULL_NAME_ASCII = "fullnameAscii";
    public static final String AVATAR_SMALL = "avatarSmall";
    public static final String STATUS = "status";
    public static final String REFRESH_GROUP_LIST = "rfgrouplist";
    public static final String SEX = "sex";
    public static final String MODIFIED = "modified";
    public static final String LOGOUT = "LOG_OUT";
    public static final int MESSAGE_READ = 1;
    public static final int MESSAGE_UNREAD = 0;
    public static final int ATTACHMENT_TYPE_IMAGE = 0;
    public static final int VIEW_TYPE_HEADER = 1;
    public static final String CHATTING_USER = "chatting_user";
    public static final String AREA_NAME = "name";
    public static final String ID = "id";
    public static final String TAB = "tab";
    public static final String SETTING = "Borua_Setting";
    public static final String AREA = "area";
    public static final String AREA_ID = "area_id";
    public static final String ROOM_ID = "room";
    public static final String ROOM_NAME = "room_name";
    public static final String ROOM_CHAT = "room_chat";
    public static final String ROOM_CONTACT = "room_contact";
    public static final String ROOM_TMPID = "tmpId";
    public static final String SUCCESS = "success";
    public static final int TIME_TYPE_HEADER = 0;
    public static final int TIME_TYPE_CHAT = 1;
    public static final int CONVERSATION_TYPE_CONTACT = 0;
    public static final int CONVERSATION_TYPE_ROOM = 1;
    public static final String FROM_NOTIFY = "from_notify";
    public static final String REGISTER_ID = "register_id";
    public static final String IM_MESSAGE = "im_message";
    public static final int TYPE_MESSAGE_UNKNOWN = 1000;
    public static final int TYPE_MESSAGE_SENT = 1;
    public static final int TYPE_MESSAGE_SENT_NOT_LAST = 24;
    public static final int TYPE_MESSAGE_SENT_L = 18;
    public static final int TYPE_MESSAGE_INCOME = 2;
    public static final int TYPE_MESSAGE_INCOME_L = 19;
    public static final int TYPE_PICTURE_SENT = 3;
    public static final int TYPE_PICTURE_INCOME = 4;
    public static final int TYPE_LOCATION_SENT = 5;
    public static final int TYPE_LOCATION_INCOME = 6;
    public static final int TYPE_AUDIO_SENT = 7;
    public static final int TYPE_AUDIO_INCOME = 8;
    public static final int TYPE_STICKER_SENT = 9;
    public static final int TYPE_STICKER_INCOME = 10;
    public static final int TYPE_PICTURE_URL = 11;
    public static final int TYPE_AUDIO_URL = 12;
    public static final int TYPE_NOTIFICATION = 13;
    public static final int TYPE_FILE_SENT = 14;
    public static final int TYPE_FILE_INCOME = 15;
    public static final int TYPE_CALL_TO = 16;
    public static final int TYPE_CALL_SENT = 17;
    public static final int TYPE_CALL_OUT = 20;
    public static final int TYPE_CALL_IN = 38;
    public static final int TYPE_READ_UNREAD = 21;
    public static final int TYPE_VIDEO_SEND = 22;
    public static final int TYPE_VIDEO_INCOME = 23;
    public static final int TYPE_TIME_HEADER = 0;
    public static final int TYPE_MESSAGE_SENT_L_NOT_LAST = 25;
    public static final int TYPE_MESSAGE_INCOME_NOT_LAST = 26;
    public static final int TYPE_MESSAGE_INCOME_L_NOT_LAST = 27;
    public static final int TYPE_PICTURE_SENT_NOT_LAST = 28;
    public static final int TYPE_PICTURE_URL_NOT_LAST = 29;
    public static final int TYPE_AUDIO_SENT_NOT_LAST = 30;
    public static final int TYPE_AUDIO_INCOME_NOT_LAST = 31;
    public static final int TYPE_LOCATION_SENT_NOT_LAST = 32;
    public static final int TYPE_LOCATION_INCOME_NOT_LAST = 33;
    public static final int TYPE_FILE_SENT_NOT_LAST = 34;
    public static final int TYPE_FILE_INCOME_NOT_LAST = 35;
    public static final int TYPE_CALL_SENT_NOT_LAST = 36;
    public static final int TYPE_CALL_TO_NOT_LAST = 37;
    public static final int MAX_FILE_LENTH = 150000000;
    public static final int CHAT_VALID = 1;
    public static final int CHAT_INVALID = 0;
    public static final int CHAT_TYPE_PRIVATE = 1;
    public static final int CHAT_TYPE_ROOM = 2;
    public static final int CHAT_TYPE_GROUP = 3;
    public static final int CHAT_TYPE_BROADCAST = 4;
    public static final String GROUP = "group";
    public static final int CON_MSG_SEND = 1;
    public static final int CON_MSG_RECEIVE = 2;
    public static final int CON_MSG_NOTIFICATION = 3;
    public static final long FILE_LENGTH_MAX = 200000;
    public static final String MEMBERS = "members";
    public static final String MESSAGE_ID = "message_id";
    public static final String IS_FIRST = "is_first";
    public static final int TYPE_CONNECT_FIST = 1;
    public static final int TYPE_REAL_CONNECT = 3;
    public static final int TYPE_OLA_CONNECT = 4;
    public static final String OLA_SERVER_IP = "210.211.116.139";
    public static final int OLA_SERVER_PORT = 1236;
    public static final String CONTACT = "contact";
    public static final String DATETIME_FORMAT = "yyyyMMddHHmmss";
    public static final String TIMELINE_CURRENT_USER = "timeline_current_user";
    public static final String FEED = "feed";
    public static final String FEED_ID = "feed_id";
    public static final String FILE_PATH = "file_path";
    public static final int SPLASH_TYPE_TO_MAIN = 1;
    public static final int SPLASH_TYPE_TO_CHAT = 2;
    public static final String RESULT = "r";
    public static final String RESULT_CODE = "result_code";
    public static final String FEEDS = "feeds";
    public static final String USER_LIKES = "user_likes";
    public static final String AVATAR = "avatar";
    public static final String CALL_ID = "call_id";
    public static final String RELAY_SERVER = "relayServer";
    public static final String RELAY_SERVER_PORT = "relayServerPort";
    public static final String IS_ALLOW_NEARBY = "vn.onchat.is_allow_nearby";
    public static final String NOTIFICATION_ID = "notification_id";
    public static final String LATITUDE = "latitude";
    public static final String LONGITUDE = "longitude";
    public static final String ADDRESS = "address";
    public static final String RBT = "rbt";
    public static final String REL_TYPE = "rel_type";
    public static final String STATUS_MESSAGE = "status_message";
    public static final String TEXT = "text";
    public static final String MESSAGE = "message";
    public static final String REQUEST_TYPE = "request_type";
    public static final String TYPE = "type";
    public static final String DURATION = "duration";
    public static final String POSITION = "position";
    public static final String VIEW_ONLY = "view_only";
    public static final String CROP_X = "crop_x";
    public static final String CROP_Y = "crop_y";
    public static final String CROP_WIDTH = "crop_width";
    public static final String CROP_HEIGHT = "crop_height";
    public static final String IS_NO_MORE = "is_nomore";
    public static final String PURPOSE = "purpose";
    public static final String FRIEND_REQUEST = "friend_request";
    public static final String NOTIFICATION = "notification";
    public static final String VISIT_ME = "visit_me";
    public static final String REQUEST_MAKE_FRIEND = "requestMakeFriend";
    public static final String LIST_AREA = "list_area";
    public static final String LIST_ROOM = "list_room";
    public static final String LIST_CONTACT = "list_contact";
    public static final String COMMENT_ID = "comment_id";
    public static final String TEMP_ID = "temp_id";
    public static final String LIST_STICKER = "list_sticker";
    public static final String STICKER_SET = "sticker_set";
    public static final String NAME = "name";
    public static final String LIST_CATEGORIES = "list_categories";
    public static final String BG_MUSIC = "bg_music";
    public static final String LIST_MUSIC = "list_music";
    public static final String MUSIC = "music";
    public static final String MUSIC_ID = "music_id";
    public static final int FEED_TYPE_NEWS = 1;
    public static final int FEED_TYPE_USER = 2;
    public static final String EMAIL = "email";
    public static final String PASSWORD = "password";
    public static final String STATE = "state";
    public static final int CONTACT_TYPE_NORMAL = 0;
    public static final int CONTACT_TYPE_VIP = 1;
    public static final int CONTACT_TYPE_OFFICIAL = 2;
    public static final String CALLEE_SIGN = "callee_sign";
    public static final String CALLER_SIGN = "caller_sign";
    public static final String LIST_MESSAGE = "list_message";
    public static final String PAGE = "page";
    public static final String IS_SENT = "is_sent";
    public static final String DATE = "date";
    public static final String HOUR = "hour";
    public static final String CALL_SIGNATURE = "call_signature";
    public static final String BIRTHDAY = "birthday";
    public static final String IS_FROM_NOTIFICATION = "is_from_notification";
    public static final String IS_VIEW_FULL = "is_view_full";
    public static final String LIST_COMMENTS = "list_comments";
    public static final String IS_PRIVATE = "is_private";
    public static final String LIST_PHOTO = "list_photo";
    public static final int TYPE_USER_IN_CONTACT = 1;
    public static final int TYPE_USER_NOT_IN_CONTACT = 0;
    public static final String NOT_DOWNLOAD = "not_download";
    public static final String IS_START = "is_start";
    public static final String FRIEND_SUGGEST = "friend_suggest";
    public static final int STICKER_ICON_SIZE = 130;
    public static final String COUNTRY_CODE = "country_code";
    public static final String PHONE_NO = "phone_no";
    public static final String IS_UPDATE_PHONE = "is_update_phone";
    public static final int IS_NEW_FRIEND = 1;
    public static final int NOT_NEW_FRIEND = 0;
    public static final String TOTAL = "total";
    public static final int CHECK_PASSWORD_UPDATE = 1;
    public static final int CHECK_PASSWORD_LOGOUT = 2;
    public static final String IS_LOGOUT = "is_logout";
    public static final String IS_FORGOT_PASSWORD = "is_forgot_password";
    public static final String IS_FIND_BY_PHONE = "is_find_by_phone";
    public static final String COUNTRY = "country";
    public static final String SDP_CANDIDATE = "sdp_candidate";
    public static final String NAME_CALL = "name_call";

    // Get user info
    public static final int GET_USER_INFO_TO_CALL = 1;
    public static final int GET_USER_INFO_TO_CHAT = 2;
    public static final int GET_USER_INFO_HAVE_MSG = 3;
    public static final int GET_USER_INFO_TO_LIST_CONTACT = 4;
    public static final int GET_USER_INFO_TO_BLOCK = 5;
    public static final int GET_USER_INFO_TO_VIEW_BLOCK = 6;
    public static final int GET_USER_INFO_TO_ADD_FRIEND = 7;
    public static final int GET_USER_INFO_CONVERSATION = 8;
    public static final int GET_USER_INFO_TIMELINE = 9;
    public static final int GET_USER_INFO_ACCOUNT = 10;
    public static final int GET_USER_INFO_BLOCK_LIST = 11;
    public static final int GET_USER_INFO_CREATE_GROUP = 12;
    public static final int GET_USER_INFO_INVITE_GROUP = 13;
    public static final int GET_USER_INFO_LAST_VISIT_DATE = 14;
    public static final int GET_USER_INFO_FOR_GROUP = 100000000;
    public static final int GET_USER_INFO_FOR_LIST_FILE = 200000000;
    public static final int GET_USER_INFO_FOR_SEND_MESSAGE = 50;
    public static final int GET_USER_INFO_FOR_HANDLE_GROUP = 51;

    public static final String CHAT_TYPE = "chatType";

    // Directory name
    public static final String PICTURES = "picture";
    public static final String DRAWS = "draw";
    public static final String AUDIO = "audio";
    public static final String STICKER = ".sticker";
    public static final String RINGTONE = ".ringtone";
    public static final String FILE = "file";
    public static final String GALLERY_CACHE = ".gallery_cache";

    public static final String AVIARY_KEY_SECRET = "cmr65k9vhhj2gobm";

    // Get info type
    // public static final int TYPE_GET_INFO_TIMELINE = 1;
    // public static final int TYPE_GET_INFO_MESSAGE = 2;
    // public static final int TYPE_GET_INFO_ADD_FRIEND = 3;
    // public static final int TYPE_GET_INFO_CHAT = 4;
    // public static final int TYPE_GET_INFO_BLOCK = 5;
    // public static final int TYPE_GET_INFO_CONVERSATION = 6;
    // public static final int TYPE_GET_INFO_CALL = 7;
    // public static final int TYPE_GET_INFO_ACCOUNT = 8;
    // public static final int TYPE_GET_INFO_VIEW_BLOCK = 9;

    // Send type
    public static final String TYPE_FILE_PICTURE = "photo";
    public static final String TYPE_FILE_AUDIO = "audio";
    public static final String TYPE_FILE = "file";
    public static final String TYPE_VIDEO = "video";
    // Send type group
    public static final int TYPE_GROUP_MESSAGE = 0;
    public static final int TYPE_GROUP_IMAGE = 1;
    public static final int TYPE_GROUP_VOICE = 2;
    public static final int TYPE_GROUP_STICKER = 3;
    public static final int TYPE_GROUP_LOCATION = 4;
    public static final int TYPE_GROUP_FILE = 8;
    public static final int TYPE_GROUP_VIDEO = 9;

    // Friend request type
    public static final int TYPE_FRIEND_REQUEST_RECEIVED = 0;
    public static final int TYPE_FRIEND_REQUEST_SENT = 1;

    // Unfriend
    public static final int UNFRIEND_CANCEL_REQUEST = 1;
    public static final int UNFRIEND_DELETE = 2;

    // Make friend
    public static final int MAKE_FRIEND_ACCEPT = 1;
    public static final int MAKE_FRIEND_REFUSE = 0;

    // Voice chat
    public static final String PARAM_VOICE_TYPE = "voice_type";
    public static final int CHAT_VOICE = 1;
    public static final int POST_VOICE = 2;

    // Notification type
    public static final int NOTIFICATION_WALL = 1;
    public static final int NOTIFICATION_COMMENT = 2;
    public static final int NOTIFICATION_LIKE = 3;
    public static final int NOTIFICATION_FRIEND_ACCEPTED = 4;
    public static final int NOTIFICATION_FRIEND_REJECTED = 5;
    public static final int NOTIFICATION_COMMENT_WALL = 6;
    public static final int NOTIFICATION_COMMENT_AFTER_ME = 7;
    public static final int NOTIFICATION_FAMILY_ACCEPTED = 8;
    public static final int NOTIFICATION_FAMILY_REJECTED = 9;
    public static final int NOTIFICATION_CONFIRM_TAG_PHOTO = 10;

    // Relationship type
    public static final int REL_TYPE_FRIEND = 2;
    public static final int REL_TYPE_ADDED = 1;
    public static final int REL_TYPE_USER = 0;

    // Notification id
    public static final int NEW_NOTIFICATION_ID = -1;

    // Push notification
    public static final String PUSH_NOTI_POST = "pushNotiWall";
    public static final String PUSH_NOTI_COMMENT = "pushNotiComment";
    public static final String PUSH_NOTI_LIKE = "pushNotiLike";
    public static final String PUSH_NOTI_COMMENT_WALL = "pushNotiCommentWall";
    public static final String PUSH_NOTI_ADD_FRIEND = "pushNotiFriendRequest";
    public static final String PUSH_NOTI_ACCEPT_FRIEND = "pushNotiFriendAccepted";
    public static final String PUSH_NOTI_REJECT_FRIEND = "pushNotiFriendRejected";
    public static final String PUSH_NOTI_COMMENT_AFTER_ME = "pushNotiCommentAfterMe";

    // Privacy setting
    public static final int PRIVACY_MESSAGE_EVERY_ONE = 0;
    public static final int PRIVACY_MESSAGE_FRIENDS_ONLY = 2;
    public static final int PRIVACY_WIFI_NOT_ALLOW = 0;
    public static final int PRIVACY_WIFI_ALLOW = 1;

    public static final int PRIVACY_ALLOW_MESSAGE = 1;
    public static final int PRIVACY_ALLOW_VIEW_HOMEPAGE = 2;
    public static final int PRIVACY_ALLOW_COMMENT = 3;
    public static final int PRIVACY_ALLOW_POST = 4;
    public static final int PRIVACY_VIEW_OTHER_TIMELINE = 5;
    public static final int PRIVACY_USE_WIFI = 6;
    public static final int PRIVACY_LIKE_COMMENT = 7;

    public static final String THEME_PATH = "themePath";

    // show popup reply
    public static final String BG_TRANSPARENT = "bg_transparent";

    // Create, invite group error
    public static final int INVITE_GROUP_NO_USERID = 1;
    public static final int CREATE_GROUP_USERID_NOT_ENOUGH = 2;

    // Conversation screen type
    public static final int CONVERSATION_TYPE_ACTIVITY = 1;
    public static final int CONVERSATION_TYPE_FRAGMENT = 2;
    public static final int CONVERSATION_TYPE_FAVORITE_FRAGMENT = 3;
    public static final int CONVERSATION_TYPE_BROADCAST_FRAGMENT = 4;

    public static class Stickers {
        public static int[] stickerDefault = {R.drawable.chatsdk_st_01, R.drawable.chatsdk_st_02,
                R.drawable.chatsdk_st_03, R.drawable.chatsdk_st_04, R.drawable.chatsdk_st_05, R.drawable.chatsdk_st_06,
                R.drawable.chatsdk_st_07, R.drawable.chatsdk_st_08, R.drawable.chatsdk_st_09, R.drawable.chatsdk_st_10,
                R.drawable.chatsdk_st_11, R.drawable.chatsdk_st_12, R.drawable.chatsdk_st_13, R.drawable.chatsdk_st_14,
                R.drawable.chatsdk_st_15, R.drawable.chatsdk_st_16, R.drawable.chatsdk_st_17, R.drawable.chatsdk_st_18,
                R.drawable.chatsdk_st_19, R.drawable.chatsdk_st_20, R.drawable.chatsdk_st_21, R.drawable.chatsdk_st_22,
                R.drawable.chatsdk_st_23, R.drawable.chatsdk_st_24, R.drawable.chatsdk_st_25, R.drawable.chatsdk_st_26,
                R.drawable.chatsdk_st_27, R.drawable.chatsdk_st_28, R.drawable.chatsdk_st_29, R.drawable.chatsdk_st_30,
                R.drawable.chatsdk_st_31, R.drawable.chatsdk_st_32, R.drawable.chatsdk_st_33, R.drawable.chatsdk_st_34,
                R.drawable.chatsdk_st_35, R.drawable.chatsdk_st_36, R.drawable.chatsdk_st_37, R.drawable.chatsdk_st_38,
                R.drawable.chatsdk_st_39, R.drawable.chatsdk_st_40, R.drawable.chatsdk_st_41, R.drawable.chatsdk_st_42,
                R.drawable.chatsdk_st_43, R.drawable.chatsdk_st_44, R.drawable.chatsdk_st_45, R.drawable.chatsdk_st_46,
                R.drawable.chatsdk_st_47, R.drawable.chatsdk_st_48, R.drawable.chatsdk_st_49, R.drawable.chatsdk_st_50};
        public static final int[] stickerSdk = {R.drawable.chatsdk_st_01, R.drawable.chatsdk_st_02,
                R.drawable.chatsdk_st_03, R.drawable.chatsdk_st_04, R.drawable.chatsdk_st_05, R.drawable.chatsdk_st_06,
                R.drawable.chatsdk_st_07, R.drawable.chatsdk_st_08, R.drawable.chatsdk_st_09, R.drawable.chatsdk_st_10,
                R.drawable.chatsdk_st_11, R.drawable.chatsdk_st_12, R.drawable.chatsdk_st_13, R.drawable.chatsdk_st_14,
                R.drawable.chatsdk_st_15, R.drawable.chatsdk_st_16, R.drawable.chatsdk_st_17, R.drawable.chatsdk_st_18,
                R.drawable.chatsdk_st_19, R.drawable.chatsdk_st_20, R.drawable.chatsdk_st_21, R.drawable.chatsdk_st_22,
                R.drawable.chatsdk_st_23, R.drawable.chatsdk_st_24, R.drawable.chatsdk_st_25, R.drawable.chatsdk_st_26,
                R.drawable.chatsdk_st_27, R.drawable.chatsdk_st_28, R.drawable.chatsdk_st_29, R.drawable.chatsdk_st_30,
                R.drawable.chatsdk_st_31, R.drawable.chatsdk_st_32, R.drawable.chatsdk_st_33, R.drawable.chatsdk_st_34,
                R.drawable.chatsdk_st_35, R.drawable.chatsdk_st_36, R.drawable.chatsdk_st_37, R.drawable.chatsdk_st_38,
                R.drawable.chatsdk_st_39, R.drawable.chatsdk_st_40, R.drawable.chatsdk_st_41, R.drawable.chatsdk_st_42,
                R.drawable.chatsdk_st_43, R.drawable.chatsdk_st_44, R.drawable.chatsdk_st_45, R.drawable.chatsdk_st_46,
                R.drawable.chatsdk_st_47, R.drawable.chatsdk_st_48, R.drawable.chatsdk_st_49, R.drawable.chatsdk_st_50};
        public static final int[] stickerEmma = {R.drawable.emma_st_01, R.drawable.emma_st_02,
                R.drawable.emma_st_03, R.drawable.emma_st_04, R.drawable.emma_st_05, R.drawable.emma_st_06,
                R.drawable.emma_st_07, R.drawable.emma_st_08, R.drawable.emma_st_09, R.drawable.emma_st_10, R.drawable.emma_st_11, R.drawable.emma_st_12};
    }

    public static class Backgrounds {
        public static int[] backgroundDefault = {
                R.drawable.chatsdk_bg_chat_0, R.drawable.chatsdk_bg_chat_1, R.drawable.chatsdk_bg_chat_2, R.drawable.chatsdk_bg_chat_3, R.drawable.chatsdk_bg_chat_4, R.drawable.chatsdk_bg_chat_5
        };
    }

    // Call constants
    public static final String SRTP_TX_KEY = "000000000000000000000000000000000000000000000000000000000000";
    public static final String SRTP_RX_KEY = "000000000000000000000000000000000000000000000000000000000000";
    public static final int SRTP_APP_TO_APP = 1;
    public static final int SRTP_CALLOUT = 0;
    public static final int ECHO_CANCELLATION_TAIL = 256;
    public static final int VOLUME = 50;

    // Cyradar
    public static final String CYRADAR_CHECK_BASE_URL = "http://azgram.com/scan/?redirect=";
}
