package com.chatsdk.util;

import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import javax.crypto.Cipher;

/**
 *
 * @author Zaider
 */
public class RsaCrypto {
	
	public static byte[] loadFile(String fileName) {
		try {
			FileInputStream fis = new FileInputStream(fileName);
			ByteArrayOutputStream baos = new ByteArrayOutputStream();

			int theByte = 0;
			while ((theByte = fis.read()) != -1) {
				baos.write(theByte);
			}
			fis.close();

			byte[] keyBytes = baos.toByteArray();
			baos.close();

			return keyBytes;
		} catch (IOException ex) {
			ex.printStackTrace();
		}
		return null;
	}
	
	/**
	 *
	 * @param fileName X509 Encoded file (der file)
	 * @return
	 * @throws Exception
	 */
	public static PublicKey loadPublicKeyFromDerFile(String fileName) throws Exception {
		byte[] keyBytes = loadFile(fileName);

		X509EncodedKeySpec keySpec = new X509EncodedKeySpec(keyBytes);
		KeyFactory keyFactory = KeyFactory.getInstance("RSA");
		PublicKey publicKey = keyFactory.generatePublic(keySpec);
		return publicKey;
	}
	
	/**
	 * Ma hoa voi mode=RSA/ECB/PKCS1Padding
	 *
	 * @param publicKeyBytes X509 Encoded Key
	 * @param data
	 * @return
	 * @throws Exception
	 */
	public static byte[] enc(byte[] publicKeyBytes, byte[] data) throws Exception {
		X509EncodedKeySpec keySpec = new X509EncodedKeySpec(publicKeyBytes);
		KeyFactory keyFactory = KeyFactory.getInstance("RSA");
		PublicKey publicKey = keyFactory.generatePublic(keySpec);

		return enc(publicKey, data);
	}
	
	public static byte[] enc(PublicKey publicKey, byte[] data) throws Exception {
		Cipher cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
		cipher.init(Cipher.ENCRYPT_MODE, publicKey);

		byte[] encypted = cipher.doFinal(data);

		return encypted;
	}

	/**
	 * Giai ma voi mode=RSA/ECB/PKCS1Padding
	 *
	 * @param privateKeyBytes PKCS8 Encoded Key
	 * @param data
	 * @return
	 * @throws Exception
	 */
	public static byte[] dec(byte[] privateKeyBytes, byte[] data) throws Exception {
		PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(privateKeyBytes);
		KeyFactory keyFactory = KeyFactory.getInstance("RSA");
		PrivateKey privateKey = keyFactory.generatePrivate(keySpec);

		return dec(privateKey, data);
	}
	
	public static byte[] dec(PrivateKey privateKey, byte[] data) throws Exception {
		Cipher rsaCipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
		rsaCipher.init(Cipher.DECRYPT_MODE, privateKey);
		byte[] decypted = rsaCipher.doFinal(data);
		return decypted;
	}
}
