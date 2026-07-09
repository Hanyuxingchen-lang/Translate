package com.example.translate;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;

public class SpeechRecognitionHelper {
    private final Context context;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private OnResultListener listener;

    public interface OnResultListener {
        void onSuccess(String recognizedText);
        void onFail();
    }

    public SpeechRecognitionHelper(Context context) { this.context = context; }

    public void startRecognize(String text, String lang, OnResultListener listener) {
        this.listener = listener;
        new Thread(() -> {
            try {
                String urlStr = "https://fanyi.baidu.com/sug?kw=" + URLEncoder.encode(text, "UTF-8");
                URL url = new URL(urlStr);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(5000);

                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) sb.append(line);
                reader.close();
                conn.disconnect();

                JSONObject obj = new JSONObject(sb.toString());
                String res = obj.getJSONArray("data").getJSONObject(0).getString("k");

                handler.post(() -> listener.onSuccess(res));
            } catch (Exception e) {
                e.printStackTrace();
                handler.post(() -> {
                    Toast.makeText(context, "识别失败，使用模拟评分", Toast.LENGTH_SHORT).show();
                    listener.onFail();
                });
            }
        }).start();
    }
}