package com.example.translate;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class SPUtil {
    private static final String SP_NAME = "translate_history";
    private static  String KEY_HISTORY_LIST = "history_list";
    private static SharedPreferences sp;
    private static final String TAG = "SPUtil"; // 日志标签

    // ===================== 【核心新增】获取当前账号的独立 KEY =====================
    private static void updateHistoryKey(Context context) {
        Account account = ExternalAccountUtil.getAccount(context);
        if (account != null) {
            KEY_HISTORY_LIST = "history_list_" + account.getUsername();
        } else {
            KEY_HISTORY_LIST = "history_list_default";
        }
    }
    private static void initSP(Context context) {
        if (sp == null) {
            sp = context.getApplicationContext().getSharedPreferences(SP_NAME, Context.MODE_PRIVATE);
        }
        // 每次初始化都更新为当前账号的KEY
        updateHistoryKey(context);
    }

    // 保存单条历史记录（优化版，彻底解决覆盖问题）
    public static void saveHistoryRecord(Context context, HistoryRecord record) {
        initSP(context);
        // 1. 强制读取最新的历史列表（避免内存缓存导致的旧数据）
        List<HistoryRecord> list = getHistoryList(context);
        Log.d(TAG, "保存前历史列表大小：" + list.size()); // 日志排查

        // 2. 新记录添加到列表头部（最新的在最前面）
        list.add(0, record);
        Log.d(TAG, "保存后历史列表大小：" + list.size()); // 日志排查

        // 3. 转JSON并保存（apply() 异步提交，避免主线程阻塞）
        Gson gson = new Gson();
        String json = gson.toJson(list);
        Log.d(TAG, "保存的JSON：" + json); // 日志排查
        sp.edit().putString(KEY_HISTORY_LIST, json).apply();
    }

    // 获取所有历史记录（优化版，强制返回非空列表）
    public static List<HistoryRecord> getHistoryList(Context context) {
        initSP(context);
        Gson gson = new Gson();
        String json = sp.getString(KEY_HISTORY_LIST, "");
        Log.d(TAG, "读取的JSON：" + json); // 日志排查

        Type type = new TypeToken<ArrayList<HistoryRecord>>() {}.getType();
        List<HistoryRecord> list = gson.fromJson(json, type);

        // 强制返回非空列表，避免空指针
        if (list == null) {
            Log.d(TAG, "读取到空列表，返回新列表");
            return new ArrayList<>();
        }
        return list;
    }

    // 只清除当前登录账号的历史记录
    public static void clearHistoryList(Context context) {
        initSP(context);
        sp.edit().remove(KEY_HISTORY_LIST).apply();
        Log.d(TAG, "当前账号历史记录已清空");
    }
}