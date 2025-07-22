package com.chatsdk.activity;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationManager;
import android.os.AsyncTask;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.chatsdk.AzUI;
import com.chatsdk.R;
import com.chatsdk.business.RoomManager;
import com.chatsdk.business.UserManager;
import com.chatsdk.common.CallBack;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.DataHandler;
import com.chatsdk.common.DateTimeUtils;
import com.chatsdk.common.Utils;
import com.chatsdk.database.model.AzContact;
import com.chatsdk.database.model.Conversation;
import com.chatsdk.database.model.Group;
import com.chatsdk.database.model.IMMessage;
import com.chatsdk.view.dialog.AzDialog;
import com.chatsdk.view.dialog.AzDialog.BtnDialogListener;
import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.api.GoogleApiClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.GoogleMap.OnCameraChangeListener;
import com.google.android.gms.maps.GoogleMapOptions;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.UiSettings;
import com.google.android.gms.maps.model.CameraPosition;
import com.google.android.gms.maps.model.LatLng;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.FragmentTransaction;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;


public class SendLocationActivity extends CusActionbarActivity implements GoogleApiClient.ConnectionCallbacks,
        GoogleApiClient.OnConnectionFailedListener, CallBack {
    private SupportMapFragment mMapFragment;
    private GoogleMap mMap;
    private static final String MAP_FRAGMENT_TAG = "map";
    private GoogleApiClient mGoogleApiClient;
    // private static final String TAG = Constant.SERVICE_NAME;
    private double latitude = 0;
    private double longitude = 0;
    private boolean isConnected = false;
    private int userId = 0;
    private String mAddress = "";
    private UiSettings mSettings;
    private TextView tvAddress;
    private ImageView btnCurrentLocation;
    private Location currentLocation;

    private int chatType = Constant.CHAT_TYPE_PRIVATE;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.chatsdk_activity_send_location);

        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            userId = extras.getInt(Constant.USER_ID);
            chatType = extras.getInt(Constant.CHAT_TYPE, Constant.CHAT_TYPE_PRIVATE);
        } else if (savedInstanceState != null) {
            userId = savedInstanceState.getInt(Constant.USER_ID);
            chatType = savedInstanceState.getInt(Constant.CHAT_TYPE, Constant.CHAT_TYPE_PRIVATE);
        }

        getSupportActionBar().setTitle(R.string.chatsdk_send_location);

        tvAddress = (TextView) findViewById(R.id.tv_address);
        btnCurrentLocation = (ImageView) findViewById(R.id.btn_current_location);
        btnCurrentLocation.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View arg0) {
                if (mMap != null && currentLocation != null) {
                    CameraPosition cameraPosition = new CameraPosition.Builder()
                            .target(new LatLng(currentLocation.getLatitude(), currentLocation.getLongitude()))
                            .zoom(mMap.getCameraPosition().zoom).build();
                    mMap.animateCamera(CameraUpdateFactory.newCameraPosition(cameraPosition));
                }
            }
        });

        mMapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentByTag(MAP_FRAGMENT_TAG);

        if (mMapFragment == null) {
            GoogleMapOptions options = new GoogleMapOptions();
            options.useViewLifecycleInFragment(true);
            mMapFragment = SupportMapFragment.newInstance(options);

            // Then we add it using a FragmentTransaction.
            FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();
            fragmentTransaction.add(R.id.v_map, mMapFragment, MAP_FRAGMENT_TAG);
            fragmentTransaction.commit();
        }

        mGoogleApiClient = new GoogleApiClient.Builder(this).addConnectionCallbacks(this)
                .addOnConnectionFailedListener(this).addApi(LocationServices.API).build();
    }

    @Override
    protected void onStart() {
        super.onStart();
        setupMap();
        // Get my location
        if (isLocationAccessAvailable()) {
            mGoogleApiClient.connect();
        } else {
            AzDialog dialog = new AzDialog(SendLocationActivity.this);
            dialog.setContent(getString(R.string.chatsdk_location_content));
            dialog.setNegative(getString(R.string.chatsdk_cancel), new BtnDialogListener() {

                @Override
                public void onClick() {
                    finish();
                }
            });
            dialog.setPositive(getString(R.string.chatsdk_ok), new AzDialog.BtnDialogListener() {
                @Override
                public void onClick() {
                    startActivity(new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS));
                }
            });
            dialog.setCanceledOnTouchOutside(true);
            dialog.show();
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (mGoogleApiClient.isConnected()) {
            mGoogleApiClient.disconnect();
        }
    }

    @Override
    public void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(Constant.USER_ID, userId);
        outState.putInt("chatType", chatType);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.chatsdk_menu_send, menu);
        MenuItem sendItem = menu.findItem(R.id.chatsdk_menu_send);
        PorterDuffColorFilter greyFilter = new PorterDuffColorFilter(AzUI.getInstance(this).getIconColor(), PorterDuff.Mode.MULTIPLY);
        sendItem.getIcon().setColorFilter(greyFilter);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int menuItemId = item.getItemId();
        if (menuItemId == android.R.id.home) {
            onBackPressed();
        } else if (menuItemId == R.id.chatsdk_menu_send) {
            if (Utils.checkNetwork(getBaseContext())) {
                if (!isConnected || currentLocation == null) {
                    Toast toast = Toast.makeText(getBaseContext(), getString(R.string.chatsdk_not_get_location),
                            Toast.LENGTH_SHORT);
                    toast.show();
                } else {
                    saveLocation();
                }
            } else {
                Toast.makeText(getBaseContext(), R.string.chatsdk_no_connection, Toast.LENGTH_LONG).show();
            }
        }
        return true;
    }

    private void setupMap() {
        if (mMap == null) {
            mMapFragment.getMapAsync(new OnMapReadyCallback() {
                @Override
                public void onMapReady(GoogleMap googleMap) {
                    mMap = googleMap;
                    if (mMap != null) {
                        mMap.setMyLocationEnabled(false);
                        mSettings = mMap.getUiSettings();
                        mSettings.setMyLocationButtonEnabled(true);
                        mSettings.setZoomControlsEnabled(false);

                        mMap.setOnCameraChangeListener(new OnCameraChangeListener() {

                            @Override
                            public void onCameraChange(CameraPosition pos) {
                                tvAddress.setVisibility(View.GONE);
                                latitude = pos.target.latitude;
                                longitude = pos.target.longitude;
                                if (Geocoder.isPresent()) {
                                    (new GetAddressTask(SendLocationActivity.this)).execute(pos.target.latitude,
                                            pos.target.longitude);
                                }
                            }
                        });
                    }
                }
            });
        }
    }

    @Override
    public void onConnectionFailed(ConnectionResult arg0) {

    }

    @Override
    public void onConnectionSuspended(int i) {
        mGoogleApiClient.connect();
    }

    @Override
    public void onConnected(Bundle arg0) {
        isConnected = true;
        // Get the current location
        currentLocation = LocationServices.FusedLocationApi.getLastLocation(mGoogleApiClient);
        if (currentLocation != null) {
            latitude = currentLocation.getLatitude();
            longitude = currentLocation.getLongitude();
            if (mMap != null) {
                CameraPosition cameraPosition = new CameraPosition.Builder()
                        .target(new LatLng(currentLocation.getLatitude(), currentLocation.getLongitude())).zoom(14f)
                        .build();
                mMap.animateCamera(CameraUpdateFactory.newCameraPosition(cameraPosition));
            }
        }
    }

    private boolean isLocationAccessAvailable() {
        LocationManager lm = null;
        boolean gps_enabled = false;
        boolean network_enabled = false;
        if (lm == null)
            lm = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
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

    // /**
    // * Verify that Google Play services is available before making a request.
    // *
    // * @return true if Google Play services is available, otherwise false
    // */
    // private boolean servicesConnected() {
    // // Check that Google Play services is available
    // int resultCode =
    // GooglePlayServicesUtil.isGooglePlayServicesAvailable(this);
    //
    // // If Google Play services is available
    // if (ConnectionResult.SUCCESS == resultCode) {
    // // Continue
    // return true;
    // // Google Play services was not available for some reason
    // } else {
    // // Display an error dialog
    // Dialog dialog = GooglePlayServicesUtil.getErrorDialog(resultCode, this,
    // 0);
    // if (dialog != null) {
    // ErrorDialogFragment errorFragment = new ErrorDialogFragment();
    // errorFragment.setDialog(dialog);
    // errorFragment.show(getSupportFragmentManager(), TAG);
    // }
    // return false;
    // }
    // }

    /**
     * Define a DialogFragment to display the error dialog generated in
     * showErrorDialog.
     */
    public static class ErrorDialogFragment extends DialogFragment {

        // Global field to contain the error dialog
        private Dialog mDialog;

        /**
         * Default constructor. Sets the dialog field to null
         */
        public ErrorDialogFragment() {
            super();
            mDialog = null;
        }

        /**
         * Set the dialog to display
         *
         * @param dialog An error dialog
         */
        public void setDialog(Dialog dialog) {
            mDialog = dialog;
        }

        /*
         * This method must return a Dialog to the DialogFragment.
         */
        @Override
        public Dialog onCreateDialog(Bundle savedInstanceState) {
            return mDialog;
        }
    }

    private class GetAddressTask extends AsyncTask<Double, Void, String> {
        private Context mContext;
        private int count = 0;

        public GetAddressTask(Context context) {
            super();
            mContext = context;
        }

        /**
         * Get a Geocoder instance, get the latitude and longitude look up the
         * address, and return it
         *
         * @return A string containing the address of the current location, or
         * an empty string if no address can be found, or an error
         * message
         * @params params One or more Location objects
         */
        @Override
        protected String doInBackground(Double... params) {
            Geocoder geocoder = new Geocoder(mContext, Locale.getDefault());
            // Get the current location from the input parameter list
            double latitude = params[0];
            double longitude = params[1];
            // Create a list to contain the result address
            List<Address> addresses = null;
            while (count < 3) {
                try {
                    /*
                     * Return 1 address.
					 */
                    addresses = geocoder.getFromLocation(latitude, longitude, 1);
                    break;
                } catch (Exception ex) {
                    count++;
                }
            }
            // If the reverse geocode returned an address
            if (addresses != null && addresses.size() > 0) {
                /*
                 * Format the first line of address (if available), city, and
				 * country name.
				 */

                String strAddress = addresses.get(0).getAddressLine(0);
                String city = addresses.get(0).getAddressLine(1);
                String country = addresses.get(0).getAddressLine(2);

                String addressText = String.format("%s,%s,%s",
                        // If there's a street address, add it
                        strAddress, city, country);
                // Return the text
                return addressText;
            } else {
                return "";
            }
        }

        @Override
        protected void onPostExecute(String address) {
            mAddress = address;
            tvAddress.setVisibility(View.VISIBLE);
            tvAddress.setText(mAddress);
        }
    }

    private void saveLocation() {
        Object[] params = new Object[1];
        DataHandler handler = new DataHandler(this, this);
        handler.execute(params);
    }

    private IMMessage doSaveLocation() {
        // Save message
        Date date = new Date();
        SimpleDateFormat format = new SimpleDateFormat(Constant.DATETIME_FORMAT);
        String strTime = format.format(date);

        mAddress.trim();
        if (mAddress == null || mAddress.equals("")) {
            mAddress = "Lat: " + String.format("%.2f", Double.parseDouble(String.valueOf(latitude))) + "-" + "Long: "
                    + String.format("%.2f", Double.parseDouble(String.valueOf(longitude)));
        } else {
        }
        IMMessage imMessage = new IMMessage(Common.userId, userId, mAddress, strTime, Constant.TYPE_LOCATION_SENT,
                chatType);
        if (chatType == Constant.CHAT_TYPE_PRIVATE || chatType == Constant.CHAT_TYPE_GROUP ||
                chatType == Constant.CHAT_TYPE_BROADCAST) {
            imMessage.setMsgId(++Common.messageId);
            if (chatType == Constant.CHAT_TYPE_GROUP ||
                    chatType == Constant.CHAT_TYPE_BROADCAST) {
                Group group = Common.userDb.getGroupByGroupId(userId);
                if (group != null && group.getUsers() != null) {
                    Common.messageId += group.getUsers().size();
                }
            }
            if (chatType == Constant.CHAT_TYPE_BROADCAST) {
                imMessage.setBroadcastId(userId);
            }
        } else if (chatType == Constant.CHAT_TYPE_ROOM) {
            imMessage.setMsgId(RoomManager.getInstance().getTmpMessageId());
        }
        imMessage.setState(Constant.MESSAGE_SENDING);
        imMessage.setIsRead(Constant.MESSAGE_READ);
        // imMessage.setPath(filePath);
        imMessage.setShortDate(DateTimeUtils.getTime(date));
        imMessage.setLatitude(String.valueOf(latitude));
        imMessage.setLongitude(String.valueOf(longitude));
        imMessage.setSenderId(Common.userId);
        imMessage.setAddress(mAddress);
        imMessage.setCreated(date.getTime());

        int conId = 0;
        Conversation conversation = null;
        if (chatType == Constant.CHAT_TYPE_PRIVATE || chatType == Constant.CHAT_TYPE_GROUP ||
                chatType == Constant.CHAT_TYPE_BROADCAST)
            conversation = Common.messageDb.getConversationByUserId(userId, chatType);
        else if (chatType == Constant.CHAT_TYPE_ROOM)
            conversation = RoomManager.getInstance().conversation;
        boolean isExist;
        if (conversation != null) {
            isExist = true;
            conId = conversation.getId();
        } else {
            isExist = false;
            conversation = new Conversation();
        }
        conversation.setUserId(userId);
        if (chatType == Constant.CHAT_TYPE_PRIVATE)
            conversation.setText(imMessage.getText());
        else
            conversation.setText(UserManager.getInstance().getContactUserId(Common.userId) + ": " + imMessage.getText());
        conversation.setDatetime(imMessage.getDatetime());
        conversation.setType(Constant.TYPE_LOCATION_SENT);
        conversation.setChatType(chatType);
        conversation.setLastMsgId(imMessage.getMsgId());
        conversation.setMsgType(Constant.CON_MSG_SEND);
        conversation.setShortDate(Utils.getConversationTime(imMessage.getDatetime(), this));
        conversation.setState(Constant.MESSAGE_SENDING);
        AzContact contact = UserManager.getInstance().getContactUserId(userId);
        if (contact != null) {
            String name = contact.getName();
            conversation.setName(name);
            conversation.setAvatar(contact.getAvatar());
        }
        if (chatType == Constant.CHAT_TYPE_PRIVATE || chatType == Constant.CHAT_TYPE_GROUP || chatType == Constant.CHAT_TYPE_BROADCAST) {
            if (isExist) {
                Common.messageDb.updateConversation(conversation);
            } else {
                conId = Common.messageDb.insertConversation(conversation);
            }

            imMessage.setConversationId(conId);
            int id = Common.messageDb.insertMessage(imMessage);
            imMessage.setId(id);
        }

        return imMessage;
    }

    private void doneSaveLocation(IMMessage imMessage) {
        Intent intent = new Intent();
        intent.putExtra("message", imMessage);
        setResult(RESULT_OK, intent);
        finish();
    }

    @Override
    public void start() {
        showProgressDialog(R.string.chatsdk_sending);
    }

    @Override
    public void doWork(Object... params) {
        IMMessage imMessage = doSaveLocation();
        params[0] = imMessage;
    }

    @Override
    public void end(Object[] params) {
        dismissProgressDialog();
        IMMessage imMessage = (IMMessage) params[0];
        doneSaveLocation(imMessage);
    }
}
