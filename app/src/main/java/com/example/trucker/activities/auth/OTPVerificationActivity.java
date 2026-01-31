package com.example.trucker.activities.auth;
import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.trucker.R;
import com.example.trucker.firebase.FirebaseAuthHelper;
import com.example.trucker.utils.Constants;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.PhoneAuthCredential;
public class OTPVerificationActivity extends AppCompatActivity {
    private EditText etOtp;
    private Button btnVerify;
    private TextView tvSubtitle, tvTimer, tvResend;
    private ProgressBar progressBar;
    private FirebaseAuthHelper authHelper;
    private String phoneNumber;
    private String verificationId;
    private CountDownTimer countDownTimer;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_otp_verification);
        initViews();
        getIntentData();
        authHelper = new FirebaseAuthHelper();
        setupListeners();
        startTimer();
    }
    private void initViews() {
        etOtp = findViewById(R.id.etOtp);
        btnVerify = findViewById(R.id.btnVerify);
        tvSubtitle = findViewById(R.id.tvSubtitle);
        tvTimer = findViewById(R.id.tvTimer);
        tvResend = findViewById(R.id.tvResend);
        progressBar = findViewById(R.id.progressBar);
    }
    private void getIntentData() {
        phoneNumber = getIntent().getStringExtra(Constants.INTENT_PHONE);
        verificationId = getIntent().getStringExtra(Constants.INTENT_VERIFICATION_ID);
        if (phoneNumber != null) {
            tvSubtitle.setText("Enter the OTP sent to +91" + phoneNumber);
        }
        if (verificationId != null) {
            authHelper.setVerificationId(verificationId);
        }
    }
    private void setupListeners() {
        btnVerify.setOnClickListener(v -> verifyOTP());
        tvResend.setOnClickListener(v -> resendOTP());
    }
    private void verifyOTP() {
        String otp = etOtp.getText().toString().trim();
        if (TextUtils.isEmpty(otp)) {
            Toast.makeText(this, "Please enter OTP", Toast.LENGTH_SHORT).show();
            return;
        }
        if (otp.length() != 6) {
            Toast.makeText(this, "Please enter valid 6-digit OTP", Toast.LENGTH_SHORT).show();
            return;
        }
        showLoading(true);
        authHelper.verifyOTP(otp, new FirebaseAuthHelper.AuthCallback() {
            @Override
            public void onSuccess(FirebaseUser user) {
                showLoading(false);
                navigateToRoleSelection();
            }
            @Override
            public void onError(String error) {
                showLoading(false);
                Toast.makeText(OTPVerificationActivity.this, error, Toast.LENGTH_SHORT).show();
            }
        });
    }
    private void resendOTP() {
        if (phoneNumber == null) {
            Toast.makeText(this, "Phone number not found", Toast.LENGTH_SHORT).show();
            return;
        }
        showLoading(true);
        tvResend.setVisibility(View.GONE);
        authHelper.resendOTP(phoneNumber, this, new FirebaseAuthHelper.OTPCallback() {
            @Override
            public void onCodeSent(String newVerificationId) {
                showLoading(false);
                verificationId = newVerificationId;
                authHelper.setVerificationId(newVerificationId);
                Toast.makeText(OTPVerificationActivity.this, "OTP sent again!", Toast.LENGTH_SHORT).show();
                startTimer();
            }
            @Override
            public void onVerificationCompleted(PhoneAuthCredential credential) {
                showLoading(false);
                authHelper.signInWithCredential(credential, new FirebaseAuthHelper.AuthCallback() {
                    @Override
                    public void onSuccess(FirebaseUser user) {
                        navigateToRoleSelection();
                    }
                    @Override
                    public void onError(String error) {
                        Toast.makeText(OTPVerificationActivity.this, error, Toast.LENGTH_SHORT).show();
                    }
                });
            }
            @Override
            public void onVerificationFailed(String error) {
                showLoading(false);
                Toast.makeText(OTPVerificationActivity.this, error, Toast.LENGTH_SHORT).show();
                tvResend.setVisibility(View.VISIBLE);
            }
        });
    }
    private void startTimer() {
        tvTimer.setVisibility(View.VISIBLE);
        tvResend.setVisibility(View.GONE);
        countDownTimer = new CountDownTimer(60000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                tvTimer.setText("Resend OTP in " + (millisUntilFinished / 1000) + "s");
            }
            @Override
            public void onFinish() {
                tvTimer.setVisibility(View.GONE);
                tvResend.setVisibility(View.VISIBLE);
            }
        }.start();
    }
    private void navigateToRoleSelection() {
        Intent intent = new Intent(this, RoleSelectionActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        btnVerify.setEnabled(!show);
    }
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }
}
