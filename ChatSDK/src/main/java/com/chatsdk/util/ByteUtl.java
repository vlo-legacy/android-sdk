package com.chatsdk.util;

import java.nio.ByteBuffer;

/**
 *
 * @author Zaider
 */
public class ByteUtl {

	public static int ilij(byte d, byte c, byte b, byte a) {
		return ((d & 255) << 24) + ((c & 255) << 16) + ((b & 255) << 8) + (a & 255);
	}

	public static int ilIT(byte a) {
		return a & 255;
	}

	//chuyen gia tri int => bytes
	public static byte[] intToBytes(int a) {
		return new byte[]{(byte) ((a >>> 24) & 255), (byte) ((a >>> 16) & 255), (byte) ((a >>> 8) & 255), (byte) (a & 255)};
	}

	//ham chuyen mang 2 bytes sang int
	public static int ili1(byte[] a) {
		return ((a[0] & 255) << 8) + (a[1] & 255);
	}

	//ham chuyen mang 4 bytes sang int
	public static int ilii(byte[] a) {
		return ((a[0] & 255) << 24) + ((a[1] & 255) << 16) + ((a[2] & 255) << 8) + (a[3] & 255);
	}

	public static long bytesToLongForRoom(byte[] a) {
		return ((a[0] & 255) << 56)
				+ ((a[1] & 255) << 48)
				+ ((a[2] & 255) << 40)
				+ ((a[3] & 255) << 32)
				+ ((a[4] & 255) << 24)
				+ ((a[5] & 255) << 16)
				+ ((a[6] & 255) << 8)
				+ ((a[7] & 255) << 0);
	}

	//ham chuyen mang 1 byte sang int
	public static int ilIJ(byte[] a) {
		return a[0] & 255;
	}

	/**
	 * Dinh kem` b vao a
	 *
	 * @param a
	 * @param b
	 * @return
	 */
	public static byte[] appendBytes(byte[] a, byte[] b) {
		byte[] c = new byte[a.length + b.length];
		System.arraycopy(a, 0, c, 0, a.length);
		System.arraycopy(b, 0, c, a.length, b.length);
		return c;
	}

	public static byte[] slice(byte[] src, int start, int end) {
		byte[] c = new byte[end - start];
		System.arraycopy(src, start, c, 0, end - start);
		return c;
	}

	public static byte[] encryptPassword(byte[] publicKey, String rawPassword) {
		byte a = publicKey[0];
		byte[] j = rawPassword.getBytes();//String to byte

		int max = Math.max(publicKey.length - 1, j.length + a);

		byte[] l = new byte[max + 1];
		l[0] = (byte) j.length;

		for (int c = 0; c < max; c++) {
			int h = 17, f = 0;
			if ((c + 1) < publicKey.length) {
				h = publicKey[c + 1];
			}
			if (c >= a && (c - a) < j.length) {
				f = j[c - a];
			}
			l[c + 1] = (byte) (h ^ f);
		}
		return l;
	}

	public static int ilit(byte[] a) {
		return (int) ((a[7] & 255) + (a[6] & 255) * Math.pow(2, 8) + (a[5] & 255) * Math.pow(2, 16) + (a[4] & 255) * Math.pow(2, 24) + (a[3] & 255) * Math.pow(2, 32) + (a[2] & 255) * Math.pow(2, 40) + (a[1] & 255) * Math.pow(2, 48) + (a[0] & 255) * Math.pow(2, 56));
	}

	public static byte[] iliT(long a) {
		return new byte[]{
					(byte) (a / (long) Math.pow(2, 56) & 255),
					(byte) (a / (long) Math.pow(2, 48) & 255),
					(byte) (a / (long) Math.pow(2, 40) & 255),
					(byte) (a / (long) Math.pow(2, 32) & 255),
					(byte) ((a >>> 24) & 255),
					(byte) ((a >>> 16) & 255),
					(byte) ((a >>> 8) & 255),
					(byte) (a & 255)
				};
	}

	public static byte[] longToBytes(long a) {
		return ByteBuffer.allocate(8).putLong(a).array();
	}

	public static long bytesToLong2(byte[] bytes) {
		ByteBuffer buffer = ByteBuffer.allocate(8);
		buffer.put(bytes);
		buffer.compact();
		return buffer.getLong();
	}
}
