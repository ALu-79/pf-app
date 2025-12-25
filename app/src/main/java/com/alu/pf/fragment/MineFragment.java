package com.alu.pf.fragment;

import android.app.DatePickerDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.alu.pf.R;
import com.alu.pf.activity.LoginActivity;
import com.alu.pf.activity.ProfileActivity;
import com.alu.pf.utils.ExcelExporter;
import com.alu.pf.utils.UserManager;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

/**
 * 我的界面
 * 用于展示用户个人信息和提供相关功能
 * 包括导出收入/支出数据、修改个人资料、切换账号等功能
 * @Autor ALu
 */
public class MineFragment extends Fragment {

    private TextView tvUserName;
    private TextView tvStartDate;
    private TextView tvEndDate;
    private Button btnExportIncome;
    private Button btnExportExpense;
    private Button btnEditProfile;
    private Button btnSwitchAccount;
    
    private Calendar startDateCalendar;
    private Calendar endDateCalendar;
    private SimpleDateFormat dateFormat;
    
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
        View view = inflater.inflate(R.layout.fragment_mine, container, false);
        
        initViews(view);
        setupData();
        setupListeners();
        
        return view;
    }
    
    /**
     * Fragment恢复时刷新数据
     */
    @Override
    public void onResume() {
        super.onResume();
        refreshUserName();
    }
    
    /**
     * 刷新用户名显示
     */
    private void refreshUserName() {
        UserManager userManager = UserManager.getInstance(getContext());
        String username = userManager.getCurrentUsername();
        if (username.isEmpty()) {
            tvUserName.setText("未登录");
        } else {
            tvUserName.setText(username);
        }
    }
    
    /**
     * 初始化视图组件
     * @param view 根视图
     */
    private void initViews(View view) {
        tvUserName = view.findViewById(R.id.tv_user_name);
        tvStartDate = view.findViewById(R.id.tv_start_date);
        tvEndDate = view.findViewById(R.id.tv_end_date);
        btnExportIncome = view.findViewById(R.id.btn_export_income);
        btnExportExpense = view.findViewById(R.id.btn_export_expense);
        btnEditProfile = view.findViewById(R.id.btn_edit_profile);
        btnSwitchAccount = view.findViewById(R.id.btn_switch_account);
    }
    
    /**
     * 设置初始数据
     */
    private void setupData() {
        dateFormat = new SimpleDateFormat("yyyy年MM月dd日", Locale.getDefault());
        
        startDateCalendar = Calendar.getInstance();
        endDateCalendar = Calendar.getInstance();
        
        startDateCalendar.set(Calendar.DAY_OF_MONTH, 1);
        
        updateDateDisplay();
        
        refreshUserName();
    }
    
    /**
     * 设置按钮点击监听器
     */
    private void setupListeners() {
        tvStartDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDatePickerDialog(startDateCalendar, new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(android.widget.DatePicker view, int year, int month, int dayOfMonth) {
                        startDateCalendar.set(year, month, dayOfMonth);
                        updateDateDisplay();
                    }
                });
            }
        });
        
        tvEndDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDatePickerDialog(endDateCalendar, new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(android.widget.DatePicker view, int year, int month, int dayOfMonth) {
                        endDateCalendar.set(year, month, dayOfMonth);
                        updateDateDisplay();
                    }
                });
            }
        });
        
        btnExportIncome.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                exportIncomeData();
            }
        });
        
        btnExportExpense.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                exportExpenseData();
            }
        });
        
        btnEditProfile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getContext(), ProfileActivity.class);
                startActivity(intent);
            }
        });
        
        btnSwitchAccount.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                UserManager userManager = UserManager.getInstance(getContext());
                userManager.logout();
                
                Intent intent = new Intent(getContext(), LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            }
        });
    }
    
    /**
     * 显示日期选择对话框
     * @param calendar 日历对象
     * @param listener 日期设置监听器
     */
    private void showDatePickerDialog(Calendar calendar, DatePickerDialog.OnDateSetListener listener) {
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                getContext(),
                listener,
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.show();
    }
    
    /**
     * 更新日期显示
     */
    private void updateDateDisplay() {
        tvStartDate.setText(dateFormat.format(startDateCalendar.getTime()));
        tvEndDate.setText(dateFormat.format(endDateCalendar.getTime()));
    }
    
    /**
     * 导出收入数据
     */
    private void exportIncomeData() {
        SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy年MM月dd日", Locale.getDefault());
        SimpleDateFormat outputFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        
        try {
            String startDate = outputFormat.format(inputFormat.parse(tvStartDate.getText().toString()));
            String endDate = outputFormat.format(inputFormat.parse(tvEndDate.getText().toString()));
            
            UserManager userManager = UserManager.getInstance(getContext());
            int userId = userManager.getCurrentUserId();
            
            String exportPath = ExcelExporter.exportIncomeData(getContext(), startDate, endDate, userId);
            
            if (exportPath != null) {
                showExportSuccessDialog("收入数据导出成功", exportPath);
            } else {
                Toast.makeText(getContext(), "当前日期范围没有收入数据", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(getContext(), "导出失败: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
    
    /**
     * 导出支出数据
     */
    private void exportExpenseData() {
        SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy年MM月dd日", Locale.getDefault());
        SimpleDateFormat outputFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        
        try {
            String startDate = outputFormat.format(inputFormat.parse(tvStartDate.getText().toString()));
            String endDate = outputFormat.format(inputFormat.parse(tvEndDate.getText().toString()));
            
            UserManager userManager = UserManager.getInstance(getContext());
            int userId = userManager.getCurrentUserId();
            
            String exportPath = ExcelExporter.exportExpenseData(getContext(), startDate, endDate, userId);
            
            if (exportPath != null) {
                showExportSuccessDialog("支出数据导出成功", exportPath);
            } else {
                Toast.makeText(getContext(), "当前日期范围没有支出数据", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(getContext(), "导出失败: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
    
    /**
     * 显示导出成功对话框
     * @param message 消息内容
     * @param filePath 文件路径
     */
    private void showExportSuccessDialog(String message, String filePath) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("导出成功")
                .setMessage(message + "\n\n文件保存在:\n" + filePath + "\n\n导出目录:\n" + ExcelExporter.getExportDirectoryPath())
                .setPositiveButton("查看文件", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        boolean success = ExcelExporter.openFileLocation(getContext(), filePath);
                        if (!success) {
                            Toast.makeText(getContext(), "无法打开文件管理器", Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .setNegativeButton("确定", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                    }
                })
                .show();
    }
}
