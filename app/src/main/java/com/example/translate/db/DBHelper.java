package com.example.translate.db;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import androidx.annotation.Nullable;

public class DBHelper extends SQLiteOpenHelper {
    // 表名
    public static final String TABLE_NAME = "culture_info";
    // 列名
    public static final String COL_KEY = "关键词";
    public static final String COL_CHINA = "china";
    public static final String COL_ENGLAND = "england";
    public static final String COL_AMERICA = "america";
    public static final String COL_RUSSIA = "russia";
    public static final String COL_FRANCE = "france";


    // 构造函数（指定数据库名）
    public DBHelper(@Nullable Context context, String dbName) {
        super(context, dbName, null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // 和DatabaseManager中的建表语句完全一致
        String createTable = " CREATE TABLE IF NOT EXISTS " + TABLE_NAME + " (" +
                COL_KEY + " TEXT PRIMARY KEY," +
                COL_CHINA + " TEXT," +
                COL_ENGLAND + " TEXT," +
                COL_AMERICA + " TEXT," +
                COL_RUSSIA + " TEXT," +
                COL_FRANCE + " TEXT)";
        db.execSQL(createTable);
        // 初始化一行测试数据
        //String insertInit = "INSERT INTO " + TABLE_NAME +
             //   " VALUES ('China', 'China', 'China', 'China', 'China', 'China')";
        //db.execSQL(insertInit);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // 升级逻辑（删除旧表重建）
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }
}