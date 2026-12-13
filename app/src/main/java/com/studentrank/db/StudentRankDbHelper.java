package com.studentrank.db;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * SQLite database schema and connection helper for StudentRank.
 * Demonstrates Lab 11 (SQLite database creation, relational schema, and lifecycle management).
 */
public class StudentRankDbHelper extends SQLiteOpenHelper {
    public static final String DATABASE_NAME = "student_rank.db";
    public static final int DATABASE_VERSION = 1;

    public static final String TABLE_STUDENTS = "students";
    public static final String COL_ID = "id";
    public static final String COL_STUDENT_ID = "student_id";
    public static final String COL_NAME = "name";
    public static final String COL_USN = "usn";
    public static final String COL_CLASS_NAME = "class_name";
    public static final String COL_DEPARTMENT = "department";
    public static final String COL_SEMESTER = "semester";

    public static final String TABLE_SUBJECTS = "subjects";
    public static final String COL_SUBJECT_CODE = "code";
    public static final String COL_SUBJECT_NAME = "name";
    public static final String COL_MAX_MARKS = "max_marks";
    public static final String COL_PASS_MARKS = "pass_marks";

    public static final String TABLE_MARKS = "marks";
    public static final String COL_MARKS_STUDENT_ID = "student_db_id";
    public static final String COL_MARKS_SUBJECT_ID = "subject_db_id";
    public static final String COL_MARKS_OBTAINED = "marks_obtained";

    public static final String TABLE_GRADING_RULES = "grading_rules";
    public static final String COL_GRADE = "grade";
    public static final String COL_MIN_PCT = "min_percentage";
    public static final String COL_DESCRIPTION = "description";
    public static final String COL_SORT_ORDER = "sort_order";

    public static final String TABLE_SETTINGS = "app_settings";
    public static final String COL_SETTING_KEY = "setting_key";
    public static final String COL_SETTING_VALUE = "setting_value";

    public StudentRankDbHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_STUDENTS + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_STUDENT_ID + " TEXT NOT NULL UNIQUE, "
                + COL_NAME + " TEXT NOT NULL, "
                + COL_USN + " TEXT NOT NULL UNIQUE, "
                + COL_CLASS_NAME + " TEXT NOT NULL, "
                + COL_DEPARTMENT + " TEXT NOT NULL, "
                + COL_SEMESTER + " INTEGER NOT NULL DEFAULT 3"
                + ");");

        db.execSQL("CREATE TABLE " + TABLE_SUBJECTS + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_SUBJECT_CODE + " TEXT NOT NULL UNIQUE, "
                + COL_SUBJECT_NAME + " TEXT NOT NULL, "
                + COL_MAX_MARKS + " INTEGER NOT NULL, "
                + COL_PASS_MARKS + " INTEGER NOT NULL"
                + ");");

        db.execSQL("CREATE TABLE " + TABLE_MARKS + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_MARKS_STUDENT_ID + " INTEGER NOT NULL, "
                + COL_MARKS_SUBJECT_ID + " INTEGER NOT NULL, "
                + COL_MARKS_OBTAINED + " INTEGER NOT NULL, "
                + "UNIQUE(" + COL_MARKS_STUDENT_ID + ", " + COL_MARKS_SUBJECT_ID + "), "
                + "FOREIGN KEY(" + COL_MARKS_STUDENT_ID + ") REFERENCES " + TABLE_STUDENTS + "(" + COL_ID + ") ON DELETE CASCADE, "
                + "FOREIGN KEY(" + COL_MARKS_SUBJECT_ID + ") REFERENCES " + TABLE_SUBJECTS + "(" + COL_ID + ") ON DELETE CASCADE"
                + ");");

        db.execSQL("CREATE TABLE " + TABLE_GRADING_RULES + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_GRADE + " TEXT NOT NULL UNIQUE, "
                + COL_MIN_PCT + " REAL NOT NULL, "
                + COL_DESCRIPTION + " TEXT NOT NULL, "
                + COL_SORT_ORDER + " INTEGER NOT NULL"
                + ");");

        db.execSQL("CREATE TABLE " + TABLE_SETTINGS + " ("
                + COL_SETTING_KEY + " TEXT PRIMARY KEY, "
                + COL_SETTING_VALUE + " TEXT NOT NULL"
                + ");");

        seedDefaultGradingRules(db);
    }

    private void seedDefaultGradingRules(SQLiteDatabase db) {
        Object[][] defaults = {
                {"O", 90.0, "Outstanding (90% - 100%)", 1},
                {"A+", 80.0, "Excellent (80% - 89.99%)", 2},
                {"A", 70.0, "Very Good (70% - 79.99%)", 3},
                {"B+", 60.0, "Good (60% - 69.99%)", 4},
                {"B", 50.0, "Above Average (50% - 59.99%)", 5},
                {"C", 40.0, "Pass (40% - 49.99%)", 6},
                {"F", 0.0, "Fail (< 40% or failed any subject)", 7}
        };
        for (Object[] row : defaults) {
            db.execSQL("INSERT INTO " + TABLE_GRADING_RULES
                            + " (" + COL_GRADE + ", " + COL_MIN_PCT + ", " + COL_DESCRIPTION + ", " + COL_SORT_ORDER + ")"
                            + " VALUES (?, ?, ?, ?);",
                    row);
        }
        db.execSQL("INSERT INTO " + TABLE_SETTINGS + " (" + COL_SETTING_KEY + ", " + COL_SETTING_VALUE + ") VALUES (?, ?);",
                new Object[]{"min_pass_percentage", "40.0"});
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MARKS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SUBJECTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_STUDENTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_GRADING_RULES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SETTINGS);
        onCreate(db);
    }
}
