package com.finalexam.aurawell.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.finalexam.aurawell.model.User;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "aurawell.db";
    private static final int DATABASE_VERSION = 2; // Incremented to trigger onUpgrade

    private static final String TABLE_USERS = "users";
    private static final String TABLE_SCREENINGS = "screenings";
    private static final String TABLE_REFERRALS = "referrals";

    private static final String COLUMN_USER_ID = "id";
    private static final String COLUMN_USER_FULL_NAME = "full_name";
    private static final String COLUMN_USER_EMAIL = "email";
    private static final String COLUMN_USER_PASSWORD = "password";
    private static final String COLUMN_USER_PHONE = "phone";
    private static final String COLUMN_USER_CHW_ID = "chw_id";

    private static final String COLUMN_SCREENING_ID = "id";
    private static final String COLUMN_SCREENING_CONDITION = "condition";
    private static final String COLUMN_SCREENING_DATE = "date"; // expect ISO yyyy-MM-dd or compatible

    private static final String COLUMN_REFERRAL_ID = "id";
    private static final String COLUMN_REFERRAL_RISK_LEVEL = "risk_level";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createUsersTable = "CREATE TABLE IF NOT EXISTS " + TABLE_USERS + " (" +
                COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_USER_FULL_NAME + " TEXT, " +
                COLUMN_USER_EMAIL + " TEXT UNIQUE, " +
                COLUMN_USER_PASSWORD + " TEXT, " +
                COLUMN_USER_PHONE + " TEXT, " +
                COLUMN_USER_CHW_ID + " TEXT)";
        db.execSQL(createUsersTable);

        String createScreeningsTable = "CREATE TABLE IF NOT EXISTS " + TABLE_SCREENINGS + " (" +
                COLUMN_SCREENING_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_SCREENING_CONDITION + " TEXT, " +
                COLUMN_SCREENING_DATE + " TEXT)";
        db.execSQL(createScreeningsTable);

        String createReferralsTable = "CREATE TABLE IF NOT EXISTS " + TABLE_REFERRALS + " (" +
                COLUMN_REFERRAL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_REFERRAL_RISK_LEVEL + " TEXT)";
        db.execSQL(createReferralsTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            // Add phone and chw_id columns to existing users table
            try {
                db.execSQL("ALTER TABLE " + TABLE_USERS + " ADD COLUMN " + COLUMN_USER_PHONE + " TEXT");
                db.execSQL("ALTER TABLE " + TABLE_USERS + " ADD COLUMN " + COLUMN_USER_CHW_ID + " TEXT");
            } catch (Exception e) {
                // If columns already exist, drop and recreate
                db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
                db.execSQL("DROP TABLE IF EXISTS " + TABLE_SCREENINGS);
                db.execSQL("DROP TABLE IF EXISTS " + TABLE_REFERRALS);
                onCreate(db);
            }
        }
    }

    public long addUser(User user) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_FULL_NAME, user.getFullName());
        values.put(COLUMN_USER_EMAIL, user.getEmail());
        values.put(COLUMN_USER_PASSWORD, user.getPassword());
        if (user.getPhone() != null) {
            values.put(COLUMN_USER_PHONE, user.getPhone());
        }
        if (user.getChwId() != null) {
            values.put(COLUMN_USER_CHW_ID, user.getChwId());
        }
        long id = db.insert(TABLE_USERS, null, values);
        db.close();
        return id;
    }

    public int updateUser(User user) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_FULL_NAME, user.getFullName());
        values.put(COLUMN_USER_EMAIL, user.getEmail());
        // Only update password if it's not null/empty
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            values.put(COLUMN_USER_PASSWORD, user.getPassword());
        }
        if (user.getPhone() != null) {
            values.put(COLUMN_USER_PHONE, user.getPhone());
        }
        if (user.getChwId() != null) {
            values.put(COLUMN_USER_CHW_ID, user.getChwId());
        }

        int rowsAffected = db.update(TABLE_USERS, values, COLUMN_USER_ID + " = ?",
                new String[]{String.valueOf(user.getId())});
        db.close();
        return rowsAffected;
    }

    public User getUser(String identifier, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        User user = null;
        try {
            // Check if identifier is email or ID
            String sql = "SELECT * FROM " + TABLE_USERS + " WHERE (" +
                    COLUMN_USER_EMAIL + " = ? OR " + COLUMN_USER_ID + " = ?) AND " +
                    COLUMN_USER_PASSWORD + " = ?";

            // Try to parse identifier as ID, if it fails use -1 (no match)
            String idValue = "-1";
            try {
                Integer.parseInt(identifier);
                idValue = identifier;
            } catch (NumberFormatException e) {
                // Not a number, keep -1
            }

            cursor = db.rawQuery(sql, new String[]{identifier, idValue, password});

            if (cursor != null && cursor.moveToFirst()) {
                user = new User();
                int idxId = cursor.getColumnIndex(COLUMN_USER_ID);
                int idxName = cursor.getColumnIndex(COLUMN_USER_FULL_NAME);
                int idxEmail = cursor.getColumnIndex(COLUMN_USER_EMAIL);
                int idxPassword = cursor.getColumnIndex(COLUMN_USER_PASSWORD);
                int idxPhone = cursor.getColumnIndex(COLUMN_USER_PHONE);
                int idxChwId = cursor.getColumnIndex(COLUMN_USER_CHW_ID);

                if (idxId >= 0) user.setId(cursor.getInt(idxId));
                if (idxName >= 0) user.setFullName(cursor.getString(idxName));
                if (idxEmail >= 0) user.setEmail(cursor.getString(idxEmail));
                if (idxPassword >= 0) user.setPassword(cursor.getString(idxPassword));
                if (idxPhone >= 0) user.setPhone(cursor.getString(idxPhone));
                if (idxChwId >= 0) user.setChwId(cursor.getString(idxChwId));
            }
        } finally {
            if (cursor != null) cursor.close();
        }
        return user;
    }

    public boolean emailExists(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_USERS + " WHERE " + COLUMN_USER_EMAIL + " = ?", new String[]{email});
            if (cursor != null && cursor.moveToFirst()) {
                int count = cursor.getInt(0);
                return count > 0;
            }
        } finally {
            if (cursor != null) cursor.close();
        }
        return false;
    }

    public User getUserById(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        User user = null;
        try {
            cursor = db.rawQuery("SELECT * FROM " + TABLE_USERS + " WHERE " + COLUMN_USER_ID + " = ?", new String[]{String.valueOf(userId)});
            if (cursor != null && cursor.moveToFirst()) {
                user = new User();
                int idxId = cursor.getColumnIndex(COLUMN_USER_ID);
                int idxName = cursor.getColumnIndex(COLUMN_USER_FULL_NAME);
                int idxEmail = cursor.getColumnIndex(COLUMN_USER_EMAIL);
                int idxPhone = cursor.getColumnIndex(COLUMN_USER_PHONE);
                int idxChwId = cursor.getColumnIndex(COLUMN_USER_CHW_ID);
                int idxPassword = cursor.getColumnIndex(COLUMN_USER_PASSWORD);

                if (idxId >= 0) user.setId(cursor.getInt(idxId));
                if (idxName >= 0) user.setFullName(cursor.getString(idxName));
                if (idxEmail >= 0) user.setEmail(cursor.getString(idxEmail));
                if (idxPhone >= 0) user.setPhone(cursor.getString(idxPhone));
                if (idxChwId >= 0) user.setChwId(cursor.getString(idxChwId));
                if (idxPassword >= 0) user.setPassword(cursor.getString(idxPassword));
            }
        } finally {
            if (cursor != null) cursor.close();
        }
        return user;
    }

    /**
     * Count screenings for a given condition within the last `days` days.
     * Expects screening dates stored in a format SQLite date() understands (YYYY-MM-DD).
     */
    public int getScreeningCountByCondition(String condition, int days) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        int count = 0;
        try {
            String sql = "SELECT COUNT(*) FROM " + TABLE_SCREENINGS +
                    " WHERE " + COLUMN_SCREENING_CONDITION + " = ? AND " +
                    COLUMN_SCREENING_DATE + " >= date('now', '-" + days + " days')";
            cursor = db.rawQuery(sql, new String[]{condition});
            if (cursor != null && cursor.moveToFirst()) {
                count = cursor.getInt(0);
            }
        } finally {
            if (cursor != null) cursor.close();
        }
        return count;
    }

    public int getHighRiskReferralCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        int count = 0;
        try {
            cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_REFERRALS + " WHERE " + COLUMN_REFERRAL_RISK_LEVEL + " = ?", new String[]{"high"});
            if (cursor != null && cursor.moveToFirst()) {
                count = cursor.getInt(0);
            }
        } finally {
            if (cursor != null) cursor.close();
        }
        return count;
    }

    // Optional helpers to insert sample screening/referral rows for testing
    public long addScreening(String condition, String isoDate) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_SCREENING_CONDITION, condition);
        values.put(COLUMN_SCREENING_DATE, isoDate);
        long id = db.insert(TABLE_SCREENINGS, null, values);
        db.close();
        return id;
    }

    public long addReferral(String riskLevel) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_REFERRAL_RISK_LEVEL, riskLevel);
        long id = db.insert(TABLE_REFERRALS, null, values);
        db.close();
        return id;
    }
}