package com.example.translate;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class Registrate extends AppCompatActivity {
    private EditText etUsername, etPassword;
    private Button btnSignIn;
    private TextView tvOpenDoc, tvOpenDoca;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.registrate);

        etUsername = findViewById(R.id.input_edit_texta);
        etPassword = findViewById(R.id.password);
        btnSignIn = findViewById(R.id.signinb);
        tvOpenDoc = findViewById(R.id.tv_open_doc);
        tvOpenDoca = findViewById(R.id.tv_open_doca);

        // 注册协议
        tvOpenDoc.setOnClickListener(v -> {
            Intent intent = new Intent(Registrate.this, WebViewActivity.class);
            intent.putExtra(WebViewActivity.EXTRA_FILE_NAME, "注册协议.html");
            intent.putExtra(WebViewActivity.EXTRA_TITLE, "用户注册协议");
            startActivity(intent);
        });

        // 隐私政策
        tvOpenDoca.setOnClickListener(v -> {
            Intent intent = new Intent(Registrate.this, WebViewActivity.class);
            intent.putExtra(WebViewActivity.EXTRA_FILE_NAME, "隐私政策.html");
            intent.putExtra(WebViewActivity.EXTRA_TITLE, "隐私政策");
            startActivity(intent);
        });

        // 注册逻辑
        btnSignIn.setOnClickListener(v -> {
            String username = etUsername.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            EditText etConfirmPwd = findViewById(R.id.querenpassword);
            String confirmPassword = etConfirmPwd.getText().toString().trim();


            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "请填写完整注册信息", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!password.equals(confirmPassword)) {
                Toast.makeText(this, "两次输入密码不一致", Toast.LENGTH_SHORT).show();
                return;
            }

            SharedPreferences sp = getSharedPreferences("UserInfo", Context.MODE_PRIVATE);
            SharedPreferences.Editor editor = sp.edit();
            editor.putString("username", username);
            editor.putString("password", password);
            editor.apply();

            Account account = new Account(username, password, false);
            ExternalAccountUtil.saveAccount(Registrate.this, account);

            Toast.makeText(this, "注册成功！请返回登录", Toast.LENGTH_SHORT).show();
            finish();
        });

        // 跳转登录
        TextView loginBtn = findViewById(R.id.denglu);
        loginBtn.setOnClickListener(v -> {
            Intent intent = new Intent(Registrate.this, MainActivity.class);
            startActivity(intent);
        });
    }
}