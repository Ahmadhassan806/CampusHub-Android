package com.campushub.app.ui.main;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.campushub.app.R;
import com.campushub.app.data.DatabaseHelper;
import com.campushub.app.model.TaskItem;
import com.campushub.app.ui.adapter.TaskAdapter;
import com.google.android.material.chip.ChipGroup;

import java.util.List;

/**
 * Tasks tab displaying SQLite tasks in a RecyclerView with custom TaskAdapter,
 * filter chips, Context Menu (long-press), and Popup Menu (3-dot button).
 */
public class TasksFragment extends Fragment implements TaskAdapter.TaskActionListener {

    private DatabaseHelper dbHelper;
    private TaskAdapter adapter;
    private TextView tvEmpty;
    private String currentFilter = "all";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_tasks, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dbHelper = new DatabaseHelper(requireContext());
        tvEmpty = view.findViewById(R.id.tvEmptyTasks);

        RecyclerView recyclerView = view.findViewById(R.id.recyclerViewTasks);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new TaskAdapter(this);
        recyclerView.setAdapter(adapter);
        registerForContextMenu(recyclerView);

        ChipGroup chipGroup = view.findViewById(R.id.chipGroupFilter);
        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                return;
            }
            int id = checkedIds.get(0);
            if (id == R.id.chipPending) {
                currentFilter = "pending";
            } else if (id == R.id.chipCompleted) {
                currentFilter = "completed";
            } else {
                currentFilter = "all";
            }
            loadTasks();
        });

        loadTasks();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadTasks();
    }

    private void loadTasks() {
        if (dbHelper == null || adapter == null) {
            return;
        }
        List<TaskItem> tasks = dbHelper.getTasks(currentFilter);
        adapter.setTasks(tasks);
        tvEmpty.setVisibility(tasks.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        TaskItem selected = adapter != null ? adapter.getContextTask() : null;
        if (selected == null) {
            return super.onContextItemSelected(item);
        }

        int id = item.getItemId();
        if (id == R.id.ctx_toggle_complete) {
            onToggleComplete(selected, !selected.isCompleted());
            return true;
        } else if (id == R.id.ctx_edit_task) {
            onEditTask(selected);
            return true;
        } else if (id == R.id.ctx_delete_task) {
            onDeleteTask(selected);
            return true;
        }
        return super.onContextItemSelected(item);
    }

    @Override
    public void onToggleComplete(TaskItem task, boolean isCompleted) {
        dbHelper.toggleTaskComplete(task.getId(), isCompleted);
        loadTasks();
    }

    @Override
    public void onEditTask(TaskItem task) {
        Intent intent = new Intent(requireContext(), AddEditTaskActivity.class);
        intent.putExtra(AddEditTaskActivity.EXTRA_TASK_ID, task.getId());
        intent.putExtra(AddEditTaskActivity.EXTRA_TASK_TITLE, task.getTitle());
        intent.putExtra(AddEditTaskActivity.EXTRA_TASK_COURSE, task.getCourseCode());
        intent.putExtra(AddEditTaskActivity.EXTRA_TASK_DUE, task.getDueDate());
        intent.putExtra(AddEditTaskActivity.EXTRA_TASK_PRIORITY, task.getPriority());
        intent.putExtra(AddEditTaskActivity.EXTRA_TASK_COMPLETED, task.isCompleted());
        startActivity(intent);
    }

    @Override
    public void onDeleteTask(TaskItem task) {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.delete_confirm_title)
                .setMessage(getString(R.string.delete_confirm_message, task.getTitle()))
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    dbHelper.deleteTask(task.getId());
                    loadTasks();
                    Toast.makeText(requireContext(), "Task deleted", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    @Override
    public void onViewDetails(TaskItem task) {
        String status = task.isCompleted() ? "Completed" : "Pending";
        new AlertDialog.Builder(requireContext())
                .setTitle(task.getTitle())
                .setMessage("Course: " + task.getCourseCode()
                        + "\nDue Date: " + task.getDueDate()
                        + "\nPriority: " + task.getPriority()
                        + "\nStatus: " + status)
                .setPositiveButton(R.string.ok, null)
                .show();
    }

    @Override
    public void onShareTask(TaskItem task) {
        String summary = task.getTitle() + " (" + task.getCourseCode() + ") - Due " + task.getDueDate();
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, summary);
        startActivity(Intent.createChooser(shareIntent, getString(R.string.popup_share)));
    }
}
