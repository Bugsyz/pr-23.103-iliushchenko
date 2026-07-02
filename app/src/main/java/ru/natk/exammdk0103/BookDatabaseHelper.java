package ru.natk.exammdk0103;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class BookDatabaseHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "book_manager.db";
    private static final int DB_VERSION = 1;

    public BookDatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE users (_id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, password TEXT NOT NULL)");
        db.execSQL("CREATE TABLE settings (_id INTEGER PRIMARY KEY CHECK (_id = 1), orders INTEGER NOT NULL, promos INTEGER NOT NULL, news INTEGER NOT NULL)");
        db.execSQL("INSERT INTO settings (_id, orders, promos, news) VALUES (1, 1, 1, 0)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS users");
        db.execSQL("DROP TABLE IF EXISTS settings");
        onCreate(db);
    }

    public void saveUser(String name, String password) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("password", password);
        db.insert("users", null, values);
    }

    public String latestUserName() {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.rawQuery("SELECT name FROM users ORDER BY _id DESC LIMIT 1", null)) {
            if (cursor.moveToFirst()) {
                return cursor.getString(0);
            }
        }
        return "Яна";
    }

    public boolean[] readSettings() {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.rawQuery("SELECT orders, promos, news FROM settings WHERE _id = 1", null)) {
            if (cursor.moveToFirst()) {
                return new boolean[]{cursor.getInt(0) == 1, cursor.getInt(1) == 1, cursor.getInt(2) == 1};
            }
        }
        return new boolean[]{true, true, false};
    }

    public void saveSettings(boolean orders, boolean promos, boolean news) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("orders", orders ? 1 : 0);
        values.put("promos", promos ? 1 : 0);
        values.put("news", news ? 1 : 0);
        db.update("settings", values, "_id = 1", null);
    }
}
