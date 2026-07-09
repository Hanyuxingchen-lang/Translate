package com.example.translate;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class HistoryRecord implements Serializable {
    private String originalText;
    private String translatedText;
    private String diagnoseResult;
    private String createTime;

    // 【必须添加】无参构造方法（Gson 反序列化的核心要求）
    public HistoryRecord() {}

    // 原有的有参构造方法
    public HistoryRecord(String originalText, String translatedText, String diagnoseResult) {
        this.originalText = originalText;
        this.translatedText = translatedText;
        this.diagnoseResult = diagnoseResult;
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.CHINA);
        this.createTime = sdf.format(new Date());
    }

    // 所有 Getter/Setter 方法（必须完整，Gson 依赖）
    public String getOriginalText() { return originalText; }
    public void setOriginalText(String originalText) { this.originalText = originalText; }

    public String getTranslatedText() { return translatedText; }
    public void setTranslatedText(String translatedText) { this.translatedText = translatedText; }

    public String getDiagnoseResult() { return diagnoseResult; }
    public void setDiagnoseResult(String diagnoseResult) { this.diagnoseResult = diagnoseResult; }

    public String getCreateTime() { return createTime; }
    public void setCreateTime(String createTime) { this.createTime = createTime; }
}