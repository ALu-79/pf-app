package com.alu.pf.fragment;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Gravity;
import android.widget.NumberPicker;
import android.widget.TextView;
import android.widget.LinearLayout;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.alu.pf.R;
import com.alu.pf.adapter.GroupedTransactionAdapter;
import com.alu.pf.database.DatabaseHelper;
import com.alu.pf.model.AccountRecord;
import com.alu.pf.model.TransactionGroup;
import com.alu.pf.utils.UserManager;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/**
 * 明细界面
 * 用于展示收支明细记录，按日期分组显示
 * 支持按年月筛选查看不同时间段的交易记录
 * @Autor ALu
 */
public class DetailFragment extends Fragment {

    private TextView tvYear;
    private TextView btnSelectMonth;
    private TextView tvIncome;
    private TextView tvExpense;
    private RecyclerView recyclerTransactions;
    private GroupedTransactionAdapter transactionAdapter;
    private DatabaseHelper databaseHelper;
    private List<AccountRecord> transactionList;
    private List<TransactionGroup> groupedTransactions;
    private Calendar currentCalendar;
    private Dialog monthPickerDialog;

    private ActivityResultLauncher<Intent> transactionDetailLauncher;

    /**
     * Fragment恢复时刷新数据
     */
    @Override
    public void onResume() {
        super.onResume();
        loadTransactions();
    }

    /**
     * 创建视图
     * @param inflater 布局填充器
     * @param container 父容器
     * @param savedInstanceState 保存的实例状态
     * @return 创建的视图
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_detail, container, false);
        
        initViews(view);
        setupYearDisplay();
        setupMonthDisplay();
        setupActivityResultLauncher();
        setupRecyclerView();
        loadTransactions();
        
        return view;
    }
    
    /**
     * 初始化视图组件
     * @param view 根视图
     */
    private void initViews(View view) {
        tvYear = view.findViewById(R.id.tv_year);
        btnSelectMonth = view.findViewById(R.id.btn_select_month);
        tvIncome = view.findViewById(R.id.tv_income);
        tvExpense = view.findViewById(R.id.tv_expense);
        recyclerTransactions = view.findViewById(R.id.recycler_transactions);
        
        databaseHelper = new DatabaseHelper(getContext());
        currentCalendar = Calendar.getInstance();
        transactionList = new ArrayList<>();
        groupedTransactions = new ArrayList<>();
        
        btnSelectMonth.setOnClickListener(v -> showMonthPickerDialog());
    }
    
    /**
     * 设置年份显示
     */
    private void setupYearDisplay() {
        int currentYear = currentCalendar.get(Calendar.YEAR);
        tvYear.setText(currentYear + "年");
    }
    
    /**
     * 设置月份显示
     */
    private void setupMonthDisplay() {
        int currentMonth = currentCalendar.get(Calendar.MONTH) + 1;
        btnSelectMonth.setText(currentMonth + "月");
    }
    
    /**
     * 显示月份选择对话框
     * 允许用户选择年份和月份来筛选交易记录
     */
    private void showMonthPickerDialog() {
        monthPickerDialog = new Dialog(getContext(), R.style.BottomDialog);
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_year_month_picker, null);
        
        NumberPicker yearPicker = dialogView.findViewById(R.id.picker_year);
        NumberPicker monthPicker = dialogView.findViewById(R.id.picker_month);
        TextView btnCancel = dialogView.findViewById(R.id.btn_cancel);
        TextView btnConfirm = dialogView.findViewById(R.id.btn_confirm);
        
        yearPicker.setMinValue(1949);
        yearPicker.setMaxValue(2100);
        yearPicker.setValue(currentCalendar.get(Calendar.YEAR));
        
        monthPicker.setMinValue(1);
        monthPicker.setMaxValue(12);
        monthPicker.setValue(currentCalendar.get(Calendar.MONTH) + 1);
        
        btnCancel.setOnClickListener(v -> monthPickerDialog.dismiss());
        
        btnConfirm.setOnClickListener(v -> {
            int selectedYear = yearPicker.getValue();
            int selectedMonth = monthPicker.getValue() - 1;
            
            currentCalendar.set(Calendar.YEAR, selectedYear);
            currentCalendar.set(Calendar.MONTH, selectedMonth);
            
            tvYear.setText(selectedYear + "年");
            
            btnSelectMonth.setText((selectedMonth + 1) + "月");
            
            loadTransactions();
            
            monthPickerDialog.dismiss();
        });
        
        monthPickerDialog.setContentView(dialogView);
        monthPickerDialog.getWindow().setLayout(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        monthPickerDialog.getWindow().setGravity(Gravity.BOTTOM);
        monthPickerDialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        monthPickerDialog.show();
    }
    
    /**
     * 设置RecyclerView
     */
    private void setupRecyclerView() {
        transactionAdapter = new GroupedTransactionAdapter(getContext(), groupedTransactions, transactionDetailLauncher);
        recyclerTransactions.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerTransactions.setAdapter(transactionAdapter);
    }
    
    /**
     * 设置Activity结果启动器
     * 用于处理交易详情页面的返回结果
     */
    private void setupActivityResultLauncher() {
        transactionDetailLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == getActivity().RESULT_OK) {
                        loadTransactions();
                    }
                });
    }
    
    /**
     * 加载交易记录
     * 从数据库获取指定年月的交易记录并更新UI
     */
    public void loadTransactions() {
        int year = currentCalendar.get(Calendar.YEAR);
        int month = currentCalendar.get(Calendar.MONTH) + 1;
        
        int userId = UserManager.getInstance(getContext()).getCurrentUserId();
        
        android.util.Log.d("DetailFragment", "loadTransactions - year: " + year + ", month: " + month + ", userId: " + userId);
        
        transactionList = databaseHelper.getMonthlyTransactions(year, month, userId);
        
        android.util.Log.d("DetailFragment", "Loaded " + transactionList.size() + " transactions");
        
        groupedTransactions = groupTransactionsByDate(transactionList);
        transactionAdapter.updateTransactions(groupedTransactions);
        
        double totalIncome = 0.0;
        double totalExpense = 0.0;
        
        for (AccountRecord record : transactionList) {
            if (record.getType() == 0) { // 收入
                totalIncome += record.getAmount();
            } else { // 支出
                totalExpense += record.getAmount();
            }
        }
        
        // 更新显示
        DecimalFormat df = new DecimalFormat("0.00");
        tvIncome.setText(df.format(totalIncome));
        tvExpense.setText(df.format(totalExpense));
    }
    
    /**
     * 按日期分组交易记录
     * 将交易记录按日期分组，每组包含日期头和当天的所有交易
     * @param transactions 交易记录列表
     * @return 分组后的交易列表
     */
    private List<TransactionGroup> groupTransactionsByDate(List<AccountRecord> transactions) {
        List<TransactionGroup> result = new ArrayList<>();
        
        if (transactions.isEmpty()) {
            return result;
        }
        
        transactions.sort((t1, t2) -> t2.getDate().compareTo(t1.getDate()));
        
        Calendar today = Calendar.getInstance();
        SimpleDateFormat dateFormat = new SimpleDateFormat("MM月dd日", Locale.getDefault());
        SimpleDateFormat weekFormat = new SimpleDateFormat("E", Locale.getDefault());
        
        String currentDate = "";
        List<AccountRecord> dailyTransactions = new ArrayList<>();
        double dailyIncome = 0.0;
        double dailyExpense = 0.0;
        
        for (AccountRecord record : transactions) {
            String recordDate = record.getDate().substring(5);
            
            if (!currentDate.equals(recordDate)) {
                if (!currentDate.isEmpty()) {
                    String weekDay = getWeekDay(currentDate);
                    result.add(new TransactionGroup(currentDate, weekDay, dailyIncome, dailyExpense, new ArrayList<>(dailyTransactions)));
                    
                    for (AccountRecord dailyRecord : dailyTransactions) {
                        result.add(new TransactionGroup(dailyRecord));
                    }
                }
                
                currentDate = recordDate;
                dailyTransactions.clear();
                dailyIncome = 0.0;
                dailyExpense = 0.0;
            }
            
            dailyTransactions.add(record);
            
            if (record.getType() == 0) { // 收入
                dailyIncome += record.getAmount();
            } else { // 支出
                dailyExpense += record.getAmount();
            }
        }
        
        if (!currentDate.isEmpty()) {
            String weekDay = getWeekDay(currentDate);
            result.add(new TransactionGroup(currentDate, weekDay, dailyIncome, dailyExpense, new ArrayList<>(dailyTransactions)));
            
            for (AccountRecord dailyRecord : dailyTransactions) {
                result.add(new TransactionGroup(dailyRecord));
            }
        }
        
        return result;
    }

    /**
     * 根据日期获取星期几
     * @param dateStr mm月dd日
     * @return
     */
    private String getWeekDay(String dateStr) {
        try {
            String[] parts = dateStr.split("-");
            int month = Integer.parseInt(parts[0]);
            int day = Integer.parseInt(parts[1]);
            
            Calendar calendar = Calendar.getInstance();
            calendar.set(Calendar.MONTH, month - 1);
            calendar.set(Calendar.DAY_OF_MONTH, day);
            
            SimpleDateFormat weekFormat = new SimpleDateFormat("E", Locale.getDefault());
            String weekDay = weekFormat.format(calendar.getTime());
            
            if (weekDay.startsWith("星期")) {
                return weekDay.replace("星期", "周");
            } else if (weekDay.startsWith("Mon")) {
                return "周一";
            } else if (weekDay.startsWith("Tue")) {
                return "周二";
            } else if (weekDay.startsWith("Wed")) {
                return "周三";
            } else if (weekDay.startsWith("Thu")) {
                return "周四";
            } else if (weekDay.startsWith("Fri")) {
                return "周五";
            } else if (weekDay.startsWith("Sat")) {
                return "周六";
            } else if (weekDay.startsWith("Sun")) {
                return "周日";
            }
            return weekDay;
        } catch (Exception e) {
            return "";
        }
    }
}