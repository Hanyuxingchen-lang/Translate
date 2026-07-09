package com.example.translate.api;

import com.google.gson.Gson;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class TranslateApi {
    // 替换为你的百度翻译API AppID和密钥
    private static final String APP_ID = "20251121002502741";
    private static final String SECRET_KEY = "ktPRJWgP0dMdQhhkrxqV";

    // 语言映射（百度翻译API标准）
    public static String getLangCode(String language) {
        switch (language) {
                case "汉语":
                    return "zh"; // 百度API：zh = 中文
                case "英语":
                    return "en"; // 百度API：en = 英语
                case "法语":
                    return "fra"; // 百度API：fra = 法语
                case "俄语":
                    return "ru"; // 百度API：ru = 俄语
                case "自动识别":
                    return "auto"; // 自动识别源语言（推荐）
                default:
                    return "zh"; // 默认中文
            }
    }

    // 翻译方法（子线程调用）
    public static String translate(String text, String fromLang, String toLang) {
        // 边界校验：文本为空直接返回
        if (text == null || text.trim().isEmpty()) {
            return "翻译失败：请输入要翻译的文本";
        }
        try {
            String from = getLangCode(fromLang);
            String to = getLangCode(toLang);
            // 关键：盐值必须唯一且一致！只生成一次
            long salt = System.currentTimeMillis();
            // 拼接签名原文：APP_ID + 翻译文本 + 盐值 + 密钥
            // 3. 签名生成：text取前20个字符（百度官方要求）
            String textForSign = text.length() > 20 ? text.substring(0, 20) : text;
            String signSource = APP_ID + text + salt + SECRET_KEY;
            String sign = MD5(signSource);
            // 校验签名：为空则返回失败
            if (sign.isEmpty()) {
                return "翻译失败：签名生成失败";
            }
            // 4. 拼接正确的请求URL（核心修复：百度翻译API正确域名）
            // 注意：所有参数必须单独URL编码，避免拼接错误
            String encodedText = URLEncoder.encode(text, StandardCharsets.UTF_8.name());
            String encodedSalt = URLEncoder.encode(String.valueOf(salt), StandardCharsets.UTF_8.name());
            String encodedSign = URLEncoder.encode(sign, StandardCharsets.UTF_8.name());

            // 拼接请求URL（用同一个salt）
            String url = "https://fanyi-api.baidu.com/api/trans/vip/translate?" +
                    "q=" + encodedText +
                    "&from=" + from +
                    "&to=" + to +
                    "&appid=" + APP_ID +
                    "&salt=" + encodedSalt +
                    "&sign=" + encodedSign;

            // 发送请求
            HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
            conn.setRequestMethod("GET");
            // 新增：设置超时时间，避免网络问题
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);
            conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64)"); // 新增：模拟浏览器请求
            conn.setRequestProperty("Charset", "UTF-8");

            // 6. 校验响应码
            int responseCode = conn.getResponseCode();
            if (responseCode != 200) {
                // 读取错误响应，方便排查
                BufferedReader errorReader = new BufferedReader(new InputStreamReader(conn.getErrorStream(), StandardCharsets.UTF_8));
                StringBuilder errorSb = new StringBuilder();
                String errorLine;
                while ((errorLine = errorReader.readLine()) != null) {
                    errorSb.append(errorLine);
                }
                errorReader.close();
                return "翻译失败：响应码=" + responseCode + "，错误信息=" + errorSb.toString();
            }

            //7.读取响应
            BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            reader.close();
            conn.disconnect();

            // 8.解析Json响应
            Gson gson = new Gson();
            TranslateResponse result = gson.fromJson(response.toString(), TranslateResponse.class);

            // 9.校验API返回结果
            if (result == null) {
                return "翻译失败：API返回空数据";
            }
            // 修复：数组用length判断长度，用[0]访问元素
            if (result.getError_code() == 0 && result.getTrans_result() != null && result.getTrans_result().length > 0) {
                return result.getTrans_result()[0].getDst(); // 返回翻译结果
            } else {
                String errorMsg = result.getError_msg() == null ? "未知错误" : result.getError_msg();
                System.out.println("百度翻译错误：code=" + result.getError_code() + "，msg=" + errorMsg);
                return "翻译失败：" + errorMsg;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "翻译异常：" + e.getMessage();
        }
    }

    // MD5加密（修复字符集问题）
    private static String MD5(String s) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("MD5");
            byte[] bytes = md.digest(s.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b)); // 小写MD5（百度要求）
            }
            return sb.toString();
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }

    // 百度翻译API响应实体类（必须匹配返回格式）
    public static class TranslateResponse {
        private int error_code; // 错误码：0=成功
        private String error_msg; // 错误信息
        private TransResult[] trans_result; // 翻译结果
        // Getter方法
        public int getError_code() {
            return error_code;
        }
        public String getError_msg() {
            return error_msg;
        }
        public TransResult[] getTrans_result() {
            return trans_result;
        }
        // 翻译结果子实体
        public static class TransResult {
            private String src; // 原文
            private String dst; // 译文
            public String getSrc() {
                return src;
            }
            public String getDst() {
                return dst;
            }
        }
    }



}