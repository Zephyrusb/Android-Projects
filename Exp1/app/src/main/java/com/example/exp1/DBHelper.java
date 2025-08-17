package com.example.exp1;

import android.content.Context;
import android.database.sqlite.SQLiteOpenHelper;
import android.database.sqlite.SQLiteDatabase;
import android.content.ContentValues;
import android.database.Cursor;

public class DBHelper extends SQLiteOpenHelper {

    public static final String DB_NAME = "employees.db";
    public static final int DB_VERSION = 1;

    public static final String TABLE_EMP = "employees";
    public static final String COL_ID = "emp_id";
    public static final String COL_NAME = "name";
    public static final String COL_ADDRESS = "address";
    public static final String COL_DESIGNATION = "designation";

    public DBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String create = "CREATE TABLE " + TABLE_EMP + " ("
                + COL_ID + " TEXT PRIMARY KEY, "
                + COL_NAME + " TEXT NOT NULL, "
                + COL_ADDRESS + " TEXT, "
                + COL_DESIGNATION + " TEXT);";
        db.execSQL(create);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_EMP);
        onCreate(db);
    }

    // INSERT
    public boolean insertEmployee(String empId, String name, String address, String designation) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_ID, empId);
        cv.put(COL_NAME, name);
        cv.put(COL_ADDRESS, address);
        cv.put(COL_DESIGNATION, designation);
        long res = db.insert(TABLE_EMP, null, cv);
        return res != -1; // false if duplicate emp_id
    }

    // UPDATE (by emp_id)
    public boolean updateEmployee(String empId, String name, String address, String designation) {
        SQLiteDatabase db = this.getWritableDatabase();

        // ensure record exists
        try (Cursor c = db.rawQuery("SELECT " + COL_ID + " FROM " + TABLE_EMP + " WHERE " + COL_ID + "=?",
                new String[]{empId})) {
            if (c.getCount() == 0) return false;
        }

        ContentValues cv = new ContentValues();
        cv.put(COL_NAME, name);
        cv.put(COL_ADDRESS, address);
        cv.put(COL_DESIGNATION, designation);

        int rows = db.update(TABLE_EMP, cv, COL_ID + "=?", new String[]{empId});
        return rows > 0;
    }

    // DELETE (by emp_id)
    public boolean deleteEmployee(String empId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_EMP, COL_ID + "=?", new String[]{empId});
        return rows > 0;
    }

    // SEARCH (by emp_id)
    public Cursor getEmployeeById(String empId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_EMP + " WHERE " + COL_ID + "=?",
                new String[]{empId});
    }

    // VIEW ALL
    public Cursor getAllEmployees() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_EMP + " ORDER BY " + COL_NAME + " ASC", null);
    }
}
