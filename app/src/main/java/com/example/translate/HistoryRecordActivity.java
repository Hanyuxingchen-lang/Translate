package com.example.translate;

import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.List;

public class HistoryRecordActivity extends AppCompatActivity {

    private LinearLayout llHistoryContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history_record);

        llHistoryContainer = findViewById(R.id.ll_history_container);
        // 加载历史记录
        loadHistoryRecords();
    }

    // 加载所有历史记录并显示（已修复语法错误，无SP/DP报错）
    private void loadHistoryRecords() {
        List<HistoryRecord> list = SPUtil.getHistoryList(this); // 修正：去掉 context: 写法
        if (list.isEmpty()) {
            // 无记录时显示提示
            TextView emptyTip = new TextView(this); // 修正：去掉 context: 写法
            emptyTip.setText("暂无翻译诊断记录");
            emptyTip.setTextSize(16); // 修正：直接写数字，去掉 sp
            emptyTip.setGravity(Gravity.CENTER);
            emptyTip.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            // 无单位时的内边距（直接写数字）
            emptyTip.setPadding(20, 40, 20, 40);
            llHistoryContainer.addView(emptyTip);
            return;
        }

        // 遍历记录，逐个添加到布局
        for (HistoryRecord record : list) {
            // 单个记录的容器
            LinearLayout itemLayout = new LinearLayout(this);
            itemLayout.setOrientation(LinearLayout.VERTICAL);
            itemLayout.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            // 无单位时的内边距（直接写数字）
            itemLayout.setPadding(12, 12, 12, 12);
            // 可选：添加背景（如果没有shape_history_item，可注释掉这行）
            // itemLayout.setBackgroundResource(R.drawable.shape_history_item);

            // 时间
            TextView tvTime = new TextView(this);
            tvTime.setText("📅 " + record.getCreateTime());
            tvTime.setTextSize(12); // 去掉 sp
            tvTime.setTextColor(getResources().getColor(android.R.color.darker_gray));

            // 原句
            TextView tvOriginal = new TextView(this);
            tvOriginal.setText("原句：" + record.getOriginalText());
            tvOriginal.setTextSize(14); // 去掉 sp
            tvOriginal.setTextColor(getResources().getColor(android.R.color.black));

            // 翻译后
            TextView tvTranslated = new TextView(this);
            tvTranslated.setText("翻译：" + record.getTranslatedText());
            tvTranslated.setTextSize(14); // 去掉 sp
            tvTranslated.setTextColor(getResources().getColor(R.color.blue)); // 确保 colors.xml 中有 blue

            // 诊断结果
            TextView tvDiagnose = new TextView(this);
            tvDiagnose.setText("诊断：" + record.getDiagnoseResult());
            tvDiagnose.setTextSize(14); // 去掉 sp
            tvDiagnose.setTextColor(getResources().getColor(android.R.color.darker_gray));
            tvDiagnose.setMaxLines(Integer.MAX_VALUE);
            // 行间距（用 setLineSpacing，单位是像素，1.2f 倍）
            tvDiagnose.setLineSpacing(2, 1.2f);

            // 添加到item布局
            itemLayout.addView(tvTime);
            itemLayout.addView(tvOriginal);
            itemLayout.addView(tvTranslated);
            itemLayout.addView(tvDiagnose);

            // 添加到总容器
            llHistoryContainer.addView(itemLayout);
        }
    }
}