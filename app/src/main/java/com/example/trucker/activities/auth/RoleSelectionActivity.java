package com.example.trucker.activities.auth;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.example.trucker.R;
import com.example.trucker.activities.admin.AdminDashboardActivity;
import com.example.trucker.activities.consumer.ConsumerHomeActivity;
import com.example.trucker.activities.vendor.VendorDashboardActivity;
import com.example.trucker.firebase.FirestoreHelper;
import com.example.trucker.models.User;
import com.example.trucker.utils.Constants;
import com.example.trucker.utils.SharedPrefManager;
public class RoleSelectionActivity extends AppCompatActivity {
    private CardView cardConsumer, cardVendor, cardAdmin;
    private FirestoreHelper firestoreHelper;
    private SharedPrefManager prefManager;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_role_selection);
        initViews();
        firestoreHelper =FirestoreHelper.getInstance();
        prefManager = SharedPrefManager.getInstance(this);
        setupListeners();
    }
    private void initViews() {
        cardConsumer = findViewById(R.id.cardConsumer);
        cardVendor = findViewById(R.id.cardVendor);
        cardAdmin = findViewById(R.id.cardAdmin);
    }
    private void setupListeners() {
        cardConsumer.setOnClickListener(v -> selectRole(Constants.ROLE_CONSUMER));
        cardVendor.setOnClickListener(v -> selectRole(Constants.ROLE_VENDOR));
        cardAdmin.setOnClickListener(v -> selectRole(Constants.ROLE_ADMIN));
    }
    private void selectRole(String role) {
        FirebaseUser firebaseUser = FirebaseAuth.getInstance().getCurrentUser();
        if (firebaseUser == null) {
            Toast.makeText(this, "Session expired. Please login again.", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }
        User user = new User();
        user.setId(firebaseUser.getUid());
        user.setPhone(firebaseUser.getPhoneNumber() != null ?
                firebaseUser.getPhoneNumber().replace("+91", "") : "");
        user.setEmail(firebaseUser.getEmail() != null ? firebaseUser.getEmail() : "");
        user.setName(firebaseUser.getDisplayName() != null ? firebaseUser.getDisplayName() : "User");
        user.setRole(role);
        user.setStatus(Constants.STATUS_ACTIVE);
        user.setCreatedAt(System.currentTimeMillis());
        firestoreHelper.saveUser(user, new FirestoreHelper.DataCallback<String>() {
            @Override
            public void onSuccess(String userId) {
                prefManager.saveUser(user);
                if (role.equals(Constants.ROLE_VENDOR)) {
                    Intent intent = new Intent(RoleSelectionActivity.this, ProfileSetupActivity.class);
                    intent.putExtra(Constants.INTENT_USER, user);
                    startActivity(intent);
                } else {
                    navigateToDashboard(role);
                }
                finish();
            }
            @Override
            public void onError(String error) {
                Toast.makeText(RoleSelectionActivity.this, error, Toast.LENGTH_SHORT).show();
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
            case Constants.ROLE_CONSUMER:
            default:
                intent = new Intent(this, ConsumerHomeActivity.class);
                break;
        }
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }
}
