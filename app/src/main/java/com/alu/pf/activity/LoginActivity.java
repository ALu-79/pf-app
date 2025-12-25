package com.alu.pf.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.alu.pf.R;
import com.alu.pf.database.DatabaseHelper;
import com.alu.pf.utils.UserManager;

/**
 * 登录界面
 * 用于用户登录，输入用户名和密码进行身份验证
 * 验证成功后跳转到主界面，并保存用户登录状态
 * 提供注册界面入口，方便新用户注册
 * @Autor ALu
 */
public class LoginActivity extends AppCompatActivity {

    private EditText etUsername;
    private EditText etPassword;
    private Button btnLogin;
    private Button btnRegister;
    private DatabaseHelper databaseHelper;

    /**
     * Activity创建时的回调方法
     * 初始化界面组件、设置监听器
     * @param savedInstanceState 保存的实例状态
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        databaseHelper = new DatabaseHelper(this);
        
        initViews();
        setupListeners();
    }

    /**
     * 初始化界面视图组件
     * 通过findViewById获取所有需要使用的视图引用
     */
    private void initViews() {
        etUsername = findViewById(R.id.et_username);
        etPassword = findViewById(R.id.et_password);
        btnLogin = findViewById(R.id.btn_login);
        btnRegister = findViewById(R.id.btn_register);
    }

    /**
     * 设置界面组件的监听器
     * 为登录按钮设置点击事件，触发登录验证
     * 为注册按钮设置点击事件，跳转到注册界面
     */
    private void setupListeners() {
        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                attemptLogin();
            }
        });

        btnRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
                startActivity(intent);
            }
        });
    }

    /**
     * 尝试登录
     * 获取用户输入的用户名和密码
     * 验证输入是否为空
     * 调用validateLogin方法进行身份验证
     * 验证成功后跳转到主界面，失败则提示错误信息
     */
    private void attemptLogin() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (username.isEmpty()) {
            etUsername.setError("请输入用户名");
            etUsername.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            etPassword.setError("请输入密码");
            etPassword.requestFocus();
            return;
        }

        if (validateLogin(username, password)) {
            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "用户名或密码错误", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * 验证用户登录信息
     * 调用数据库帮助类验证用户名和密码是否匹配
     * 验证成功后保存用户信息到UserManager
     * @param username 用户名
     * @param password 密码
     * @return 验证成功返回true，失败返回false
     */
    private boolean validateLogin(String username, String password) {
        if (databaseHelper.validateUser(username, password)) {
            int userId = databaseHelper.getUserId(username);
            UserManager.getInstance(this).setCurrentUser(userId, username);
            return true;
        }
        return false;
    }
    
    /**
     * Activity销毁时的回调方法
     * 关闭数据库连接，释放资源
     */
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}