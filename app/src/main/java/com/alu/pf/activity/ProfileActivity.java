package com.alu.pf.activity;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.alu.pf.R;
import com.alu.pf.database.DatabaseHelper;
import com.alu.pf.utils.UserManager;

/**
 * 个人资料界面
 * 用于修改用户个人信息，包括用户名和密码
 * 支持修改用户名、修改密码（需要验证当前密码）
 * 修改成功后更新UserManager中的用户信息
 * @Autor ALu
 */
public class ProfileActivity extends AppCompatActivity {

    private ImageView ivBack;
    private EditText etUsername;
    private EditText etCurrentPassword;
    private EditText etNewPassword;
    private EditText etConfirmPassword;
    private Button btnSave;
    private Button btnCancel;
    
    private DatabaseHelper dbHelper;
    private UserManager userManager;
    private String originalUsername;
    
    /**
     * Activity创建时的回调方法
     * 初始化界面组件、设置数据、设置监听器
     * @param savedInstanceState 保存的实例状态
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);
        
        dbHelper = new DatabaseHelper(this);
        userManager = UserManager.getInstance(this);
        
        initViews();
        setupData();
        setupListeners();
    }
    
    /**
     * 初始化界面视图组件
     * 通过findViewById获取所有需要使用的视图引用
     */
    private void initViews() {
        ivBack = findViewById(R.id.iv_back);
        etUsername = findViewById(R.id.et_username);
        etCurrentPassword = findViewById(R.id.et_current_password);
        etNewPassword = findViewById(R.id.et_new_password);
        etConfirmPassword = findViewById(R.id.et_confirm_password);
        btnSave = findViewById(R.id.btn_save);
        btnCancel = findViewById(R.id.btn_cancel);
    }
    
    /**
     * 设置界面数据
     * 从UserManager获取当前用户名并显示在输入框中
     */
    private void setupData() {
        originalUsername = userManager.getCurrentUsername();
        etUsername.setText(originalUsername);
    }
    
    /**
     * 设置界面组件的点击监听器
     * 为返回按钮、保存按钮和取消按钮设置点击事件处理
     * 返回和取消按钮关闭当前界面
     * 保存按钮调用saveProfile()方法保存用户信息
     */
    private void setupListeners() {
        ivBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveProfile();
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
     * 保存用户个人资料
     * 验证用户名输入，检查用户名是否已存在
     * 如果要修改密码，验证当前密码是否正确，验证新密码和确认密码是否一致
     * 调用数据库帮助类更新用户信息
     * 更新成功后更新UserManager中的用户信息并关闭界面
     * 更新失败则显示错误提示
     */
    private void saveProfile() {
        String newUsername = etUsername.getText().toString().trim();
        String currentPassword = etCurrentPassword.getText().toString().trim();
        String newPassword = etNewPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();
        
        if (newUsername.isEmpty()) {
            Toast.makeText(this, "用户名不能为空", Toast.LENGTH_SHORT).show();
            return;
        }
        
        if (!newUsername.equals(originalUsername) && dbHelper.isUsernameExists(newUsername)) {
            Toast.makeText(this, "用户名已存在", Toast.LENGTH_SHORT).show();
            return;
        }
        
        boolean passwordChanged = false;
        if (!newPassword.isEmpty()) {
            if (currentPassword.isEmpty()) {
                Toast.makeText(this, "请输入当前密码", Toast.LENGTH_SHORT).show();
                return;
            }
            
                if (!dbHelper.validateUser(originalUsername, currentPassword)) {
                    Toast.makeText(this, "当前密码不正确", Toast.LENGTH_SHORT).show();
                    return;
                }
            
            if (!newPassword.equals(confirmPassword)) {
                Toast.makeText(this, "新密码和确认密码不一致", Toast.LENGTH_SHORT).show();
                return;
            }
            
            passwordChanged = true;
        }
        
        int userId = userManager.getCurrentUserId();
        boolean success;
        
        if (passwordChanged) {
            success = dbHelper.updateUserProfile(userId, newUsername, newPassword);
        } else {
            success = dbHelper.updateUsername(userId, newUsername);
        }
        
        if (success) {
            userManager.setCurrentUser(userId, newUsername);
            
            Toast.makeText(this, "个人资料更新成功", Toast.LENGTH_SHORT).show();
            
            finish();
        } else {
            Toast.makeText(this, "个人资料更新失败", Toast.LENGTH_SHORT).show();
        }
    }
}