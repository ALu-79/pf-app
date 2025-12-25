package com.alu.pf.activity;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.alu.pf.R;
import com.alu.pf.database.DatabaseHelper;
import com.alu.pf.utils.UserManager;

/**
 * 记账界面
 * 用于添加收入或支出记录，包括选择类别、输入金额、日期和备注功能
 * 支持新增模式和编辑模式两种操作方式
 * 提供内置计算器功能，支持加减运算
 * @Autor ALu
 */
public class AccountActivity extends AppCompatActivity {

    private TextView tvExpense;
    private TextView tvIncome;
    private TextView tvCancel;
    private LinearLayout llExpenseCategories;
    private LinearLayout llIncomeCategories;
    private boolean isExpenseMode = true; // 默认为支出模式
    private String selectedCategory = ""; // 当前选中的类别
    private View selectedCategoryView = null; // 当前选中的类别视图
    
    // 横线指示器，用于显示当前选中的模式（支出或收入）
    private View viewExpenseIndicator;
    private View viewIncomeIndicator;
    
    // 计算器相关变量
    private LinearLayout llCalculator;
    private TextView tvAmount;
    private EditText etRemark;
    private TextView tvDateDisplay;
    private String currentAmount = "0"; // 当前输入的金额或计算表达式
    private String selectedDate = ""; // 当前选择的日期
    
    // 数据库帮助类
    private DatabaseHelper dbHelper;
    
    // 编辑模式相关变量
    private boolean isEditMode = false; // 是否为编辑模式
    private long editTransactionId = -1; // 编辑模式下的交易ID

    /**
     * Activity创建时的回调方法
     * 初始化界面组件、设置监听器、创建类别网格
     * 检查是否为编辑模式并加载相应的数据
     * @param savedInstanceState 保存的实例状态
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_account);

        // 初始化数据库帮助类
        dbHelper = new DatabaseHelper(this);
        
        initViews();
        setupListeners();
        setupCategories();
        
        // 检查是否是编辑模式
        checkEditMode();
        
        // 如果不是编辑模式，重置状态
        if (!isEditMode) {
            resetAllStates();
        }
        
        updateUI();
    }
    
    /**
     * Activity恢复时的回调方法
     * 在非编辑模式下重置界面状态
     */
    @Override
    protected void onResume() {
        super.onResume();
        // 如果不是编辑模式，每次恢复界面时重置状态
        if (!isEditMode) {
            resetAllStates();
            updateUI();
        }
    }
    
    /**
     * 检查是否为编辑模式
     * 如果Intent中包含edit_transaction_id参数，则进入编辑模式
     * 加载需要编辑的交易数据并填充到界面
     */
    private void checkEditMode() {
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("edit_transaction_id")) {
            isEditMode = true;
            editTransactionId = intent.getLongExtra("edit_transaction_id", -1);
            
            // 获取编辑数据
            String editCategory = intent.getStringExtra("edit_category");
            double editAmount = intent.getDoubleExtra("edit_amount", 0);
            String editDate = intent.getStringExtra("edit_date");
            String editRemark = intent.getStringExtra("edit_remark");
            boolean editIsExpense = intent.getBooleanExtra("edit_is_expense", true);
            
            // 设置模式
            isExpenseMode = editIsExpense;
            
            // 设置日期
            selectedDate = editDate;
            tvDateDisplay.setText(selectedDate);
            
            // 设置备注
            etRemark.setText(editRemark);
            
            // 设置金额
            currentAmount = String.valueOf(editAmount);
            updateAmountDisplay();
            
            // 延迟设置类别，确保UI已初始化
            llCalculator.post(new Runnable() {
                @Override
                public void run() {
                    // 查找并选中对应的类别
                    selectCategoryByName(editCategory, isExpenseMode);
                    // 更新日期显示
                    tvDateDisplay.setText(selectedDate);
                    // 更新备注显示
                    etRemark.setText(editRemark);
                }
            });
        }
    }
    
    /**
     * 根据类别名称选中对应的类别视图
     * 先重置所有类别的样式，然后查找并设置目标类别的选中状态
     * @param categoryName 要选中的类别名称
     * @param isExpenseMode 是否为支出模式
     */
    private void selectCategoryByName(String categoryName, boolean isExpenseMode) {
        LinearLayout container = isExpenseMode ? llExpenseCategories : llIncomeCategories;
        
        for (int i = 0; i < container.getChildCount(); i++) {
            View child = container.getChildAt(i);
            if (child instanceof LinearLayout) {
                LinearLayout rowLayout = (LinearLayout) child;
                for (int j = 0; j < rowLayout.getChildCount(); j++) {
                    View categoryView = rowLayout.getChildAt(j);
                    resetCategoryStyle(categoryView);
                }
            }
        }
        
        for (int i = 0; i < container.getChildCount(); i++) {
            View child = container.getChildAt(i);
            if (child instanceof LinearLayout) {
                LinearLayout rowLayout = (LinearLayout) child;
                for (int j = 0; j < rowLayout.getChildCount(); j++) {
                    View categoryView = rowLayout.getChildAt(j);
                    TextView tvCategoryName = categoryView.findViewById(R.id.tv_category_name);
                    if (tvCategoryName != null && tvCategoryName.getText().toString().equals(categoryName)) {
                        selectedCategoryView = categoryView;
                        selectedCategory = categoryName;
                        setCategorySelectedStyle(categoryView);
                        llCalculator.setVisibility(View.VISIBLE);
                        updateAmountDisplay();
                        return;
                    }
                }
            }
        }
    }
    
    /**
     * 重置所有界面状态
     * 包括选中的类别、计算器状态、金额、日期等
     */
    private void resetAllStates() {
        // 重置选中的类别
        selectedCategory = "";
        selectedCategoryView = null;
        
        // 重置计算器状态
        currentAmount = "0";
        selectedDate = "";
        
        // 重置所有图标的背景色
        resetAllCategoryBackgrounds();
        
        // 隐藏计算器
        hideCalculator();
    }
    
    /**
     * 重置所有类别的背景色
     * 包括支出类别和收入类别
     */
    private void resetAllCategoryBackgrounds() {
        // 重置支出类别
        resetCategoryContainerBackground(llExpenseCategories);
        // 重置收入类别
        resetCategoryContainerBackground(llIncomeCategories);
    }
    
    /**
     * 重置指定容器内所有类别的背景色
     * 遍历容器中的所有类别视图并重置其样式
     * @param container 包含类别视图的容器
     */
    private void resetCategoryContainerBackground(LinearLayout container) {
        for (int i = 0; i < container.getChildCount(); i++) {
            View child = container.getChildAt(i);
            if (child instanceof LinearLayout) {
                LinearLayout rowLayout = (LinearLayout) child;
                for (int j = 0; j < rowLayout.getChildCount(); j++) {
                    View categoryView = rowLayout.getChildAt(j);
                    resetCategoryStyle(categoryView);
                }
            }
        }
    }

    /**
     * 初始化界面视图组件
     * 通过findViewById获取所有需要使用的视图引用
     */
    private void initViews() {
        tvExpense = findViewById(R.id.tv_expense);
        tvIncome = findViewById(R.id.tv_income);
        tvCancel = findViewById(R.id.tv_cancel);
        llExpenseCategories = findViewById(R.id.ll_expense_categories);
        llIncomeCategories = findViewById(R.id.ll_income_categories);
        
        // 初始化横线指示器
        viewExpenseIndicator = findViewById(R.id.view_expense_indicator);
        viewIncomeIndicator = findViewById(R.id.view_income_indicator);
        
        // 初始化计算器相关视图
        llCalculator = findViewById(R.id.ll_calculator);
        tvAmount = findViewById(R.id.tv_amount);
        etRemark = findViewById(R.id.et_remark);
        tvDateDisplay = findViewById(R.id.tv_date_display);
    }

    /**
     * 设置界面组件的监听器
     * 包括支出/收入切换、取消按钮和计算器按钮的监听
     */
    private void setupListeners() {
        tvExpense.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                isExpenseMode = true;
                updateUI();
            }
        });

        tvIncome.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                isExpenseMode = false;
                updateUI();
            }
        });

        tvCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 重置选中状态
                resetSelectedCategory();
                hideCalculator();
                finish();
            }
        });
        
        // 设置计算器按钮监听器
        setupCalculatorListeners();
    }

    /**
     * 设置支出和收入类别
     * 创建支出类别网格和收入类别网格
     */
    private void setupCategories() {
        setupExpenseCategories();
        setupIncomeCategories();
    }

    /**
     * 设置支出类别
     * 创建包含32种支出类别的网格布局
     */
    private void setupExpenseCategories() {
        // 支出类别
        String[] expenseCategories = {
            "餐饮", "购物", "日用", "交通", "蔬菜", "水果", "零食", "运动", 
            "娱乐", "通讯", "服饰", "美容", "住房", "居家", "社交", "旅行",
            "烟酒", "数码", "汽车", "医疗", "书籍", "学习", "宠物", "礼金",
            "礼物", "办公", "维修", "捐赠", "彩票", "亲友", "快递", "其它"
        };

        createCategoryGrid(expenseCategories, llExpenseCategories, true);
    }

    /**
     * 设置收入类别
     * 创建包含5种收入类别的网格布局
     */
    private void setupIncomeCategories() {
        // 收入类别
        String[] incomeCategories = {
            "工资", "兼职", "理财", "礼金", "其它"
        };

        createCategoryGrid(incomeCategories, llIncomeCategories, false);
    }

    /**
     * 创建类别网格布局
     * 将类别名称数组转换为网格布局，每行显示4个类别
     * @param categories 类别名称数组
     * @param container 容器布局
     * @param isExpenseMode 是否为支出模式
     */
    private void createCategoryGrid(String[] categories, LinearLayout container, boolean isExpenseMode) {
        // 每行4个类别
        int itemsPerRow = 4;
        
        for (int i = 0; i < categories.length; i += itemsPerRow) {
            // 创建行布局
            LinearLayout rowLayout = new LinearLayout(this);
            rowLayout.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT));
            rowLayout.setOrientation(LinearLayout.HORIZONTAL);
            
            // 计算当前行的实际类别数量
            int currentRowCount = Math.min(itemsPerRow, categories.length - i);
            
            // 添加当前行的类别
            for (int j = i; j < i + currentRowCount; j++) {
                View categoryView = createCategoryView(categories[j], isExpenseMode);
                
                // 设置布局参数，使用固定宽度而不是权重
                int screenWidth = getResources().getDisplayMetrics().widthPixels;
                int itemWidth = screenWidth / itemsPerRow; // 计算每个类别项的宽度
                
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        itemWidth, // 固定宽度
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );
                
                categoryView.setLayoutParams(params);
                rowLayout.addView(categoryView);
            }
            
            container.addView(rowLayout);
        }
    }

    /**
     * 创建单个类别视图
     * 加载类别布局，设置类别名称和图标，并添加点击监听器
     * @param categoryName 类别名称
     * @param isExpenseMode 是否为支出模式
     * @return 类别视图
     */
    private View createCategoryView(String categoryName, boolean isExpenseMode) {
        // 创建类别项视图
        View categoryView = getLayoutInflater().inflate(R.layout.item_category_grid, null);
        
        TextView tvCategoryName = categoryView.findViewById(R.id.tv_category_name);
        ImageView ivCategoryIcon = categoryView.findViewById(R.id.iv_category_icon);
        
        tvCategoryName.setText(categoryName);
        
        // 根据类别名称和当前模式设置对应的图标
        int iconResId = getCategoryIconResource(categoryName, isExpenseMode);
        if (iconResId != 0) {
            ivCategoryIcon.setImageResource(iconResId);
        }
        
        categoryView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 处理类别点击事件
                selectCategory(categoryName, v);
            }
        });
        
        return categoryView;
    }
    
    /**
     * 根据类别名称和当前模式获取对应的图标资源ID
     * 支出类别有32种，收入类别有5种
     * @param categoryName 类别名称
     * @param isExpenseMode 是否为支出模式
     * @return 图标资源ID，未找到返回默认图标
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
     * 选中类别
     * 处理类别点击事件，更新选中状态并显示计算器
     * @param categoryName 类别名称
     * @param categoryView 类别视图
     */
    private void selectCategory(String categoryName, View categoryView) {
        // 如果点击的是已选中的类别，则显示计算器
        if (selectedCategory.equals(categoryName)) {
            showCalculator();
            return;
        }
        
        // 恢复之前选中的类别的默认样式
        if (selectedCategoryView != null) {
            resetCategoryStyle(selectedCategoryView);
        }
        
        // 设置新选中类别的样式
        setCategorySelectedStyle(categoryView);
        
        // 更新选中的类别
        selectedCategory = categoryName;
        selectedCategoryView = categoryView;
        
        // 直接显示计算器
        showCalculator();
    }
    
    /**
     * 重置类别视图的样式
     * 将类别图标背景设置为浅灰色
     * @param categoryView 类别视图
     */
    private void resetCategoryStyle(View categoryView) {
        // 重置背景颜色
        ImageView ivCategoryIcon = categoryView.findViewById(R.id.iv_category_icon);
        GradientDrawable background = (GradientDrawable) ivCategoryIcon.getBackground();
        background.setColor(getColor(R.color.light_gray));
    }
    
    /**
     * 设置类别视图为选中样式
     * 将类别图标背景设置为主题色
     * @param categoryView 类别视图
     */
    private void setCategorySelectedStyle(View categoryView) {
        // 设置背景颜色为渐变
        ImageView ivCategoryIcon = categoryView.findViewById(R.id.iv_category_icon);
        GradientDrawable background = (GradientDrawable) ivCategoryIcon.getBackground();
        background.setColor(getColor(R.color.primary));
    }

    /**
     * 打开金额输入界面
     * @param categoryName 类别名称
     */
    private void openAmountInputActivity(String categoryName) {
        Intent intent = new Intent(AccountActivity.this, AmountInputActivity.class);
        intent.putExtra("category_name", categoryName);
        intent.putExtra("is_expense", isExpenseMode);
        startActivity(intent);
    }

    /**
     * 更新界面显示
     * 根据当前模式（支出或收入）切换显示的类别和指示器
     */
    private void updateUI() {
        if (isExpenseMode) {
            // 支出模式
            tvExpense.setTextColor(getColor(R.color.black));
            tvIncome.setTextColor(getColor(R.color.black));
            llExpenseCategories.setVisibility(View.VISIBLE);
            llIncomeCategories.setVisibility(View.GONE);
            
            // 显示支出下的横线，隐藏收入下的横线
            viewExpenseIndicator.setVisibility(View.VISIBLE);
            viewIncomeIndicator.setVisibility(View.INVISIBLE);
        } else {
            // 收入模式
            tvExpense.setTextColor(getColor(R.color.black));
            tvIncome.setTextColor(getColor(R.color.black));
            llExpenseCategories.setVisibility(View.GONE);
            llIncomeCategories.setVisibility(View.VISIBLE);
            
            // 显示收入下的横线，隐藏支出下的横线
            viewExpenseIndicator.setVisibility(View.INVISIBLE);
            viewIncomeIndicator.setVisibility(View.VISIBLE);
        }
        
        // 切换模式时重置选中的类别和隐藏计算器
        if (!isEditMode) {
            resetSelectedCategory();
            hideCalculator();
        } else {
            // 编辑模式下，切换类型时重置所有类别背景，但保留金额、备注和日期
            resetAllCategoryBackgrounds();
            selectedCategory = "";
            selectedCategoryView = null;
            llCalculator.setVisibility(View.VISIBLE);
            updateAmountDisplay();
            tvDateDisplay.setText(selectedDate);
        }
    }
    
    /**
     * 重置选中的类别
     * 恢复之前选中类别的默认样式并清空选中状态
     */
    private void resetSelectedCategory() {
        // 恢复之前选中的类别的默认样式
        if (selectedCategoryView != null) {
            resetCategoryStyle(selectedCategoryView);
        }
        
        // 清空选中的类别
        selectedCategory = "";
        selectedCategoryView = null;
    }
    
    /**
     * 隐藏计算器
     * 隐藏计算器布局并重置金额、备注和日期
     */
    private void hideCalculator() {
        if (llCalculator != null) {
            llCalculator.setVisibility(View.GONE);
            // 重置金额和备注
            tvAmount.setText("0.00");
            etRemark.setText("");
            currentAmount = "0";
            // 重置日期
            selectedDate = "";
            tvDateDisplay.setText("");
        }
    }
    
    /**
     * 显示计算器
     * 显示计算器布局并初始化金额和日期
     */
    private void showCalculator() {
        if (llCalculator != null) {
            llCalculator.setVisibility(View.VISIBLE);
            // 如果不是编辑模式，才初始化显示为0
            if (!isEditMode || currentAmount.equals("0")) {
                currentAmount = "0";
                tvAmount.setText("0");
            } else {
                // 编辑模式下，保持当前金额
                updateAmountDisplay();
            }
            // 设置默认日期为今天
            if (selectedDate.isEmpty()) {
                java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault());
                selectedDate = sdf.format(new java.util.Date());
                tvDateDisplay.setText(selectedDate);
            } else {
                tvDateDisplay.setText(selectedDate);
            }
            // 初始化完成按钮状态
            updateCompleteButton();
        }
    }
    
    /**
     * 设置计算器按钮监听器
     * 为数字按钮、运算符按钮、日期按钮、清除按钮和完成按钮设置点击事件
     */
    private void setupCalculatorListeners() {
        // 数字按钮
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
        
        // 小数点按钮
        findViewById(R.id.btn_dot).setOnClickListener(v -> appendDot());
        
        // 运算符按钮
        findViewById(R.id.btn_plus).setOnClickListener(v -> appendOperator("+"));
        findViewById(R.id.btn_minus).setOnClickListener(v -> appendOperator("-"));
        
        // 日期按钮
        findViewById(R.id.btn_date_calc).setOnClickListener(v -> showDatePicker());
        
        // 清除按钮
        findViewById(R.id.btn_backspace).setOnClickListener(v -> backspace());
        
        // 完成按钮
        findViewById(R.id.btn_complete).setOnClickListener(v -> completeTransaction());
    }
    
    /**
     * 追加数字到金额表达式
     * @param number 要追加的数字
     */
    private void appendNumber(String number) {
        // 如果当前是0，则替换为输入的数字
        if (currentAmount.equals("0")) {
            currentAmount = number;
        } else {
            // 否则追加数字
            currentAmount += number;
        }
        updateAmountDisplay();
        updateCompleteButton();
    }
    
    /**
     * 更新金额显示
     * 根据当前金额表达式计算结果并格式化显示
     * 编辑模式下始终显示两位小数，新增模式下根据数值大小决定显示格式
     */
    private void updateAmountDisplay() {
        try {
            // 始终显示完整表达式，包括运算符
            String displayAmount = currentAmount;
            
            // 如果表达式包含运算符，显示完整表达式
            if (hasOperator(displayAmount)) {
                tvAmount.setText(displayAmount);
            } else {
                // 否则根据数值大小决定显示格式
                double amount = Double.parseDouble(displayAmount);
                
                // 如果是编辑模式，始终显示两位小数
                if (isEditMode) {
                    java.text.DecimalFormat df = new java.text.DecimalFormat("0.00");
                    tvAmount.setText(df.format(amount));
                } else {
                    // 如果是整数且小于10，直接显示整数（如9而不是9.00）
                    if (amount == Math.floor(amount) && amount < 10 && amount >= 0) {
                        tvAmount.setText(String.format("%.0f", amount));
                    } 
                    // 如果是整数但大于等于10，显示不带小数点的数字（如99而不是99.00）
                    else if (amount == Math.floor(amount)) {
                        tvAmount.setText(String.format("%.0f", amount));
                    } 
                    // 否则显示格式化后的数字（保留两位小数）
                    else {
                        java.text.DecimalFormat df = new java.text.DecimalFormat("0.00");
                        tvAmount.setText(df.format(amount));
                    }
                }
            }
        } catch (NumberFormatException e) {
            tvAmount.setText("0");
        }
    }
    
    /**
     * 检查表达式是否包含运算符
     * @param expression 要检查的表达式
     * @return 包含运算符返回true，否则返回false
     */
    private boolean hasOperator(String expression) {
        return expression.contains("+") || expression.contains("-");
    }
    
    /**
     * 计算表达式的结果
     * 支持加法和减法运算
     * @param expression 要计算的表达式
     * @return 计算结果，计算失败返回0
     */
    private double calculateExpression(String expression) {
        try {
            double result = 0;
            String currentNumber = "0";
            char currentOperator = '+';
            
            for (int i = 0; i < expression.length(); i++) {
                char c = expression.charAt(i);
                
                if (c == '+' || c == '-') {
                    // 处理之前的数字和运算符
                    double num = Double.parseDouble(currentNumber);
                    if (currentOperator == '+') {
                        result += num;
                    } else if (currentOperator == '-') {
                        result -= num;
                    }
                    
                    // 更新当前运算符和数字
                    currentOperator = c;
                    currentNumber = "";
                } else {
                    currentNumber += c;
                }
            }
            
            // 处理最后一个数字
            if (!currentNumber.isEmpty()) {
                double num = Double.parseDouble(currentNumber);
                if (currentOperator == '+') {
                    result += num;
                } else if (currentOperator == '-') {
                    result -= num;
                }
            }
            
            return result;
        } catch (Exception e) {
            return 0;
        }
    }
    
    /**
     * 更新完成按钮的状态和文本
     * 如果表达式包含运算符且不以运算符结尾，显示"="，否则显示"完成"
     */
    private void updateCompleteButton() {
        Button btnComplete = findViewById(R.id.btn_complete);
        if (hasOperator(currentAmount) && !currentAmount.endsWith("+") && !currentAmount.endsWith("-")) {
            btnComplete.setText("=");
        } else {
            btnComplete.setText("完成");
        }
    }
    
    /**
     * 追加小数点到金额表达式
     * 如果表达式已包含小数点，则不再添加
     */
    private void appendDot() {
        if (!currentAmount.contains(".")) {
            currentAmount += ".";
            updateAmountDisplay();
            updateCompleteButton();
        }
    }
    
    /**
     * 追加运算符到金额表达式
     * 如果表达式已包含运算符且不以运算符结尾，先计算结果再添加运算符
     * @param operator 要添加的运算符（+或-）
     */
    private void appendOperator(String operator) {
        // 如果当前表达式包含运算符且不以运算符结尾，先计算结果
        // 例如：输入"99+22"后再点"+"，会先计算121，然后显示"121+"
        if (hasOperator(currentAmount) && !currentAmount.endsWith("+") && !currentAmount.endsWith("-")) {
            double result = calculateExpression(currentAmount);
            // 使用整数格式保存结果，不带小数点
            if (result == Math.floor(result)) {
                currentAmount = String.format("%.0f", result) + operator;
            } else {
                java.text.DecimalFormat df = new java.text.DecimalFormat("0.00");
                currentAmount = df.format(result) + operator;
            }
        } else if (!currentAmount.endsWith("+") && !currentAmount.endsWith("-") && !currentAmount.equals("0")) {
            // 如果表达式不以运算符结尾，直接添加运算符
            currentAmount += operator;
        }
        
        updateAmountDisplay();
        updateCompleteButton();
    }
    
    /**
     * 退格删除最后一个字符
     * 如果只剩一个字符，则重置为0
     */
    private void backspace() {
        if (currentAmount.length() > 1) {
            currentAmount = currentAmount.substring(0, currentAmount.length() - 1);
        } else {
            currentAmount = "0";
        }
        updateAmountDisplay();
        updateCompleteButton();
    }
    
    /**
     * 显示日期选择器对话框
     * 如果已有选择的日期，则使用该日期作为初始值
     * 用户选择日期后更新selectedDate和显示
     */
    private void showDatePicker() {
        java.util.Calendar calendar = java.util.Calendar.getInstance();
        
        // 如果已有选择的日期，则使用该日期；否则使用当前日期
        int year, month, day;
        if (!selectedDate.isEmpty()) {
            String[] dateParts = selectedDate.split("-");
            year = Integer.parseInt(dateParts[0]);
            month = Integer.parseInt(dateParts[1]) - 1; // 月份从0开始
            day = Integer.parseInt(dateParts[2]);
        } else {
            year = calendar.get(java.util.Calendar.YEAR);
            month = calendar.get(java.util.Calendar.MONTH);
            day = calendar.get(java.util.Calendar.DAY_OF_MONTH);
        }
        
        DatePickerDialog datePickerDialog = new DatePickerDialog(
            this,
            (view, year1, monthOfYear, dayOfMonth) -> {
                selectedDate = String.format("%d-%02d-%02d", year1, monthOfYear + 1, dayOfMonth);
                tvDateDisplay.setText(selectedDate);
            },
            year, month, day);
        
        datePickerDialog.show();
    }
    
    /**
     * 完成交易
     * 验证输入数据并保存到数据库
     * 如果按钮显示"="，则先计算表达式结果
     * 支持新增模式和编辑模式
     */
    private void completeTransaction() {
        Button btnComplete = findViewById(R.id.btn_complete);
        
        // 如果按钮显示"="，则计算结果并显示
        if ("=".equals(btnComplete.getText().toString())) {
            double result = calculateExpression(currentAmount);
            // 使用整数格式保存结果，不带小数点，以便后续数字输入
            if (result == Math.floor(result)) {
                currentAmount = String.format("%.0f", result);
            } else {
                java.text.DecimalFormat df = new java.text.DecimalFormat("0.00");
                currentAmount = df.format(result);
            }
            updateAmountDisplay();
            updateCompleteButton();
            return;
        }
        
        // 否则执行完成交易逻辑
        if (selectedCategory.isEmpty()) {
            Toast.makeText(this, "请选择类别", Toast.LENGTH_SHORT).show();
            return;
        }
        
        if (currentAmount.equals("0") || currentAmount.isEmpty()) {
            Toast.makeText(this, "请输入金额", Toast.LENGTH_SHORT).show();
            return;
        }
        
        if (selectedDate.isEmpty()) {
            Toast.makeText(this, "请选择日期", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // 获取备注
        String remark = etRemark.getText().toString().trim();
        
        // 计算最终金额（如果表达式以运算符结尾，先计算结果）
        String finalAmount = currentAmount;
        if (finalAmount.endsWith("+") || finalAmount.endsWith("-")) {
            // 移除末尾运算符并计算
            finalAmount = finalAmount.substring(0, finalAmount.length() - 1);
        }
        
        // 计算表达式结果
        double amount = calculateExpression(finalAmount);
        
        // 保存到数据库
        boolean success;
        long newTransactionId = -1;
        if (isEditMode) {
            // 编辑模式：需要判断类型是否改变
            // 获取原始交易类型
            boolean originalIsExpense = getIntent().getBooleanExtra("edit_is_expense", true);
            
            if (originalIsExpense == isExpenseMode) {
                // 类型没有改变，直接更新记录
                if (isExpenseMode) {
                    success = dbHelper.updateExpense(editTransactionId, selectedCategory, amount, remark, selectedDate);
                } else {
                    success = dbHelper.updateIncome(editTransactionId, selectedCategory, amount, remark, selectedDate);
                }
                newTransactionId = editTransactionId;
            } else {
                // 类型改变了，先删除原记录，再创建新记录
                if (originalIsExpense) {
                    dbHelper.deleteExpense(editTransactionId);
                } else {
                    dbHelper.deleteIncome(editTransactionId);
                }
                // 创建新记录
                int userId = UserManager.getInstance(this).getCurrentUserId();
                if (isExpenseMode) {
                    newTransactionId = dbHelper.addExpense(userId, selectedCategory, amount, remark, selectedDate);
                } else {
                    newTransactionId = dbHelper.addIncome(userId, selectedCategory, amount, remark, selectedDate);
                }
                success = newTransactionId != -1;
            }
        } else {
            // 新增模式：添加记录
            int userId = UserManager.getInstance(this).getCurrentUserId();
            if (isExpenseMode) {
                // 保存支出记录
                newTransactionId = dbHelper.addExpense(userId, selectedCategory, amount, remark, selectedDate);
            } else {
                // 保存收入记录
                newTransactionId = dbHelper.addIncome(userId, selectedCategory, amount, remark, selectedDate);
            }
            success = newTransactionId != -1;
        }
        
        if (success) {
            Toast.makeText(this, isEditMode ? "修改成功" : "保存成功", Toast.LENGTH_SHORT).show();
            // 设置结果为成功，并返回新的交易ID（类型改变时）
            Intent resultIntent = new Intent();
            resultIntent.putExtra("new_transaction_id", newTransactionId);
            resultIntent.putExtra("is_expense", isExpenseMode);
            setResult(Activity.RESULT_OK, resultIntent);
            // 返回主界面
            finish();
        } else {
            Toast.makeText(this, "保存失败，请重试", Toast.LENGTH_SHORT).show();
        }
    }
}