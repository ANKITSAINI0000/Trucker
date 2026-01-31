package com.example.trucker.activities.auth;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;
import com.example.trucker.R;
import com.example.trucker.firebase.FirebaseAuthHelper;
import com.example.trucker.utils.ValidationUtils;
public class ForgotPasswordActivity extends AppCompatActivity {
    private TextInputEditText etEmail;
    private Button btnReset;
    private TextView tvBack;
    private ProgressBar progressBar;
    private FirebaseAuthHelper authHelper;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);
        initViews();
        authHelper = new FirebaseAuthHelper();
        setupListeners();
    }
    private void initViews() {
        etEmail = findViewById(R.id.etEmail);
        btnReset = findViewById(R.id.btnReset);
        tvBack = findViewById(R.id.tvBack);
        progressBar = findViewById(R.id.progressBar);
    }
    private void setupListeners() {
        btnReset.setOnClickListener(v -> handleResetPassword());
        tvBack.setOnClickListener(v -> finish());
    }
    private void handleResetPassword() {
        String email = etEmail.getText().toString().trim();
        if (!ValidationUtils.isValidEmail(email)) {
            etEmail.setError("Enter valid email address");
            etEmail.requestFocus();
            return;
        }
        showLoading(true);
        authHelper.resetPassword(email, new FirebaseAuthHelper.AuthCallback() {
            @Override
            public void onSuccess(com.google.firebase.auth.FirebaseUser user) {
                showLoading(false);
                Toast.makeText(ForgotPasswordActivity.this,
                        "Password reset link sent to your email!", Toast.LENGTH_LONG).show();
                finish();
            }
            @Override
            public void onError(String error) {
                showLoading(false);
                Toast.makeText(ForgotPasswordActivity.this, error, Toast.LENGTH_LONG).show();
            }
        });
    }
    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        btnReset.setEnabled(!show);
    }
}
