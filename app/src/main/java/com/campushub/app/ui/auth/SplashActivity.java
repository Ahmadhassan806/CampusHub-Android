package com.campushub.app.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.campushub.app.R;
import com.campushub.app.ui.main.MainActivity;
import com.campushub.app.util.SessionManager;

/**
 * Splash screen displaying app logo and name before navigating via explicit Intent.
 */
public class SplashActivity extends AppCompatActivity {

    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean navigated = false;

    private final Runnable autoNavigate = this::navigateNext;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SessionManager session = new SessionManager(this);
        AppCompatDelegate.setDefaultNightMode(
                session.isDarkMode() ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
        );

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        findViewById(R.id.btnGetStarted).setOnClickListener(v -> navigateNext());
        handler.postDelayed(autoNavigate, 1800);
    }

    private void navigateNext() {
        if (navigated) {
            return;
        }
        navigated = true;
        handler.removeCallbacks(autoNavigate);

        SessionManager session = new SessionManager(this);
        Class<?> target = session.isLoggedIn() ? MainActivity.class : LoginActivity.class;
        Intent intent = new Intent(SplashActivity.this, target);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(autoNavigate);
    }
}
