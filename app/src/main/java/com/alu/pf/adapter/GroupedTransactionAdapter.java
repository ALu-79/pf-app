package com.alu.pf.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.alu.pf.R;
import com.alu.pf.activity.TransactionDetailActivity;
import com.alu.pf.model.AccountRecord;
import com.alu.pf.model.TransactionGroup;

import java.text.DecimalFormat;
import java.util.List;

/**
 * 分组交易适配器
 * 用于在明细界面中显示按日期分组的交易记录
 * 支持显示日期头和交易详情两种类型的视图
 * @Autor ALu
 */
public class GroupedTransactionAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    
    private List<TransactionGroup> groupedTransactions;
    private Context context;
    private ActivityResultLauncher<Intent> launcher;
    
    /**
     * 构造函数
     * @param context 上下文
     * @param groupedTransactions 分组交易列表
     * @param launcher Activity结果启动器，用于处理交易详情页面的返回结果
     */
    public GroupedTransactionAdapter(Context context, List<TransactionGroup> groupedTransactions, ActivityResultLauncher<Intent> launcher) {
        this.context = context;
        this.groupedTransactions = groupedTransactions;
        this.launcher = launcher;
    }
    
    /**
     * 创建ViewHolder
     * @param parent 父视图组
     * @param viewType 视图类型（日期头或交易项）
     * @return 对应类型的ViewHolder
     */
    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == TransactionGroup.TYPE_DATE_HEADER) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_date_header, parent, false);
            return new DateHeaderViewHolder(view);
        } else {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_transaction, parent, false);
            return new TransactionViewHolder(view);
        }
    }
    
    /**
     * 绑定数据到ViewHolder
     * @param holder ViewHolder实例
     * @param position 数据位置
     */
    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        TransactionGroup item = groupedTransactions.get(position);
        
        if (holder instanceof DateHeaderViewHolder) {
            DateHeaderViewHolder dateHolder = (DateHeaderViewHolder) holder;
            dateHolder.tvDate.setText(item.getDate() + " " + item.getWeekDay());
            
            DecimalFormat df = new DecimalFormat("0.00");
            dateHolder.tvIncomeSummary.setText("收入：" + df.format(item.getDailyIncome()));
            dateHolder.tvExpenseSummary.setText("支出：" + df.format(item.getDailyExpense()));
        } else if (holder instanceof TransactionViewHolder) {
            TransactionViewHolder transHolder = (TransactionViewHolder) holder;
            AccountRecord record = item.getTransaction();
            
            transHolder.tvCategoryName.setText(record.getCategory());
            
            DecimalFormat df = new DecimalFormat("0.00");
            if (record.getType() == 0) { // 收入
                transHolder.tvAmount.setText(df.format(record.getAmount()));
                transHolder.tvAmount.setTextColor(context.getResources().getColor(R.color.dark_gray));
            } else { // 支出
                transHolder.tvAmount.setText("-" + df.format(record.getAmount()));
                transHolder.tvAmount.setTextColor(context.getResources().getColor(R.color.dark_gray));
            }
            
            setCategoryIcon(transHolder.ivCategoryIcon, record.getCategory(), record.getType());
            
            transHolder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(context, TransactionDetailActivity.class);
                    intent.putExtra("transaction_id", record.getId());
                    intent.putExtra("is_expense", record.isExpense());
                    intent.putExtra("category", record.getCategory());
                    intent.putExtra("amount", record.getAmount());
                    intent.putExtra("date", record.getDate());
                    intent.putExtra("remark", record.getRemark());
                    if (launcher != null) {
                        launcher.launch(intent);
                    } else {
                        context.startActivity(intent);
                    }
                }
            });
        }
    }
    
    /**
     * 获取指定位置的视图类型
     * @param position 数据位置
     * @return 视图类型
     */
    @Override
    public int getItemViewType(int position) {
        return groupedTransactions.get(position).getItemType();
    }
    
    /**
     * 获取数据项总数
     * @return 数据项总数
     */
    @Override
    public int getItemCount() {
        return groupedTransactions.size();
    }
    
    /**
     * 更新交易数据
     * @param newGroupedTransactions 新的分组交易列表
     */
    public void updateTransactions(List<TransactionGroup> newGroupedTransactions) {
        this.groupedTransactions = newGroupedTransactions;
        notifyDataSetChanged();
    }
    
    /**
     * 根据类别设置图标
     * @param iconView 图标视图
     * @param category 类别名称
     * @param type 交易类型（0为收入，1为支出）
     */
    private void setCategoryIcon(ImageView iconView, String category, int type) {
        if (type == 0) { // 收入
            iconView.setImageResource(R.drawable.ic_add_circle);
            switch (category) {
                case "工资":
                    iconView.setImageResource(R.drawable.sr_1gz);
                    break;
                case "兼职":
                    iconView.setImageResource(R.drawable.sr_2jz);
                    break;
                case "理财":
                    iconView.setImageResource(R.drawable.sr_3lc);
                    break;
                case "礼金":
                    iconView.setImageResource(R.drawable.sr_4lj);
                    break;
                case "其它":
                    iconView.setImageResource(R.drawable.sr_5qt);
                    break;
                default:
                    iconView.setImageResource(R.drawable.sr_5qt);
                    break;
            }
        } else { // 支出
            switch (category) {
                case "餐饮":
                    iconView.setImageResource(R.drawable.zc_1cy);
                    break;
                case "购物":
                    iconView.setImageResource(R.drawable.zc_2gw);
                    break;
                case "日用":
                    iconView.setImageResource(R.drawable.zc_3ry);
                    break;
                case "交通":
                    iconView.setImageResource(R.drawable.zc_4jt);
                    break;
                case "蔬菜":
                    iconView.setImageResource(R.drawable.zc_5sc);
                    break;
                case "水果":
                    iconView.setImageResource(R.drawable.zc_6sg);
                    break;
                case "零食":
                    iconView.setImageResource(R.drawable.zc_7ls);
                    break;
                case "运动":
                    iconView.setImageResource(R.drawable.zc_8yd);
                    break;
                case "娱乐":
                    iconView.setImageResource(R.drawable.zc_9yl);
                    break;
                case "通讯":
                    iconView.setImageResource(R.drawable.zc_10tx);
                    break;
                case "服饰":
                    iconView.setImageResource(R.drawable.zc_11fs);
                    break;
                case "美容":
                    iconView.setImageResource(R.drawable.zc_12mr);
                    break;
                case "住房":
                    iconView.setImageResource(R.drawable.zc_13zf);
                    break;
                case "居家":
                    iconView.setImageResource(R.drawable.zc_14jj);
                    break;
                case "社交":
                    iconView.setImageResource(R.drawable.zc_15sj);
                    break;
                case "旅行":
                    iconView.setImageResource(R.drawable.zc_16lx);
                    break;
                case "烟酒":
                    iconView.setImageResource(R.drawable.zc_17yj);
                    break;
                case "数码":
                    iconView.setImageResource(R.drawable.zc_18sm);
                    break;
                case "汽车":
                    iconView.setImageResource(R.drawable.zc_19qc);
                    break;
                case "医疗":
                    iconView.setImageResource(R.drawable.zc_20yl);
                    break;
                case "书籍":
                    iconView.setImageResource(R.drawable.zc_21sj);
                    break;
                case "学习":
                    iconView.setImageResource(R.drawable.zc_22xx);
                    break;
                case "宠物":
                    iconView.setImageResource(R.drawable.zc_23cw);
                    break;
                case "礼金":
                    iconView.setImageResource(R.drawable.zc_24lj);
                    break;
                case "礼物":
                    iconView.setImageResource(R.drawable.zc_25lw);
                    break;
                case "办公":
                    iconView.setImageResource(R.drawable.zc_26bg);
                    break;
                case "维修":
                    iconView.setImageResource(R.drawable.zc_27wx);
                    break;
                case "捐赠":
                    iconView.setImageResource(R.drawable.zc_28jz);
                    break;
                case "彩票":
                    iconView.setImageResource(R.drawable.zc_29cp);
                    break;
                case "亲友":
                    iconView.setImageResource(R.drawable.zc_30qy);
                    break;
                case "快递":
                    iconView.setImageResource(R.drawable.zc_31kd);
                    break;
                case "其它":
                    iconView.setImageResource(R.drawable.zc_32qt);
                    break;
                default:
                    iconView.setImageResource(R.drawable.zc_32qt);
                    break;
            }
        }
    }
    
    /**
     * 日期头ViewHolder
     * 用于显示日期、收入和支出汇总信息
     */
    static class DateHeaderViewHolder extends RecyclerView.ViewHolder {
        TextView tvDate;
        TextView tvIncomeSummary;
        TextView tvExpenseSummary;
        
        /**
         * 构造函数
         * @param view 日期头视图
         */
        DateHeaderViewHolder(View view) {
            super(view);
            tvDate = view.findViewById(R.id.tv_date);
            tvIncomeSummary = view.findViewById(R.id.tv_income_summary);
            tvExpenseSummary = view.findViewById(R.id.tv_expense_summary);
        }
    }
    
    /**
     * 交易项ViewHolder
     * 用于显示单个交易的类别图标、名称和金额
     */
    static class TransactionViewHolder extends RecyclerView.ViewHolder {
        ImageView ivCategoryIcon;
        TextView tvCategoryName;
        TextView tvAmount;
        
        /**
         * 构造函数
         * @param view 交易项视图
         */
        TransactionViewHolder(View view) {
            super(view);
            ivCategoryIcon = view.findViewById(R.id.iv_category_icon);
            tvCategoryName = view.findViewById(R.id.tv_category_name);
            tvAmount = view.findViewById(R.id.tv_amount);
        }
    }
}