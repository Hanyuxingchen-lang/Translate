package com.example.translate.wxapi;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.translate.Firstpage;
import com.tencent.mm.opensdk.constants.ConstantsAPI;
import com.tencent.mm.opensdk.modelbase.BaseReq;
import com.tencent.mm.opensdk.modelbase.BaseResp;
import com.tencent.mm.opensdk.modelmsg.SendAuth;
import com.tencent.mm.opensdk.openapi.IWXAPI;
import com.tencent.mm.opensdk.openapi.IWXAPIEventHandler;
import com.tencent.mm.opensdk.openapi.WXAPIFactory;

// 替换为你的微信开放平台AppID
public class WXEntryActivity extends AppCompatActivity implements IWXAPIEventHandler {
    private static final String WX_APP_ID = "wx你的AppID"; // 替换为真实AppID
    private IWXAPI wxApi;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // 初始化微信API
        wxApi = WXAPIFactory.createWXAPI(this, WX_APP_ID, true);
        wxApi.handleIntent(getIntent(), this);

    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        wxApi.handleIntent(intent, this);
    }

    // 微信请求回调（无需修改）
    @Override
    public void onReq(BaseReq baseReq) {}

    // 微信响应回调（处理登录结果）
    @Override
    public void onResp(BaseResp baseResp) {
        // 登录成功
        if (baseResp.getType() == ConstantsAPI.COMMAND_SENDAUTH && baseResp.errCode == BaseResp.ErrCode.ERR_OK) {
            String code = ((SendAuth.Resp) baseResp).code; // 获取微信授权码（实际项目需用code换token）
            Toast.makeText(this, "微信登录成功！", Toast.LENGTH_SHORT).show();

            // 跳转到Firstpage界面
            Intent intent = new Intent(WXEntryActivity.this, Firstpage.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP); // 清除栈顶，避免返回回调页
            startActivity(intent);
            finish(); // 关闭回调页面
        }
        // 登录取消
        else if (baseResp.errCode == BaseResp.ErrCode.ERR_USER_CANCEL) {
            Toast.makeText(this, "你取消了微信登录", Toast.LENGTH_SHORT).show();
            finish();
        }
        // 登录失败
        else {
            Toast.makeText(this, "微信登录失败：" + baseResp.errStr, Toast.LENGTH_SHORT).show();
            finish();
        }
    }
}
