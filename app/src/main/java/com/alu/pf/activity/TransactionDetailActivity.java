package com.alu.pf.activity;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.alu.pf.R;
import com.alu.pf.database.DatabaseHelper;
import com.alu.pf.model.AccountRecord;

import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * 交易详情界面
 * 用于显示收入或支出交易的详细信息
 * 显示交易类别、金额、日期、备注等信息
 * 支持编辑和删除交易记录
 * 编辑功能可以修改交易的各个字段
 * 删除功能需要用户确认后执行
 * @Autor ALu
 */
public class TransactionDetailActivity extends AppCompatActivity {

    private ImageView ivBack;
    private ImageView ivCategoryIcon;
    private TextView tvCategoryName;
    private TextView tvType;
    private TextView tvAmount;
    private TextView tvDate;
    private TextView tvRemark;
    private Button btnEdit;
    private Button btnDelete;

    private DatabaseHelper dbHelper;
    private AccountRecord transaction;
    private long transactionId;
    private boolean isExpense;
    private boolean isInitialized = false;

    /**
     * Activity创建时的回调方法
     * 初始化数据库帮助类、界面组件、加载交易数据和设置监听器
     * @param savedInstanceState 保存的实例状态
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_transaction_detail);

        dbHelper = new DatabaseHelper(this);
        
        initViews();
        loadTransactionData();
        setupListeners();
    }

    /**
     * 初始化界面视图组件
     * 通过findViewById获取所有需要使用的视图引用
     */
    private void initViews() {
        ivBack = findViewById(R.id.iv_back);
        ivCategoryIcon = findViewById(R.id.iv_category_icon);
        tvCategoryName = findViewById(R.id.tv_category_name);
        tvType = findViewById(R.id.tv_type);
        tvAmount = findViewById(R.id.tv_amount);
        tvDate = findViewById(R.id.tv_date);
        tvRemark = findViewById(R.id.tv_remark);
        btnEdit = findViewById(R.id.btn_edit);
        btnDelete = findViewById(R.id.btn_delete);
    }

    /**
     * 加载交易数据
     * 从Intent获取交易ID和类型信息
     * 根据交易类型从数据库获取对应的交易记录
     * 加载失败或数据不存在时显示提示并关闭界面
     * 数据加载成功后调用displayTransactionDetails()显示详情
     */
    private void loadTransactionData() {
        if (!isInitialized) {
            Intent intent = getIntent();
            transactionId = intent.getLongExtra("transaction_id", -1);
            isExpense = intent.getBooleanExtra("is_expense", true);
            isInitialized = true;
        }

        if (transactionId == -1) {
            Toast.makeText(this, "交易记录不存在", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        if (isExpense) {
            transaction = dbHelper.getExpenseById(transactionId);
        } else {
            transaction = dbHelper.getIncomeById(transactionId);
        }

        if (transaction == null) {
            Toast.makeText(this, "交易记录不存在", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        displayTransactionDetails();
    }

    /**
     * 显示交易详细信息
     * 设置类别名称、交易类型、金额、日期和备注
     * 调用setCategoryIcon()设置对应的类别图标
     */
    private void displayTransactionDetails() {
        tvCategoryName.setText(transaction.getCategory());
        
        if (transaction.isExpense()) {
            tvType.setText("支出");
        } else {
            tvType.setText("收入");
        }

        DecimalFormat df = new DecimalFormat("0.00");
        tvAmount.setText(df.format(transaction.getAmount()));

        String formattedDate = formatTransactionDate(transaction.getDate());
        tvDate.setText(formattedDate);

        if (transaction.getRemark() != null && !transaction.getRemark().isEmpty()) {
            tvRemark.setText(transaction.getRemark());
        } else {
            tvRemark.setText("无备注");
        }

        setCategoryIcon();
    }

    /**
     * 格式化交易日期
     * 将yyyy-MM-dd格式的日期转换为更友好的格式
     * 包含年、月、日和星期信息
     * @param dateStr 原始日期字符串（yyyy-MM-dd格式）
     * @return 格式化后的日期字符串
     */
    private String formatTransactionDate(String dateStr) {
        try {
            SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            Date date = inputFormat.parse(dateStr);
            
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(date);
            
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH) + 1;
            int day = calendar.get(Calendar.DAY_OF_MONTH);
            int dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK);
            
            String[] weekDays = {"周日", "周一", "周二", "周三", "周四", "周五", "周六"};
            
            return String.format(Locale.getDefault(), "%d年%02d月%02d日 %s", year, month, day, weekDays[dayOfWeek - 1]);
        } catch (ParseException e) {
            return dateStr;
        }
    }

    /**
     * 设置类别图标
     * 根据交易类别和类型获取对应的图标资源ID
     * 支出和收入有不同的图标资源
     * 调用getCategoryIconResource()方法获取图标资源
     */
    private void setCategoryIcon() {
        String category = transaction.getCategory();
        boolean isExpense = transaction.isExpense();
        
        int iconResId = getCategoryIconResource(category, isExpense);
        if (iconResId != 0) {
            ivCategoryIcon.setImageResource(iconResId);
        }
    }

    /**
     * 获取类别对应的图标资源ID
     * 根据类别名称和交易类型返回对应的图标资源
     * 支持32种支出类别和5种收入类别
     * @param categoryName 类别名称
     * @param isExpenseMode 是否为支出模式
     * @return 图标资源ID，未找到时返回默认图标
     */
    private int getCategoryIconResource(String categoryName, boolean isExpenseMode) {
        if (isExpenseMode) {
            if (categoryName.equals("餐饮")) return R.drawable.zc_1cy;
            if (categoryName.equals("购物")) return R.drawable.zc_2gw;
            if (categoryName.equals("日用")) return R.drawable.zc_3ry;
            if (categoryName.equals("交通")) return R.drawable.zc_4jt;
            if (categoryName.equals("蔬菜")) return R.drawable.zc_5sc;
            if (categoryName.equals("水果")) return R.drawable.zc_6sg;
            if (categoryName.equals("零食")) return R.drawable.zc_7ls;
            if (categoryName.equals("运动")) return R.drawable.zc_8yd;
            if (categoryName.equals("娱乐")) return R.drawable.zc_9yl;
            if (categoryName.equals("通讯")) return R.drawable.zc_10tx;
            if (categoryName.equals("服饰")) return R.drawable.zc_11fs;
            if (categoryName.equals("美容")) return R.drawable.zc_12mr;
            if (categoryName.equals("住房")) return R.drawable.zc_13zf;
            if (categoryName.equals("居家")) return R.drawable.zc_14jj;
            if (categoryName.equals("社交")) return R.drawable.zc_15sj;
            if (categoryName.equals("旅行")) return R.drawable.zc_16lx;
            if (categoryName.equals("烟酒")) return R.drawable.zc_17yj;
            if (categoryName.equals("数码")) return R.drawable.zc_18sm;
            if (categoryName.equals("汽车")) return R.drawable.zc_19qc;
            if (categoryName.equals("医疗")) return R.drawable.zc_20yl;
            if (categoryName.equals("书籍")) return R.drawable.zc_21sj;
            if (categoryName.equals("学习")) return R.drawable.zc_22xx;
            if (categoryName.equals("宠物")) return R.drawable.zc_23cw;
            if (categoryName.equals("礼金")) return R.drawable.zc_24lj;
            if (categoryName.equals("礼物")) return R.drawable.zc_25lw;
            if (categoryName.equals("办公")) return R.drawable.zc_26bg;
            if (categoryName.equals("维修")) return R.drawable.zc_27wx;
            if (categoryName.equals("捐赠")) return R.drawable.zc_28jz;
            if (categoryName.equals("彩票")) return R.drawable.zc_29cp;
            if (categoryName.equals("亲友")) return R.drawable.zc_30qy;
            if (categoryName.equals("快递")) return R.drawable.zc_31kd;
            if (categoryName.equals("其它")) return R.drawable.zc_32qt;
        } else {
            if (categoryName.equals("工资")) return R.drawable.sr_1gz;
            if (categoryName.equals("兼职")) return R.drawable.sr_2jz;
            if (categoryName.equals("理财")) return R.drawable.sr_3lc;
            if (categoryName.equals("礼金")) return R.drawable.sr_4lj;
            if (categoryName.equals("其它")) return R.drawable.sr_5qt;
        }
        return R.drawable.ic_account;
    }

    /**
     * 设置界面组件的监听器
     * 为返回按钮设置点击事件，关闭当前界面
     * 为编辑按钮设置点击事件，跳转到记账界面编辑交易
     * 为删除按钮设置点击事件，显示删除确认对话框
     */
    private void setupListeners() {
        ivBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        btnEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(TransactionDetailActivity.this, AccountActivity.class);
                intent.putExtra("edit_transaction_id", transactionId);
                intent.putExtra("edit_is_expense", isExpense);
                intent.putExtra("edit_category", transaction.getCategory());
                intent.putExtra("edit_amount", transaction.getAmount());
                intent.putExtra("edit_date", transaction.getDate());
                intent.putExtra("edit_remark", transaction.getRemark());
                startActivityForResult(intent, 100);
            }
        });

        btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDeleteConfirmationDialog();
            }
        });
    }

    /**
     * 显示删除确认对话框
     * 弹出对话框提示用户确认删除操作
     * 用户点击确定后调用deleteTransaction()方法执行删除
     * 用户点击取消则关闭对话框
     */
    private void showDeleteConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle("确认删除")
                .setMessage("确定要删除这条交易记录吗？")
                .setPositiveButton("确定", (dialog, which) -> {
                    deleteTransaction();
                })
                .setNegativeButton("取消", null)
                .show();
    }

    /**
     * 删除交易记录
     * 根据交易类型调用数据库帮助类的删除方法
     * 删除成功后显示提示，设置结果并关闭界面
     * 删除失败则显示错误提示
     */
    private void deleteTransaction() {
        boolean success;
        if (isExpense) {
            success = dbHelper.deleteExpense(transactionId);
        } else {
            success = dbHelper.deleteIncome(transactionId);
        }

        if (success) {
            Toast.makeText(this, "删除成功", Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK);
            finish();
        } else {
            Toast.makeText(this, "删除失败", Toast.LENGTH_SHORT).show();
        }
    }
    
    /**
     * 处理从其他Activity返回的结果
     * 处理编辑交易后的返回结果
     * 如果交易类型改变，更新交易ID和类型
     * 编辑成功后重新加载交易数据并通知调用者数据已更新
     * @param requestCode 请求码
     * @param resultCode 结果码
     * @param data 返回的Intent数据
     */
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 100 && resultCode == RESULT_OK && data != null) {
            long newTransactionId = data.getLongExtra("new_transaction_id", -1);
            if (newTransactionId != -1) {
                transactionId = newTransactionId;
                isExpense = data.getBooleanExtra("is_expense", true);
            }
            loadTransactionData();
            setResult(RESULT_OK);
        }
    }
}
