package com.chatsdk.service;

import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.IBinder;
import android.util.Log;

import com.chatsdk.common.LocationUtils;
import com.chatsdk.listener.GPSTrackerListener;

public class GPSTracker extends Service implements LocationListener {
	private Context context;
	private GPSTrackerListener gpsTrackerListener;

	// flag check location enable
	private boolean isGPSEnable = false, isNetworkEnable = false;

	// min distant to change update
	private static final long MIN_DISTANCE_CHANGE_FOR_UPDATE = 1;// 0metter
	private static final long MIN_TIME_UPDATE = 30000;// 30second

	private Location location;
	private double latitude, longitude;

	private LocationManager locationManager;

	public GPSTracker(Context context, GPSTrackerListener listener) {
		this.context = context;
		this.gpsTrackerListener = listener;
		getLocation();
	}

	public Location getLocation() {
		try {
			locationManager = (LocationManager) context.getSystemService(LOCATION_SERVICE);

			// getting GPS status
			isGPSEnable = LocationUtils.isGPSProviderEnable();

			// getting network status
			isNetworkEnable = LocationUtils.isNetworkProviderEnable();

			if (!isGPSEnable && !isNetworkEnable) {
				// no network provider is enabled
			} else {
				// First get location from Network Provider
				if (isNetworkEnable) {
					locationManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, MIN_TIME_UPDATE,
							MIN_DISTANCE_CHANGE_FOR_UPDATE, this);
					Log.d("Network", "Network");
					if (locationManager != null) {
						location = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
						if (location != null) {
							latitude = location.getLatitude();
							longitude = location.getLongitude();
						}
					}
				}
				// if GPS Enabled get lat/long using GPS Services
				if (isGPSEnable) {
					if (location == null) {
						locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, MIN_TIME_UPDATE,
								MIN_DISTANCE_CHANGE_FOR_UPDATE, this);
						Log.d("GPS Enabled", "GPS Enabled");
						if (locationManager != null) {
							location = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
							if (location != null) {
								latitude = location.getLatitude();
								longitude = location.getLongitude();
							}
						}
					}
				}

				if (location != null) {
					gpsTrackerListener.onUpdateLocation(location);
				}
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		return location;
	}

	/**
	 * Stop using gps
	 */
	public void stopGPSTracker() {
		if (locationManager != null)
			locationManager.removeUpdates(GPSTracker.this);
	}

	/**
	 * Function to get latitude
	 * */
	public double getLatitude() {
		if (location != null) {
			latitude = location.getLatitude();
		}

		// return latitude
		return latitude;
	}

	/**
	 * Function to get longitude
	 * */
	public double getLongitude() {
		if (location != null) {
			longitude = location.getLongitude();
		}

		// return longitude
		return longitude;
	}

	@Override
	public void onProviderDisabled(String arg0) {
		// TODO Auto-generated method stub

	}

	@Override
	public void onProviderEnabled(String arg0) {
		// TODO Auto-generated method stub

	}

	@Override
	public void onStatusChanged(String arg0, int arg1, Bundle arg2) {
		// TODO Auto-generated method stub

	}

	@Override
	public void onLocationChanged(Location location) {
		gpsTrackerListener.onUpdateLocation(location);
	}

	@Override
	public IBinder onBind(Intent arg0) {
		// TODO Auto-generated method stub
		return null;
	}

}
