package com.alu.pf.activity;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.alu.pf.R;
import com.alu.pf.database.DatabaseHelper;
import com.alu.pf.model.Note;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * 便签详情界面
 * 用于显示便签的详细信息，包括标题、内容和创建时间
 * 支持编辑和删除便签功能
 * 提供编辑对话框和删除确认对话框
 * @Autor ALu
 */
public class NoteDetailActivity extends AppCompatActivity {

    private static final int REQUEST_CODE_EDIT_NOTE = 1001;

    private ImageView ivBack;
    private ImageView ivEdit;
    private TextView tvNoteTitle;
    private TextView tvNoteDatetime;
    private TextView tvNoteContent;
    private Button btnDelete;

    private DatabaseHelper dbHelper;
    private Note currentNote;
    private long noteId;

    /**
     * Activity创建时的回调方法
     * 获取便签ID，从数据库加载便签数据
     * 初始化界面组件、设置数据、设置监听器
     * 如果便签ID无效或便签不存在，则关闭当前Activity
     * @param savedInstanceState 保存的实例状态
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_note_detail);

        noteId = getIntent().getLongExtra("NOTE_ID", -1);
        if (noteId == -1) {
            Toast.makeText(this, "便签ID无效", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        dbHelper = new DatabaseHelper(this);
        currentNote = dbHelper.getNoteById(noteId);

        if (currentNote == null) {
            Toast.makeText(this, "便签不存在", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        setupData();
        setupListeners();
    }

    /**
     * 初始化界面视图组件
     * 通过findViewById获取所有需要使用的视图引用
     */
    private void initViews() {
        ivBack = findViewById(R.id.iv_back);
        ivEdit = findViewById(R.id.iv_edit);
        tvNoteTitle = findViewById(R.id.tv_note_title);
        tvNoteDatetime = findViewById(R.id.tv_note_datetime);
        tvNoteContent = findViewById(R.id.tv_note_content);
        btnDelete = findViewById(R.id.btn_delete);
    }

    /**
     * 设置界面数据
     * 显示便签的标题、内容和创建时间
     * 将日期时间格式从"yyyy-MM-dd HH:mm:ss"转换为"yyyy/MM/dd HH:mm"
     */
    private void setupData() {
        tvNoteTitle.setText(currentNote.getTitle());
        tvNoteContent.setText(currentNote.getContent());

        String createdTime = currentNote.getCreatedTime();
        if (createdTime != null && !createdTime.isEmpty()) {
            try {
                SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
                SimpleDateFormat outputFormat = new SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.getDefault());
                Date date = inputFormat.parse(createdTime);
                tvNoteDatetime.setText(outputFormat.format(date));
            } catch (Exception e) {
                tvNoteDatetime.setText(createdTime);
            }
        } else {
            tvNoteDatetime.setText("");
        }
    }

    /**
     * 设置界面组件的监听器
     * 为返回按钮设置点击事件，关闭当前Activity
     * 为编辑按钮设置点击事件，显示编辑对话框
     * 为删除按钮设置点击事件，显示删除确认对话框
     */
    private void setupListeners() {
        ivBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        ivEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showEditDialog();
            }
        });

        btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDeleteConfirmDialog();
            }
        });
    }

    /**
     * 显示编辑便签对话框
     * 提供标题和内容的编辑输入框
     * 点击保存按钮时验证输入并更新便签
     */
    private void showEditDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("编辑便签");

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_edit_note, null);
        final EditText etTitle = dialogView.findViewById(R.id.et_note_title);
        final EditText etContent = dialogView.findViewById(R.id.et_note_content);

        etTitle.setText(currentNote.getTitle());
        etContent.setText(currentNote.getContent());

        builder.setView(dialogView);
        builder.setPositiveButton("保存", (dialog, which) -> {
            String newTitle = etTitle.getText().toString().trim();
            String newContent = etContent.getText().toString().trim();

            if (newTitle.isEmpty()) {
                Toast.makeText(NoteDetailActivity.this, "标题不能为空", Toast.LENGTH_SHORT).show();
                return;
            }

            if (newContent.isEmpty()) {
                Toast.makeText(NoteDetailActivity.this, "内容不能为空", Toast.LENGTH_SHORT).show();
                return;
            }

            updateNote(newTitle, newContent);
        });

        builder.setNegativeButton("取消", (dialog, which) -> {
            dialog.dismiss();
        });

        builder.show();
    }

    /**
     * 更新便签信息
     * 调用数据库帮助类更新便签的标题、内容和创建时间
     * 更新成功后刷新界面显示
     * @param newTitle 新的标题
     * @param newContent 新的内容
     */
    private void updateNote(String newTitle, String newContent) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        String currentTime = sdf.format(new Date());

        boolean success = dbHelper.updateNote(noteId, newTitle, newContent, currentTime);

        if (success) {
            currentNote.setTitle(newTitle);
            currentNote.setContent(newContent);
            currentNote.setCreatedTime(currentTime);

            setupData();
            Toast.makeText(this, "便签更新成功", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "便签更新失败", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * 显示删除确认对话框
     * 提示用户确认是否删除当前便签
     * 点击删除按钮时调用deleteNote方法
     */
    private void showDeleteConfirmDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("确认删除");
        builder.setMessage("确定要删除这条便签吗？");

        builder.setPositiveButton("删除", (dialog, which) -> {
            deleteNote();
        });

        builder.setNegativeButton("取消", (dialog, which) -> {
            dialog.dismiss();
        });

        builder.show();
    }

    /**
     * 删除便签
     * 调用数据库帮助类删除当前便签
     * 删除成功后返回RESULT_OK并关闭当前Activity
     */
    private void deleteNote() {
        boolean success = dbHelper.deleteNote(noteId);

        if (success) {
            Toast.makeText(this, "便签删除成功", Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK);
            finish();
        } else {
            Toast.makeText(this, "便签删除失败", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * 处理从其他Activity返回的结果
     * 当编辑便签成功时，重新加载便签数据并刷新界面
     * @param requestCode 请求码
     * @param resultCode 结果码
     * @param data 返回的Intent数据
     */
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_CODE_EDIT_NOTE && resultCode == RESULT_OK) {
            currentNote = dbHelper.getNoteById(noteId);
            if (currentNote != null) {
                setupData();
            }
        }
    }
}
