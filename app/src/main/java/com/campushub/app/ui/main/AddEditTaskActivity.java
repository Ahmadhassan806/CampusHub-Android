package com.campushub.app.ui.main;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.campushub.app.R;
import com.campushub.app.data.DatabaseHelper;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * Activity for creating or editing a TaskItem in SQLite, using a default ArrayAdapter for priority Spinner.
 */
public class AddEditTaskActivity extends AppCompatActivity {

    public static final String EXTRA_TASK_ID = "extra_task_id";
    public static final String EXTRA_TASK_TITLE = "extra_task_title";
    public static final String EXTRA_TASK_COURSE = "extra_task_course";
    public static final String EXTRA_TASK_DUE = "extra_task_due";
    public static final String EXTRA_TASK_PRIORITY = "extra_task_priority";
    public static final String EXTRA_TASK_COMPLETED = "extra_task_completed";

    private TextInputLayout tilTitle, tilCourse;
    private TextInputEditText etTitle, etCourse, etDue;
    private Spinner spinnerPriority;
    private DatabaseHelper dbHelper;

    private long editTaskId = -1;
    private boolean isCompleted = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_task);

        dbHelper = new DatabaseHelper(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbarAddTask);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        tilTitle = findViewById(R.id.tilTaskTitle);
        tilCourse = findViewById(R.id.tilTaskCourse);
        etTitle = findViewById(R.id.etTaskTitle);
        etCourse = findViewById(R.id.etTaskCourse);
        etDue = findViewById(R.id.etTaskDue);
        spinnerPriority = findViewById(R.id.spinnerPriority);

        String[] priorities = {"High", "Medium", "Low"};
        ArrayAdapter<String> priorityAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, priorities);
        priorityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPriority.setAdapter(priorityAdapter);

        if (getIntent().hasExtra(EXTRA_TASK_ID)) {
            editTaskId = getIntent().getLongExtra(EXTRA_TASK_ID, -1);
            isCompleted = getIntent().getBooleanExtra(EXTRA_TASK_COMPLETED, false);
            toolbar.setTitle(R.string.edit_task_title);

            etTitle.setText(getIntent().getStringExtra(EXTRA_TASK_TITLE));
            etCourse.setText(getIntent().getStringExtra(EXTRA_TASK_COURSE));
            etDue.setText(getIntent().getStringExtra(EXTRA_TASK_DUE));

            String priority = getIntent().getStringExtra(EXTRA_TASK_PRIORITY);
            for (int i = 0; i < priorities.length; i++) {
                if (priorities[i].equals(priority)) {
                    spinnerPriority.setSelection(i);
                    break;
                }
            }
        }

        findViewById(R.id.btnSaveTask).setOnClickListener(v -> saveTask());
    }

    private void saveTask() {
        tilTitle.setError(null);
        tilCourse.setError(null);

        String title = etTitle.getText() != null ? etTitle.getText().toString().trim() : "";
        String course = etCourse.getText() != null ? etCourse.getText().toString().trim() : "";
        String due = etDue.getText() != null ? etDue.getText().toString().trim() : "";
        String priority = spinnerPriority.getSelectedItem().toString();

        if (TextUtils.isEmpty(title)) {
            tilTitle.setError(getString(R.string.error_empty_task_title));
            etTitle.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(course)) {
            tilCourse.setError(getString(R.string.error_empty_course));
            etCourse.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(due)) {
            due = "Upcoming";
        }

        if (editTaskId != -1) {
            dbHelper.updateTask(editTaskId, title, course, due, priority, isCompleted);
            Toast.makeText(this, "Task updated", Toast.LENGTH_SHORT).show();
        } else {
            dbHelper.insertTask(title, course, due, priority);
            Toast.makeText(this, "Task added", Toast.LENGTH_SHORT).show();
        }
        finish();
    }
}
