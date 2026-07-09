package com.example.translate;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.translate.adapter.CultureAdapter;
import com.example.translate.db.DatabaseManager;
import com.example.translate.model.CultureBean;
import com.example.translate.util.ThreadUtil;
import java.util.ArrayList;
import java.util.List;

public class Knowledge extends AppCompatActivity {
    private Button tvZhong, tvYing, tvFa, tvE;
    private Button btnAdd, btnDelete;
    private RecyclerView recyclerView;
    private CultureAdapter adapter;
    private DatabaseManager dbManager;
    private String currentDbName = "one.db"; // 默认汉语

    @Override
    protected void onCreate(Bundle savedInstanceState) {
            //初始逻辑
            super.onCreate(savedInstanceState);
            setContentView(R.layout.knowledge);
            //自定义Part
            Button returnToFirstTv = findViewById(R.id.returntofirst);//返回首页
            Button toTranslateTv = findViewById(R.id.totranslate);
            Button wenHuaZhenDuanBTv = findViewById(R.id.wenhuazhenduanb);
            dbManager = DatabaseManager.getInstance(this);
            // 新增：仅首次进入时初始化默认数据（关键！只调用一次）
            dbManager.initDefaultDataIfNeeded(currentDbName);

            // 初始化所有控件
            initViews();
            //  初始化RecyclerView
            initRecyclerView();
            // 加载初始数据
            loadData(currentDbName);
            // 设置语言TextView的点击监听（核心：调用switchDatabase）
            setLanguageClickListener();

            // 新增按钮
            btnAdd.setOnClickListener(v -> showAddDialog());
          // 删除按钮（优化：增加确认删除弹窗）
            btnDelete.setOnClickListener(v -> {
            CultureBean selected = adapter.getSelectedBean();
            if (selected == null) {
                return;
            }
            // 🔥 弹出确认删除对话框
            new androidx.appcompat.app.AlertDialog.Builder(Knowledge.this)
                    .setTitle("确认删除")
                    .setMessage("确定要删除词条：「" + selected.getKey() + "」吗？\n删除后无法恢复！")
                    .setPositiveButton("确认删除", (dialog, which) -> {
                        // 用户点击确认 → 执行删除
                        ThreadUtil.runOnSubThread(() -> {
                            dbManager.deleteData(currentDbName, selected.getKey());
                            // 主线程刷新列表
                            ThreadUtil.runOnMainThread(() -> {
                                loadData(currentDbName);
                                // 可选：加个删除成功提示
                                Toast.makeText(Knowledge.this, "删除成功", Toast.LENGTH_SHORT).show();
                            });
                        });
                    })
                    .setNegativeButton("取消", (dialog, which) -> {
                        // 用户点击取消 → 关闭弹窗，不执行删除
                        dialog.dismiss();
                    })
                    .setCancelable(false) // 禁止点击空白处关闭弹窗（必须手动点按钮）
                    .show();
        });

            // 设置点击事件knowledge跳转到首页
            returnToFirstTv.setOnClickListener(v -> {
                Intent intent6 = new Intent(Knowledge.this, Firstpage.class);
                startActivity(intent6);
            });

            // 创建Intent，从Knowledge跳转到Translate页面
            toTranslateTv.setOnClickListener(v -> {
                Intent intent7 = new Intent(Knowledge.this, Translatec.class);
                startActivity(intent7);
            });

            //  创建Intent，跳转到Translatec页面
            wenHuaZhenDuanBTv.setOnClickListener(v -> {
                Intent intent8 = new Intent(Knowledge.this, Translatec.class);
                // 2. 携带参数：标记需要滚动的距离（1000像素）
                intent8.putExtra("SCROLL_DISTANCE", 1500);
                startActivity(intent8);
            });

    }//Oncreate——end

    // 初始化控件
    private void initViews() {
        tvZhong = findViewById(R.id.zhong);
        tvYing = findViewById(R.id.ying);
        tvFa = findViewById(R.id.fa);
        tvE = findViewById(R.id.e);
        btnAdd = findViewById(R.id.btn_add);
        btnDelete = findViewById(R.id.btn_delete);
        recyclerView = findViewById(R.id.recyclerView);
        // 新增：空指针检查，避免崩溃
        if (tvZhong == null) Log.e("Knowledge", "控件ID:zhong 未找到");
        if (tvYing == null) Log.e("Knowledge", "控件ID:ying 未找到");
        if (tvFa == null) Log.e("Knowledge", "控件ID:fa 未找到");
        if (tvE == null) Log.e("Knowledge", "控件ID:e 未找到");
        if (btnAdd == null) Log.e("Knowledge", "控件ID:btn_add 未找到");
        if (btnDelete == null) Log.e("Knowledge", "控件ID:btn_delete 未找到");
        if (recyclerView == null) Log.e("Knowledge", "控件ID:recyclerView 未找到");
    }

    // 初始化RecyclerView
    private void initRecyclerView() {
        //  初始化适配器时传入空列表（ListAdapter必须有初始数据）
        adapter = new CultureAdapter();
        //  先给适配器提交空列表，避免空指针
        adapter.submitList(new ArrayList<>());
        // 显式指定布局管理器（保留原有逻辑）
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setOrientation(LinearLayoutManager.VERTICAL);
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setAdapter(adapter);
        //  添加分割线（保留）
        recyclerView.addItemDecoration(new androidx.recyclerview.widget.DividerItemDecoration(this, LinearLayoutManager.VERTICAL));
    }

    // 语言切换监听
    private void setLanguageClickListener() {
        tvZhong.setOnClickListener(v -> {
            switchDatabase("汉语"); // 调用切换方法
            resetLanguageTextColor();
            // 👇 这里换成 背景变色（你要的 #a0bf52）
            tvZhong.setTextColor(Color.parseColor("#c8b89b"));
        });
        tvYing.setOnClickListener(v -> {
            // 仅执行切换数据库+加载数据，无finish()/startActivity(主页)等代码
            switchDatabase("英语"); // 调用切换方法
            // 可选：高亮选中的语言（避免用户混淆）
            resetLanguageTextColor();
            tvYing.setTextColor(Color.parseColor("#c8b89b"));
        });
        tvFa.setOnClickListener(v -> {
            switchDatabase("法语"); // 调用切换方法
            resetLanguageTextColor();
            tvFa.setTextColor(Color.parseColor("#c8b89b"));
        });
        tvE.setOnClickListener(v -> {
            switchDatabase("俄语"); // 调用切换方法
            resetLanguageTextColor();
            tvE.setTextColor(Color.parseColor("#c8b89b"));
        });
    }

    // 辅助方法：重置所有语言TextView颜色为默认
    private void resetLanguageTextColor() {
        tvZhong.setTextColor(Color.parseColor("#ffffff"));
        tvYing.setTextColor(Color.parseColor("#ffffff"));
        tvFa.setTextColor(Color.parseColor("#ffffff"));
        tvE.setTextColor(Color.parseColor("#ffffff"));
    }

    // 切换数据库（现在会被点击监听调用，不再是“未被使用”）
    private void switchDatabase(String language) {
        currentDbName = dbManager.getDbNameByLanguage(language);
        // 🔥🔥🔥 修复点：切换语言时，必须初始化新数据库！
        dbManager.initDefaultDataIfNeeded(currentDbName);
        loadData(currentDbName); // 重新加载对应数据库的数据
    }

    // 加载数据
    private void loadData(String dbName) {
        ThreadUtil.runOnSubThread(() -> {
            List<CultureBean> data = dbManager.queryAllData(dbName);
            // 打印数据日志（保留，验证数据是否正确）
            for (CultureBean bean : data) {
                android.util.Log.d("KnowledgeData",
                        "关键词：" + bean.getKey() +
                                " | 中国：" + bean.getChina() +
                                " | 英国：" + bean.getEngland() +
                                " | 美国：" + bean.getAmerica() +
                                " | 俄国：" + bean.getRussia() +
                                " | 法国：" + bean.getFrance()
                );
            }
            // 核心修复：创建新的ArrayList包装数据，强制ListAdapter识别为新数据
            List<CultureBean> newData = new ArrayList<>(data);
            // 主线程更新适配器（仅保留submitList，移除notifyDataSetChanged）
            ThreadUtil.runOnMainThread(() -> {
                // ListAdapter通过submitList自动刷新，无需notifyDataSetChanged
                adapter.submitList(newData);
                android.util.Log.d("KnowledgeUI", "列表已刷新，数据条数：" + newData.size());
            });
        });
    }

    // 新增数据弹窗（修复点击确认跳首页的问题）--start
    private void showAddDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("新增数据");
        View view = getLayoutInflater().inflate(R.layout.dialog_add, null);
        EditText etKey = view.findViewById(R.id.et_key);
        EditText etChina = view.findViewById(R.id.et_china);
        EditText etEngland = view.findViewById(R.id.et_england);
        EditText etAmerica = view.findViewById(R.id.et_america);
        EditText etRussia = view.findViewById(R.id.et_russia);
        EditText etFrance = view.findViewById(R.id.et_france);
        builder.setView(view);
        // ========== 核心修复1：给按钮设置默认文字（避免布局消失） ==========
        builder.setPositiveButton("确认", null);  // 先设默认文字，保证按钮布局渲染
        builder.setNegativeButton("取消", null);  // 取消按钮同理
        AlertDialog dialog = builder.create();
        dialog.setCanceledOnTouchOutside(false);
        dialog.setCancelable(false); // 禁止返回键关闭，强制点击按钮
        // 显示弹窗后，替换系统确认按钮的点击逻辑
        dialog.setOnShowListener(dialogInterface -> {
            Button positiveBtn = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            positiveBtn.setText("确认");
            positiveBtn.setOnClickListener(v -> {
                // 1. 立即消费点击事件（阻止穿透）
                v.setClickable(false);
                // 2. 关闭弹窗（同步执行）
                dialog.dismiss();
                // 3. 获取输入内容
                String key = etKey.getText().toString().trim();
                if (key.isEmpty()) {
                    Toast.makeText(Knowledge.this, "关键词不能为空", Toast.LENGTH_SHORT).show();
                    v.setClickable(true); // 恢复点击
                    return;
                }
                // 4. 构建数据
                CultureBean bean = new CultureBean();
                bean.setKey(key);
                bean.setChina(etChina.getText().toString().trim());
                bean.setEngland(etEngland.getText().toString().trim());
                bean.setAmerica(etAmerica.getText().toString().trim());
                bean.setRussia(etRussia.getText().toString().trim());
                bean.setFrance(etFrance.getText().toString().trim());
                // 5. 延迟执行新增逻辑（确保弹窗完全关闭，避免线程调度冲突）
                new Handler(Looper.getMainLooper()).postDelayed(() -> {
                    // 子线程新增
                    ThreadUtil.runOnSubThread(() -> {
                        dbManager.insertData(currentDbName, bean);
                        // 主线程刷新+提示
                        ThreadUtil.runOnMainThread(() -> {
                            loadData(currentDbName);
                            Toast.makeText(Knowledge.this, "数据新增成功", Toast.LENGTH_SHORT).show();
                        });
                    });
                }, 100); // 100ms延迟，确保弹窗完全关闭
            });
            // 自定义取消按钮
            Button negativeBtn = dialog.getButton(AlertDialog.BUTTON_NEGATIVE);
            negativeBtn.setOnClickListener(v -> {
                dialog.dismiss();
            });
        });
        dialog.show();
    }
    //showAddDIalog(新增数据弹窗--end）



}

