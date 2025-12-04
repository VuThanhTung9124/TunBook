package com.example.myapplication;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "books.db";
    private static final int DATABASE_VERSION = 5;

    // ---------------- TABLE BOOKS ----------------
    public static final String TABLE_BOOKS = "books";
    public static final String COL_BOOK_ID = "book_id";
    public static final String COL_TITLE = "title";
    public static final String COL_AUTHOR = "author";
    public static final String COL_CATEGORY = "category";
    public static final String COL_PRICE = "price";
    public static final String COL_FAVORITE = "favorite";

    // ---------------- TABLE ACCOUNT ----------------
    public static final String TABLE_ACCOUNT = "account";
    public static final String COL_ACC_ID = "acc_id";
    public static final String COL_EMAIL = "email";
    public static final String COL_USERNAME = "username";
    public static final String COL_PASSWORD = "password";

    // ---------------- TABLE RENTER ----------------
    public static final String TABLE_RENTER = "renter";
    public static final String COL_RENTER_ID = "renter_id";
    public static final String COL_RENTER_BOOK_ID = "book_id";
    public static final String COL_RENTER_NAME = "name";
    public static final String COL_RENTER_PHONE = "phone";
    public static final String COL_RENTER_ADDRESS = "address";
    public static final String COL_RENTER_START = "start_date";
    public static final String COL_RENTER_END = "end_date";
    public static final String COL_RENTER_PAYMENT = "payment";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // ---------------- CREATE TABLE ----------------
    @Override
    public void onCreate(SQLiteDatabase db) {

        // Bảng BOOKS
        db.execSQL(
                "CREATE TABLE IF NOT EXISTS " + TABLE_BOOKS + "(" +
                        COL_BOOK_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                        COL_TITLE + " TEXT," +
                        COL_AUTHOR + " TEXT," +
                        COL_CATEGORY + " TEXT," +
                        COL_PRICE + " REAL," +
                        COL_FAVORITE + " INTEGER DEFAULT 0)"
        );

        // Bảng ACCOUNT
        db.execSQL(
                "CREATE TABLE IF NOT EXISTS " + TABLE_ACCOUNT + "(" +
                        COL_ACC_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                        COL_EMAIL + " TEXT," +
                        COL_USERNAME + " TEXT UNIQUE," +
                        COL_PASSWORD + " TEXT)"
        );

        // Bảng RENTER
        db.execSQL(
                "CREATE TABLE IF NOT EXISTS " + TABLE_RENTER + "(" +
                        COL_RENTER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                        COL_RENTER_BOOK_ID + " INTEGER," +
                        COL_RENTER_NAME + " TEXT," +
                        COL_RENTER_PHONE + " TEXT," +
                        COL_RENTER_ADDRESS + " TEXT," +
                        COL_RENTER_START + " TEXT," +
                        COL_RENTER_END + " TEXT," +
                        COL_RENTER_PAYMENT + " REAL)"
        );
    }

    // ---------------- SAFE UPGRADE ----------------
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        if (oldVersion < 4) {
            db.execSQL("ALTER TABLE " + TABLE_BOOKS +
                    " ADD COLUMN " + COL_FAVORITE + " INTEGER DEFAULT 0");
        }

        if (oldVersion < 5) {
            db.execSQL(
                    "CREATE TABLE IF NOT EXISTS " + TABLE_RENTER + "(" +
                            COL_RENTER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                            COL_RENTER_BOOK_ID + " INTEGER," +
                            COL_RENTER_NAME + " TEXT," +
                            COL_RENTER_PHONE + " TEXT," +
                            COL_RENTER_ADDRESS + " TEXT," +
                            COL_RENTER_START + " TEXT," +
                            COL_RENTER_END + " TEXT," +
                            COL_RENTER_PAYMENT + " REAL)"
            );
        }
    }

    // =================================================================
    //                         BOOK FUNCTIONS
    // =================================================================

    public long addBook(Book book) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COL_TITLE, book.getTitle());
        values.put(COL_AUTHOR, book.getAuthor());
        values.put(COL_CATEGORY, book.getCategory());
        values.put(COL_PRICE, book.getPrice());
        values.put(COL_FAVORITE, book.getFavorite());

        return db.insert(TABLE_BOOKS, null, values);
    }

    public int updateBook(Book book) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COL_TITLE, book.getTitle());
        values.put(COL_AUTHOR, book.getAuthor());
        values.put(COL_CATEGORY, book.getCategory());
        values.put(COL_PRICE, book.getPrice());
        values.put(COL_FAVORITE, book.getFavorite());

        return db.update(TABLE_BOOKS, values,
                COL_BOOK_ID + "=?",
                new String[]{String.valueOf(book.getId())});
    }

    public int deleteBook(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_BOOKS,
                COL_BOOK_ID + "=?",
                new String[]{String.valueOf(id)});
    }

    // ---------------- Helper chuyển Cursor -> Book ----------------
    private Book cursorToBook(Cursor cursor) {
        return new Book(
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_BOOK_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_TITLE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_AUTHOR)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_CATEGORY)),
                cursor.getDouble(cursor.getColumnIndexOrThrow(COL_PRICE)),
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_FAVORITE))
        );
    }

    public ArrayList<Book> getAllBooks() {
        ArrayList<Book> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_BOOKS, null);

        if (cursor.moveToFirst()) {
            do {
                list.add(cursorToBook(cursor));
            } while (cursor.moveToNext());
        }

        cursor.close();
        return list;
    }

    public ArrayList<Book> searchBooks(String keyword) {
        ArrayList<Book> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_BOOKS +
                        " WHERE " + COL_TITLE + " LIKE ? OR " +
                        COL_AUTHOR + " LIKE ? OR " +
                        COL_CATEGORY + " LIKE ?",
                new String[]{
                        "%" + keyword + "%",
                        "%" + keyword + "%",
                        "%" + keyword + "%"
                }
        );

        if (cursor.moveToFirst()) {
            do {
                list.add(cursorToBook(cursor));
            } while (cursor.moveToNext());
        }

        cursor.close();
        return list;
    }

    public ArrayList<Book> getBooksByCategory(String category) {
        ArrayList<Book> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_BOOKS +
                        " WHERE " + COL_CATEGORY + "=?",
                new String[]{category}
        );

        if (cursor.moveToFirst()) {
            do {
                list.add(cursorToBook(cursor));
            } while (cursor.moveToNext());
        }

        cursor.close();
        return list;
    }

    public ArrayList<Book> getFavoriteBooks() {
        ArrayList<Book> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_BOOKS +
                        " WHERE " + COL_FAVORITE + "=1",
                null
        );

        if (cursor.moveToFirst()) {
            do {
                list.add(cursorToBook(cursor));
            } while (cursor.moveToNext());
        }

        cursor.close();
        return list;
    }

    public double getTotalPrice() {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT SUM(" + COL_PRICE + ") FROM " + TABLE_BOOKS,
                null
        );

        double total = 0;
        if (cursor.moveToFirst()) total = cursor.getDouble(0);

        cursor.close();
        return total;
    }

    // =================================================================
    //                        ACCOUNT FUNCTIONS
    // =================================================================

    public long register(String email, String username, String password) {

        SQLiteDatabase db = this.getWritableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_ACCOUNT +
                        " WHERE " + COL_EMAIL + "=? OR " + COL_USERNAME + "=?",
                new String[]{email, username}
        );

        if (cursor.getCount() > 0) {
            cursor.close();
            return -1; // Email hoặc username đã tồn tại
        }
        cursor.close();

        ContentValues v = new ContentValues();
        v.put(COL_EMAIL, email);
        v.put(COL_USERNAME, username);
        v.put(COL_PASSWORD, password);

        return db.insert(TABLE_ACCOUNT, null, v);
    }

    public boolean login(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_ACCOUNT +
                        " WHERE " + COL_USERNAME + "=? AND " + COL_PASSWORD + "=?",
                new String[]{username, password}
        );

        boolean ok = cursor.getCount() > 0;
        cursor.close();
        return ok;
    }

    public Account getAccountByUsername(String username) {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_ACCOUNT +
                        " WHERE " + COL_USERNAME + "=?",
                new String[]{username}
        );

        if (cursor.moveToFirst()) {

            Account acc = new Account(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_ACC_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_EMAIL)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_USERNAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_PASSWORD))
            );

            cursor.close();
            return acc;
        }

        cursor.close();
        return null;
    }

    // =================================================================
    //                        RENTER FUNCTIONS
    // =================================================================

    public long addRenter(Renter renter) {

        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();

        v.put(COL_RENTER_BOOK_ID, renter.getBookId());
        v.put(COL_RENTER_NAME, renter.getName());
        v.put(COL_RENTER_PHONE, renter.getPhone());
        v.put(COL_RENTER_ADDRESS, renter.getAddress());
        v.put(COL_RENTER_START, renter.getStartDate());
        v.put(COL_RENTER_END, renter.getEndDate());
        v.put(COL_RENTER_PAYMENT, renter.getPayment());

        return db.insert(TABLE_RENTER, null, v);
    }

    public ArrayList<Renter> getRentersByBookId(int bookId) {

        ArrayList<Renter> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_RENTER + " WHERE " + COL_RENTER_BOOK_ID + "=?",
                new String[]{String.valueOf(bookId)}
        );

        if (cursor.moveToFirst()) {
            do {
                Renter r = new Renter(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_RENTER_ID)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_RENTER_BOOK_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_RENTER_NAME)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_RENTER_PHONE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_RENTER_ADDRESS)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_RENTER_START)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_RENTER_END)),
                        cursor.getDouble(cursor.getColumnIndexOrThrow(COL_RENTER_PAYMENT))
                );
                list.add(r);
            } while (cursor.moveToNext());
        }

        cursor.close();
        return list;
    }

    public int updateRenter(Renter r) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();

        v.put(COL_RENTER_NAME, r.getName());
        v.put(COL_RENTER_PHONE, r.getPhone());
        v.put(COL_RENTER_ADDRESS, r.getAddress());
        v.put(COL_RENTER_START, r.getStartDate());
        v.put(COL_RENTER_END, r.getEndDate());
        v.put(COL_RENTER_PAYMENT, r.getPayment());

        return db.update(TABLE_RENTER, v,
                COL_RENTER_ID + "=?",
                new String[]{String.valueOf(r.getId())});
    }

    public int deleteRenter(int renterId) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_RENTER,
                COL_RENTER_ID + "=?",
                new String[]{String.valueOf(renterId)});
    }

}
