package com.campushub.app.ui.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.campushub.app.R;
import com.campushub.app.model.CourseItem;

import java.util.List;

/**
 * Custom ArrayAdapter for rendering SQLite CourseItems inside a ListView.
 */
public class CourseAdapter extends ArrayAdapter<CourseItem> {

    public CourseAdapter(@NonNull Context context, @NonNull List<CourseItem> courses) {
        super(context, 0, courses);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        View view = convertView;
        if (view == null) {
            view = LayoutInflater.from(getContext()).inflate(R.layout.item_course, parent, false);
        }

        CourseItem course = getItem(position);
        if (course != null) {
            TextView tvCode = view.findViewById(R.id.tvCourseCode);
            TextView tvTitle = view.findViewById(R.id.tvCourseTitle);
            TextView tvInstructor = view.findViewById(R.id.tvCourseInstructor);
            TextView tvSchedule = view.findViewById(R.id.tvCourseSchedule);

            tvCode.setText(course.getCode());
            tvTitle.setText(course.getTitle());
            tvInstructor.setText(course.getInstructor());
            tvSchedule.setText(course.getSchedule());
        }

        return view;
    }
}
