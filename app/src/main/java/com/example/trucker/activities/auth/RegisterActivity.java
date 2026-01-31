package com.example.trucker.activities.auth;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.PhoneAuthCredential;
import com.example.trucker.R;
import com.example.trucker.firebase.FirebaseAuthHelper;
import com.example.trucker.utils.Constants;
import com.example.trucker.utils.ValidationUtils;
public class RegisterActivity extends AppCompatActivity {
    private TextInputEditText etName, etEmail, etPhone;
    private RadioGroup rgRole;
    private Button btnRegister;
    private TextView tvLogin;
    private ProgressBar progressBar;
    private FirebaseAuthHelper authHelper;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        initViews();
        authHelper = new FirebaseAuthHelper();
        setupListeners();
    }
    private void initViews() {
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        rgRole = findViewById(R.id.rgRole);
        btnRegister = findViewById(R.id.btnRegister);
        tvLogin = findViewById(R.id.tvLogin);
        progressBar = findViewById(R.id.progressBar);
    }
    private void setupListeners() {
        btnRegister.setOnClickListener(v -> handleRegister());
        tvLogin.setOnClickListener(v -> finish());
    }
    private void handleRegister() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        // Validation
        if (!ValidationUtils.isValidName(name)) {
            etName.setError("Enter valid name");
            etName.requestFocus();
            return;
        }
        if (!ValidationUtils.isValidEmail(email)) {
            etEmail.setError("Enter valid email");
            etEmail.requestFocus();
            return;
        }
        if (!ValidationUtils.isValidPhone(phone)) {
            etPhone.setError("Enter valid 10-digit phone");
            etPhone.requestFocus();
            return;
        }
        // Get role
        String role;
        int selectedId = rgRole.getCheckedRadioButtonId();
        if (selectedId == R.id.rbVendor) {
            role = Constants.ROLE_VENDOR;
        } else {
            role = Constants.ROLE_CONSUMER;
        }
        showLoading(true);
        authHelper.sendOTP(this, phone, new FirebaseAuthHelper.OTPCallback() {
            @Override
            public void onCodeSent(String verificationId) {
                showLoading(false);
                Intent intent = new Intent(RegisterActivity.this, OTPVerificationActivity.class);
                intent.putExtra(Constants.INTENT_PHONE, phone);
                intent.putExtra(Constants.INTENT_VERIFICATION_ID, verificationId);
                intent.putExtra(Constants.INTENT_IS_NEW_USER, true);
                intent.putExtra("name", name);
                intent.putExtra("email", email);
                intent.putExtra("role", role);
                startActivity(intent);
            }
            @Override
            public void onVerificationCompleted(PhoneAuthCredential credential) {
                showLoading(false);
            }
            @Override
            public void onVerificationFailed(String error) {
                showLoading(false);
                Toast.makeText(RegisterActivity.this, error, Toast.LENGTH_LONG).show();
            }
        });
    }
    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        btnRegister.setEnabled(!show);
    }
}
