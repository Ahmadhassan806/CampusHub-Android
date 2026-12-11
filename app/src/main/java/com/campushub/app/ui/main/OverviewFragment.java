package com.campushub.app.ui.main;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.campushub.app.R;
import com.campushub.app.util.SessionManager;

/**
 * Overview tab displaying Assignment 2's GridLayout of module cards (icon + text).
 */
public class OverviewFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_overview, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        SessionManager sessionManager = new SessionManager(requireContext());
        TextView tvWelcome = view.findViewById(R.id.tvOverviewWelcome);
        tvWelcome.setText(getString(R.string.welcome_user, sessionManager.getUserName()));

        view.findViewById(R.id.cardModuleTasks).setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).selectTab(1);
            }
        });

        view.findViewById(R.id.cardModuleCourses).setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).selectTab(2);
            }
        });

        view.findViewById(R.id.cardModuleAddTask).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), AddEditTaskActivity.class)));

        view.findViewById(R.id.cardModuleProfile).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), ProfileActivity.class)));

        view.findViewById(R.id.cardModuleTheme).setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).toggleTheme();
            }
        });

        view.findViewById(R.id.cardModuleAbout).setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).showAboutDialog();
            }
        });
    }
}
