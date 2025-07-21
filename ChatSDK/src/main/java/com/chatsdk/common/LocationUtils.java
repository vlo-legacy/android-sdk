package com.chatsdk.common;

import android.content.Context;
import android.location.LocationManager;

import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.GooglePlayServicesUtil;

public class LocationUtils {
	/**
	 * Check mobile turn on/off gps
	 */
	public static boolean isLocationAccessAvailable() {
		LocationManager locationManager = null;
		boolean gps_enabled = false;
		boolean network_enabled = false;
		if (locationManager == null)
			locationManager = (LocationManager) Common.context
					.getSystemService(Context.LOCATION_SERVICE);
		try {
			gps_enabled = locationManager
					.isProviderEnabled(LocationManager.GPS_PROVIDER);
		} catch (Exception ex) {
		}
		try {
			network_enabled = locationManager
					.isProviderEnabled(LocationManager.NETWORK_PROVIDER);
		} catch (Exception ex) {
		}
		return gps_enabled || network_enabled;
	}

	/**
	 * check gps_provider enable
	 */
	public static boolean isGPSProviderEnable() {
		LocationManager locationManager = null;
		boolean gps_enabled = false;
		if (locationManager == null)
			locationManager = (LocationManager) Common.context
					.getSystemService(Context.LOCATION_SERVICE);
		try {
			gps_enabled = locationManager
					.isProviderEnabled(LocationManager.GPS_PROVIDER);
		} catch (Exception ex) {
		}
		return gps_enabled;
	}

	/**
	 * check network_provider enable
	 */
	public static boolean isNetworkProviderEnable() {
		LocationManager locationManager = null;
		boolean network_enabled = false;
		if (locationManager == null)
			locationManager = (LocationManager) Common.context
					.getSystemService(Context.LOCATION_SERVICE);
		try {
			network_enabled = locationManager
					.isProviderEnabled(LocationManager.NETWORK_PROVIDER);
		} catch (Exception ex) {
		}
		return network_enabled;
	}

	/**
	 * Kiem tra goi google_play_service
	 */
	public static boolean servicesConnected(Context context) {
		// Check that Google Play services is available
		int resultCode = GooglePlayServicesUtil
				.isGooglePlayServicesAvailable(context);

		// If Google Play services is available
		if (ConnectionResult.SUCCESS == resultCode) {
			// Continue
			return true;
			// Google Play services was not available for some reason
		} else {
			return false;
		}
	}
}
