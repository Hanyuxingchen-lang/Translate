package com.example.translate;

import android.content.Context;
import android.os.Environment;
import android.util.Log;

import com.google.gson.Gson;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class ExternalAccountUtil {
    private static final String TAG = "ExternalAccountUtil";
    private static final String ACCOUNT_FILE = "translate_account.json";
    private static final String ENCRYPT_KEY = "translate_2026";

    // MD5加密（不变）
    public static String encrypt(String content) {
        try {
            String saltContent = content + ENCRYPT_KEY;
            MessageDigest md5 = MessageDigest.getInstance("MD5");
            byte[] bytes = md5.digest(saltContent.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
            return content;
        }
    }

    // ======================== 核心：保存账号（含头像、登录状态） ========================
    public static void saveAccount(Context context, Account account) {
        if (!Environment.getExternalStorageState().equals(Environment.MEDIA_MOUNTED)) {
            Log.e(TAG, "外部存储不可用");
            return;
        }

        File externalDir = context.getExternalFilesDir(null);
        if (externalDir == null) {
            Log.e(TAG, "外部存储目录为空");
            return;
        }

        // 注意：只在注册/首次设置时加密，避免重复加密
        if (!account.isPasswordEncrypted()) {
            account.setPassword(encrypt(account.getPassword()));
            account.setPasswordEncrypted(true); // 标记已加密
        }

        String json = new Gson().toJson(account);
        File accountFile = new File(externalDir, ACCOUNT_FILE);

        try (FileOutputStream fos = new FileOutputStream(accountFile)) {
            fos.write(json.getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // ======================== 读取账号（不变，只兼容新字段） ========================
    public static Account getAccount(Context context) {
        if (!Environment.getExternalStorageState().equals(Environment.MEDIA_MOUNTED)) {
            return null;
        }

        File externalDir = context.getExternalFilesDir(null);
        if (externalDir == null) return null;

        File accountFile = new File(externalDir, ACCOUNT_FILE);
        if (!accountFile.exists()) return null;

        try (FileInputStream fis = new FileInputStream(accountFile)) {
            byte[] bytes = new byte[(int) accountFile.length()];
            fis.read(bytes);
            String json = new String(bytes, StandardCharsets.UTF_8);
            return new Gson().fromJson(json, Account.class);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    // ======================== 删除账号（不变） ========================
    public static void deleteAccount(Context context) {
        File externalDir = context.getExternalFilesDir(null);
        if (externalDir == null) return;
        File accountFile = new File(externalDir, ACCOUNT_FILE);
        if (accountFile.exists()) accountFile.delete();
    }

    // ======================== 验证密码（不变） ========================
    public static boolean verifyPassword(String inputPwd, String savedEncryptedPwd) {
        return encrypt(inputPwd).equals(savedEncryptedPwd);
    }

    // ======================== 新增：退出登录（只改状态，不删文件） ========================
    public static void logout(Context context) {
        Account account = getAccount(context);
        if (account != null) {
            account.setLogin(false);
            saveAccount(context, account);
        }
    }
}