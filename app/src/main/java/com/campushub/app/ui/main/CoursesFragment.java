package com.campushub.app.ui.main;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.campushub.app.R;
import com.campushub.app.data.DatabaseHelper;
import com.campushub.app.model.CourseItem;
import com.campushub.app.ui.adapter.CourseAdapter;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

/**
 * Courses tab displaying SQLite CourseItems in a ListView via custom CourseAdapter,
 * with support for viewing and updating course details (code, title, teacher name, schedule).
 */
public class CoursesFragment extends Fragment {

    private DatabaseHelper dbHelper;
    private final List<CourseItem> courses = new ArrayList<>();
    private CourseAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_courses, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dbHelper = new DatabaseHelper(requireContext());
        ListView listView = view.findViewById(R.id.listViewCourses);
        adapter = new CourseAdapter(requireContext(), courses);
        listView.setAdapter(adapter);

        loadCourses();

        listView.setOnItemClickListener((parent, itemView, position, id) -> {
            CourseItem course = courses.get(position);
            new AlertDialog.Builder(requireContext())
                    .setTitle(course.getCode() + " - " + course.getTitle())
                    .setMessage("Instructor: " + course.getInstructor()
                            + "\nSchedule: " + course.getSchedule())
                    .setPositiveButton(R.string.ok, null)
                    .setNeutralButton(R.string.edit_course_title, (d, which) -> showEditCourseDialog(course))
                    .show();
        });
    }

    private void loadCourses() {
        courses.clear();
        courses.addAll(dbHelper.getAllCourses());
        adapter.notifyDataSetChanged();
    }

    private void showEditCourseDialog(CourseItem course) {
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_edit_course, null);
        TextInputEditText etCode = dialogView.findViewById(R.id.etEditCourseCode);
        TextInputEditText etTitle = dialogView.findViewById(R.id.etEditCourseTitle);
        TextInputEditText etInstructor = dialogView.findViewById(R.id.etEditCourseInstructor);
        TextInputEditText etSchedule = dialogView.findViewById(R.id.etEditCourseSchedule);

        etCode.setText(course.getCode());
        etTitle.setText(course.getTitle());
        etInstructor.setText(course.getInstructor());
        etSchedule.setText(course.getSchedule());

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setTitle(R.string.edit_course_title)
                .setView(dialogView)
                .setPositiveButton(R.string.save_course_button, null)
                .setNegativeButton(R.string.cancel, null)
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String code = etCode.getText() != null ? etCode.getText().toString().trim() : "";
            String title = etTitle.getText() != null ? etTitle.getText().toString().trim() : "";
            String instructor = etInstructor.getText() != null ? etInstructor.getText().toString().trim() : "";
            String schedule = etSchedule.getText() != null ? etSchedule.getText().toString().trim() : "";

            if (TextUtils.isEmpty(code) || TextUtils.isEmpty(title)
                    || TextUtils.isEmpty(instructor) || TextUtils.isEmpty(schedule)) {
                Toast.makeText(requireContext(), R.string.error_course_fields, Toast.LENGTH_SHORT).show();
                return;
            }

            dbHelper.updateCourse(course.getId(), code, title, instructor, schedule);
            loadCourses();
            Toast.makeText(requireContext(), R.string.msg_course_updated, Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        }));

        dialog.show();
    }
}
