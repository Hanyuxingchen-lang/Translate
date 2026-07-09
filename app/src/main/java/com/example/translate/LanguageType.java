package com.example.translate;

public enum LanguageType {
    EN("英语", "en-US"),
    ZH("汉语", "zh-CN"),
    FR("法语", "fr"),
    RU("俄语", "ru"),
    ES("西班牙语", "es"),
    JP("日语", "ja-JP"),
    KR("韩语", "ko-KR");

    private final String name;
    private final String code;

    LanguageType(String name, String code) {
        this.name = name;
        this.code = code;
    }

    public String getName() { return name; }
    public String getCode() { return code; }
}