package com.example.trucker.activities.auth;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.PhoneAuthCredential;
import com.example.trucker.R;
import com.example.trucker.activities.admin.AdminDashboardActivity;
import com.example.trucker.activities.consumer.ConsumerHomeActivity;
import com.example.trucker.activities.vendor.VendorDashboardActivity;
import com.example.trucker.firebase.FirebaseAuthHelper;
import com.example.trucker.firebase.FirestoreHelper;
import com.example.trucker.models.User;
import com.example.trucker.utils.Constants;
import com.example.trucker.utils.SharedPrefManager;
import com.example.trucker.utils.ValidationUtils;
public class LoginActivity extends AppCompatActivity {
    private TabLayout tabLayout;
    private View phoneLoginLayout, emailLoginLayout;
    private TextInputEditText etPhone, etEmail, etPassword;
    private Button btnLogin;
    private TextView tvRegister, tvForgotPassword;
    private ProgressBar progressBar;
    private FirebaseAuthHelper authHelper;
    private FirestoreHelper firestoreHelper;
    private SharedPrefManager prefManager;
    private boolean isPhoneLogin = true;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        initViews();
        initFirebase();
        setupTabs();
        setupListeners();
    }
    private void initViews() {
        tabLayout = findViewById(R.id.tabLayout);
        phoneLoginLayout = findViewById(R.id.phoneLoginLayout);
        emailLoginLayout = findViewById(R.id.emailLoginLayout);
        etPhone = findViewById(R.id.etPhone);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegister = findViewById(R.id.tvRegister);
        tvForgotPassword = findViewById(R.id.tvForgotPassword);
        progressBar = findViewById(R.id.progressBar);
    }
    private void initFirebase() {
        authHelper = FirebaseAuthHelper.getInstance();  // ✅ FIXED: new → getInstance()
        firestoreHelper = FirestoreHelper.getInstance();
        prefManager = SharedPrefManager.getInstance(this);
    }
    private void setupTabs() {
        if (tabLayout == null) return;
        tabLayout.addTab(tabLayout.newTab().setText("Phone"));
        tabLayout.addTab(tabLayout.newTab().setText("Email"));
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                isPhoneLogin = tab.getPosition() == 0;
                if (isPhoneLogin) {
                    if (phoneLoginLayout != null) phoneLoginLayout.setVisibility(View.VISIBLE);
                    if (emailLoginLayout != null) emailLoginLayout.setVisibility(View.GONE);
                    btnLogin.setText("Send OTP");
                } else {
                    if (phoneLoginLayout != null) phoneLoginLayout.setVisibility(View.GONE);
                    if (emailLoginLayout != null) emailLoginLayout.setVisibility(View.VISIBLE);
                    btnLogin.setText("Login");
                }
            }
            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}
            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });
    }
    private void setupListeners() {
        btnLogin.setOnClickListener(v -> {
            if (isPhoneLogin) {
                handlePhoneLogin();
            } else {
                handleEmailLogin();
            }
        });
        tvRegister.setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
        });
        if (tvForgotPassword != null) {
            tvForgotPassword.setOnClickListener(v -> {
                startActivity(new Intent(this, ForgotPasswordActivity.class));
            });
        }
    }
    private void handlePhoneLogin() {
        String phone = etPhone.getText().toString().trim();
        if (!ValidationUtils.isValidPhone(phone)) {
            etPhone.setError("Enter valid 10-digit phone number");
            etPhone.requestFocus();
            return;
        }
        String fullPhone = "+91" + phone;
        showLoading(true);
        authHelper.sendOTP(this, fullPhone, new FirebaseAuthHelper.OTPCallback() {
            @Override
            public void onCodeSent(String verificationId) {
                showLoading(false);
                Intent intent = new Intent(LoginActivity.this, OTPVerificationActivity.class);
                intent.putExtra(Constants.INTENT_PHONE, fullPhone);
                intent.putExtra(Constants.INTENT_VERIFICATION_ID, verificationId);
                intent.putExtra(Constants.INTENT_IS_NEW_USER, false);
                startActivity(intent);
            }
            @Override
            public void onVerificationCompleted(PhoneAuthCredential credential) {
                showLoading(false);
                signInWithCredential(credential, fullPhone);
            }
            @Override
            public void onVerificationFailed(String error) {
                showLoading(false);
                Toast.makeText(LoginActivity.this, "Error: " + error, Toast.LENGTH_LONG).show();
            }
        });
    }
    private void signInWithCredential(PhoneAuthCredential credential, String phone) {
        showLoading(true);
        authHelper.signInWithCredential(credential, new FirebaseAuthHelper.AuthCallback() {
            @Override
            public void onSuccess(com.google.firebase.auth.FirebaseUser user) {
                checkUserAndNavigate(user.getUid());
            }
            @Override
            public void onFailure(String error) {  // ✅ FIXED: onError → onFailure
                showLoading(false);
                Toast.makeText(LoginActivity.this, error, Toast.LENGTH_SHORT).show();
            }
        });
    }
    private void handleEmailLogin() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        if (!ValidationUtils.isValidEmail(email)) {
            etEmail.setError("Enter valid email");
            etEmail.requestFocus();
            return;
        }
        if (!ValidationUtils.isValidPassword(password)) {
            etPassword.setError("Password must be at least 6 characters");
            etPassword.requestFocus();
            return;
        }
        showLoading(true);
        authHelper.signInWithEmail(email, password, new FirebaseAuthHelper.AuthCallback() {
            @Override
            public void onSuccess(com.google.firebase.auth.FirebaseUser user) {
                checkUserAndNavigate(user.getUid());
            }
            @Override
            public void onFailure(String error) {  // ✅ FIXED: onError → onFailure
                showLoading(false);
                Toast.makeText(LoginActivity.this, error, Toast.LENGTH_LONG).show();
            }
        });
    }
    private void checkUserAndNavigate(String userId) {
        firestoreHelper.getUser(userId, new FirestoreHelper.DataCallback<User>() {
            @Override
            public void onSuccess(User user) {
                showLoading(false);
                if (user != null) {
                    prefManager.saveUser(user);
                    navigateToDashboard(user.getRole());
                } else {
                    startActivity(new Intent(LoginActivity.this, RoleSelectionActivity.class));
                }
                finish();
            }
            @Override
            public void onFailure(String error) {  // ✅ FIXED: onError → onFailure
                showLoading(false);
                startActivity(new Intent(LoginActivity.this, RoleSelectionActivity.class));
                finish();
            }
        });
    }
    private void navigateToDashboard(String role) {
        Intent intent;
        switch (role) {
            case Constants.ROLE_ADMIN:
                intent = new Intent(this, AdminDashboardActivity.class);
                break;
            case Constants.ROLE_VENDOR:
                intent = new Intent(this, VendorDashboardActivity.class);
                break;
            default:
                intent = new Intent(this, ConsumerHomeActivity.class);
                break;
        }
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }
    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        btnLogin.setEnabled(!show);
    }
}
