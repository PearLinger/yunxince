package com.yunxince.intelligentsoul.common.util;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class FolderHash {

    public static String calculateFolderHash(File folder) throws NoSuchAlgorithmException, IOException {
        if (!folder.isDirectory()) {
            throw new IllegalArgumentException("Provided file is not a directory.");
        }

        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        updateDigestWithFolder(folder, digest);

        byte[] hashBytes = digest.digest();
        return bytesToHex(hashBytes);
    }

    private static void updateDigestWithFolder(File folder, MessageDigest digest) throws IOException {
        File[] files = folder.listFiles();
        if (files == null) {
            return;
        }

        // Sort files to ensure consistent hash calculation
        java.util.Arrays.sort(files);

        for (File file : files) {
            if (file.isDirectory()) {
                updateDigestWithFolder(file, digest);
            } else {
                updateDigestWithFile(file, digest);
            }
        }
    }

    private static void updateDigestWithFile(File file, MessageDigest digest) throws IOException {
        try (FileInputStream fis = new FileInputStream(file)) {
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = fis.read(buffer)) != -1) {
                digest.update(buffer, 0, bytesRead);
            }
        }
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder hexString = new StringBuilder();
        for (byte b : bytes) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }
        return hexString.toString();
    }

    public static void main(String[] args) {
        try {
            File folder = new File("C:\\Users\\tangsq\\Desktop\\yxc\\yunzice1\\IntelligentSoul-Backend\\intelligent-soul");
            String folderHash = calculateFolderHash(folder);
            System.out.println("Folder Hash: " + folderHash);
        } catch (NoSuchAlgorithmException | IOException e) {
            e.printStackTrace();
        }
    }

}
