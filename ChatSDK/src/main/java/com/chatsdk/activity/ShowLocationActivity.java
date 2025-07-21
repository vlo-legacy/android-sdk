package com.chatsdk.activity;


import android.os.Bundle;
import androidx.fragment.app.FragmentTransaction;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import com.chatsdk.R;
import com.chatsdk.common.Constant;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.GoogleMapOptions;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.UiSettings;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.CameraPosition;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;

public class ShowLocationActivity extends CusActionbarActivity {
    private SupportMapFragment mMapFragment;
    private GoogleMap googleMap;
    private static final String MAP_FRAGMENT_TAG = "map";
    private String latitude = "";
    private String longitude = "";
    private UiSettings mSettings;
    private String mAddress = "";

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.azstack_activity_show_location);

        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            latitude = extras.getString(Constant.LATITUDE);
            longitude = extras.getString(Constant.LONGITUDE);
            mAddress = extras.getString(Constant.ADDRESS);
        } else if (savedInstanceState != null) {
            latitude = savedInstanceState.getString(Constant.LATITUDE);
            longitude = savedInstanceState.getString(Constant.LONGITUDE);
            mAddress = savedInstanceState.getString(Constant.ADDRESS);
        }

        initActionBar();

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
    }

    private void initActionBar() {
        getSupportActionBar().setTitle(R.string.chatsdk_location);
    }

    @Override
    public void onResume() {
        super.onResume();
        setupMap();
    }

    @Override
    public void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(Constant.LATITUDE, latitude);
        outState.putString(Constant.LONGITUDE, longitude);
        outState.putString(Constant.ADDRESS, mAddress);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                finish();
                break;
            default:
                return super.onOptionsItemSelected(item);
        }
        return true;
    }

    private void setupMap() {
        if (googleMap == null) {
            mMapFragment.getMapAsync(new OnMapReadyCallback() {
                @Override
                public void onMapReady(GoogleMap googleMap) {
                    if (googleMap != null) {
                        googleMap.setMyLocationEnabled(false);
                        mSettings = googleMap.getUiSettings();
                        mSettings.setMyLocationButtonEnabled(true);
                        mSettings.setZoomControlsEnabled(false);

                        Marker marker = googleMap.addMarker(new MarkerOptions()
                                .position(new LatLng(Double.parseDouble(latitude), Double.parseDouble(longitude)))
                                .icon(BitmapDescriptorFactory.fromResource(R.drawable.azstack_ic_marker)).title(mAddress));
                        marker.showInfoWindow();

                        CameraPosition cameraPosition = new CameraPosition.Builder()
                                .target(new LatLng(Double.parseDouble(latitude), Double.parseDouble(longitude))).zoom(14f)
                                .build();
                        googleMap.animateCamera(CameraUpdateFactory.newCameraPosition(cameraPosition));

                        googleMap.setInfoWindowAdapter(new GoogleMap.InfoWindowAdapter() {

                            @Override
                            public View getInfoWindow(Marker marker) {
                                View v = getLayoutInflater().inflate(R.layout.azstack_marker_infowindow, null);
                                TextView title = (TextView) v.findViewById(R.id.tv_address);
                                title.setText(marker.getTitle());
                                return v;
                            }

                            @Override
                            public View getInfoContents(Marker marker) {
                                return null;
                            }
                        });
                    }
                }
            });
        }
    }

    @Override
    public void onStart() {
        super.onStart();
    }

    @Override
    public void onStop() {
        super.onStop();
    }
}
