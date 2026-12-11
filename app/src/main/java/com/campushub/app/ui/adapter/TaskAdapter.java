package com.campushub.app.ui.adapter;

import android.content.Context;
import android.graphics.Paint;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.MenuInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.campushub.app.R;
import com.campushub.app.model.TaskItem;

import java.util.ArrayList;
import java.util.List;

/**
 * Custom RecyclerView Adapter for displaying SQLite TaskItems with PopupMenu and ContextMenu support.
 */
public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    public interface TaskActionListener {
        void onToggleComplete(TaskItem task, boolean isCompleted);
        void onEditTask(TaskItem task);
        void onDeleteTask(TaskItem task);
        void onViewDetails(TaskItem task);
        void onShareTask(TaskItem task);
    }

    private final List<TaskItem> items = new ArrayList<>();
    private final TaskActionListener listener;
    private int contextMenuPosition = -1;

    public TaskAdapter(TaskActionListener listener) {
        this.listener = listener;
    }

    public void setTasks(List<TaskItem> tasks) {
        items.clear();
        items.addAll(tasks);
        notifyDataSetChanged();
    }

    public TaskItem getContextTask() {
        if (contextMenuPosition >= 0 && contextMenuPosition < items.size()) {
            return items.get(contextMenuPosition);
        }
        return null;
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        TaskItem task = items.get(position);
        Context context = holder.itemView.getContext();

        holder.tvTitle.setText(task.getTitle());
        holder.tvMeta.setText(task.getCourseCode() + " • Due " + task.getDueDate());
        holder.tvPriority.setText(task.getPriority());

        // Strike-through completed tasks
        if (task.isCompleted()) {
            holder.tvTitle.setPaintFlags(holder.tvTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            holder.tvTitle.setAlpha(0.6f);
        } else {
            holder.tvTitle.setPaintFlags(holder.tvTitle.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
            holder.tvTitle.setAlpha(1.0f);
        }

        // Priority badge colors
        switch (task.getPriority()) {
            case "High":
                holder.tvPriority.setTextColor(ContextCompat.getColor(context, R.color.statusError));
                holder.tvPriority.setBackgroundColor(ContextCompat.getColor(context, R.color.statusErrorBg));
                break;
            case "Medium":
                holder.tvPriority.setTextColor(ContextCompat.getColor(context, R.color.statusWarning));
                holder.tvPriority.setBackgroundColor(ContextCompat.getColor(context, R.color.statusWarningBg));
                break;
            default:
                holder.tvPriority.setTextColor(ContextCompat.getColor(context, R.color.statusSuccess));
                holder.tvPriority.setBackgroundColor(ContextCompat.getColor(context, R.color.statusSuccessBg));
                break;
        }

        holder.cbComplete.setOnCheckedChangeListener(null);
        holder.cbComplete.setChecked(task.isCompleted());
        holder.cbComplete.setOnCheckedChangeListener((buttonView, isChecked) ->
                listener.onToggleComplete(task, isChecked));

        // Popup Menu on 3-dot button
        holder.btnMore.setOnClickListener(v -> showPopupMenu(v, task));

        // Track position for Context Menu on long press
        holder.itemView.setOnLongClickListener(v -> {
            contextMenuPosition = holder.getBindingAdapterPosition();
            return false;
        });
    }

    private void showPopupMenu(View anchor, TaskItem task) {
        PopupMenu popup = new PopupMenu(anchor.getContext(), anchor);
        popup.getMenuInflater().inflate(R.menu.task_popup_menu, popup.getMenu());
        popup.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.popup_view_details) {
                listener.onViewDetails(task);
                return true;
            } else if (id == R.id.popup_edit_task) {
                listener.onEditTask(task);
                return true;
            } else if (id == R.id.popup_share_task) {
                listener.onShareTask(task);
                return true;
            } else if (id == R.id.popup_delete_task) {
                listener.onDeleteTask(task);
                return true;
            }
            return false;
        });
        popup.show();
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class TaskViewHolder extends RecyclerView.ViewHolder implements View.OnCreateContextMenuListener {
        final CheckBox cbComplete;
        final TextView tvTitle;
        final TextView tvMeta;
        final TextView tvPriority;
        final ImageButton btnMore;

        TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            cbComplete = itemView.findViewById(R.id.cbTaskComplete);
            tvTitle = itemView.findViewById(R.id.tvTaskTitle);
            tvMeta = itemView.findViewById(R.id.tvTaskMeta);
            tvPriority = itemView.findViewById(R.id.tvTaskPriority);
            btnMore = itemView.findViewById(R.id.btnTaskMore);
            itemView.setOnCreateContextMenuListener(this);
        }

        @Override
        public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
            MenuInflater inflater = new MenuInflater(v.getContext());
            inflater.inflate(R.menu.task_context_menu, menu);
        }
    }
}
