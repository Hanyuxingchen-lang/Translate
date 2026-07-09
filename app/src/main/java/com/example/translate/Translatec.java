package com.example.translate;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import com.example.translate.R;
import com.example.translate.api.TranslateApi;
import com.example.translate.db.DBHelper;
import com.example.translate.db.DatabaseManager;
import com.example.translate.model.CultureBean;
import com.example.translate.util.ThreadUtil;
import com.sina.weibo.sdk.B;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Translatec extends AppCompatActivity {
    private Spinner spinnerFrom, spinnerTo;
    private EditText etOriginal, etTranslate, etDiagnose;
    private String fromLang = "汉语", toLang = "英语";
    // 语言数组（和 arrays.xml 中的 language_list 保持一致）

    private DatabaseManager dbManager;
    private ScrollView mainScrollView; // 类内的变量声明
    private Button wenHuaZhenDuanATv;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.translatec);


        dbManager = DatabaseManager.getInstance(this);
        // 初始化控件
        initView();
        // 1. 获取语言列表
        String[] languageList = getResources().getStringArray(R.array.language_list);
        // 2. 自定义Spinner选中项的文字布局（用之前创建的spinner_item.xml）
        ArrayAdapter<String> fromAdapter = new ArrayAdapter<>(this,
                R.layout.spinner_item, languageList);
        fromAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        // 3. 绑定适配器到Spinner
        spinnerFrom.setAdapter(fromAdapter);
        spinnerTo.setAdapter(fromAdapter);
        // 设置默认选中项（可选）
        spinnerFrom.setSelection(0); // 默认选中 汉语
        spinnerTo.setSelection(1);   // 默认选中 英语

        Button btnTranslate = findViewById(R.id.btn_translate);
        Button btnDiagnose = findViewById(R.id.btn_diagnose);
        Button btnGoMypage = findViewById(R.id.btn_go_mypage);
        Button returnFirstTv = findViewById(R.id.returnfirst);//返回首页
        mainScrollView = findViewById(R.id.main_scrollview);
        wenHuaZhenDuanATv = findViewById(R.id.wenhuazhenduana);
        Button zhiShiTuPuTv = findViewById(R.id.zhishitupu);


        // 设置首页点击事件从Translatec跳转到Firstpage
        returnFirstTv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 创建Intent，从Translatec跳转到Firstpage
                Intent intent4 = new Intent(Translatec.this, Firstpage.class);
                // 可选优化：添加这行代码，让Firstpage成为栈顶唯一实例（避免多次创建首页）
                // intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                // 启动首页
                startActivity(intent4);
                // 关闭当前Translatec页面（返回首页后，按返回键不会回到Translatec，更符合“首页”逻辑）
                finish();
            }
        });

        // 从翻译服务页跳转到知识图谱
        zhiShiTuPuTv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 创建Intent，指定从Translatec跳转到Knowledge
                Intent intent5 = new Intent(Translatec.this, Knowledge.class);
                // 启动Knowledge页面
                startActivity(intent5);
                // 可选：关闭当前Translatec页面（按返回键不会回到Translatec，根据需求选择是否添加）
                finish();
            }
        });

        //  设置文本控件的点击事件当前页面向下滚动
        wenHuaZhenDuanATv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 3. 让ScrollView向下滚动固定距离（单位：像素）
                // 参数说明：scrollBy(x, y) → x=横向滚动距离（0=不横向滚），y=纵向滚动距离（正数=向下，负数=向上）
                // 示例：向下滚动500像素，你可以根据需求修改数值（比如300、800等）
                int scrollDistance = 1500; // 自定义向下滚动的像素距离
                mainScrollView.scrollBy(0, scrollDistance);
                // 可选：如果需要平滑滚动（而非瞬间滚动），替换上面这行代码为：
                // mainScrollView.smoothScrollBy(0, scrollDistance);
            }
        });

        // 从Translatec跳转到Knowledge
        zhiShiTuPuTv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 创建Intent，指定从Translatec跳转到Knowledge
                Intent intent10 = new Intent(Translatec.this, Knowledge.class);
                // 启动Knowledge页面
                startActivity(intent10);
                // 可选：关闭当前Translatec页面（按返回键不会回到Translatec，根据需求选择是否添加）
                finish();
            }
        });

        //  接收从Knowledge传递过来的滚动参数
        Intent intent8 = getIntent();
        int scrollDistance = intent8.getIntExtra("SCROLL_DISTANCE", 0); // 默认值0（无滚动）
        // 执行滚动操作（延迟执行，确保页面完全加载后再滚动，避免无效）
        if (scrollDistance > 0) {
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                mainScrollView.scrollBy(0, scrollDistance);
            }, 100);
        }

        //  接收从Firstpage传递过来的滚动参数
        Intent intent2 = getIntent();
        int scrollDistance1 = intent2.getIntExtra("SCROLL_DISTANCE", 0); // 默认值0（无滚动）
        // 执行滚动操作（延迟执行，确保页面完全加载后再滚动，避免无效）
        if (scrollDistance1 > 0) {
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
            mainScrollView.scrollBy(0, scrollDistance1);
            }, 100);
        }


        // 语言选择监听
        spinnerFrom.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                fromLang = parent.getItemAtPosition(position).toString();
                ((TextView) parent.getChildAt(0)).setText(fromLang);
                ((TextView) parent.getChildAt(0)).setTextColor(Color.BLACK);
                ((TextView) parent.getChildAt(0)).setTextSize(14);
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                fromLang = "汉语";
                spinnerFrom.setSelection(0);
            }
        });
        spinnerTo.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                toLang = parent.getItemAtPosition(position).toString();
                ((TextView) parent.getChildAt(0)).setText(toLang);
                ((TextView) parent.getChildAt(0)).setTextColor(Color.BLACK);
                ((TextView) parent.getChildAt(0)).setTextSize(14);
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                toLang = "英语";
                spinnerTo.setSelection(1);
            }
        });


        // 翻译按钮点击
        btnTranslate.setOnClickListener(v -> {
            String text = etOriginal.getText().toString().trim();
            if (text.isEmpty()) {
                etTranslate.setHint("请输入翻译内容");
                return;
            }
            String fromLangName = spinnerFrom.getSelectedItem().toString();
            String toLangName = spinnerTo.getSelectedItem().toString();
            // 子线程执行翻译（核心：传语言名称，不是编码）
            new Thread(() -> {
                String result = TranslateApi.translate(text, fromLangName, toLangName);
                // 主线程更新UI（优化：直接用类内的etTranslate，无需重新findViewById）
                runOnUiThread(() -> {
                    etTranslate.setText(result);
                });
            }).start();
        });


        // 诊断按钮点击（最终版：模糊匹配+关键词提取）
        btnDiagnose.setOnClickListener(v -> {
            String translateText = etTranslate.getText().toString().trim();
            if (translateText.isEmpty()) {
                etDiagnose.setHint("请先翻译内容");
                return;
            }
            // 子线程执行模糊查询
            ThreadUtil.runOnSubThread(() -> {
                // 1. 自动获取当前目标语言对应的数据库（英语/汉语/法语/俄语自动切换）
                String dbName = dbManager.getDbNameByLanguage(toLang);

                // 🔥 关键修复：确保当前语言数据库已经初始化（有默认数据）
                dbManager.initDefaultDataIfNeeded(dbName);
                // 1. 获取数据库中所有关键词（用于模糊匹配）
                List<String> allDbKeywords = getAllKeywordsFromDb(dbName);
                if (allDbKeywords.isEmpty()) {
                    ThreadUtil.runOnMainThread(() -> {
                        etDiagnose.setText("数据库中暂无关键词数据");
                    });
                    return;
                }
                // 2. 模糊匹配：找出翻译文本中包含的数据库关键词
                // 2. 🔥 核心改动：统一转小写，不区分大小写匹配
                String lowerTranslate = translateText.toLowerCase(); // 翻译文本全部转小写
                Set<String> matchedKeywords = new HashSet<>();

                for (String dbKey : allDbKeywords) {
                    if (dbKey == null || dbKey.isEmpty()) continue;
                    // 过滤表头“关键词”
                    if (dbKey.equals("关键词")) continue;

                    // 关键词也转小写，然后判断是否包含
                    String lowerDbKey = dbKey.toLowerCase();

                    // ✅ 不区分大小写匹配
                    if (lowerTranslate.contains(lowerDbKey)) {
                        matchedKeywords.add(dbKey); // 保存原关键词，不影响查询
                    }
                }
                // 3. 构建诊断结果
                StringBuilder diagnoseResult = new StringBuilder();
                // 🔥 修复：获取当前账号绑定的数据库名（和知识图谱完全一致）
               // String currentLang = "汉语"; // 你翻译界面默认语言，保持不变
                //String dbNameByAccount = dbManager.getDbNameByLanguage(currentLang);
                // 先展示匹配到的关键词
                if (!matchedKeywords.isEmpty()) {
                    diagnoseResult.append("✅ 本系统已为您匹配到以下关键词的文化含义：\n\n");
                    for (String key : matchedKeywords) {
                      // 🔥 修复 2：查询时必须使用【带账号的正确库名】
                         CultureBean bean = dbManager.queryByKey(dbName, key);
                         if (bean != null) {
                            diagnoseResult.append("=== 关键词：").append(bean.getKey()).append(" ===\n")
                                    .append("中国文化含义：").append(bean.getChina()).append("\n")
                                    .append("英国文化含义：").append(bean.getEngland()).append("\n")
                                    .append("美国文化含义：").append(bean.getAmerica()).append("\n")
                                    .append("俄国文化含义：").append(bean.getRussia()).append("\n")
                                    .append("法国文化含义：").append(bean.getFrance()).append("\n\n");
                        }
                    }
                } else {
                    diagnoseResult.append("❌ 抱歉，未匹配到任何关键词的文化含义，您可以前往知识图谱界面创建属于您自己的数据库再次尝试\n\n");
                }
                // 可选：展示数据库中所有关键词（方便用户参考）
               // diagnoseResult.append("💡 已经为您查询到目标语言对应的数据库中所有关键词：").append(String.join("、", allDbKeywords));
                // 4. 主线程更新UI
                ThreadUtil.runOnMainThread(() -> {
                    // 先处理diagnoseResult为null的情况
                    String diagnoseResultStr = (diagnoseResult == null) ? "" : diagnoseResult.toString().trim();

                    // 把最终的诊断结果显示到etDiagnose控件上
                    etDiagnose.setText(diagnoseResultStr);

                    // 判断诊断结果是否为空（未找到关键词）
                    if (diagnoseResultStr.isEmpty()) {
                        Toast.makeText(Translatec.this, "请建立知识图谱，有诊断结果才能保存历史记录！！", Toast.LENGTH_LONG).show();
                    } else {
                        String originalText = etOriginal.getText().toString().trim();
                        String translatedText = etTranslate.getText().toString().trim();
                        Log.d("HistorySave", "原句：" + originalText + " | 翻译：" + translatedText + " | 诊断：" + diagnoseResultStr);

                        HistoryRecord record = new HistoryRecord(originalText, translatedText, diagnoseResultStr);
                        SPUtil.saveHistoryRecord(Translatec.this, record);
                        Toast.makeText(Translatec.this, "记录已保存", Toast.LENGTH_SHORT).show();
                    }
                });
            });
        });

        // 跳转详情页
        btnGoMypage.setOnClickListener(v -> {
            String original = etOriginal.getText().toString();
            String translate = etTranslate.getText().toString();
            String diagnose = etDiagnose.getText().toString();
            Intent intent9 = new Intent(Translatec.this, Mypage.class);
            Bundle bundle = new Bundle();
            bundle.putString("original", original);
            bundle.putString("translate", translate);
            bundle.putString("diagnose", diagnose);
            intent9.putExtras(bundle);
            startActivity(intent9);
        });
    }//Oncreate


     private void initView() {
    spinnerFrom = findViewById(R.id.spinner_from);
    spinnerTo = findViewById(R.id.spinner_to);
    etOriginal = findViewById(R.id.et_original);
    etTranslate = findViewById(R.id.et_translate);
    etDiagnose = findViewById(R.id.et_diagnose);
    mainScrollView = findViewById(R.id.main_scrollview);
    wenHuaZhenDuanATv = findViewById(R.id.wenhuazhenduana);
    }

    // 辅助方法1：获取数据库中所有关键词
    private List<String>getAllKeywordsFromDb (String dbName){
        List<String> keywords = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            DBHelper helper = new DBHelper(this, dbName);
            db = helper.getReadableDatabase();
            if (db == null) return keywords;
            // 只查询key列
            cursor = db.query(
                    DBHelper.TABLE_NAME,
                    new String[]{DBHelper.COL_KEY},
                    null, null, null, null, null
            );
            if (cursor.moveToFirst()) {
                do {
                    // 核心修复：先获取列索引并校验有效性
                    int keyColumnIndex = cursor.getColumnIndex(DBHelper.COL_KEY);
                    String key = "";
                    // 只有索引有效（≥0）且值非空时，才获取字符串
                    if (keyColumnIndex != -1 && !cursor.isNull(keyColumnIndex)) {
                        key = cursor.getString(keyColumnIndex);
                    }
                    // 过滤空值，避免无效关键词
                    if (key != null && !key.trim().isEmpty()) {
                        keywords.add(key.trim());
                    }
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e("Diagnose", "获取所有关键词失败：" + e.getMessage());
        } finally {
            if (cursor != null) cursor.close();
            if (db != null && db.isOpen()) db.close();
        }
        return keywords;
    }


}