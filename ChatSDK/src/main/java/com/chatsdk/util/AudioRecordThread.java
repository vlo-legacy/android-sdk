package com.chatsdk.util;

import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.MediaRecorder.AudioSource;
import android.util.Log;

public class AudioRecordThread extends Thread {

	private static boolean running = false;
	private static AudioRecordThread thread;

	/**
	 * Give the thread high priority so that it's not canceled unexpectedly, and
	 * start it
	 */
	public static AudioRecordThread getInstance() {
		if (thread == null) {
			thread = new AudioRecordThread();
			android.os.Process
					.setThreadPriority(android.os.Process.THREAD_PRIORITY_URGENT_AUDIO);
		}
		return thread;
	}

	@Override
	public void run() {
		Log.i("Audio", "Running Audio Thread");
		AudioRecord recorder = null;
		short[] buffer = new short[160];

		/*
		 * Initialize buffer to hold continuously recorded audio data, start
		 * recording, and start playback.
		 */
		try {
			int N = AudioRecord
					.getMinBufferSize(8000, AudioFormat.CHANNEL_IN_MONO,
							AudioFormat.ENCODING_PCM_16BIT);
			recorder = new AudioRecord(AudioSource.MIC, 8000,
					AudioFormat.CHANNEL_IN_MONO,
					AudioFormat.ENCODING_PCM_16BIT, N * 10);
			recorder.startRecording();
			/*
			 * Loops until something outside of this thread stops it. Reads the
			 * data from the recorder and writes it to the audio track for
			 * playback.
			 */
			while (running) {
				N = recorder.read(buffer, 0, buffer.length);

				// Send audio data
			}
		} catch (Throwable x) {
			Log.w("Audio", "Error reading voice audio", x);
		}
		/*
		 * Frees the thread's resources after the loop completes so that it can
		 * be run again
		 */
		finally {
			recorder.stop();
			recorder.release();
		}
	}

	/**
	 * Called from outside of the thread in order to stop the recording/playback
	 * loop
	 */
	public static void cancel() {
		running = false;
	}
}
