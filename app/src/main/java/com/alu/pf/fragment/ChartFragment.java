package com.alu.pf.fragment;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.app.AlertDialog;
import android.widget.ImageView;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.alu.pf.R;
import com.alu.pf.adapter.RankingAdapter;
import com.alu.pf.database.DatabaseHelper;
import com.alu.pf.model.AccountRecord;
import com.alu.pf.utils.UserManager;

import androidx.core.content.ContextCompat;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 图表界面
 * 用于展示收支数据的统计图表，包括排行榜
 * 支持按周、月、年查看不同时间范围的数据
 * @Autor ALu
 */
public class ChartFragment extends Fragment {

    private TextView tvChartType;
    private TextView tvWeek;
    private TextView tvMonth;
    private TextView tvYear;
    private HorizontalScrollView hsvTimeNavigation;
    private LinearLayout llTimeNavigation;
    private TextView tvTotalLabel;
    private TextView tvTotalAmount;
    private TextView tvAverageLabel;
    private TextView tvAverageAmount;
    private RecyclerView rvRanking;

    private DatabaseHelper dbHelper;
    private RankingAdapter rankingAdapter;
    private List<RankingItem> rankingList = new ArrayList<>();

    private String currentChartType = "支出";
    private String currentTimeType = "周";
    private String currentTimeRange = "本周";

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
        View view = inflater.inflate(R.layout.fragment_chart, container, false);

        initViews(view);
        setupData();
        setupListeners();

        return view;
    }

    /**
     * 初始化视图组件
     * @param view 根视图
     */
    private void initViews(View view) {
        tvChartType = view.findViewById(R.id.tv_chart_type);
        tvWeek = view.findViewById(R.id.tv_week);
        tvMonth = view.findViewById(R.id.tv_month);
        tvYear = view.findViewById(R.id.tv_year);
        hsvTimeNavigation = view.findViewById(R.id.hsv_time_navigation);
        llTimeNavigation = view.findViewById(R.id.ll_time_navigation);
        tvTotalLabel = view.findViewById(R.id.tv_total_label);
        tvTotalAmount = view.findViewById(R.id.tv_total_amount);
        tvAverageLabel = view.findViewById(R.id.tv_average_label);
        tvAverageAmount = view.findViewById(R.id.tv_average_amount);
        rvRanking = view.findViewById(R.id.rv_ranking);

        dbHelper = new DatabaseHelper(getContext());
    }

    /**
     * 设置初始数据
     */
    private void setupData() {
        boolean isExpense = currentChartType.equals("支出");
        rankingAdapter = new RankingAdapter(rankingList, isExpense);
        rvRanking.setLayoutManager(new LinearLayoutManager(getContext()));
        rvRanking.setAdapter(rankingAdapter);

        updateTimeNavigation();
        updateChartData();
    }

    /**
     * 设置监听器
     */
    private void setupListeners() {
        tvChartType.setOnClickListener(v -> {
            showChartTypeDropdown();
        });

        tvWeek.setOnClickListener(v -> {
            selectTimeType("周");
            currentTimeRange = "本周";
            updateTimeNavigation();
            updateChartData();
        });

        tvMonth.setOnClickListener(v -> {
            selectTimeType("月");
            currentTimeRange = "本月";
            updateTimeNavigation();
            updateChartData();
        });

        tvYear.setOnClickListener(v -> {
            selectTimeType("年");
            currentTimeRange = "今年";
            updateTimeNavigation();
            updateChartData();
        });
    }

    /**
     * 选择时间类型（周/月/年）
     * @param timeType 时间类型
     */
    private void selectTimeType(String timeType) {
        currentTimeType = timeType;

        tvWeek.setTextColor(timeType.equals("周") ? ContextCompat.getColor(getContext(), R.color.primary) : ContextCompat.getColor(getContext(), R.color.white));
        tvWeek.setBackground(timeType.equals("周") ? ContextCompat.getDrawable(getContext(), R.drawable.bg_tab_selected) : ContextCompat.getDrawable(getContext(), R.drawable.bg_tab_unselected));

        tvMonth.setTextColor(timeType.equals("月") ? ContextCompat.getColor(getContext(), R.color.primary) : ContextCompat.getColor(getContext(), R.color.white));
        tvMonth.setBackground(timeType.equals("月") ? ContextCompat.getDrawable(getContext(), R.drawable.bg_tab_selected) : ContextCompat.getDrawable(getContext(), R.drawable.bg_tab_unselected));

        tvYear.setTextColor(timeType.equals("年") ? ContextCompat.getColor(getContext(), R.color.primary) : ContextCompat.getColor(getContext(), R.color.white));
        tvYear.setBackground(timeType.equals("年") ? ContextCompat.getDrawable(getContext(), R.drawable.bg_tab_selected) : ContextCompat.getDrawable(getContext(), R.drawable.bg_tab_unselected));
    }

    /**
     * 更新时间导航
     * 根据当前时间类型生成时间范围列表
     */
    private void updateTimeNavigation() {
        llTimeNavigation.removeAllViews();

        List<String> timeRanges = getTimeRanges();
        for (String timeRange : timeRanges) {
            TextView textView = new TextView(getContext());
            textView.setText(timeRange);
            textView.setPadding(24, 8, 24, 8);
            textView.setTextColor(ContextCompat.getColor(getContext(), R.color.dark_gray));

            textView.setOnClickListener(v -> {
                currentTimeRange = timeRange;
                updateChartData();
                updateTimeNavigation();
            });

            if (timeRange.equals(currentTimeRange)) {
                textView.setTextColor(ContextCompat.getColor(getContext(), R.color.primary));
                textView.setBackgroundColor(ContextCompat.getColor(getContext(), R.color.white));
            }

            llTimeNavigation.addView(textView);
        }
        
        hsvTimeNavigation.post(() -> hsvTimeNavigation.fullScroll(HorizontalScrollView.FOCUS_RIGHT));
    }

    /**
     * 获取时间范围列表
     * 根据当前时间类型生成周、月或年的时间范围
     * @return 时间范围列表
     */
    private List<String> getTimeRanges() {
        List<String> timeRanges = new ArrayList<>();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        Calendar calendar = Calendar.getInstance();
        int currentYear = calendar.get(Calendar.YEAR);
        int currentMonth = calendar.get(Calendar.MONTH) + 1;
        int currentWeek = calendar.get(Calendar.WEEK_OF_YEAR);

        if (currentTimeType.equals("周")) {
            calendar.add(Calendar.YEAR, -3);
            
            Calendar current = Calendar.getInstance();
            while (calendar.before(current) || calendar.equals(current)) {
                int year = calendar.get(Calendar.YEAR);
                int weekOfYear = calendar.get(Calendar.WEEK_OF_YEAR);
                
                boolean isRecentWeek = (year == currentYear &&
                    (weekOfYear == currentWeek || weekOfYear == currentWeek - 1));
                
                if (!isRecentWeek) {
                    timeRanges.add(year + "-" + weekOfYear + "周");
                }
                calendar.add(Calendar.WEEK_OF_YEAR, 1);
            }

            timeRanges.add("上周");
            timeRanges.add("本周");

        } else if (currentTimeType.equals("月")) {
            calendar.add(Calendar.YEAR, -3);
            
            Calendar current = Calendar.getInstance();
            while (calendar.before(current) || calendar.equals(current)) {
                int year = calendar.get(Calendar.YEAR);
                int month = calendar.get(Calendar.MONTH) + 1;
                
                boolean isRecentMonth = (year == currentYear &&
                    (month == currentMonth || month == currentMonth - 1));
                
                if (!isRecentMonth) {
                    timeRanges.add(year + "-" + month + "月");
                }
                calendar.add(Calendar.MONTH, 1);
            }

            timeRanges.add("上月");
            timeRanges.add("本月");

        } else if (currentTimeType.equals("年")) {
            for (int year = currentYear - 5; year <= currentYear; year++) {
                boolean isRecentYear = (year == currentYear || year == currentYear - 1);
                
                if (!isRecentYear) {
                    timeRanges.add(year + "年");
                }
            }
            
            timeRanges.add("去年");
            timeRanges.add("今年");
        }

        return timeRanges;
    }

    /**
     * 更新图表数据
     * 获取当前时间范围内的交易记录并更新UI显示
     */
    public void updateChartData() {
        int userId = UserManager.getInstance(getContext()).getCurrentUserId();

        List<AccountRecord> records = getRecordsByTimeRange(userId);

        double totalAmount = 0;
        for (AccountRecord record : records) {
            totalAmount += record.getAmount();
        }

        double averageAmount = records.size() > 0 ? totalAmount / records.size() : 0;

        tvTotalAmount.setText(String.format(Locale.getDefault(), "%.2f", totalAmount));
        tvAverageAmount.setText(String.format(Locale.getDefault(), "%.2f", averageAmount));

        updateRanking(records);
    }

    /**
     * 根据时间范围获取交易记录
     * @param userId 用户ID
     * @return 交易记录列表
     */
    private List<AccountRecord> getRecordsByTimeRange(int userId) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        Calendar calendar = Calendar.getInstance();
        String startDate = "", endDate = "";

        if (currentTimeRange.equals("本周")) {
            calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
            startDate = sdf.format(calendar.getTime());
            
            calendar.add(Calendar.DAY_OF_WEEK, 6);
            endDate = sdf.format(calendar.getTime());
        } else if (currentTimeRange.equals("上周")) {
            calendar.add(Calendar.WEEK_OF_YEAR, -1);
            calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
            startDate = sdf.format(calendar.getTime());
            
            calendar.add(Calendar.DAY_OF_WEEK, 6);
            endDate = sdf.format(calendar.getTime());
        } else if (currentTimeRange.equals("2周前")) {
            calendar.add(Calendar.WEEK_OF_YEAR, -2);
            calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
            startDate = sdf.format(calendar.getTime());
            
            calendar.add(Calendar.DAY_OF_WEEK, 6);
            endDate = sdf.format(calendar.getTime());
        } else if (currentTimeRange.equals("本月")) {
            calendar.set(Calendar.DAY_OF_MONTH, 1);
            startDate = sdf.format(calendar.getTime());
            
            calendar.add(Calendar.MONTH, 1);
            calendar.add(Calendar.DAY_OF_MONTH, -1);
            endDate = sdf.format(calendar.getTime());
        } else if (currentTimeRange.equals("上月")) {
            calendar.add(Calendar.MONTH, -1);
            calendar.set(Calendar.DAY_OF_MONTH, 1);
            startDate = sdf.format(calendar.getTime());
            
            calendar.add(Calendar.MONTH, 1);
            calendar.add(Calendar.DAY_OF_MONTH, -1);
            endDate = sdf.format(calendar.getTime());
        } else if (currentTimeRange.equals("今年")) {
            calendar.set(Calendar.DAY_OF_YEAR, 1);
            startDate = sdf.format(calendar.getTime());
            
            calendar.add(Calendar.YEAR, 1);
            calendar.add(Calendar.DAY_OF_YEAR, -1);
            endDate = sdf.format(calendar.getTime());
        } else if (currentTimeRange.equals("去年")) {
            calendar.add(Calendar.YEAR, -1);
            calendar.set(Calendar.DAY_OF_YEAR, 1);
            startDate = sdf.format(calendar.getTime());
            
            calendar.add(Calendar.YEAR, 1);
            calendar.add(Calendar.DAY_OF_YEAR, -1);
            endDate = sdf.format(calendar.getTime());
        } else {
            try {
                if (currentTimeType.equals("周")) {
                    String[] parts = currentTimeRange.split("-");
                    int year = Integer.parseInt(parts[0]);
                    String weekPart = parts[1];
                    int week = Integer.parseInt(weekPart.substring(0, weekPart.length() - 1));
                    
                    calendar.set(Calendar.YEAR, year);
                    calendar.set(Calendar.WEEK_OF_YEAR, week);
                    calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
                    startDate = sdf.format(calendar.getTime());
                    
                    calendar.add(Calendar.DAY_OF_WEEK, 6);
                    endDate = sdf.format(calendar.getTime());
                } else if (currentTimeType.equals("月")) {
                    String[] parts = currentTimeRange.split("-");
                    int year = Integer.parseInt(parts[0]);
                    String monthPart = parts[1];
                    int month = Integer.parseInt(monthPart.substring(0, monthPart.length() - 1));
                    
                    calendar.set(Calendar.YEAR, year);
                    calendar.set(Calendar.MONTH, month - 1);
                    calendar.set(Calendar.DAY_OF_MONTH, 1);
                    startDate = sdf.format(calendar.getTime());
                    
                    calendar.add(Calendar.MONTH, 1);
                    calendar.add(Calendar.DAY_OF_MONTH, -1);
                    endDate = sdf.format(calendar.getTime());
                } else if (currentTimeType.equals("年")) {
                    int year = Integer.parseInt(currentTimeRange.substring(0, currentTimeRange.length() - 1));
                    
                    calendar.set(Calendar.YEAR, year);
                    calendar.set(Calendar.DAY_OF_YEAR, 1);
                    startDate = sdf.format(calendar.getTime());
                    
                    calendar.add(Calendar.YEAR, 1);
                    calendar.add(Calendar.DAY_OF_YEAR, -1);
                    endDate = sdf.format(calendar.getTime());
                }
            } catch (Exception e) {
                calendar.set(Calendar.DAY_OF_MONTH, 1);
                startDate = sdf.format(calendar.getTime());
                
                calendar.add(Calendar.MONTH, 1);
                calendar.add(Calendar.DAY_OF_MONTH, -1);
                endDate = sdf.format(calendar.getTime());
            }
        }

        if (startDate.isEmpty()) {
            startDate = sdf.format(new Date());
        }
        if (endDate.isEmpty()) {
            endDate = sdf.format(new Date());
        }

        if (currentChartType.equals("支出")) {
            return dbHelper.getExpenseRecordsByDateRange(startDate, endDate, userId);
        } else {
            return dbHelper.getIncomeRecordsByDateRange(startDate, endDate, userId);
        }
    }

    /**
     * 更新排行榜
     * 按类别分组计算金额和占比，并按金额降序排序
     * @param records 交易记录列表
     */
    private void updateRanking(List<AccountRecord> records) {
        Map<String, Double> categoryAmountMap = new HashMap<>();
        double totalAmount = 0;

        for (AccountRecord record : records) {
            String category = record.getCategory();
            double amount = record.getAmount();
            
            categoryAmountMap.put(category, categoryAmountMap.getOrDefault(category, 0.0) + amount);
            totalAmount += amount;
        }

        rankingList.clear();
        for (Map.Entry<String, Double> entry : categoryAmountMap.entrySet()) {
            String category = entry.getKey();
            double amount = entry.getValue();
            double percentage = totalAmount > 0 ? (amount / totalAmount) * 100 : 0;
            
            rankingList.add(new RankingItem(category, amount, percentage));
        }

        rankingList.sort((a, b) -> Double.compare(b.getAmount(), a.getAmount()));

        rankingAdapter.notifyDataSetChanged();
    }
    
    /**
     * 显示图表类型下拉菜单
     * 允许用户选择查看支出或收入数据
     */
    private void showChartTypeDropdown() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View view = LayoutInflater.from(getContext()).inflate(R.layout.dropdown_chart_type, null);
        
        LinearLayout llExpense = view.findViewById(R.id.ll_expense);
        LinearLayout llIncome = view.findViewById(R.id.ll_income);
        ImageView ivExpenseCheck = view.findViewById(R.id.iv_expense_check);
        ImageView ivIncomeCheck = view.findViewById(R.id.iv_income_check);
        
        if (currentChartType.equals("支出")) {
            ivExpenseCheck.setVisibility(View.VISIBLE);
            ivIncomeCheck.setVisibility(View.INVISIBLE);
        } else {
            ivExpenseCheck.setVisibility(View.INVISIBLE);
            ivIncomeCheck.setVisibility(View.VISIBLE);
        }
        
        AlertDialog dialog = builder.create();
        dialog.setView(view);
        
        llExpense.setOnClickListener(v -> {
            currentChartType = "支出";
            tvChartType.setText("支出");
            tvTotalLabel.setText("总" + currentChartType);
            updateChartData();
            rankingAdapter = new RankingAdapter(rankingList, true);
            rvRanking.setAdapter(rankingAdapter);
            dialog.dismiss();
        });
        
        llIncome.setOnClickListener(v -> {
            currentChartType = "收入";
            tvChartType.setText("收入");
            tvTotalLabel.setText("总" + currentChartType);
            updateChartData();
            rankingAdapter = new RankingAdapter(rankingList, false);
            rvRanking.setAdapter(rankingAdapter);
            dialog.dismiss();
        });
        
        dialog.show();
    }

    /**
     * 排行榜项数据类
     * 用于存储排行榜中每个类别的名称、金额和占比
     */
    public static class RankingItem {
        private String category;
        private double amount;
        private double percentage;

        /**
         * 构造函数
         * @param category 类别名称
         * @param amount 金额
         * @param percentage 占比
         */
        public RankingItem(String category, double amount, double percentage) {
            this.category = category;
            this.amount = amount;
            this.percentage = percentage;
        }

        /**
         * 获取类别名称
         * @return 类别名称
         */
        public String getCategory() {
            return category;
        }

        /**
         * 获取金额
         * @return 金额
         */
        public double getAmount() {
            return amount;
        }

        /**
         * 获取占比
         * @return 占比
         */
        public double getPercentage() {
            return percentage;
        }
    }
}