package com.example.translate;

import android.content.Context;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;
import java.net.URLEncoder;

public class TextToSpeechHelper {
    private final Context context;
    private MediaPlayer mediaPlayer;
    private final Handler handler = new Handler(Looper.getMainLooper());

    public TextToSpeechHelper(Context context) {
        this.context = context;
    }

    // 只保留百度真正能发音的语言（100% 可用）
    private String getBaiduCode(String langCode) {
        switch (langCode) {
            case "en-US": return "en";
            case "zh-CN": return "zh";
            case "fr": return "fra";
            case "ru": return "ru";
            case "es": return "spa";
            case "ja-JP": return "jp";
            case "ko-KR": return "kor";
            default: return "en";
        }
    }

    public void speak(String text, String langCode) {
        try {
            // 安全释放
            if (mediaPlayer != null) {
                mediaPlayer.release();
                mediaPlayer = null;
            }

            String lan = getBaiduCode(langCode);
            String encoded = URLEncoder.encode(text, "UTF-8");

            // 百度唯一稳定接口
            String url = "https://fanyi.baidu.com/gettts?lan=" + lan + "&text=" + encoded + "&spd=3&source=web";

            mediaPlayer = new MediaPlayer();
            mediaPlayer.setAudioStreamType(AudioManager.STREAM_MUSIC);
            mediaPlayer.setDataSource(context, Uri.parse(url));

            mediaPlayer.setOnPreparedListener(mp -> {
                mp.start();
                showToast("开始播放");
            });

            mediaPlayer.setOnErrorListener((mp, what, extra) -> {
                // 百度小语种偶尔不稳定 → 自动降级提示
                showToast("该语言在线发音暂时不可用");
                return true;
            });

            mediaPlayer.prepareAsync();
        } catch (Exception e) {
            e.printStackTrace();
            showToast("播放失败");
        }
    }

    private void showToast(String msg) {
        handler.post(() -> Toast.makeText(context, msg, Toast.LENGTH_SHORT).show());
    }

    public void release() {
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }
}