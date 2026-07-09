package com.example.translate;// firstpage.java
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class Firstpage extends AppCompatActivity { // 注意：类名建议大写开头（如 FirstPage），这里按你的命名编写
    private ScrollView mainScrollView; // 类内的变量声明
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // 加载目标界面的布局文件 firstpage.xml
        setContentView(R.layout.firstpage);

        Button toTranslateTv = findViewById(R.id.totranslatepage);
        Button myselfTv = findViewById(R.id.myself);
        Button zhiShiTuTv = findViewById(R.id.zhishitu);
        Button jiuYin = findViewById(R.id.jiaoyuclass);


        // 1. 从首页跳转到翻译服务页
        toTranslateTv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 3. 创建Intent，实现页面跳转
                Intent intent1 = new Intent(Firstpage.this, Translatec.class);
                // 启动新的Activity
                startActivity(intent1);
                // 可选：如果需要关闭当前页面，添加下面这行代码
                //finish();
            }
        });

        // ========== 2. 新增：文化诊断 控件跳转到翻译服务页 ==========
       /* wenHuaZhenDuanTv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 跳转到同一个Translatec界面
                Intent intent2 = new Intent(Firstpage.this, Translatec.class);
                // 2. 携带参数：标记需要滚动的距离（1000像素）
                intent2.putExtra("SCROLL_DISTANCE", 2000);
                startActivity(intent2);
                finish();
                // 可选：如果需要关闭当前页面，添加 finish();
            }
        });*/

        // ========== 3. 新增：我的 控件跳转 ==========
        myselfTv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 跳转到Mypage界面
                Intent intent3 = new Intent(Firstpage.this, Mypage.class);
                startActivity(intent3);

                // 可选：如果需要点击后关闭当前Firstpage页面，添加这行代码
                //finish();
            }
        });

        // ========== 4. 新增：知识图谱 控件跳转 ==========
        zhiShiTuTv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 跳转到Knowledge界面
                Intent intentd = new Intent(Firstpage.this, Knowledge.class);
                startActivity(intentd);
            }
        });
        // ========== 纠音服务 控件跳转 ==========
        jiuYin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intentn = new Intent(Firstpage.this, RecordActivity.class);
                startActivity(intentn);
            }
        });


    }
}