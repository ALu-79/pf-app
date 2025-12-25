package com.alu.pf.utils;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * 用户管理工具类
 * 用于管理用户登录状态和用户信息
 * 使用单例模式确保全局只有一个实例
 * @Autor ALu
 */
public class UserManager {
    private static final String PREF_NAME = "user_pref";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USERNAME = "username";
    
    private static UserManager instance;
    private SharedPreferences sharedPreferences;
    private int currentUserId = -1;
    private String currentUsername = "";
    
    /**
     * 私有构造函数
     * 初始化SharedPreferences并加载用户数据
     * @param context 上下文对象
     */
    private UserManager(Context context) {
        sharedPreferences = context.getApplicationContext()
                .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        loadUserData();
    }
    
    /**
     * 获取UserManager单例实例
     * @param context 上下文对象
     * @return UserManager实例
     */
    public static synchronized UserManager getInstance(Context context) {
        if (instance == null) {
            instance = new UserManager(context);
        }
        return instance;
    }
    
    /**
     * 从SharedPreferences加载用户数据
     */
    private void loadUserData() {
        currentUserId = sharedPreferences.getInt(KEY_USER_ID, -1);
        currentUsername = sharedPreferences.getString(KEY_USERNAME, "");
    }
    
    /**
     * 设置当前登录用户
     * @param userId 用户ID
     * @param username 用户名
     */
    public void setCurrentUser(int userId, String username) {
        currentUserId = userId;
        currentUsername = username;
        
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putInt(KEY_USER_ID, userId);
        editor.putString(KEY_USERNAME, username);
        editor.apply();
    }
    
    /**
     * 用户登出
     * 清除当前用户信息和SharedPreferences中的数据
     */
    public void logout() {
        currentUserId = -1;
        currentUsername = "";
        
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.remove(KEY_USER_ID);
        editor.remove(KEY_USERNAME);
        editor.apply();
    }
    
//    /**
//     * 检查用户是否已登录
//     * @return true表示已登录，false表示未登录
//     */
//    public boolean isLoggedIn() {
//        return currentUserId != -1;
//    }
    
    /**
     * 获取当前用户ID
     * @return 当前用户ID，未登录时返回-1
     */
    public int getCurrentUserId() {
        return currentUserId;
    }
    
    /**
     * 获取当前用户名
     * @return 当前用户名，未登录时返回空字符串
     */
    public String getCurrentUsername() {
        return currentUsername;
    }
}