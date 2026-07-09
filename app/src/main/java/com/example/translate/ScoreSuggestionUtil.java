package com.example.translate;

public class ScoreSuggestionUtil {
    public static String getSuggestion(int score) {
        if (score < 60) {
            return "不合格：发音偏差明显，建议重新学习基础发音并跟读标准音频";
        } else if (score >= 60 && score <= 79) {
            return "需加强练习：发音基本可辨识，语调、重音存在明显问题，多模仿标准发音";
        } else if (score >= 80 && score <= 89) {
            return "良好：发音较标准，语调自然，仅少量细节可进一步优化";
        } else {
            return "优秀：发音标准地道，流畅度与准确度均达到较高水平";
        }
    }
}