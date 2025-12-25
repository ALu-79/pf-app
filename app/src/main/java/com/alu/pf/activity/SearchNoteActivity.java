package com.alu.pf.activity;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.alu.pf.R;
import com.alu.pf.adapter.NoteAdapter;
import com.alu.pf.database.DatabaseHelper;
import com.alu.pf.model.Note;
import com.alu.pf.utils.UserManager;

import java.util.ArrayList;
import java.util.List;

/**
 * 搜索笔记界面
 * 用于搜索和查看笔记记录，支持按关键词搜索
 * 实时搜索功能，输入关键词后自动过滤显示匹配的笔记
 * 支持搜索笔记标题
 * 显示搜索结果列表，无结果时显示提示信息
 * @Autor ALu
 */
public class SearchNoteActivity extends AppCompatActivity {

    private EditText etSearch;
    private TextView tvCancel;
    private RecyclerView recyclerSearchResults;
    private LinearLayout layoutNoResult;
    private NoteAdapter searchAdapter;
    private List<Note> allNotes;
    private List<Note> filteredNotes;
    private DatabaseHelper dbHelper;
    private int currentUserId;

    /**
     * Activity创建时的回调方法
     * 初始化界面组件、获取当前用户ID、设置数据和监听器
     * @param savedInstanceState 保存的实例状态
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search_note);

        initViews();
        getCurrentUserId();
        setupData();
        setupListeners();
    }
    
    /**
     * 获取当前登录用户的ID
     * 使用UserManager获取当前用户ID
     */
    private void getCurrentUserId() {
        UserManager userManager = UserManager.getInstance(this);
        currentUserId = userManager.getCurrentUserId();
    }

    /**
     * 初始化界面视图组件
     * 通过findViewById获取所有需要使用的视图引用
     */
    private void initViews() {
        etSearch = findViewById(R.id.et_search);
        tvCancel = findViewById(R.id.tv_cancel);
        recyclerSearchResults = findViewById(R.id.recycler_search_results);
        layoutNoResult = findViewById(R.id.layout_no_result);
    }

    /**
     * 设置界面数据
     * 初始化数据库帮助类，从数据库加载当前用户的所有笔记
     * 初始化RecyclerView和适配器，显示所有笔记
     */
    private void setupData() {
        dbHelper = new DatabaseHelper(this);
        
        allNotes = dbHelper.getAllNotes(currentUserId);
        filteredNotes = new ArrayList<>(allNotes);
        
        searchAdapter = new NoteAdapter(this, filteredNotes);
        recyclerSearchResults.setLayoutManager(new LinearLayoutManager(this));
        recyclerSearchResults.setAdapter(searchAdapter);
        
        updateSearchResults();
    }

    /**
     * 设置界面组件的监听器
     * 为取消按钮设置点击事件，关闭当前界面
     * 为搜索框设置文本变化监听器，实时搜索笔记
     */
    private void setupListeners() {
        tvCancel.setOnClickListener(v -> finish());
        
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                String searchText = s.toString().trim();
                filterNotes(searchText);
            }
        });
    }

    /**
     * 根据搜索关键词过滤笔记
     * 如果搜索关键词为空，显示所有笔记
     * 否则调用数据库搜索功能查找匹配的笔记
     * 更新适配器数据并刷新界面显示
     * @param searchText 搜索关键词
     */
    private void filterNotes(String searchText) {
        filteredNotes.clear();
        
        if (searchText.isEmpty()) {
            filteredNotes.addAll(allNotes);
        } else {
            filteredNotes = dbHelper.searchNotesByTitle(currentUserId, searchText);
        }
        
        searchAdapter.updateNotes(filteredNotes);
        updateSearchResults();
    }

    /**
     * 更新搜索结果显示
     * 刷新适配器数据
     * 根据搜索结果数量控制列表和无结果提示的显示
     * 有结果时显示列表，无结果时显示提示信息
     */
    private void updateSearchResults() {
        searchAdapter.notifyDataSetChanged();
        
        if (filteredNotes.isEmpty()) {
            recyclerSearchResults.setVisibility(View.GONE);
            layoutNoResult.setVisibility(View.VISIBLE);
        } else {
            recyclerSearchResults.setVisibility(View.VISIBLE);
            layoutNoResult.setVisibility(View.GONE);
        }
    }
}