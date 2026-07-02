package ru.natk.exammdk0103;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class BookDatabaseHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "book_manager.db";
    private static final int DB_VERSION = 3;
    public static final long AUTH_USER_NOT_FOUND = -1;
    public static final long AUTH_BAD_PASSWORD = -2;

    public BookDatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE users (" +
                "_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "login TEXT NOT NULL UNIQUE, " +
                "password TEXT NOT NULL)");
        db.execSQL("CREATE TABLE auth_log (" +
                "_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "user_id INTEGER NOT NULL, " +
                "created_at INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE books (" +
                "_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "title TEXT NOT NULL, " +
                "date_text TEXT NOT NULL, " +
                "image_name TEXT NOT NULL)");
        db.execSQL("CREATE TABLE settings (" +
                "_id INTEGER PRIMARY KEY CHECK (_id = 1), " +
                "orders INTEGER NOT NULL, " +
                "promos INTEGER NOT NULL, " +
                "news INTEGER NOT NULL)");

        db.execSQL("INSERT INTO settings (_id, orders, promos, news) VALUES (1, 1, 1, 0)");
        seedBooks(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS auth_log");
        db.execSQL("DROP TABLE IF EXISTS books");
        db.execSQL("DROP TABLE IF EXISTS users");
        db.execSQL("DROP TABLE IF EXISTS settings");
        onCreate(db);
    }

    public long registerUser(String login, String password) {
        SQLiteDatabase db = getWritableDatabase();
        long existingId = findUserId(db, login);
        if (existingId > 0) {
            return -1;
        }

        ContentValues values = new ContentValues();
        values.put("login", login);
        values.put("password", password);
        return db.insert("users", null, values);
    }

    public long authenticateUser(String login, String password) {
        SQLiteDatabase db = getWritableDatabase();
        try (Cursor cursor = db.rawQuery("SELECT _id, password FROM users WHERE login = ?",
                new String[]{login})) {
            if (!cursor.moveToFirst()) {
                return AUTH_USER_NOT_FOUND;
            }

            long userId = cursor.getLong(0);
            String savedPassword = cursor.getString(1);
            if (!savedPassword.equals(password)) {
                return AUTH_BAD_PASSWORD;
            }

            recordLogin(db, userId);
            return userId;
        }
    }

    public String userLogin(long userId) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.rawQuery("SELECT login FROM users WHERE _id = ?",
                new String[]{String.valueOf(userId)})) {
            if (cursor.moveToFirst()) {
                return cursor.getString(0);
            }
        }
        return latestUserName();
    }

    public String latestUserName() {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.rawQuery(
                "SELECT u.login FROM users u INNER JOIN auth_log l ON l.user_id = u._id " +
                        "ORDER BY l._id DESC LIMIT 1",
                null)) {
            if (cursor.moveToFirst()) {
                return cursor.getString(0);
            }
        }
        return contextStringFallback();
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

    private long findUserId(SQLiteDatabase db, String login) {
        try (Cursor cursor = db.rawQuery("SELECT _id FROM users WHERE login = ?", new String[]{login})) {
            if (cursor.moveToFirst()) {
                return cursor.getLong(0);
            }
        }
        return -1;
    }

    private void recordLogin(SQLiteDatabase db, long userId) {
        ContentValues values = new ContentValues();
        values.put("user_id", userId);
        values.put("created_at", System.currentTimeMillis());
        db.insert("auth_log", null, values);
    }

    private void seedBooks(SQLiteDatabase db) {
        insertBook(db, "Гарри Поттер и философский\nкамень", "22 декабря, в 11:20", "book_potter");
        insertBook(db, "Алиса в стране чудес", "23 декабря, в 12:40", "book_alice");
    }

    private void insertBook(SQLiteDatabase db, String title, String dateText, String imageName) {
        ContentValues values = new ContentValues();
        values.put("title", title);
        values.put("date_text", dateText);
        values.put("image_name", imageName);
        db.insert("books", null, values);
    }

    private String contextStringFallback() {
        return "Гость";
    }
}
