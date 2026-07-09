package com.example.translate;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.tencent.mm.opensdk.modelmsg.SendAuth;
import com.tencent.mm.opensdk.openapi.IWXAPI;
import com.tencent.mm.opensdk.openapi.WXAPIFactory;


public class MainActivity extends AppCompatActivity {
    private EditText etLoginUsername, etLoginPassword;
    private Button btnLogin;
    private static final String WX_APP_ID = "wx你的AppID";
    private IWXAPI wxApi;
    private ImageButton btnWeixin,btnQq;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 绑定控件
        etLoginUsername = findViewById(R.id.login_username);
        etLoginPassword = findViewById(R.id.login_password);
        btnLogin = findViewById(R.id.signina);
        btnWeixin = findViewById(R.id.btn_weixin);
        btnQq = findViewById(R.id.btn_qq);

        // 【新增】启动时尝试自动登录（读取外部存储的账号）
        autoLogin();

        // 1. 登录按钮点击事件（核心修改：兼容外部存储验证）
        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String inputUsername = etLoginUsername.getText().toString().trim();
                String inputPassword = etLoginPassword.getText().toString().trim();

                   if (inputUsername.isEmpty() || inputPassword.isEmpty()) {
                    Toast.makeText(MainActivity.this, "请输入用户名和密码", Toast.LENGTH_SHORT).show();
                    return;
                }
                // ==============================================
                // 🔥 新增：测试账号直接登录（test001 / 123456）
                // ==============================================
                if ("test001".equals(inputUsername) && "123456".equals(inputPassword)) {
                    Toast.makeText(MainActivity.this, "测试账号登录成功！", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(MainActivity.this, Firstpage.class);
                    startActivity(intent);
                    finish();
                    return;
                }
                // 优先从外部存储验证（卸载不丢失的账号）
              Account savedAccount = ExternalAccountUtil.getAccount(MainActivity.this);
                if (savedAccount != null) {
                    // 验证用户名 + 加密后的密码
                    if (inputUsername.equals(savedAccount.getUsername())
                            && ExternalAccountUtil.verifyPassword(inputPassword, savedAccount.getPassword())) {
                        // 登录成功：更新外部存储的登录状态
                        savedAccount.setLogin(true);
                        ExternalAccountUtil.saveAccount(MainActivity.this, savedAccount);

                        Toast.makeText(MainActivity.this, "登录成功！", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(MainActivity.this, Firstpage.class);
                        startActivity(intent);
                        finish(); // 关闭登录页
                        return;
                    }
                }

                // 兼容原有逻辑：从SharedPreferences验证（防止外部存储读取失败）
                SharedPreferences sp = getSharedPreferences("UserInfo", Context.MODE_PRIVATE);
                String spUsername = sp.getString("username", "");
                String spPassword = sp.getString("password", "");
                if (inputUsername.equals(spUsername) && inputPassword.equals(spPassword)) {
                    // 同步到外部存储
                    Account account = new Account(inputUsername, inputPassword, true);
                    ExternalAccountUtil.saveAccount(MainActivity.this, account);

                    Toast.makeText(MainActivity.this, "登录成功！", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(MainActivity.this, Firstpage.class);
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(MainActivity.this, "用户名或密码错误", Toast.LENGTH_SHORT).show();
                }

                // ===================== 直接登录，随便输入账号密码都能进 =====================
             /* Toast.makeText(MainActivity.this, "测试模式：直接登录成功", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(MainActivity.this, Firstpage.class);
                startActivity(intent);
                finish();*/
            }
        });



        // 2. 注册按钮点击事件（保留原有逻辑）
        TextView registerBtn = findViewById(R.id.zhuce);
        registerBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent((Activity)MainActivity.this, Registrate.class);
                startActivity(intent);
            }
        });

        // 3. 微信登录逻辑（保留原有）
        //wxApi = WXAPIFactory.createWXAPI(this, WX_APP_ID, true);
        //wxApi.registerApp(WX_APP_ID);
        btnWeixin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
               /* if (!wxApi.isWXAppInstalled()) {
                    Toast.makeText(MainActivity.this, "未安装微信，请先安装", Toast.LENGTH_SHORT).show();
                    return;
                }
                SendAuth.Req req = new SendAuth.Req();
                req.scope = "snsapi_userinfo";
                req.state = "wechat_login";
                wxApi.sendReq(req);   */
                Toast.makeText(MainActivity.this, "暂不支持微信登录，请等待后续版本更新", Toast.LENGTH_SHORT).show();
            }
        });
        // QQ点击事件
        btnQq.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(MainActivity.this, "暂不支持QQ登录，请等待后续版本更新", Toast.LENGTH_SHORT).show();
            }
        });


    }//oncreate end

    // 【新增】自动登录逻辑：读取外部存储的已登录账号，直接跳转到首页
    private void autoLogin() {
        Account account = ExternalAccountUtil.getAccount(this);
        if (account != null && account.isLogin()) {
            // 自动填充用户名（可选，提升体验）
            etLoginUsername.setText(account.getUsername());
            // 直接跳转到首页
            Toast.makeText(this, "自动登录成功！", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(MainActivity.this, Firstpage.class);
            startActivity(intent);
            finish(); // 关闭登录页
        }
    }
}