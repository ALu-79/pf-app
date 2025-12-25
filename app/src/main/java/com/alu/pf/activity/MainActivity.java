package com.alu.pf.activity;

import android.app.Activity;
import android.content.Intent;
import android.graphics.LinearGradient;
import android.graphics.Shader;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.alu.pf.R;
import com.alu.pf.fragment.DetailFragment;
import com.alu.pf.fragment.ChartFragment;
import com.alu.pf.fragment.MineFragment;
import com.alu.pf.fragment.NoteFragment;

/**
 * 主界面
 * 应用程序的主界面，包含底部导航栏，可以切换到明细、图表、记账、笔记、我的等不同功能页面
 * 使用Fragment管理不同功能模块，实现标签页切换
 * 支持Fragment的显示和隐藏，避免重复创建
 * @Autor ALu
 */
public class MainActivity extends AppCompatActivity {

    private LinearLayout tabDetail;
    private LinearLayout tabChart;
    private LinearLayout tabAccount;
    private LinearLayout tabNote;
    private LinearLayout tabMine;
    private Fragment currentFragment;
    private int currentTab = 0;

    /**
     * Activity创建时的回调方法
     * 初始化界面组件、设置底部导航监听器、默认显示明细页面
     * @param savedInstanceState 保存的实例状态
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        initViews();
        setupTabListeners();
        switchToTab(0);
    }

    /**
     * 初始化界面视图组件
     * 通过findViewById获取底部导航栏的所有标签引用
     */
    private void initViews() {
        tabDetail = findViewById(R.id.tab_detail);
        tabChart = findViewById(R.id.tab_chart);
        tabAccount = findViewById(R.id.tab_account);
        tabNote = findViewById(R.id.tab_discover);
        tabMine = findViewById(R.id.tab_mine);
    }

    /**
     * 设置底部导航栏监听器
     * 为每个标签设置点击事件，点击时切换到对应的Fragment或Activity
     * 记账标签会打开AccountActivity，其他标签会切换Fragment
     */
    private void setupTabListeners() {
        tabDetail.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                switchToTab(0);
            }
        });

        tabChart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                switchToTab(1);
            }
        });

        tabAccount.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 打开记账界面
                Intent intent = new Intent(MainActivity.this, AccountActivity.class);
                startActivityForResult(intent, 2);
            }
        });

        tabNote.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                switchToTab(3);
            }
        });

        tabMine.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                switchToTab(4);
            }
        });
    }

    /**
     * 切换到指定的标签页
     * 更新当前标签索引、更新标签样式、切换对应的Fragment
     * 如果已经是当前标签且Fragment已存在，则不执行任何操作
     * @param tabIndex 要切换到的标签索引（0:明细, 1:图表, 2:记账, 3:笔记, 4:我的）
     */
    private void switchToTab(int tabIndex) {
        if (currentTab == tabIndex && currentFragment != null) {
            return;
        }
        currentTab = tabIndex;
        updateTabSelection();
        Fragment fragment = getFragmentForTab(tabIndex);
        if (fragment != null) {
            switchFragment(fragment);
        }
    }

    /**
     * 根据标签索引获取对应的Fragment实例
     * @param tabIndex 标签索引
     * @return 对应的Fragment实例，如果索引无效则返回DetailFragment
     */
    private Fragment getFragmentForTab(int tabIndex) {
        switch (tabIndex) {
            case 0:
                return new DetailFragment();//明细页面
            case 1:
                return new ChartFragment();//图表页面
            case 3:
                return new NoteFragment();//便签页面
            case 4:
                return new MineFragment();//我的页面
            default:
                return new DetailFragment();
        }
    }

    /**
     * 切换Fragment显示
     * 隐藏当前Fragment，显示或添加新的Fragment
     * 如果目标Fragment已存在则直接显示，否则创建并添加
     * 使用Fragment的类名作为tag，便于查找和复用
     * @param fragment 要显示的Fragment
     */
    private void switchFragment(Fragment fragment) {
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        
        if (currentFragment != null) {
            transaction.hide(currentFragment);
        }
        
        String tag = fragment.getClass().getSimpleName();
        Fragment existingFragment = getSupportFragmentManager().findFragmentByTag(tag);
        
        if (existingFragment != null) {
            transaction.show(existingFragment);
            currentFragment = existingFragment;
        } else {
            transaction.add(R.id.fragment_container, fragment, tag);
            currentFragment = fragment;
        }
        
        transaction.commit();
    }

    /**
     * 更新标签选中状态
     * 重置所有标签的样式，然后设置当前选中标签的样式
     */
    private void updateTabSelection() {
        resetTabStyles();
        
        switch (currentTab) {
            case 0:
                setTabSelectedStyle(0);
                break;
            case 1:
                setTabSelectedStyle(1);
                break;
            case 2:
                setTabSelectedStyle(2);
                break;
            case 3:
                setTabSelectedStyle(3);
                break;
            case 4:
                setTabSelectedStyle(4);
                break;
        }
    }

    /**
     * 重置所有标签的样式为未选中状态
     */
    private void resetTabStyles() {
        setTabUnselectedStyle(0);
        setTabUnselectedStyle(1);
        setTabUnselectedStyle(2);
        setTabUnselectedStyle(3);
        setTabUnselectedStyle(4);
    }

    /**
     * 设置指定标签为选中样式
     * 为图标应用渐变效果，设置文字颜色为选中颜色
     * @param tabIndex 标签索引
     */
    private void setTabSelectedStyle(int tabIndex) {
        switch (tabIndex) {
            case 0:
                applyGradientToIcon(tabDetail.findViewById(R.id.tab_detail_icon));
                ((TextView) tabDetail.findViewById(R.id.tab_detail_text)).setTextColor(getColor(R.color.tab_selected));
                break;
            case 1:
                applyGradientToIcon(tabChart.findViewById(R.id.tab_chart_icon));
                ((TextView) tabChart.findViewById(R.id.tab_chart_text)).setTextColor(getColor(R.color.tab_selected));
                break;
            case 2:
                applyGradientToIcon(tabAccount.findViewById(R.id.tab_account_icon));
                ((TextView) tabAccount.findViewById(R.id.tab_account_text)).setTextColor(getColor(R.color.tab_selected));
                break;
            case 3:
                applyGradientToIcon(tabNote.findViewById(R.id.tab_discover_icon));
                ((TextView) tabNote.findViewById(R.id.tab_discover_text)).setTextColor(getColor(R.color.tab_selected));
                break;
            case 4:
                applyGradientToIcon(tabMine.findViewById(R.id.tab_mine_icon));
                ((TextView) tabMine.findViewById(R.id.tab_mine_text)).setTextColor(getColor(R.color.tab_selected));
                break;
        }
    }

    /**
     * 设置指定标签为未选中样式
     * 为图标和文字设置未选中颜色
     * @param tabIndex 标签索引
     */
    private void setTabUnselectedStyle(int tabIndex) {
        switch (tabIndex) {
            case 0:
                ((ImageView) tabDetail.findViewById(R.id.tab_detail_icon)).setColorFilter(getColor(R.color.tab_unselected));
                ((TextView) tabDetail.findViewById(R.id.tab_detail_text)).setTextColor(getColor(R.color.tab_unselected));
                break;
            case 1:
                ((ImageView) tabChart.findViewById(R.id.tab_chart_icon)).setColorFilter(getColor(R.color.tab_unselected));
                ((TextView) tabChart.findViewById(R.id.tab_chart_text)).setTextColor(getColor(R.color.tab_unselected));
                break;
            case 2:
                ((ImageView) tabAccount.findViewById(R.id.tab_account_icon)).setColorFilter(getColor(R.color.tab_unselected));
                ((TextView) tabAccount.findViewById(R.id.tab_account_text)).setTextColor(getColor(R.color.tab_unselected));
                break;
            case 3:
                ((ImageView) tabNote.findViewById(R.id.tab_discover_icon)).setColorFilter(getColor(R.color.tab_unselected));
                ((TextView) tabNote.findViewById(R.id.tab_discover_text)).setTextColor(getColor(R.color.tab_unselected));
                break;
            case 4:
                ((ImageView) tabMine.findViewById(R.id.tab_mine_icon)).setColorFilter(getColor(R.color.tab_unselected));
                ((TextView) tabMine.findViewById(R.id.tab_mine_text)).setTextColor(getColor(R.color.tab_unselected));
                break;
        }
    }

    /**
     * 为图标应用渐变效果
     * @param iconView 要应用渐变的ImageView
     */
    private void applyGradientToIcon(ImageView iconView) {
        int iconSize = 24;
        
        double angleRad = Math.toRadians(135);
        float x1 = (float) (0 - iconSize * Math.cos(angleRad));
        float y1 = (float) (0 - iconSize * Math.sin(angleRad));
        float x2 = (float) (iconSize * Math.cos(angleRad));
        float y2 = (float) (iconSize * Math.sin(angleRad));
        
        LinearGradient gradient = new LinearGradient(x1, y1, x2, y2,
            getColor(R.color.gradient_start), getColor(R.color.gradient_end),
            Shader.TileMode.CLAMP);
        
        iconView.setColorFilter(getColor(R.color.tab_selected));
    }

    /**
     * 为文字应用渐变效果
     * 使用135度角度的线性渐变，从gradient_start到gradient_end
     * 通过设置TextView的Paint的Shader来实现渐变效果
     * @param textView 要应用渐变的TextView
     */
//    private void applyGradientToText(TextView textView) {
//        // 为文字应用渐变效果，使用135度角度
//        // 由于文字较小，我们使用固定的渐变范围来确保效果明显
//        int gradientSize = 50; // 使用固定的渐变范围
//
//        // 计算135度方向的渐变坐标
//        double angleRad = Math.toRadians(135);
//        float x1 = (float) (0 - gradientSize * Math.cos(angleRad));
//        float y1 = (float) (0 - gradientSize * Math.sin(angleRad));
//        float x2 = (float) (gradientSize * Math.cos(angleRad));
//        float y2 = (float) (gradientSize * Math.sin(angleRad));
//
//        LinearGradient gradient = new LinearGradient(
//            x1, y1, x2, y2,
//            getColor(R.color.gradient_start), getColor(R.color.gradient_end),
//            Shader.TileMode.CLAMP
//        );
//        textView.getPaint().setShader(gradient);
//        textView.invalidate();
//    }
    
    /**
     * 处理从其他Activity返回的结果
     * 当记账成功或添加笔记成功时，刷新对应的Fragment数据
     * requestCode=2表示记账成功，requestCode=1表示添加笔记成功
     * @param requestCode 请求码
     * @param resultCode 结果码
     * @param data 返回的Intent数据
     */
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == Activity.RESULT_OK) {
            if (requestCode == 2) {
                if (currentFragment instanceof DetailFragment) {
                    ((DetailFragment) currentFragment).loadTransactions();
                }
                Fragment chartFragment = getSupportFragmentManager().findFragmentByTag("ChartFragment");
                if (chartFragment instanceof ChartFragment) {
                    ((ChartFragment) chartFragment).updateChartData();
                }
            } else if (requestCode == 1 && currentFragment instanceof NoteFragment) {
                ((NoteFragment) currentFragment).loadNotes();
            }
        }
    }
}