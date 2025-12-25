package com.alu.pf.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.alu.pf.R;
import com.alu.pf.activity.NoteDetailActivity;
import com.alu.pf.model.Note;

import java.util.List;

/**
 * 便签适配器
 * 用于在便签列表中显示便签记录
 * 显示便签标题和日期信息
 * @Autor ALu
 */
public class NoteAdapter extends RecyclerView.Adapter<NoteAdapter.NoteViewHolder> {

    private Context context;
    private List<Note> noteList;
    private LayoutInflater inflater;

    /**
     * 构造函数
     * @param context 上下文
     * @param noteList 便签列表
     */
    public NoteAdapter(Context context, List<Note> noteList) {
        this.context = context;
        this.noteList = noteList;
        this.inflater = LayoutInflater.from(context);
    }

    /**
     * 创建ViewHolder
     * @param parent 父视图组
     * @param viewType 视图类型
     * @return NoteViewHolder实例
     */
    @NonNull
    @Override
    public NoteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = inflater.inflate(R.layout.item_note, parent, false);
        return new NoteViewHolder(view);
    }

    /**
     * 绑定数据到ViewHolder
     * @param holder ViewHolder实例
     * @param position 数据位置
     */
    @Override
    public void onBindViewHolder(@NonNull NoteViewHolder holder, int position) {
        Note note = noteList.get(position);
        holder.tvNoteTitle.setText(note.getTitle());
        holder.tvNoteDate.setText(note.getFormattedDate());

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(context, NoteDetailActivity.class);
                intent.putExtra("NOTE_ID", note.getId());
                context.startActivity(intent);
            }
        });
    }

    /**
     * 获取数据项总数
     * @return 数据项总数
     */
    @Override
    public int getItemCount() {
        return noteList.size();
    }
    
    /**
     * 更新便签列表
     * @param newNoteList 新的便签列表
     */
    public void updateNotes(List<Note> newNoteList) {
        this.noteList = newNoteList;
        notifyDataSetChanged();
    }

    /**
     * 便签ViewHolder
     * 用于显示便签标题和日期
     */
    public static class NoteViewHolder extends RecyclerView.ViewHolder {
        TextView tvNoteTitle;
        TextView tvNoteDate;

        /**
         * 构造函数
         * @param itemView 便签项视图
         */
        public NoteViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNoteTitle = itemView.findViewById(R.id.tv_note_title);
            tvNoteDate = itemView.findViewById(R.id.tv_note_date);
        }
    }
}