package com.example.translate;

// 标准例句Bean，绑定文字+对应音频
public class SentenceBean {
    private String text;
    private int audioResId;

    public SentenceBean(String text, int audioResId) {
        this.text = text;
        this.audioResId = audioResId;
    }

    public String getText() {
        return text;
    }

    public int getAudioResId() {
        return audioResId;
    }
}