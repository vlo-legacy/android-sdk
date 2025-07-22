# Add project specific ProGuard rules here.
# By default, the flags in this file are appended to flags specified
# in C:\Users\Luan Nguyen\AppData\Local\Android\sdk/tools/proguard/proguard-android.txt
# You can edit the include path and order by changing the proguardFiles
# directive in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# Add any project specific keep options here:

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

-dontwarn org.apache.**
-dontwarn org.webrtc.voiceengine.WebRtcAudioTrack
-dontnote android.net.http.*
-dontnote org.apache.commons.codec.**
-dontnote org.apache.http.**

-keep class com.chatsdk.ChatSdkClient { *; }
-keep class com.chatsdk.listener.ChatSdkAuthenticateListener { *; }
-keep class com.chatsdk.listener.ChatSdkConnectListener { *; }
-keep class com.chatsdk.listener.ChatSdkUserListener { *; }
-keep class com.chatsdk.listener.ChatSdkUserPageListener { *; }
-keep class com.chatsdk.listener.ChatSdkBlockListListener { *; }
-keep class com.chatsdk.listener.ChatSdkBlockUserListener { *; }
-keep class com.chatsdk.listener.ChatSdkBlockTypeListener { *; }
-keep class com.chatsdk.listener.ChatSdkKeyboardRecentListener { *; }
-keep class com.chatsdk.listener.ChatSdkTopUpListener { *; }
-keep class com.chatsdk.listener.ChatSdkGroupListener { *; }
-keep class com.chatsdk.listener.ChatSdkChatBackListener { *; }
-keep class com.chatsdk.listener.ChatSdkAppStatusListener { *; }
-keep class com.chatsdk.listener.ChatSdkChargingGetBalanceListener { *; }
-keep class com.chatsdk.listener.ChatSdkCountNotifyListener { *; }
-keep class com.chatsdk.listener.OnGetFriendsByPageListener { *; }
-keep class com.chatsdk.adapter.GroupAdapter { *; }
-keep class com.chatsdk.database.model.Group { *; }
-keep class com.chatsdk.database.model.SpecialChat { *; }
-keep class com.chatsdk.database.model.Conversation { *; }
-keep class com.chatsdk.database.model.IMMessage { *; }
-keep class com.chatsdk.common.Common { *; }
-keep class com.chatsdk.common.Notify { *; }
-keep class com.chatsdk.database.handler.UserHandler { *; }
-keep class com.chatsdk.business.SendPacketBusiness { *; }
-keep class com.chatsdk.common.Utils { *; }
-keep class com.chatsdk.database.model.AzContact { *; }
-keep class com.chatsdk.exception.ChatSdkException
-keep class com.chatsdk.activity.**
-keep class com.chatsdk.AzOptions { *; }
-keep class com.chatsdk.ChatSdkConfig { *; }
-keep class com.chatsdk.ChatSdkConfig$CodeType { *; }
-keep class com.chatsdk.ChatSdkChatMenuFlag { *; }
-keep class com.chatsdk.ChatSdkInstanceIDListenerService
-keep class com.chatsdk.RegistrationIntentService
-keep class com.chatsdk.AzUI { *; }
-keep class com.chatsdk.extralibs.gallery.GunGPhoto { *; }
-keep class com.chatsdk.extralibs.gallery.GunGConfig { *; }
-keep class com.chatsdk.fragment.**
-keep class com.chatsdk.fragment.AzChannelListFragment { *; }
-keep class com.chatsdk.fragment.AzRecentFragment { *; }
-keep class com.chatsdk.fragment.AzConversationFragment { *; }
-keep class com.chatsdk.fragment.AzFavoriteConversationFragmentLiveSupport { *; }
-keep class com.chatsdk.fragment.AzFileFragment { *; }
-keep class com.chatsdk.service.ChatSdkNotificationReceiver { *; }
-keep class com.chatsdk.listener.ChatSdkSyncConversationListener { *; }
-keep class com.chatsdk.listener.ChatSdkSyncMessageListener { *; }
-keep class com.chatsdk.listener.ChatSdkMakeChatGroupListener { *; }
-keep class com.chatsdk.listener.ChatSdkReportSentMessageListener { *; }
-keep class com.chatsdk.listener.ChatSdkMessageListener { *; }
-keep class com.chatsdk.listener.ChatSdkConversationListener { *; }
-keep class com.chatsdk.listener.ChatSdkChangePasswordListener { *; }
-keep class com.chatsdk.listener.ChatSdkConversationLiveSupportListener { *; }
-keep class com.chatsdk.listener.ChatSdkEndSupportListenner { *; }
-keep class com.chatsdk.listener.ChatSdkCallListener { *; }
-keep class com.chatsdk.listener.ChatSdkCallVisitorListenner { *; }
-keep class com.chatsdk.listener.ChatSdkClickNotifyARPUListener { *; }
-keep class com.chatsdk.listener.ChatSdkChargingMobiGoListener { *; }
-keep class com.chatsdk.listener.OnClickLiveSupportListener { *; }
-keep class com.chatsdk.listener.ChatSdkCallFromVisitorListenner { *; }
-keep class com.chatsdk.listener.AZOnClickItemListener { *; }
-keep class com.chatsdk.listener.ChatSdkClickBackCallListener { *; }
-keep class com.chatsdk.** { *; }
-keep class vn.onchat.voip.** { *; }

-keep class com.chatsdk.ChatSdkContact { *; }
-keep class com.chatsdk.ChatSdkMessage { *; }
-keep class com.chatsdk.ChatSdkConversation { *; }

-keep class com.chatsdk.universalimageloader.** { *; }
-keep class org.apache.** { *; }
-keep class org.webrtc.** { *; }
-keep class android.support.** { *; }
-keep class com.google.** { *; }
-keep class com.chatsdk.sephiroth.** { *; }
-keep class com.facebook.** { *; }
-keep class android.media.AudioTrack { *; }

-keepattributes Exceptions,InnerClasses,Signature,Deprecated,SourceFile,LineNumberTable,*Annotation*,EnclosingMethod
-assumenosideeffects class android.util.Log {
    public static *** d(...);
    public static *** w(...);
    public static *** v(...);
    public static *** i(...);
    public static *** e(...);
}