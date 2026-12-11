package com.campushub.app.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.campushub.app.model.CourseItem;
import com.campushub.app.model.TaskItem;
import com.campushub.app.model.User;

import java.util.ArrayList;
import java.util.List;

/**
 * SQLite database helper managing Users, Tasks, and Courses for CampusHub.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "campushub.db";
    private static final int DATABASE_VERSION = 2;

    // Users table
    private static final String TABLE_USERS = "users";
    private static final String COL_USER_ID = "id";
    private static final String COL_USER_NAME = "name";
    private static final String COL_USER_EMAIL = "email";
    private static final String COL_USER_PASSWORD = "password";

    // Tasks table
    private static final String TABLE_TASKS = "tasks";
    private static final String COL_TASK_ID = "id";
    private static final String COL_TASK_TITLE = "title";
    private static final String COL_TASK_COURSE = "course_code";
    private static final String COL_TASK_DUE = "due_date";
    private static final String COL_TASK_PRIORITY = "priority";
    private static final String COL_TASK_COMPLETED = "is_completed";

    // Courses table
    private static final String TABLE_COURSES = "courses";
    private static final String COL_COURSE_ID = "id";
    private static final String COL_COURSE_CODE = "code";
    private static final String COL_COURSE_TITLE = "title";
    private static final String COL_COURSE_INSTRUCTOR = "instructor";
    private static final String COL_COURSE_SCHEDULE = "schedule";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_USERS + " ("
                + COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_USER_NAME + " TEXT NOT NULL, "
                + COL_USER_EMAIL + " TEXT UNIQUE NOT NULL, "
                + COL_USER_PASSWORD + " TEXT NOT NULL)");

        db.execSQL("CREATE TABLE " + TABLE_TASKS + " ("
                + COL_TASK_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_TASK_TITLE + " TEXT NOT NULL, "
                + COL_TASK_COURSE + " TEXT NOT NULL, "
                + COL_TASK_DUE + " TEXT NOT NULL, "
                + COL_TASK_PRIORITY + " TEXT NOT NULL, "
                + COL_TASK_COMPLETED + " INTEGER DEFAULT 0)");

        db.execSQL("CREATE TABLE " + TABLE_COURSES + " ("
                + COL_COURSE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_COURSE_CODE + " TEXT NOT NULL, "
                + COL_COURSE_TITLE + " TEXT NOT NULL, "
                + COL_COURSE_INSTRUCTOR + " TEXT NOT NULL, "
                + COL_COURSE_SCHEDULE + " TEXT NOT NULL)");

        seedInitialData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TASKS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_COURSES);
        onCreate(db);
    }

    private void seedInitialData(SQLiteDatabase db) {
        // Default demo account for quick testing
        ContentValues demoUser = new ContentValues();
        demoUser.put(COL_USER_NAME, "Afridi Shb");
        demoUser.put(COL_USER_EMAIL, "student@campus.edu");
        demoUser.put(COL_USER_PASSWORD, "Password123");
        db.insert(TABLE_USERS, null, demoUser);

        // Sample courses
        insertCourseRow(db, "CS-301", "Mobile Application Development", "Dr. Sarah Chen", "Mon/Wed 10:00 AM");
        insertCourseRow(db, "CS-315", "Database Management Systems", "Prof. David Kim", "Tue/Thu 11:30 AM");
        insertCourseRow(db, "SE-302", "Software Engineering", "Dr. Nadia Patel", "Mon/Wed 02:00 PM");
        insertCourseRow(db, "CS-340", "Computer Networks", "Prof. James Reed", "Fri 09:00 AM");

        // Sample tasks
        insertTaskRow(db, "Android Assignment 3: Adapters & Menus", "CS-301", "Dec 18, 2026", "High", 0);
        insertTaskRow(db, "Normalize ER Schema to 3NF", "CS-315", "Dec 20, 2026", "Medium", 0);
        insertTaskRow(db, "Sprint 2 Retrospective Document", "SE-302", "Dec 15, 2026", "Low", 1);
        insertTaskRow(db, "TCP/UDP Socket Lab Report", "CS-340", "Dec 22, 2026", "High", 0);
        insertTaskRow(db, "Material 3 UI Prototype Review", "CS-301", "Dec 12, 2026", "Medium", 1);
    }

    private void insertCourseRow(SQLiteDatabase db, String code, String title, String instructor, String schedule) {
        ContentValues cv = new ContentValues();
        cv.put(COL_COURSE_CODE, code);
        cv.put(COL_COURSE_TITLE, title);
        cv.put(COL_COURSE_INSTRUCTOR, instructor);
        cv.put(COL_COURSE_SCHEDULE, schedule);
        db.insert(TABLE_COURSES, null, cv);
    }

    private void insertTaskRow(SQLiteDatabase db, String title, String course, String due, String priority, int completed) {
        ContentValues cv = new ContentValues();
        cv.put(COL_TASK_TITLE, title);
        cv.put(COL_TASK_COURSE, course);
        cv.put(COL_TASK_DUE, due);
        cv.put(COL_TASK_PRIORITY, priority);
        cv.put(COL_TASK_COMPLETED, completed);
        db.insert(TABLE_TASKS, null, cv);
    }

    // --- User Authentication & Account Methods ---

    public boolean registerUser(String name, String email, String password) {
        if (emailExists(email)) {
            return false;
        }
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_USER_NAME, name.trim());
        cv.put(COL_USER_EMAIL, email.trim().toLowerCase());
        cv.put(COL_USER_PASSWORD, password);
        long result = db.insert(TABLE_USERS, null, cv);
        return result != -1;
    }

    public User authenticateUser(String email, String password) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.query(
                TABLE_USERS,
                new String[]{COL_USER_ID, COL_USER_NAME, COL_USER_EMAIL},
                COL_USER_EMAIL + " = ? AND " + COL_USER_PASSWORD + " = ?",
                new String[]{email.trim().toLowerCase(), password},
                null, null, null)) {
            if (cursor.moveToFirst()) {
                return new User(
                        cursor.getLong(0),
                        cursor.getString(1),
                        cursor.getString(2)
                );
            }
        }
        return null;
    }

    public boolean emailExists(String email) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.query(
                TABLE_USERS,
                new String[]{COL_USER_ID},
                COL_USER_EMAIL + " = ?",
                new String[]{email.trim().toLowerCase()},
                null, null, null)) {
            return cursor.getCount() > 0;
        }
    }

    public boolean updatePassword(String email, String newPassword) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_USER_PASSWORD, newPassword);
        int rows = db.update(TABLE_USERS, cv, COL_USER_EMAIL + " = ?",
                new String[]{email.trim().toLowerCase()});
        return rows > 0;
    }

    // --- Task CRUD Methods ---

    public List<TaskItem> getTasks(String filter) {
        List<TaskItem> tasks = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String selection = null;
        String[] selectionArgs = null;

        if ("pending".equalsIgnoreCase(filter)) {
            selection = COL_TASK_COMPLETED + " = ?";
            selectionArgs = new String[]{"0"};
        } else if ("completed".equalsIgnoreCase(filter)) {
            selection = COL_TASK_COMPLETED + " = ?";
            selectionArgs = new String[]{"1"};
        }

        try (Cursor cursor = db.query(
                TABLE_TASKS,
                null,
                selection,
                selectionArgs,
                null, null,
                COL_TASK_COMPLETED + " ASC, " + COL_TASK_ID + " DESC")) {
            while (cursor.moveToNext()) {
                tasks.add(new TaskItem(
                        cursor.getLong(cursor.getColumnIndexOrThrow(COL_TASK_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_TASK_TITLE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_TASK_COURSE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_TASK_DUE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_TASK_PRIORITY)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_TASK_COMPLETED)) == 1
                ));
            }
        }
        return tasks;
    }

    public long insertTask(String title, String courseCode, String dueDate, String priority) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_TASK_TITLE, title.trim());
        cv.put(COL_TASK_COURSE, courseCode.trim().toUpperCase());
        cv.put(COL_TASK_DUE, dueDate.trim());
        cv.put(COL_TASK_PRIORITY, priority);
        cv.put(COL_TASK_COMPLETED, 0);
        return db.insert(TABLE_TASKS, null, cv);
    }

    public boolean updateTask(long id, String title, String courseCode, String dueDate, String priority, boolean completed) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_TASK_TITLE, title.trim());
        cv.put(COL_TASK_COURSE, courseCode.trim().toUpperCase());
        cv.put(COL_TASK_DUE, dueDate.trim());
        cv.put(COL_TASK_PRIORITY, priority);
        cv.put(COL_TASK_COMPLETED, completed ? 1 : 0);
        return db.update(TABLE_TASKS, cv, COL_TASK_ID + " = ?", new String[]{String.valueOf(id)}) > 0;
    }

    public boolean toggleTaskComplete(long id, boolean completed) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_TASK_COMPLETED, completed ? 1 : 0);
        return db.update(TABLE_TASKS, cv, COL_TASK_ID + " = ?", new String[]{String.valueOf(id)}) > 0;
    }

    public boolean deleteTask(long id) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(TABLE_TASKS, COL_TASK_ID + " = ?", new String[]{String.valueOf(id)}) > 0;
    }

    public int getTotalTaskCount() {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_TASKS, null)) {
            return c.moveToFirst() ? c.getInt(0) : 0;
        }
    }

    public int getCompletedTaskCount() {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_TASKS + " WHERE " + COL_TASK_COMPLETED + " = 1", null)) {
            return c.moveToFirst() ? c.getInt(0) : 0;
        }
    }

    // --- Course Methods ---

    public List<CourseItem> getAllCourses() {
        List<CourseItem> courses = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.query(TABLE_COURSES, null, null, null, null, null, COL_COURSE_CODE + " ASC")) {
            while (cursor.moveToNext()) {
                courses.add(new CourseItem(
                        cursor.getLong(cursor.getColumnIndexOrThrow(COL_COURSE_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_COURSE_CODE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_COURSE_TITLE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_COURSE_INSTRUCTOR)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_COURSE_SCHEDULE))
                ));
            }
        }
        return courses;
    }

    public boolean updateCourse(long id, String code, String title, String instructor, String schedule) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_COURSE_CODE, code.trim().toUpperCase());
        cv.put(COL_COURSE_TITLE, title.trim());
        cv.put(COL_COURSE_INSTRUCTOR, instructor.trim());
        cv.put(COL_COURSE_SCHEDULE, schedule.trim());
        return db.update(TABLE_COURSES, cv, COL_COURSE_ID + " = ?", new String[]{String.valueOf(id)}) > 0;
    }
}
