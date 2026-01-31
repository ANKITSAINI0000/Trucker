package com.example.trucker.activities.auth;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;
import com.example.trucker.R;
import com.example.trucker.activities.vendor.VendorDashboardActivity;
import com.example.trucker.firebase.FirestoreHelper;
import com.example.trucker.models.User;
import com.example.trucker.utils.Constants;
import com.example.trucker.utils.SharedPrefManager;
import com.example.trucker.utils.ValidationUtils;
public class ProfileSetupActivity extends AppCompatActivity {
    private TextInputEditText etCompanyName, etGstNumber, etAddress, etPanNumber;
    private Button btnSave, btnSkip;
    private ProgressBar progressBar;
    private User user;
    private FirestoreHelper firestoreHelper;
    private SharedPrefManager prefManager;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile_setup);
        // Get user from intent
        user = (User) getIntent().getSerializableExtra(Constants.INTENT_USER);
        initViews();
        firestoreHelper =FirestoreHelper.getInstance();
        prefManager = SharedPrefManager.getInstance(this);
        setupListeners();
        // Pre-fill if data exists
        prefillData();
    }
    private void initViews() {
        etCompanyName = findViewById(R.id.etCompanyName);
        etGstNumber = findViewById(R.id.etGstNumber);
        etAddress = findViewById(R.id.etAddress);
        etPanNumber = findViewById(R.id.etPanNumber);
        btnSave = findViewById(R.id.btnSave);
        btnSkip = findViewById(R.id.btnSkip);
        progressBar = findViewById(R.id.progressBar);
    }
    private void prefillData() {
        if (user != null) {
            if (user.getCompanyName() != null) {
                etCompanyName.setText(user.getCompanyName());
            }
            if (user.getGstNumber() != null) {
                etGstNumber.setText(user.getGstNumber());
            }
            if (user.getAddress() != null) {
                etAddress.setText(user.getAddress());
            }
        }
    }
    private void setupListeners() {
        btnSave.setOnClickListener(v -> saveProfile());
        btnSkip.setOnClickListener(v -> navigateToVendorDashboard());
    }
    private void saveProfile() {
        String companyName = etCompanyName.getText().toString().trim();
        String gstNumber = etGstNumber.getText().toString().trim().toUpperCase();
        String address = etAddress.getText().toString().trim();
        String panNumber = etPanNumber.getText().toString().trim().toUpperCase();
        // Validation
        if (ValidationUtils.isEmpty(companyName)) {
            etCompanyName.setError("Enter company name");
            etCompanyName.requestFocus();
            return;
        }
        if (!ValidationUtils.isEmpty(gstNumber) && !ValidationUtils.isValidGST(gstNumber)) {
            etGstNumber.setError("Enter valid GST number (e.g., 22AAAAA0000A1Z5)");
            etGstNumber.requestFocus();
            return;
        }
        if (ValidationUtils.isEmpty(address)) {
            etAddress.setError("Enter business address");
            etAddress.requestFocus();
            return;
        }
        showLoading(true);
        // Update user object
        if (user == null) {
            user = new User();
            user.setId(prefManager.getUserId());
        }
        user.setCompanyName(companyName);
        user.setGstNumber(gstNumber);
        user.setAddress(address);
        user.setUpdatedAt(System.currentTimeMillis());
        firestoreHelper.saveUser(user, new FirestoreHelper.DataCallback<String>() {
            @Override
            public void onSuccess(String userId) {
                showLoading(false);
                prefManager.saveUser(user);
                Toast.makeText(ProfileSetupActivity.this, "Profile saved successfully!", Toast.LENGTH_SHORT).show();
                navigateToVendorDashboard();
            }
            @Override
            public void onError(String error) {
                showLoading(false);
                Toast.makeText(ProfileSetupActivity.this, error, Toast.LENGTH_LONG).show();
            }
        });
    }
    private void navigateToVendorDashboard() {
        Intent intent = new Intent(this, VendorDashboardActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        btnSave.setEnabled(!show);
        btnSkip.setEnabled(!show);
    }
    @Override
    public void onBackPressed() {
        // Show confirmation dialog
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Skip Profile Setup?")
                .setMessage("You can complete your profile later from settings.")
                .setPositiveButton("Skip", (dialog, which) -> navigateToVendorDashboard())
                .setNegativeButton("Stay", null)
                .show();
    }
}
