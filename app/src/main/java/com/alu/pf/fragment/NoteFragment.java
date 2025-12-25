package com.alu.pf.fragment;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.alu.pf.R;
import com.alu.pf.activity.AddNoteActivity;
import com.alu.pf.activity.SearchNoteActivity;
import com.alu.pf.adapter.NoteAdapter;
import com.alu.pf.database.DatabaseHelper;
import com.alu.pf.model.Note;
import com.alu.pf.utils.UserManager;

import java.util.ArrayList;
import java.util.List;

/**
 * 便签界面
 * 支持添加便签和搜索便签功能
 * @Autor ALu
 */
public class NoteFragment extends Fragment {

    private RecyclerView recyclerNotes;
    private NoteAdapter noteAdapter;
    private TextView tvNoteCount;
    private ImageView ivSearch;
    private List<Note> noteList;
    private DatabaseHelper dbHelper;
    private int currentUserId;
    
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
        View view = inflater.inflate(R.layout.fragment_note, container, false);
        
        initViews(view);
        getCurrentUserId();
        setupRecyclerView();
        loadNotes();
        
        return view;
    }
    
    /**
     * 获取当前登录用户ID
     */
    private void getCurrentUserId() {
        UserManager userManager = UserManager.getInstance(getActivity());
        currentUserId = userManager.getCurrentUserId();
    }
    
    /**
     * 初始化视图组件
     * @param view 根视图
     */
    private void initViews(View view) {
        recyclerNotes = view.findViewById(R.id.recycler_notes);
        tvNoteCount = view.findViewById(R.id.tv_note_count);
        ivSearch = view.findViewById(R.id.iv_search);
        
        ivSearch.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), SearchNoteActivity.class);
            startActivity(intent);
        });
        
        view.findViewById(R.id.fab_add_note).setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), AddNoteActivity.class);
            startActivityForResult(intent, 1);
        });
    }
    
    /**
     * 设置RecyclerView
     */
    private void setupRecyclerView() {
        dbHelper = new DatabaseHelper(getContext());
        noteAdapter = new NoteAdapter(getContext(), noteList);
        recyclerNotes.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerNotes.setAdapter(noteAdapter);
    }
    
    /**
     * 加载便签数据
     */
    public void loadNotes() {
        noteList = dbHelper.getAllNotes(currentUserId);
        noteAdapter.updateNotes(noteList);
        updateNoteCount(noteList.size());
    }
    
    /**
     * Fragment恢复时刷新数据
     */
    @Override
    public void onResume() {
        super.onResume();
        if (dbHelper != null) {
            loadNotes();
        }
    }
    
    /**
     * 更新便签数量显示
     * @param count 便签数量
     */
    private void updateNoteCount(int count) {
        tvNoteCount.setText(count + "篇便签");
    }
    
    /**
     * 处理Activity返回结果
     * @param requestCode 请求码
     * @param resultCode 结果码
     * @param data 返回数据
     */
    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1 && resultCode == Activity.RESULT_OK) {
            loadNotes();
        }
    }
}
