package com.campushub.app.ui.adapter;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.campushub.app.ui.main.CoursesFragment;
import com.campushub.app.ui.main.OverviewFragment;
import com.campushub.app.ui.main.TasksFragment;

/**
 * ViewPager2 adapter managing Overview, Tasks, and Courses tabs.
 */
public class MainPagerAdapter extends FragmentStateAdapter {

    public MainPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 1:
                return new TasksFragment();
            case 2:
                return new CoursesFragment();
            case 0:
            default:
                return new OverviewFragment();
        }
    }

    @Override
    public int getItemCount() {
        return 3;
    }
}
