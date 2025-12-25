package com.alu.pf.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.alu.pf.model.AccountRecord;
import com.alu.pf.model.Note;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * 数据库帮助类
 * 用于管理应用程序的SQLite数据库，包括用户、收入、支出和便签表
 * 提供数据库创建、升级以及各种增删改查操作
 * @Autor ALu
 */
public class DatabaseHelper extends SQLiteOpenHelper {
    
    // 数据库信息
    private static final String DATABASE_NAME = "PF.db";
    private static final int DATABASE_VERSION = 11;
    
    // 用户表
    public static final String TABLE_USERS = "users";
    public static final String COLUMN_USER_ID = "id";
    public static final String COLUMN_USERNAME = "username";
    public static final String COLUMN_PASSWORD = "password";
    public static final String COLUMN_USER_CREATED_TIME = "created_time";
    public static final String COLUMN_USER_LAST_LOGIN = "last_login";
    
    // 支出表
    public static final String TABLE_EXPENSE = "expense";
    public static final String COLUMN_EXPENSE_ID = "id";
    public static final String COLUMN_EXPENSE_USER_ID = "user_id";
    public static final String COLUMN_EXPENSE_CATEGORY = "category";
    public static final String COLUMN_EXPENSE_AMOUNT = "amount";
    public static final String COLUMN_EXPENSE_REMARK = "remark";
    public static final String COLUMN_EXPENSE_DATE = "date";
    public static final String COLUMN_EXPENSE_CREATED_TIME = "created_time";
    public static final String COLUMN_EXPENSE_UPDATED_TIME = "updated_time";
    
    // 收入表
    public static final String TABLE_INCOME = "income";
    public static final String COLUMN_INCOME_ID = "id";
    public static final String COLUMN_INCOME_USER_ID = "user_id";
    public static final String COLUMN_INCOME_CATEGORY = "category";
    public static final String COLUMN_INCOME_AMOUNT = "amount";
    public static final String COLUMN_INCOME_REMARK = "remark";
    public static final String COLUMN_INCOME_DATE = "date";
    public static final String COLUMN_INCOME_CREATED_TIME = "created_time";
    public static final String COLUMN_INCOME_UPDATED_TIME = "updated_time";
    
    // 便签表
    public static final String TABLE_NOTES = "notes";
    public static final String COLUMN_NOTE_ID = "id";
    public static final String COLUMN_NOTE_USER_ID = "user_id";
    public static final String COLUMN_NOTE_TITLE = "title";
    public static final String COLUMN_NOTE_CONTENT = "content";
    public static final String COLUMN_NOTE_CREATED_TIME = "created_time";
    
    // 创建用户表
    private static final String CREATE_USERS_TABLE = 
            "CREATE TABLE " + TABLE_USERS + "(" +
                    COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                    COLUMN_USERNAME + " TEXT UNIQUE NOT NULL," +
                    COLUMN_PASSWORD + " TEXT NOT NULL," +
                    COLUMN_USER_CREATED_TIME + " TEXT NOT NULL," +
                    COLUMN_USER_LAST_LOGIN + " TEXT" +
                    ")";
    
    // 创建支出表
    private static final String CREATE_EXPENSE_TABLE = 
            "CREATE TABLE " + TABLE_EXPENSE + "(" +
                    COLUMN_EXPENSE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                    COLUMN_EXPENSE_USER_ID + " INTEGER NOT NULL," +
                    COLUMN_EXPENSE_CATEGORY + " TEXT NOT NULL," +
                    COLUMN_EXPENSE_AMOUNT + " REAL NOT NULL," +
                    COLUMN_EXPENSE_REMARK + " TEXT," +
                    COLUMN_EXPENSE_DATE + " TEXT NOT NULL," +
                    COLUMN_EXPENSE_CREATED_TIME + " TEXT NOT NULL," +
                    COLUMN_EXPENSE_UPDATED_TIME + " TEXT NOT NULL," +
                    "FOREIGN KEY(" + COLUMN_EXPENSE_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_USER_ID + ")" +
                    ")";
    
    // 创建收入表
    private static final String CREATE_INCOME_TABLE = 
            "CREATE TABLE " + TABLE_INCOME + "(" +
                    COLUMN_INCOME_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                    COLUMN_INCOME_USER_ID + " INTEGER NOT NULL," +
                    COLUMN_INCOME_CATEGORY + " TEXT NOT NULL," +
                    COLUMN_INCOME_AMOUNT + " REAL NOT NULL," +
                    COLUMN_INCOME_REMARK + " TEXT," +
                    COLUMN_INCOME_DATE + " TEXT NOT NULL," +
                    COLUMN_INCOME_CREATED_TIME + " TEXT NOT NULL," +
                    COLUMN_INCOME_UPDATED_TIME + " TEXT NOT NULL," +
                    "FOREIGN KEY(" + COLUMN_INCOME_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_USER_ID + ")" +
                    ")";
    
    // 创建便签表
    private static final String CREATE_NOTES_TABLE = 
            "CREATE TABLE " + TABLE_NOTES + "(" +
                    COLUMN_NOTE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                    COLUMN_NOTE_USER_ID + " INTEGER NOT NULL," +
                    COLUMN_NOTE_TITLE + " TEXT NOT NULL," +
                    COLUMN_NOTE_CONTENT + " TEXT NOT NULL," +
                    COLUMN_NOTE_CREATED_TIME + " TEXT NOT NULL," +
                    "FOREIGN KEY(" + COLUMN_NOTE_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_USER_ID + ")" +
                    ")";
    
    /**
     * 构造函数
     * @param context 上下文
     */
    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }
    
    /**
     * 创建数据库表
     * @param db 数据库实例
     */
    @Override
    public void onCreate(SQLiteDatabase db) {
        // 创建用户表
        db.execSQL(CREATE_USERS_TABLE);
        
        // 创建支出表
        db.execSQL(CREATE_EXPENSE_TABLE);
        
        // 创建收入表
        db.execSQL(CREATE_INCOME_TABLE);
        
        // 创建便签表
        db.execSQL(CREATE_NOTES_TABLE);
        

    }
    
    /**
     * 升级数据库
     * 删除所有表并重新创建
     * @param db 数据库实例
     * @param oldVersion 旧版本号
     * @param newVersion 新版本号
     */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_EXPENSE);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_INCOME);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NOTES);

        onCreate(db);
    }
    
    /**
     * 添加新用户
     * @param username 用户名
     * @param password 密码
     * @return 添加成功返回true，失败返回false
     */
    public boolean addUser(String username, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USERNAME, username);
        values.put(COLUMN_PASSWORD, password);
        
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        String currentTime = sdf.format(new Date());
        values.put(COLUMN_USER_CREATED_TIME, currentTime);
        
        long result = db.insert(TABLE_USERS, null, values);
        db.close();
        
        return result != -1;
    }
    
    /**
     * 检查用户名是否已存在
     * @param username 用户名
     * @return 用户名存在返回true，不存在返回false
     */
    public boolean checkUsernameExists(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS,
                new String[]{COLUMN_USER_ID},
                COLUMN_USERNAME + "=?",
                new String[]{username},
                null, null, null);
        
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        db.close();
        
        return exists;
    }
    
    /**
     * 验证用户登录
     * 验证成功后会更新用户的最后登录时间
     * @param username 用户名
     * @param password 密码
     * @return 验证成功返回true，失败返回false
     */
    public boolean validateUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS,
                new String[]{COLUMN_USER_ID},
                COLUMN_USERNAME + "=? AND " + COLUMN_PASSWORD + "=?",
                new String[]{username, password},
                null, null, null);
        
        boolean isValid = cursor.getCount() > 0;
        
        if (isValid) {
            cursor.moveToFirst();
            int userId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_ID));
            cursor.close();
            
            ContentValues values = new ContentValues();
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
            String currentTime = sdf.format(new Date());
            values.put(COLUMN_USER_LAST_LOGIN, currentTime);
            db.update(TABLE_USERS, values, COLUMN_USER_ID + "=?", new String[]{String.valueOf(userId)});
        } else {
            cursor.close();
        }
        db.close();
        
        return isValid;
    }
    
    /**
     * 根据用户名获取用户ID
     * @param username 用户名
     * @return 用户ID，未找到返回-1
     */
    public int getUserId(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS,
                new String[]{COLUMN_USER_ID},
                COLUMN_USERNAME + "=?",
                new String[]{username},
                null, null, null);
        
        int userId = -1;
        if (cursor.moveToFirst()) {
            userId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_ID));
        }
        cursor.close();
        db.close();
        
        return userId;
    }
    
    /**
     * 添加支出记录
     * @param userId 用户ID
     * @param category 支出类别
     * @param amount 支出金额
     * @param remark 备注
     * @param date 日期
     * @return 新插入记录的ID，失败返回-1
     */
    public long addExpense(int userId, String category, double amount, String remark, String date) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_EXPENSE_USER_ID, userId);
        values.put(COLUMN_EXPENSE_CATEGORY, category);
        values.put(COLUMN_EXPENSE_AMOUNT, amount);
        values.put(COLUMN_EXPENSE_REMARK, remark);
        values.put(COLUMN_EXPENSE_DATE, date);
        
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        String currentTime = sdf.format(new Date());
        values.put(COLUMN_EXPENSE_CREATED_TIME, currentTime);
        values.put(COLUMN_EXPENSE_UPDATED_TIME, currentTime);
        
        long result = db.insert(TABLE_EXPENSE, null, values);
        db.close();
        
        return result;
    }
    
    /**
     * 添加收入记录
     * @param userId 用户ID
     * @param category 收入类别
     * @param amount 收入金额
     * @param remark 备注
     * @param date 日期
     * @return 新插入记录的ID，失败返回-1
     */
    public long addIncome(int userId, String category, double amount, String remark, String date) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_INCOME_USER_ID, userId);
        values.put(COLUMN_INCOME_CATEGORY, category);
        values.put(COLUMN_INCOME_AMOUNT, amount);
        values.put(COLUMN_INCOME_REMARK, remark);
        values.put(COLUMN_INCOME_DATE, date);
        
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        String currentTime = sdf.format(new Date());
        values.put(COLUMN_INCOME_CREATED_TIME, currentTime);
        values.put(COLUMN_INCOME_UPDATED_TIME, currentTime);
        
        long result = db.insert(TABLE_INCOME, null, values);
        db.close();
        
        return result;
    }
    
    /**
     * 获取指定月份的交易记录
     * 合并收入和支出记录，按日期升序、更新时间降序排序
     * @param year 年份
     * @param month 月份
     * @param userId 用户ID
     * @return 交易记录列表
     */
    public List<AccountRecord> getMonthlyTransactions(int year, int month, int userId) {
        List<AccountRecord> transactionList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        String monthStr = String.format(Locale.getDefault(), "%d-%02d", year, month);
        
        android.util.Log.d("MonthlyTransactions", "Query parameters - year: " + year + ", month: " + month + ", userId: " + userId);
        android.util.Log.d("MonthlyTransactions", "monthStr: " + monthStr);
        
        String query = "SELECT id, category, amount, remark, date, updated_time, 0 as type FROM " + TABLE_INCOME +
                " WHERE " + COLUMN_INCOME_DATE + " LIKE ? AND " + COLUMN_INCOME_USER_ID + " = ?" +
                " UNION ALL " +
                "SELECT id, category, amount, remark, date, updated_time, 1 as type FROM " + TABLE_EXPENSE + 
                " WHERE " + COLUMN_EXPENSE_DATE + " LIKE ? AND " + COLUMN_EXPENSE_USER_ID + " = ?" +
                " ORDER BY date ASC, updated_time DESC";
        
        android.util.Log.d("MonthlyTransactions", "SQL Query: " + query);
        android.util.Log.d("MonthlyTransactions", "Query params: [" + monthStr + "%, " + userId + ", " + monthStr + "%, " + userId + "]");
        
        Cursor cursor = db.rawQuery(query, new String[]{monthStr + "%", String.valueOf(userId), monthStr + "%", String.valueOf(userId)});
        
        android.util.Log.d("MonthlyTransactions", "Cursor count: " + cursor.getCount());
        
        while (cursor.moveToNext()) {
            AccountRecord record = new AccountRecord();
            record.setId(cursor.getLong(0));
            record.setCategory(cursor.getString(1));
            record.setAmount(cursor.getDouble(2));
            record.setRemark(cursor.getString(3));
            record.setDate(cursor.getString(4));
            android.util.Log.d("MonthlyTransactions", "Found record - date: " + cursor.getString(4) + ", category: " + cursor.getString(1) + ", amount: " + cursor.getDouble(2));
            record.setUserId(userId);
            int type = cursor.getInt(6);
            record.setExpense(type == 1); //1支出,0收入
            
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
                String updateTimeStr = cursor.getString(5);
                if (updateTimeStr != null) {
                    record.setUpdateTime(sdf.parse(updateTimeStr));
                }
            } catch (Exception e) {
                record.setUpdateTime(new Date());
            }
            
            transactionList.add(record);
        }
        cursor.close();
        db.close();
        
        return transactionList;
    }
    
    /**
     * 添加便签
     * @param userId 用户ID
     * @param title 便签标题
     * @param content 便签内容
     * @param createdTime 创建时间
     * @return 添加成功返回true，失败返回false
     */
    public boolean addNote(int userId, String title, String content, String createdTime) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NOTE_USER_ID, userId);
        values.put(COLUMN_NOTE_TITLE, title);
        values.put(COLUMN_NOTE_CONTENT, content);
        values.put(COLUMN_NOTE_CREATED_TIME, createdTime);
        
        long result = db.insert(TABLE_NOTES, null, values);
        db.close();
        
        return result != -1;
    }
    
    /**
     * 获取用户的所有便签
     * 按创建时间降序排序
     * @param userId 用户ID
     * @return 便签列表
     */
    public List<Note> getAllNotes(int userId) {
        List<Note> noteList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        String query = "SELECT " + COLUMN_NOTE_ID + ", " + COLUMN_NOTE_USER_ID + ", " + 
                COLUMN_NOTE_TITLE + ", " + COLUMN_NOTE_CONTENT + ", " + COLUMN_NOTE_CREATED_TIME +
                " FROM " + TABLE_NOTES + 
                " WHERE " + COLUMN_NOTE_USER_ID + " = ?" +
                " ORDER BY " + COLUMN_NOTE_CREATED_TIME + " DESC";
        
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});
        
        while (cursor.moveToNext()) {
            Note note = new Note();
            note.setId(cursor.getLong(0));
            note.setUserId(cursor.getInt(1));
            note.setTitle(cursor.getString(2));
            note.setContent(cursor.getString(3));
            note.setCreatedTime(cursor.getString(4));
            
            noteList.add(note);
        }
        cursor.close();
        db.close();
        
        return noteList;
    }
    
    /**
     * 根据标题搜索便签
     * 按创建时间降序排序
     * @param userId 用户ID
     * @param searchText 搜索文本
     * @return 匹配的便签列表
     */
    public List<Note> searchNotesByTitle(int userId, String searchText) {
        List<Note> noteList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        String query = "SELECT " + COLUMN_NOTE_ID + ", " + COLUMN_NOTE_USER_ID + ", " + 
                COLUMN_NOTE_TITLE + ", " + COLUMN_NOTE_CONTENT + ", " + COLUMN_NOTE_CREATED_TIME +
                " FROM " + TABLE_NOTES + 
                " WHERE " + COLUMN_NOTE_USER_ID + " = ? AND " + COLUMN_NOTE_TITLE + " LIKE ?" +
                " ORDER BY " + COLUMN_NOTE_CREATED_TIME + " DESC";
        
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId), "%" + searchText + "%"});
        
        while (cursor.moveToNext()) {
            Note note = new Note();
            note.setId(cursor.getLong(0));
            note.setUserId(cursor.getInt(1));
            note.setTitle(cursor.getString(2));
            note.setContent(cursor.getString(3));
            note.setCreatedTime(cursor.getString(4));
            
            noteList.add(note);
        }
        cursor.close();
        db.close();
        
        return noteList;
    }
    
    /**
     * 根据ID获取便签
     * @param noteId 便签ID
     * @return 便签对象，未找到返回null
     */
    public Note getNoteById(long noteId) {
        SQLiteDatabase db = this.getReadableDatabase();
        
        String query = "SELECT " + COLUMN_NOTE_ID + ", " + COLUMN_NOTE_USER_ID + ", " + 
                COLUMN_NOTE_TITLE + ", " + COLUMN_NOTE_CONTENT + ", " + COLUMN_NOTE_CREATED_TIME +
                " FROM " + TABLE_NOTES + 
                " WHERE " + COLUMN_NOTE_ID + " = ?";
        
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(noteId)});
        
        Note note = null;
        if (cursor.moveToFirst()) {
            note = new Note();
            note.setId(cursor.getLong(0));
            note.setUserId(cursor.getInt(1));
            note.setTitle(cursor.getString(2));
            note.setContent(cursor.getString(3));
            note.setCreatedTime(cursor.getString(4));
        }
        cursor.close();
        db.close();
        
        return note;
    }
    
    /**
     * 删除便签
     * @param noteId 便签ID
     * @return 删除成功返回true，失败返回false
     */
    public boolean deleteNote(long noteId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_NOTES, COLUMN_NOTE_ID + " = ?", new String[]{String.valueOf(noteId)});
        db.close();
        
        return result > 0;
    }
    
    /**
     * 删除支出记录
     * @param expenseId 支出记录ID
     * @return 删除成功返回true，失败返回false
     */
    public boolean deleteExpense(long expenseId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_EXPENSE, COLUMN_EXPENSE_ID + " = ?", new String[]{String.valueOf(expenseId)});
        db.close();
        
        return result > 0;
    }
    
    /**
     * 根据ID获取支出记录
     * @param expenseId 支出记录ID
     * @return 支出记录对象，未找到返回null
     */
    public AccountRecord getExpenseById(long expenseId) {
        SQLiteDatabase db = this.getReadableDatabase();
        
        String query = "SELECT " + COLUMN_EXPENSE_ID + ", " + COLUMN_EXPENSE_USER_ID + ", " + 
                COLUMN_EXPENSE_CATEGORY + ", " + COLUMN_EXPENSE_AMOUNT + ", " + COLUMN_EXPENSE_REMARK + ", " + 
                COLUMN_EXPENSE_DATE + ", " + COLUMN_EXPENSE_CREATED_TIME + ", " + COLUMN_EXPENSE_UPDATED_TIME +
                " FROM " + TABLE_EXPENSE + 
                " WHERE " + COLUMN_EXPENSE_ID + " = ?";
        
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(expenseId)});
        
        AccountRecord record = null;
        if (cursor.moveToFirst()) {
            record = new AccountRecord();
            record.setId(cursor.getLong(0));
            record.setUserId(cursor.getInt(1));
            record.setCategory(cursor.getString(2));
            record.setAmount(cursor.getDouble(3));
            record.setRemark(cursor.getString(4));
            record.setDate(cursor.getString(5));
            record.setExpense(true);
        }
        cursor.close();
        db.close();
        
        return record;
    }
    
    /**
     * 根据ID获取收入记录
     * @param incomeId 收入记录ID
     * @return 收入记录对象，未找到返回null
     */
    public AccountRecord getIncomeById(long incomeId) {
        SQLiteDatabase db = this.getReadableDatabase();
        
        String query = "SELECT " + COLUMN_INCOME_ID + ", " + COLUMN_INCOME_USER_ID + ", " + 
                COLUMN_INCOME_CATEGORY + ", " + COLUMN_INCOME_AMOUNT + ", " + COLUMN_INCOME_REMARK + ", " + 
                COLUMN_INCOME_DATE + ", " + COLUMN_INCOME_CREATED_TIME + ", " + COLUMN_INCOME_UPDATED_TIME +
                " FROM " + TABLE_INCOME + 
                " WHERE " + COLUMN_INCOME_ID + " = ?";
        
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(incomeId)});
        
        AccountRecord record = null;
        if (cursor.moveToFirst()) {
            record = new AccountRecord();
            record.setId(cursor.getLong(0));
            record.setUserId(cursor.getInt(1));
            record.setCategory(cursor.getString(2));
            record.setAmount(cursor.getDouble(3));
            record.setRemark(cursor.getString(4));
            record.setDate(cursor.getString(5));
            record.setExpense(false);
        }
        cursor.close();
        db.close();
        
        return record;
    }
    
    /**
     * 删除收入记录
     * @param incomeId 收入记录ID
     * @return 删除成功返回true，失败返回false
     */
    public boolean deleteIncome(long incomeId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_INCOME, COLUMN_INCOME_ID + " = ?", new String[]{String.valueOf(incomeId)});
        db.close();
        
        return result > 0;
    }
    
    /**
     * 更新支出记录
     * @param expenseId 支出记录ID
     * @param category 支出类别
     * @param amount 支出金额
     * @param remark 备注
     * @param date 日期
     * @return 更新成功返回true，失败返回false
     */
    public boolean updateExpense(long expenseId, String category, double amount, String remark, String date) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_EXPENSE_CATEGORY, category);
        values.put(COLUMN_EXPENSE_AMOUNT, amount);
        values.put(COLUMN_EXPENSE_REMARK, remark);
        values.put(COLUMN_EXPENSE_DATE, date);
        
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        String currentTime = sdf.format(new Date());
        values.put(COLUMN_EXPENSE_UPDATED_TIME, currentTime);
        
        int result = db.update(TABLE_EXPENSE, values, COLUMN_EXPENSE_ID + " = ?", new String[]{String.valueOf(expenseId)});
        db.close();
        
        return result > 0;
    }
    
    /**
     * 更新收入记录
     * @param incomeId 收入记录ID
     * @param category 收入类别
     * @param amount 收入金额
     * @param remark 备注
     * @param date 日期
     * @return 更新成功返回true，失败返回false
     */
    public boolean updateIncome(long incomeId, String category, double amount, String remark, String date) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_INCOME_CATEGORY, category);
        values.put(COLUMN_INCOME_AMOUNT, amount);
        values.put(COLUMN_INCOME_REMARK, remark);
        values.put(COLUMN_INCOME_DATE, date);
        
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        String currentTime = sdf.format(new Date());
        values.put(COLUMN_INCOME_UPDATED_TIME, currentTime);
        
        int result = db.update(TABLE_INCOME, values, COLUMN_INCOME_ID + " = ?", new String[]{String.valueOf(incomeId)});
        db.close();
        
        return result > 0;
    }
    
    /**
     * 更新便签
     * @param noteId 便签ID
     * @param title 便签标题
     * @param content 便签内容
     * @param createdTime 创建时间
     * @return 更新成功返回true，失败返回false
     */
    public boolean updateNote(long noteId, String title, String content, String createdTime) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NOTE_TITLE, title);
        values.put(COLUMN_NOTE_CONTENT, content);
        values.put(COLUMN_NOTE_CREATED_TIME, createdTime);
        
        int result = db.update(TABLE_NOTES, values, COLUMN_NOTE_ID + " = ?", new String[]{String.valueOf(noteId)});
        db.close();
        
        return result > 0;
    }
    
    /**
     * 按日期范围获取收入记录
     * 按日期升序、更新时间降序排序
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param userId 用户ID
     * @return 收入记录列表
     */
    public List<AccountRecord> getIncomeRecordsByDateRange(String startDate, String endDate, int userId) {
        List<AccountRecord> incomeList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        String selection = COLUMN_INCOME_DATE + " BETWEEN ? AND ? AND " + COLUMN_INCOME_USER_ID + " = ?";
        String[] selectionArgs = {startDate, endDate, String.valueOf(userId)};
        String orderBy = COLUMN_INCOME_DATE + " ASC, " + COLUMN_INCOME_UPDATED_TIME + " DESC";
        
        Cursor cursor = db.query(TABLE_INCOME, null, selection, selectionArgs, null, null, orderBy);
        
        if (cursor.moveToFirst()) {
            do {
                AccountRecord record = new AccountRecord();
                record.setId(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_INCOME_ID)));
                record.setCategory(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_INCOME_CATEGORY)));
                record.setAmount(cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_INCOME_AMOUNT)));
                record.setRemark(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_INCOME_REMARK)));
                record.setDate(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_INCOME_DATE)));
                String updatedTimeStr = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_INCOME_UPDATED_TIME));
                if (updatedTimeStr != null) {
                    try {
                        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
                        Date updateTime = sdf.parse(updatedTimeStr);
                        record.setUpdateTime(updateTime);
                    } catch (Exception e) {
                        record.setUpdateTime(new java.util.Date());
                    }
                }
                record.setExpense(false); //false收入
                
                incomeList.add(record);
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        db.close();
        
        return incomeList;
    }
    
    /**
     * 按日期范围获取支出记录
     * 按日期升序、更新时间降序排序
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param userId 用户ID
     * @return 支出记录列表
     */
    public List<AccountRecord> getExpenseRecordsByDateRange(String startDate, String endDate, int userId) {
        List<AccountRecord> expenseList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        String selection = COLUMN_EXPENSE_DATE + " BETWEEN ? AND ? AND " + COLUMN_EXPENSE_USER_ID + " = ?";
        String[] selectionArgs = {startDate, endDate, String.valueOf(userId)};
        String orderBy = COLUMN_EXPENSE_DATE + " ASC, " + COLUMN_EXPENSE_UPDATED_TIME + " DESC";
        
        Cursor cursor = db.query(TABLE_EXPENSE, null, selection, selectionArgs, null, null, orderBy);
        
        if (cursor.moveToFirst()) {
            do {
                AccountRecord record = new AccountRecord();
                record.setId(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_EXPENSE_ID)));
                record.setCategory(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EXPENSE_CATEGORY)));
                record.setAmount(cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_EXPENSE_AMOUNT)));
                record.setRemark(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EXPENSE_REMARK)));
                record.setDate(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EXPENSE_DATE)));
                String updatedTimeStr = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EXPENSE_UPDATED_TIME));
                if (updatedTimeStr != null) {
                    try {
                        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
                        Date updateTime = sdf.parse(updatedTimeStr);
                        record.setUpdateTime(updateTime);
                    } catch (Exception e) {
                        record.setUpdateTime(new java.util.Date());
                    }
                }
                record.setExpense(true); //true支出
                
                expenseList.add(record);
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        db.close();
        
        return expenseList;
    }
    
    /**
     * 检查用户名是否已存在
     * @param username 用户名
     * @return 用户名存在返回true，不存在返回false
     */
    public boolean isUsernameExists(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        
        Cursor cursor = db.query(TABLE_USERS, 
                new String[]{COLUMN_USER_ID}, 
                COLUMN_USERNAME + " = ?", 
                new String[]{username}, 
                null, null, null);
        
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        db.close();
        
        return exists;
    }
    
    /**
     * 更新用户名
     * @param userId 用户ID
     * @param newUsername 新用户名
     * @return 更新成功返回true，失败返回false
     */
    public boolean updateUsername(int userId, String newUsername) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USERNAME, newUsername);
        
        int result = db.update(TABLE_USERS, values, COLUMN_USER_ID + " = ?", 
                new String[]{String.valueOf(userId)});
        db.close();
        
        return result > 0;
    }
    
    /**
     * 更新用户资料（用户名和密码）
     * @param userId 用户ID
     * @param newUsername 新用户名
     * @param newPassword 新密码
     * @return 更新成功返回true，失败返回false
     */
    public boolean updateUserProfile(int userId, String newUsername, String newPassword) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USERNAME, newUsername);
        values.put(COLUMN_PASSWORD, newPassword);
        
        int result = db.update(TABLE_USERS, values, COLUMN_USER_ID + " = ?", 
                new String[]{String.valueOf(userId)});
        db.close();
        
        return result > 0;
    }
    

}