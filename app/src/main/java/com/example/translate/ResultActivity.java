package com.example.translate;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

public class ResultActivity extends AppCompatActivity {
    private TextView tvLang, tvScore, tvSuggest, tvAccuracy, tvTone, tvSpeed, tvEmpty;
    private TextView tvStandardText, tvUserVoiceText;
    private RecyclerView rv;
    private WordAdapter adapter;
    private List<WordBean> list = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);
        tvLang = findViewById(R.id.tv_language_show);
        tvScore = findViewById(R.id.tv_overall_score);
        tvSuggest = findViewById(R.id.tv_suggestion);
        tvAccuracy = findViewById(R.id.tv_accuracy);
        tvTone = findViewById(R.id.tv_tone);
        tvSpeed = findViewById(R.id.tv_speed);
        tvEmpty = findViewById(R.id.tv_empty);

        tvStandardText = findViewById(R.id.tv_standard_text);
        tvUserVoiceText = findViewById(R.id.tv_user_voice_text);

        rv = findViewById(R.id.rv_words);
        Button btnBack = findViewById(R.id.btn_back);

        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new WordAdapter(list);
        rv.setAdapter(adapter);
        parseData();
        btnBack.setOnClickListener(v -> finish());
    }

    private void parseData() {
        Intent intent = getIntent();
        if (intent == null || !intent.hasExtra("resultData")) {
            tvEmpty.setVisibility(View.VISIBLE);
            return;
        }
        try {
            JSONObject root = new JSONObject(intent.getStringExtra("resultData"));
            JSONObject result = root.getJSONObject("result");

            String lang = result.optString("language_name", "");
            int overall = result.getInt("overall");
            String userVoiceText = result.optString("user_voice_text", "");
            String standardText = result.optString("standard_text", "未获取到标准文本");

            tvLang.setText(lang + " 发音评测");
            tvScore.setText(String.valueOf(overall));
            tvSuggest.setText(ScoreSuggestionUtil.getSuggestion(overall));
            tvAccuracy.setText(result.getInt("phone_score") + " 分");
            tvTone.setText(result.getInt("tone_score") + " 分");
            tvSpeed.setText(result.getInt("speed_score") + " 分");

            // 标准文本正常显示
            tvStandardText.setText("标准文本：" + standardText);

            // 发音对比 + 差异标红
            if (overall == 0) {
                tvUserVoiceText.setText("你的发音：未检测到声音");
            } else if (userVoiceText.isEmpty()) {
                tvUserVoiceText.setText("你的发音：识别失败");
            } else {
                String showText = "你的发音：" + userVoiceText;
                // 对比标准文本，不一致部分标红
                SpannableString spannable = getDiffHighlight(showText, standardText, userVoiceText);
                tvUserVoiceText.setText(spannable);
            }

            JSONArray words = result.getJSONArray("words");
            list.clear();
            for (int i = 0; i < words.length(); i++) {
                JSONObject o = words.getJSONObject(i);
                WordBean b = new WordBean();
                b.setWord(o.getString("word"));
                b.setScore(o.getInt("score"));
                b.setTip(o.getString("tip"));
                list.add(b);
            }

            if (list.isEmpty()) {
                tvEmpty.setVisibility(View.VISIBLE);
                rv.setVisibility(View.GONE);
            } else {
                tvEmpty.setVisibility(View.GONE);
                rv.setVisibility(View.VISIBLE);
                adapter.notifyDataSetChanged();
            }

        } catch (JSONException e) {
            e.printStackTrace();
            tvEmpty.setVisibility(View.VISIBLE);
        }
    }

    /**
     * 文字差异标红工具方法
     */
    private SpannableString getDiffHighlight(String fullShow, String standard, String user) {
        SpannableString sp = new SpannableString(fullShow);
        // 前缀 "你的发音：" 长度
        int prefixLen = "你的发音：".length();
        String stdLower = standard.toLowerCase();
        String userLower = user.toLowerCase();

        // 简单逐字符对比，不一致标红色
        int minLen = Math.min(stdLower.length(), userLower.length());
        for (int i = 0; i < minLen; i++) {
            if (stdLower.charAt(i) != userLower.charAt(i)) {
                int start = prefixLen + i;
                int end = start + 1;
                sp.setSpan(new ForegroundColorSpan(Color.RED), start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
        }
        // 处理长度多出的部分，全部标红
        if (userLower.length() > stdLower.length()) {
            int start = prefixLen + stdLower.length();
            int end = prefixLen + userLower.length();
            sp.setSpan(new ForegroundColorSpan(Color.RED), start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        return sp;
    }

    public static class WordBean {
        private String word;
        private int score;
        private String tip;

        public String getWord() { return word; }
        public void setWord(String word) { this.word = word; }
        public int getScore() { return score; }
        public void setScore(int score) { this.score = score; }
        public String getTip() { return tip; }
        public void setTip(String tip) { this.tip = tip; }
    }

    public static class WordAdapter extends RecyclerView.Adapter<WordAdapter.VH> {
        private final List<WordBean> list;
        public WordAdapter(List<WordBean> list) { this.list = list; }

        @Override
        public VH onCreateViewHolder(ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_word_analysis, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(VH h, int pos) {
            WordBean b = list.get(pos);
            h.tvWord.setText(b.getWord());
            h.tvScore.setText(b.getScore() + " 分");
            h.tvTip.setText(b.getTip());
        }

        @Override
        public int getItemCount() { return list.size(); }

        public static class VH extends RecyclerView.ViewHolder {
            TextView tvWord, tvScore, tvTip;
            public VH(View v) {
                super(v);
                tvWord = v.findViewById(R.id.tv_word);
                tvScore = v.findViewById(R.id.tv_word_score);
                tvTip = v.findViewById(R.id.tv_tip);
            }
        }
    }
}