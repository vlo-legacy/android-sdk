package com.chatsdk.fragment;

import android.os.Bundle;
import androidx.fragment.app.Fragment;
import android.view.View;
import android.view.View.OnClickListener;

import com.chatsdk.AzStackClient;

public class MFragment extends Fragment implements OnClickListener {

	private ProgressDialogFragment progressDialogFragment;

	public MFragment() {

	}

	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
	}

	public void onClick(View view) {

	}

	public void showProgressDialog(String message) {
		try {
			progressDialogFragment = ProgressDialogFragment.newInstance(null, message);
			progressDialogFragment.show(getFragmentManager(), AzStackClient.getInstance().getAppName());
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void dismissProgressDialog() {
		try {
			if (progressDialogFragment != null)
				progressDialogFragment.dismiss();
		} catch (Exception ex) {
			ex.printStackTrace();
		}
	}
}
