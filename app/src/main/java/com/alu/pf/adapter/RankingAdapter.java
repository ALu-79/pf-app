package com.alu.pf.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.alu.pf.R;
import com.alu.pf.fragment.ChartFragment;

import java.util.List;
import java.util.Locale;

/**
 * 排行榜适配器
 * 用于在图表界面中展示各类别的支出/收入排行榜
 * 显示类别图标、名称、占比和金额信息
 * @Autor ALu
 */
public class RankingAdapter extends RecyclerView.Adapter<RankingAdapter.ViewHolder> {

    private List<ChartFragment.RankingItem> rankingItems;
    private boolean isExpense;

    /**
     * 构造函数
     * @param rankingItems 排行榜数据列表
     * @param isExpense 是否为支出模式
     */
    public RankingAdapter(List<ChartFragment.RankingItem> rankingItems, boolean isExpense) {
        this.rankingItems = rankingItems;
        this.isExpense = isExpense;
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
                .inflate(R.layout.item_ranking, parent, false);
        return new ViewHolder(view);
    }

    /**
     * 绑定数据到ViewHolder
     * @param holder ViewHolder实例
     * @param position 数据位置
     */
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ChartFragment.RankingItem item = rankingItems.get(position);

        holder.tvCategoryName.setText(item.getCategory());

        holder.tvAmount.setText(String.format(Locale.getDefault(), "%.2f", item.getAmount()));

        holder.tvPercentage.setText(String.format(Locale.getDefault(), "占比%.1f%%", item.getPercentage()));

        holder.progressBar.setProgress((int) item.getPercentage());

        setCategoryIcon(holder.ivCategoryIcon, item.getCategory());
    }

    /**
     * 获取数据项总数
     * @return 数据项总数
     */
    @Override
    public int getItemCount() {
        return rankingItems.size();
    }

    /**
     * 设置类别图标
     * @param imageView 图标视图
     * @param category 类别名称
     */
    private void setCategoryIcon(ImageView imageView, String category) {
        int iconResId = getCategoryIconResource(category, isExpense);
        if (iconResId != 0) {
            imageView.setImageResource(iconResId);
        } else {
            imageView.setImageResource(R.drawable.ic_category_default);
        }
    }
    
    /**
     * 获取类别图标资源ID
     * @param categoryName 类别名称
     * @param isExpenseMode 是否为支出模式
     * @return 图标资源ID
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
     * 排行榜ViewHolder
     * 用于显示类别图标、名称、占比、金额和进度条
     */
    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivCategoryIcon;
        TextView tvCategoryName;
        TextView tvPercentage;
        TextView tvAmount;
        ProgressBar progressBar;

        /**
         * 构造函数
         * @param itemView 排行榜项视图
         */
        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivCategoryIcon = itemView.findViewById(R.id.iv_category_icon);
            tvCategoryName = itemView.findViewById(R.id.tv_category_name);
            tvPercentage = itemView.findViewById(R.id.tv_percentage);
            tvAmount = itemView.findViewById(R.id.tv_amount);
            progressBar = itemView.findViewById(R.id.progress_bar);
        }
    }
}