package com.example.translate.model;

public class CultureBean {
    private String key;         // 关键词
    private String china;       // 中国文化含义
    private String england;     // 英国文化含义
    private String america;     // 美国文化含义
    private String russia;      // 俄国文化含义
    private String france;      // 法国文化含义


    // 空构造（必须有，数据库查询时需要）
    public CultureBean() {

    }

    // getter/setter
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CultureBean that = (CultureBean) o;
        return key.equals(that.key) &&
                china.equals(that.china) &&
                england.equals(that.england) &&
                america.equals(that.america) &&
                russia.equals(that.russia) &&
                france.equals(that.france);
    }
    @Override
    public int hashCode() {
        return java.util.Objects.hash(key, china, england, america, russia, france);
    }

    public String getKey() { return key; }
    public void setKey(String key) { this.key = key; }
    public String getChina() { return china; }
    public void setChina(String china) { this.china = china; }
    public String getEngland() { return england; }
    public void setEngland(String england) { this.england = england; }
    public String getAmerica() { return america; }
    public void setAmerica(String america) { this.america = america; }
    public String getRussia() { return russia; }
    public void setRussia(String russia) { this.russia = russia; }
    public String getFrance() { return france; }
    public void setFrance(String france) { this.france = france; }

}