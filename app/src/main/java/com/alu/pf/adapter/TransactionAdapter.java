package com.alu.pf.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.alu.pf.R;
import com.alu.pf.model.AccountRecord;

import java.text.DecimalFormat;
import java.util.List;

/**
 * 交易适配器
 * 用于在交易列表中显示交易记录
 * 显示交易类别图标、名称和金额信息
 * @Autor ALu
 */
public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.ViewHolder> {
    
    private List<AccountRecord> transactionList;
    private Context context;
    
    /**
     * 构造函数
     * @param context 上下文
     * @param transactionList 交易列表
     */
    public TransactionAdapter(Context context, List<AccountRecord> transactionList) {
        this.context = context;
        this.transactionList = transactionList;
    }
    
    /**
     * 创建ViewHolder
     * @param parent 父视图组
     * @param viewType 视图类型
     * @return ViewHolder实例
     */
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_transaction, parent, false);
        return new ViewHolder(view);
    }
    
    /**
     * 绑定数据到ViewHolder
     * @param holder ViewHolder实例
     * @param position 数据位置
     */
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AccountRecord record = transactionList.get(position);
        
        holder.tvCategoryName.setText(record.getCategory());
        
        DecimalFormat df = new DecimalFormat("0.00");
        if (record.getType() == 1) { // 收入
            holder.tvAmount.setText(df.format(record.getAmount()));
            holder.tvAmount.setTextColor(context.getResources().getColor(android.R.color.holo_green_dark));
        } else { // 支出
            holder.tvAmount.setText("-" + df.format(record.getAmount()));
            holder.tvAmount.setTextColor(context.getResources().getColor(android.R.color.holo_red_dark));
        }
        
        setCategoryIcon(holder.ivCategoryIcon, record.getCategory(), record.getType());
    }
    
    /**
     * 获取数据项总数
     * @return 数据项总数
     */
    @Override
    public int getItemCount() {
        return transactionList.size();
    }
    
    /**
     * 更新交易列表
     * @param newTransactions 新的交易列表
     */
    public void updateTransactions(List<AccountRecord> newTransactions) {
        this.transactionList = newTransactions;
        notifyDataSetChanged();
    }
    
    /**
     * 根据类别设置图标
     * @param iconView 图标视图
     * @param category 类别名称
     * @param type 交易类型（1为收入，其他为支出）
     */
    private void setCategoryIcon(ImageView iconView, String category, int type) {
        if (type == 1) { // 收入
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
     * 交易ViewHolder
     * 用于显示交易类别图标、名称和金额
     */
    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivCategoryIcon;
        TextView tvCategoryName;
        TextView tvAmount;
        
        /**
         * 构造函数
         * @param view 交易项视图
         */
        ViewHolder(View view) {
            super(view);
            ivCategoryIcon = view.findViewById(R.id.iv_category_icon);
            tvCategoryName = view.findViewById(R.id.tv_category_name);
            tvAmount = view.findViewById(R.id.tv_amount);
        }
    }
}