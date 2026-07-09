package com.example.translate;

import android.os.Bundle;
import android.view.View;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class WebViewActivity extends AppCompatActivity {
    public static final String EXTRA_FILE_NAME = "extra_file_name";
    public static final String EXTRA_TITLE = "extra_title";

    private WebView webView;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_webview);

        ImageView ivBack = findViewById(R.id.iv_back);
        TextView tvTitle = findViewById(R.id.tv_title);
        webView = findViewById(R.id.webview);
        progressBar = findViewById(R.id.progress_bar);

        // 获取传参
        String fileName = getIntent().getStringExtra(EXTRA_FILE_NAME);
        String title = getIntent().getStringExtra(EXTRA_TITLE);

        tvTitle.setText(title);
        ivBack.setOnClickListener(v -> finish());

        // WebView配置
        WebSettings webSettings = webView.getSettings();

        // 🔥 解决中文乱码
        webSettings.setDefaultTextEncodingName("UTF-8");

        // 基础配置
        webSettings.setAllowFileAccess(true);
        webSettings.setJavaScriptEnabled(false); // 不需要JS，更安全
        webSettings.setSupportZoom(true);        // 支持缩放
        webSettings.setBuiltInZoomControls(true); // 缩放控件
        webSettings.setDisplayZoomControls(false); // 隐藏缩放按钮

        // ==============================================
        // 🔥 最终修复：彻底删除冗余方法，用原生默认逻辑实现长按复制
        // ==============================================
        // WebView默认就支持长按选中文本、复制/全选，无需额外开启
        // 只需要确保不拦截长按事件，让系统处理即可
        webView.setOnLongClickListener(v -> false); // 返回false，不消费事件，系统自动弹出复制菜单

        // 加载本地assets html
        webView.loadUrl("file:///android_asset/" + fileName);

        // 🔥 进度条逻辑
        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                progressBar.setProgress(newProgress);
                if (newProgress == 100) {
                    progressBar.setVisibility(View.GONE);
                } else {
                    progressBar.setVisibility(View.VISIBLE);
                }
                super.onProgressChanged(view, newProgress);
            }
        });
    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            webView.destroy();
        }
        super.onDestroy();
    }
}