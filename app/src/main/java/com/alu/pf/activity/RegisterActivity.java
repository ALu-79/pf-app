package com.alu.pf.activity;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.alu.pf.R;
import com.alu.pf.database.DatabaseHelper;

/**
 * 注册界面
 * 用于新用户注册，输入用户名和密码创建新账户
 * 验证用户名是否已存在，验证两次输入的密码是否一致
 * 注册成功后返回登录界面
 * @Autor ALu
 */
public class RegisterActivity extends AppCompatActivity {

    private EditText etUsername;
    private EditText etPassword;
    private EditText etConfirmPassword;
    private Button btnRegister;
    private Button btnCancel;
    private DatabaseHelper databaseHelper;

    /**
     * Activity创建时的回调方法
     * 初始化数据库帮助类、界面组件和监听器
     * @param savedInstanceState 保存的实例状态
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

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
        etConfirmPassword = findViewById(R.id.et_confirm_password);
        btnRegister = findViewById(R.id.btn_register);
        btnCancel = findViewById(R.id.btn_cancel);
    }

    /**
     * 设置界面组件的点击监听器
     * 为注册按钮和取消按钮设置点击事件处理
     * 注册按钮调用attemptRegister()方法尝试注册
     * 取消按钮关闭当前界面，返回登录界面
     */
    private void setupListeners() {
        btnRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                attemptRegister();
            }
        });
        
        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    /**
     * 尝试注册新用户
     * 验证用户名、密码和确认密码是否为空
     * 验证两次输入的密码是否一致
     * 检查用户名是否已存在
     * 验证通过后调用数据库帮助类添加新用户
     * 注册成功后显示提示并关闭界面
     * 注册失败则显示错误提示
     */
    private void attemptRegister() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();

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

        if (confirmPassword.isEmpty()) {
            etConfirmPassword.setError("请确认密码");
            etConfirmPassword.requestFocus();
            return;
        }

        if (!password.equals(confirmPassword)) {
            etConfirmPassword.setError("密码不一致");
            etConfirmPassword.requestFocus();
            return;
        }

        if (databaseHelper.checkUsernameExists(username)) {
            etUsername.setError("用户名已存在");
            etUsername.requestFocus();
            return;
        }

        boolean isSuccess = databaseHelper.addUser(username, password);
        
        if (isSuccess) {
            Toast.makeText(this, "注册成功", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "注册失败，请重试", Toast.LENGTH_SHORT).show();
        }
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