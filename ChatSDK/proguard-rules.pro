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

-keep class com.chatsdk.AzStackClient { *; }
-keep class com.chatsdk.listener.AzStackAuthenticateListener { *; }
-keep class com.chatsdk.listener.AzStackConnectListener { *; }
-keep class com.chatsdk.listener.AzStackUserListener { *; }
-keep class com.chatsdk.listener.AzStackUserPageListener { *; }
-keep class com.chatsdk.listener.AzStackBlockListListener { *; }
-keep class com.chatsdk.listener.AzStackBlockUserListener { *; }
-keep class com.chatsdk.listener.AzStackBlockTypeListener { *; }
-keep class com.chatsdk.listener.AzStackKeyboardRecentListener { *; }
-keep class com.chatsdk.listener.AzStackTopUpListener { *; }
-keep class com.chatsdk.listener.AzStackGroupListener { *; }
-keep class com.chatsdk.listener.AzStackChatBackListener { *; }
-keep class com.chatsdk.listener.AzStackAppStatusListener { *; }
-keep class com.chatsdk.listener.AzStackChargingGetBalanceListener { *; }
-keep class com.chatsdk.listener.AzStackCountNotifyListener { *; }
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
-keep class com.chatsdk.exception.AzStackException
-keep class com.chatsdk.activity.**
-keep class com.chatsdk.AzOptions { *; }
-keep class com.chatsdk.AzStackConfig { *; }
-keep class com.chatsdk.AzStackConfig$CodeType { *; }
-keep class com.chatsdk.AzStackChatMenuFlag { *; }
-keep class com.chatsdk.AzStackInstanceIDListenerService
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
-keep class com.chatsdk.service.AzStackNotificationReceiver { *; }
-keep class com.chatsdk.listener.AzStackSyncConversationListener { *; }
-keep class com.chatsdk.listener.AzStackSyncMessageListener { *; }
-keep class com.chatsdk.listener.AzStackMakeChatGroupListener { *; }
-keep class com.chatsdk.listener.AzStackReportSentMessageListener { *; }
-keep class com.chatsdk.listener.AzStackMessageListener { *; }
-keep class com.chatsdk.listener.AzStackConversationListener { *; }
-keep class com.chatsdk.listener.AzStackChangePasswordListener { *; }
-keep class com.chatsdk.listener.AzStackConversationLiveSupportListener { *; }
-keep class com.chatsdk.listener.AzStackEndSupportListenner { *; }
-keep class com.chatsdk.listener.AzStackCallListener { *; }
-keep class com.chatsdk.listener.AzStackCallVisitorListenner { *; }
-keep class com.chatsdk.listener.AzStackClickNotifyARPUListener { *; }
-keep class com.chatsdk.listener.AzStackChargingMobiGoListener { *; }
-keep class com.chatsdk.listener.OnClickLiveSupportListener { *; }
-keep class com.chatsdk.listener.AzStackCallFromVisitorListenner { *; }
-keep class com.chatsdk.listener.AZOnClickItemListener { *; }
-keep class com.chatsdk.listener.AzStackClickBackCallListener { *; }
-keep class com.chatsdk.** { *; }
-keep class vn.onchat.voip.** { *; }

-keep class com.chatsdk.AzStackContact { *; }
-keep class com.chatsdk.AzStackMessage { *; }
-keep class com.chatsdk.AzStackConversation { *; }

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