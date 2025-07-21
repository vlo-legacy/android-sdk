package com.chatsdk.util;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import java.util.Random;

/**
 * @author Zaider
 */
public class Util {

    private static Random randomGenerator = new Random();

    public static byte[] randomByteArray(int length) {
        byte[] randomBytes = new byte[length];

        for (int i = 0; i < length; ++i) {
            randomBytes[i] = (byte) randomGenerator.nextInt(255);
        }

        return randomBytes;
    }

    public static byte[] fileToBytes(File file) {
        try {
            FileInputStream ios = new FileInputStream(file);
            int read = 0;
            byte[] bytes = new byte[(int) file.length()];
            byte[] buffer = new byte[4096];
            int total = 0;
            while ((read = ios.read(buffer)) != -1) {
                System.arraycopy(buffer, 0, bytes, total, read);
                total += read;
            }
            try {
                ios.close();
            } catch (Exception ex) {
            }
            return bytes;
        } catch (IOException ex) {
            ex.printStackTrace();
        }
        return null;
    }

    public static String md5(String str) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("MD5");
            byte[] array = md.digest(str.getBytes());
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < array.length; ++i) {
                sb.append(Integer.toHexString((array[i] & 0xFF) | 0x100).substring(1, 3));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException ex) {
            return "";
        }
    }
}
