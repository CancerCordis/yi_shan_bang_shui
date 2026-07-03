package com.example.yangjing;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

public class MyDBHelper extends SQLiteOpenHelper{
    public MyDBHelper(Context context) {
        super(context, "MyDatabase", null, 1);
    }
    @Override
    public void onCreate(SQLiteDatabase db) {
        // 在此方法中创建数据库表
        Log.d("","dbworking");
        String createTableSQL = "CREATE TABLE IF NOT EXISTS CBRdb ("
                + "name VARCHAR(255) PRIMARY KEY , "
                + "ImageData BLOB);";
        db.execSQL(createTableSQL);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // 数据库升级时的操作
    }
}
