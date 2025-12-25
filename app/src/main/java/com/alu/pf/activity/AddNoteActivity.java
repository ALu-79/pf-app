package com.alu.pf.activity;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.alu.pf.R;
import com.alu.pf.database.DatabaseHelper;
import com.alu.pf.utils.UserManager;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

/**
 * 添加便签界面
 * 用于创建新的便签，包括标题、内容、日期时间信息
 * 支持日期时间选择器，自动记录创建时间
 * @Autor ALu
 */
public class AddNoteActivity extends AppCompatActivity {

    private ImageView ivBack;
    private TextView tvDateTime;
    private EditText etTitle;
    private EditText etContent;
    private Button btnCancel;
    private Button btnSave;
    
    private Calendar calendar;
    private SimpleDateFormat dateTimeFormat;
    private DatabaseHelper dbHelper;
    private int currentUserId;

    /**
     * Activity创建时的回调方法
     * 初始化界面组件、设置日期时间、配置监听器
     * @param savedInstanceState 保存的实例状态
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_note);

        initViews();
        setupDateTime();
        setupListeners();
    }

    /**
     * 初始化界面视图组件
     * 通过findViewById获取所有需要使用的视图引用
     * 初始化数据库帮助类、用户ID、日历对象和日期时间格式
     */
    private void initViews() {
        ivBack = findViewById(R.id.iv_back);
        tvDateTime = findViewById(R.id.tv_date_time);
        etTitle = findViewById(R.id.et_title);
        etContent = findViewById(R.id.et_content);
        btnCancel = findViewById(R.id.btn_cancel);
        btnSave = findViewById(R.id.btn_save);
        
        dbHelper = new DatabaseHelper(this);
        
        getCurrentUserId();
        
        calendar = Calendar.getInstance();
        dateTimeFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        
        updateDateTimeDisplay();
    }

    /**
     * 设置日期时间相关功能
     * 更新日期时间显示并设置点击事件监听器
     */
    private void setupDateTime() {
        updateDateTimeDisplay();
        
        tvDateTime.setOnClickListener(v -> showDateTimePicker());
    }

    /**
     * 设置界面组件的监听器
     * 包括返回按钮、取消按钮、保存按钮和文本输入监听器
     */
    private void setupListeners() {
        ivBack.setOnClickListener(v -> finish());
        
        btnCancel.setOnClickListener(v -> finish());
        
        btnSave.setOnClickListener(v -> saveNote());
        
        etTitle.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
        
        etContent.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    /**
     * 显示日期时间选择器
     * 先显示日期选择器，选择完成后显示时间选择器
     */
    private void showDateTimePicker() {
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    calendar.set(Calendar.YEAR, year);
                    calendar.set(Calendar.MONTH, month);
                    calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                    
                    showTimePicker();
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        
        datePickerDialog.show();
    }

    /**
     * 显示时间选择器
     * 时间选择完成后更新日期时间显示
     */
    private void showTimePicker() {
        TimePickerDialog timePickerDialog = new TimePickerDialog(
                this,
                (view, hourOfDay, minute) -> {
                    calendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                    calendar.set(Calendar.MINUTE, minute);
                    
                    updateDateTimeDisplay();
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                true
        );
        
        timePickerDialog.show();
    }

    /**
     * 更新日期时间显示
     * 将日历对象格式化为字符串并显示在界面上
     */
    private void updateDateTimeDisplay() {
        String dateTimeString = dateTimeFormat.format(calendar.getTime());
        tvDateTime.setText(dateTimeString);
    }
    
    /**
     * 获取当前用户ID
     * 使用UserManager获取当前登录的用户ID
     */
    private void getCurrentUserId() {
        UserManager userManager = UserManager.getInstance(this);
        currentUserId = userManager.getCurrentUserId();
    }

    /**
     * 保存便签到数据库
     * 验证输入数据，获取当前时间，保存到数据库
     * 保存成功后返回结果并关闭界面
     */
    private void saveNote() {
        String title = etTitle.getText().toString().trim();
        String content = etContent.getText().toString().trim();
        
        if (title.isEmpty()) {
            Toast.makeText(this, "请输入便签标题", Toast.LENGTH_SHORT).show();
            return;
        }
        
        if (content.isEmpty()) {
            Toast.makeText(this, "请输入便签内容", Toast.LENGTH_SHORT).show();
            return;
        }
        
        String createdTime = dateTimeFormat.format(calendar.getTime());
        
        boolean isSaved = dbHelper.addNote(currentUserId, title, content, createdTime);
        
        if (isSaved) {
            Toast.makeText(this, "便签保存成功", Toast.LENGTH_SHORT).show();
            setResult(Activity.RESULT_OK);
            finish();
        } else {
            Toast.makeText(this, "便签保存失败，请重试", Toast.LENGTH_SHORT).show();
        }
    }
}