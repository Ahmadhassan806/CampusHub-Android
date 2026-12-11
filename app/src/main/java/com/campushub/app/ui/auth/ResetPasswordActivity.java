package com.campushub.app.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.campushub.app.R;
import com.campushub.app.data.DatabaseHelper;
import com.campushub.app.util.PasswordValidator;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * Reset Password screen validating new password & confirmation and updating SQLite.
 */
public class ResetPasswordActivity extends AppCompatActivity {

    private TextInputLayout tilNewPassword, tilConfirmPassword;
    private TextInputEditText etNewPassword, etConfirmPassword;
    private DatabaseHelper dbHelper;
    private String recoveryEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reset_password);

        dbHelper = new DatabaseHelper(this);
        recoveryEmail = getIntent().getStringExtra(ForgotPasswordActivity.EXTRA_RECOVERY_EMAIL);
        if (recoveryEmail == null) {
            recoveryEmail = "student@campus.edu";
        }

        TextView tvSubtitle = findViewById(R.id.tvResetSubtitle);
        tvSubtitle.setText(getString(R.string.reset_password_subtitle, recoveryEmail));

        tilNewPassword = findViewById(R.id.tilNewPassword);
        tilConfirmPassword = findViewById(R.id.tilConfirmNewPassword);
        etNewPassword = findViewById(R.id.etNewPassword);
        etConfirmPassword = findViewById(R.id.etConfirmNewPassword);

        findViewById(R.id.btnResetPassword).setOnClickListener(v -> resetPassword());
    }

    private void resetPassword() {
        tilNewPassword.setError(null);
        tilConfirmPassword.setError(null);

        String newPassword = etNewPassword.getText() != null ? etNewPassword.getText().toString() : "";
        String confirmPassword = etConfirmPassword.getText() != null ? etConfirmPassword.getText().toString() : "";

        if (!PasswordValidator.isStrong(newPassword)) {
            tilNewPassword.setError(getString(R.string.error_short_password));
            etNewPassword.requestFocus();
            return;
        }
        if (!newPassword.equals(confirmPassword)) {
            tilConfirmPassword.setError(getString(R.string.error_password_mismatch));
            etConfirmPassword.requestFocus();
            return;
        }

        dbHelper.updatePassword(recoveryEmail, newPassword);
        Toast.makeText(this, R.string.msg_password_updated, Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(ResetPasswordActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }
}
