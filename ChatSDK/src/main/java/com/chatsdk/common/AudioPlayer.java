package com.chatsdk.common;

import java.io.IOException;

import android.content.Context;
import android.media.MediaPlayer;
import android.media.MediaPlayer.OnCompletionListener;
import android.net.Uri;
import android.widget.Toast;

import com.chatsdk.R;

public class AudioPlayer {
	private MediaPlayer mediaPlayer;

	public void stop() {
		if (mediaPlayer != null) {
			mediaPlayer.release();
			mediaPlayer = null;
		}
	}

	public void start(Context context, Uri uri) {
		stop();
		mediaPlayer = new MediaPlayer();

		try {
			mediaPlayer.setDataSource(context, uri);
		} catch (IllegalArgumentException e) {
			Toast.makeText(context, context.getString(R.string.chatsdk_error),
					Toast.LENGTH_LONG).show();
		} catch (SecurityException e) {
			Toast.makeText(context, context.getString(R.string.chatsdk_error),
					Toast.LENGTH_LONG).show();
		} catch (IllegalStateException e) {
			Toast.makeText(context, context.getString(R.string.chatsdk_error),
					Toast.LENGTH_LONG).show();
		} catch (IOException e) {
			e.printStackTrace();
		}

		try {
			mediaPlayer.prepare();
		} catch (IllegalStateException e) {
			Toast.makeText(context, context.getString(R.string.chatsdk_error),
					Toast.LENGTH_LONG).show();
		} catch (IOException e) {
			Toast.makeText(context, context.getString(R.string.chatsdk_error),
					Toast.LENGTH_LONG).show();
		}
		mediaPlayer.start();
		mediaPlayer.setOnCompletionListener(new OnCompletionListener() {

			@Override
			public void onCompletion(MediaPlayer arg0) {
				mediaPlayer.stop();
			}
		});
	}
}
