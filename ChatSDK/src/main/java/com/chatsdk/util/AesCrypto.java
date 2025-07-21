package com.chatsdk.util;

import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import javax.crypto.Cipher;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * 
 * @author Zaider
 */
public class AesCrypto {

	private final SecretKeySpec aesKey2;
	private final IvParameterSpec ivParameterSpec;
	private final Cipher decryptCipher;
	private final Cipher encryptCipher;

	private byte[] key;

	public AesCrypto(byte[] key, byte[] iv) throws InvalidKeyException, NoSuchAlgorithmException,
			NoSuchPaddingException, InvalidAlgorithmParameterException {
		this.key = key;
		aesKey2 = new SecretKeySpec(key, "AES");
		ivParameterSpec = new IvParameterSpec(iv);

		decryptCipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
		decryptCipher.init(Cipher.DECRYPT_MODE, aesKey2, ivParameterSpec);

		encryptCipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
		encryptCipher.init(Cipher.ENCRYPT_MODE, aesKey2, ivParameterSpec);
	}

	public byte[] decrypt(byte[] data) {
		try {
			return decryptCipher.doFinal(data);
		} catch (Exception ex) {
			ex.printStackTrace();
		}
		return null;
	}

	public byte[] encrypt(byte[] data) {
		try {
			return encryptCipher.doFinal(data);
		} catch (Exception ex) {
			ex.printStackTrace();
		}
		return null;
	}

	public static void main(String[] args) throws Exception {
		byte[] key = new byte[32];
		for (int i = 0; i < key.length; i++) {
			key[i] = 9;
		}
		byte[] iv = new byte[16];
		for (int i = 0; i < iv.length; i++) {
			iv[i] = (byte) 200;
		}

		long start = System.currentTimeMillis();

		// AesCrypto aes = new AesCrypto(key, iv);
		//
		// for (int i = 0; i < 5000000; i++) {
		// byte[] encypted = aes.encrypt("DAu Huy".getBytes());
		// byte[] decypted = aes.decrypt(encypted);
		// 12s
		// }

		long time = System.currentTimeMillis() - start;
		System.out.println("time=" + time);
		// System.out.println(new String(decypted));
	}

	public byte[] getKey() {
		return key;
	}

}
