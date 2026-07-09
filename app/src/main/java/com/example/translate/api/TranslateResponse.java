package com.example.translate.api;

import java.util.List;

public class TranslateResponse {
    private int error_code;
    private String error_msg;
    private List<Result> trans_result;

    public int getError_code() { return error_code; }
    public void setError_code(int error_code) { this.error_code = error_code; }
    public String getError_msg() { return error_msg; }
    public void setError_msg(String error_msg) { this.error_msg = error_msg; }
    public List<Result> getTrans_result() { return trans_result; }
    public void setTrans_result(List<Result> trans_result) { this.trans_result = trans_result; }

    public static class Result {
        private String src;
        private String dst;

        public String getSrc() { return src; }
        public void setSrc(String src) { this.src = src; }
        public String getDst() { return dst; }
        public void setDst(String dst) { this.dst = dst; }
    }
}