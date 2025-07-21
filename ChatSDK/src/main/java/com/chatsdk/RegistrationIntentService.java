package com.chatsdk;

import android.app.IntentService;
import android.content.Intent;
import android.util.Log;

import com.chatsdk.gcm.ServerUtilities;
import com.google.android.gms.gcm.GoogleCloudMessaging;
import com.google.android.gms.iid.InstanceID;

/**
 * Created by Luan Nguyen on 7/6/2015.
 */
public class RegistrationIntentService extends IntentService {

    private static final String TAG = "RegIntentService";

    public RegistrationIntentService() {
        super(TAG);
    }

    @Override
    protected void onHandleIntent(Intent intent) {
        try {
            synchronized (TAG) {
                InstanceID instanceID = InstanceID.getInstance(this);
                String token = instanceID.getToken(
                        AzStackClient.getInstance().getOptions().getGoogleCloudMessagingId(),
                        GoogleCloudMessaging.INSTANCE_ID_SCOPE, null);
                String bundleId = getPackageName();
                ServerUtilities.register(this, token, bundleId);
            }
        } catch (Exception e) {
            Log.d(TAG, "Failed to complete token refresh", e);
        }
    }
}
