package com.example.trucker.activities.auth;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;
import com.example.trucker.R;
import com.example.trucker.activities.admin.AdminDashboardActivity;
import com.example.trucker.activities.consumer.ConsumerHomeActivity;
import com.example.trucker.activities.vendor.VendorDashboardActivity;
import com.example.trucker.utils.Constants;
import com.example.trucker.utils.SharedPrefManager;
public class SplashActivity extends AppCompatActivity {
    private static final int SPLASH_DELAY = 2000;
    private SharedPrefManager prefManager;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        prefManager = SharedPrefManager.getInstance(this);
        new Handler(Looper.getMainLooper()).postDelayed(this::checkLoginStatus, SPLASH_DELAY);
    }
    private void checkLoginStatus() {
        if (prefManager.isLoggedIn()) {
            navigateToDashboard(prefManager.getUserRole());
        } else {
            startActivity(new Intent(this, WelcomeActivity.class));
        }
        finish();
    }
    private void navigateToDashboard(String role) {
        Intent intent;
        if (role == null) {
            intent = new Intent(this, WelcomeActivity.class);
        } else {
            switch (role) {
                case Constants.ROLE_ADMIN:
                    intent = new Intent(this, AdminDashboardActivity.class);
                    break;
                case Constants.ROLE_VENDOR:
                    intent = new Intent(this, VendorDashboardActivity.class);
                    break;
                case Constants.ROLE_CONSUMER:
                default:
                    intent = new Intent(this, ConsumerHomeActivity.class);
                    break;
            }
        }
        startActivity(intent);
    }
}
