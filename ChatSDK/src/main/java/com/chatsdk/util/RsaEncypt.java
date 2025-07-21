
package com.chatsdk.util;


import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;

import javax.crypto.Cipher;

import org.apache.commons.codec.binary.Base64;

/**
 * @author Zaider
 */
public class RsaEncypt {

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

    //AnhTT

    public static String decryptBase64(String privateKeyString, String dataString) throws Exception {
        final Cipher cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");

        privateKeyString = privateKeyString.replace(" ", "");

        byte[] rsaPrivateKeyBytes = Base64.decodeBase64(privateKeyString.getBytes("UTF-8"));
        PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(rsaPrivateKeyBytes);
        KeyFactory kf = KeyFactory.getInstance("RSA");
        PrivateKey generatePrivate = kf.generatePrivate(spec);

        cipher.init(Cipher.DECRYPT_MODE, generatePrivate);
        byte[] ciphertextBytes = Base64.decodeBase64(dataString.getBytes());
        byte[] decryptedBytes = cipher.doFinal(ciphertextBytes);
        String decryptedString = new String(decryptedBytes);

        return decryptedString;
    }

    public static String encryptBase64(String publicKeyString, String dataString) throws Exception {
        byte[] rsaPublicKeyBytes = Base64.decodeBase64(publicKeyString.getBytes("UTF-8"));
        byte[] criptphertext = enc(rsaPublicKeyBytes, dataString.getBytes());
        return android.util.Base64.encodeToString(criptphertext, android.util.Base64.DEFAULT);
    }

}
