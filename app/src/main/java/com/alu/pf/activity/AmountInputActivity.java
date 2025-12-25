package com.alu.pf.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.alu.pf.R;
import com.alu.pf.database.DatabaseHelper;
import com.alu.pf.utils.UserManager;

import java.text.DateFormat;

/**
 * 金额输入界面
 * 用于输入记账金额，提供数字键盘和确认/取消功能
 * 支持支出和收入两种模式，根据选择的类别自动判断类型
 * 提供小数点输入、删除、格式化显示等功能
 * @Autor ALu
 */
public class AmountInputActivity extends AppCompatActivity {
    private TextView tvAmount;
    private TextView tvCategory;
    private Button btnDelete;
    private Button btnConfirm;
    private Button btnCancel;
    
    private String currentAmount = "0";
    private String categoryName;
    private boolean isExpense;
    private DatabaseHelper dbHelper;
    
    /**
     * Activity创建时的回调方法
     * 初始化界面组件、设置监听器、获取传入的类别信息
     * @param savedInstanceState 保存的实例状态
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_amount_input);
        
        dbHelper = new DatabaseHelper(this);
        
        Intent intent = getIntent();
        categoryName = intent.getStringExtra("category_name");
        isExpense = intent.getBooleanExtra("is_expense", true);
        
        initViews();
        setupListeners();
        updateDisplay();
    }
    
    /**
     * 初始化界面视图组件
     * 通过findViewById获取所有需要使用的视图引用
     * 设置类别名称显示
     */
    private void initViews() {
        tvAmount = findViewById(R.id.tv_amount);
        tvCategory = findViewById(R.id.tv_category);
        btnDelete = findViewById(R.id.btn_delete);
        btnConfirm = findViewById(R.id.btn_js_confirm);
        btnCancel = findViewById(R.id.btn_cancel);
        
        tvCategory.setText(categoryName);
    }
    
    /**
     * 设置界面组件的监听器
     * 为数字按钮、小数点按钮、删除按钮、确认按钮和取消按钮设置点击事件
     */
    private void setupListeners() {
        findViewById(R.id.btn_0).setOnClickListener(v -> appendNumber("0"));
        findViewById(R.id.btn_1).setOnClickListener(v -> appendNumber("1"));
        findViewById(R.id.btn_2).setOnClickListener(v -> appendNumber("2"));
        findViewById(R.id.btn_3).setOnClickListener(v -> appendNumber("3"));
        findViewById(R.id.btn_4).setOnClickListener(v -> appendNumber("4"));
        findViewById(R.id.btn_5).setOnClickListener(v -> appendNumber("5"));
        findViewById(R.id.btn_6).setOnClickListener(v -> appendNumber("6"));
        findViewById(R.id.btn_7).setOnClickListener(v -> appendNumber("7"));
        findViewById(R.id.btn_8).setOnClickListener(v -> appendNumber("8"));
        findViewById(R.id.btn_9).setOnClickListener(v -> appendNumber("9"));
        
        findViewById(R.id.btn_dot).setOnClickListener(v -> appendDot());
        
        btnDelete.setOnClickListener(v -> deleteNumber());
        
        btnConfirm.setOnClickListener(v -> confirmAmount());
        
        btnCancel.setOnClickListener(v -> finish());
    }
    
    /**
     * 追加数字到当前金额字符串
     * 如果当前金额为"0"，则直接替换为输入的数字
     * 否则将数字追加到当前金额字符串末尾
     * @param number 要追加的数字字符串
     */
    private void appendNumber(String number) {
        if (currentAmount.equals("0")) {
            currentAmount = number;
        } else {
            currentAmount += number;
        }
        updateDisplay();
    }
    
    /**
     * 追加小数点到当前金额字符串
     * 只有当当前金额字符串中不包含小数点时才允许添加
     * 防止出现多个小数点的情况
     */
    private void appendDot() {
        if (!currentAmount.contains(".")) {
            currentAmount += ".";
            updateDisplay();
        }
    }
    
    /**
     * 删除当前金额字符串的最后一个字符
     * 如果金额字符串长度大于1，则删除最后一个字符
     * 否则将金额重置为"0"
     */
    private void deleteNumber() {
        if (currentAmount.length() > 1) {
            currentAmount = currentAmount.substring(0, currentAmount.length() - 1);
        } else {
            currentAmount = "0";
        }
        updateDisplay();
    }
    
    /**
     * 更新金额显示
     * 根据当前金额字符串的格式进行相应的显示处理：
     * - 如果金额为"0"，直接显示"0"
     * - 如果金额以小数点结尾，追加"0"后显示
     * - 否则将金额解析为double并格式化为两位小数显示
     */
    private void updateDisplay() {
        if (currentAmount.equals("0")) {
            tvAmount.setText("0");
        } else if (currentAmount.endsWith(".")) {
            tvAmount.setText(currentAmount + "0");
        } else {
            try {
                double amount = Double.parseDouble(currentAmount);
                tvAmount.setText(String.format("%.2f", amount));
            } catch (NumberFormatException e) {
                tvAmount.setText(currentAmount);
            }
        }
    }
    
    /**
     * 确认金额并保存记账记录
     * 验证输入的金额是否有效（大于0）
     * 根据isExpense标志判断是支出还是收入
     * 调用数据库帮助类保存记录
     * 保存成功后返回RESULT_OK并关闭当前Activity
     */
    private void confirmAmount() {
        try {
            double amount = Double.parseDouble(currentAmount);
            if (amount <= 0) {
                Toast.makeText(this, "请输入有效金额", Toast.LENGTH_SHORT).show();
                return;
            }
            
            UserManager userManager = UserManager.getInstance(this);
            int userId = userManager.getCurrentUserId();

            String date = DateFormat.getDateTimeInstance().format(new java.util.Date());
            
            long result;
            if (isExpense) {
                result = dbHelper.addExpense(userId, categoryName, amount, "", date);
            } else {
                result = dbHelper.addIncome(userId, categoryName, amount, "", date);
            }
            
            if (result != -1) {
                Toast.makeText(this, "记账成功: " + categoryName + " " + amount + "元", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            } else {
                Toast.makeText(this, "记账失败，请重试", Toast.LENGTH_SHORT).show();
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "请输入有效金额", Toast.LENGTH_SHORT).show();
        }
    }
}