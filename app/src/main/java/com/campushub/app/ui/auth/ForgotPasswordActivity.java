package com.campushub.app.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.campushub.app.R;
import com.campushub.app.data.DatabaseHelper;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * Forgot Password screen accepting an email and initiating simulated password recovery.
 */
public class ForgotPasswordActivity extends AppCompatActivity {

    public static final String EXTRA_RECOVERY_EMAIL = "extra_recovery_email";

    private TextInputLayout tilEmail;
    private TextInputEditText etEmail;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        dbHelper = new DatabaseHelper(this);
        tilEmail = findViewById(R.id.tilForgotEmail);
        etEmail = findViewById(R.id.etForgotEmail);

        findViewById(R.id.btnSendRecovery).setOnClickListener(v -> verifyEmail());
    }

    private void verifyEmail() {
        tilEmail.setError(null);
        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";

        if (TextUtils.isEmpty(email)) {
            tilEmail.setError(getString(R.string.error_empty_email));
            etEmail.requestFocus();
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError(getString(R.string.error_invalid_email));
            etEmail.requestFocus();
            return;
        }
        if (!dbHelper.emailExists(email)) {
            tilEmail.setError(getString(R.string.error_email_not_found));
            return;
        }

        Toast.makeText(this, getString(R.string.msg_recovery_sent, email), Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(ForgotPasswordActivity.this, ResetPasswordActivity.class);
        intent.putExtra(EXTRA_RECOVERY_EMAIL, email);
        startActivity(intent);
        finish();
    }
}
