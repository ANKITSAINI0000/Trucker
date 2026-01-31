package com.example.trucker.activities.admin;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import com.example.trucker.R;
import com.example.trucker.activities.auth.LoginActivity;
import com.example.trucker.firebase.FirebaseAuthHelper;
import com.example.trucker.firebase.FirestoreHelper;
import com.example.trucker.models.Bilty;
import com.example.trucker.models.Booking;
import com.example.trucker.models.Truck;
import com.example.trucker.models.User;
import com.example.trucker.utils.Constants;
import com.example.trucker.utils.SharedPrefManager;
import java.util.List;
public class AdminDashboardActivity extends AppCompatActivity {
    private TextView tvWelcome, tvTotalTrucks, tvTotalVendors, tvTotalBookings;
    private CardView cardTrucks, cardVendors, cardBookings, cardBilties;
    private SharedPrefManager prefManager;
    private FirestoreHelper firestoreHelper;
    private FirebaseAuthHelper authHelper;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);
        initViews();
        prefManager = SharedPrefManager.getInstance(this);
        firestoreHelper = FirestoreHelper.getInstance();
        authHelper = FirebaseAuthHelper.getInstance();
        setupWelcome();
        setupListeners();
        loadDashboardData();
    }
    private void initViews() {
        tvWelcome = findViewById(R.id.tvWelcome);
        tvTotalTrucks = findViewById(R.id.tvTotalTrucks);
        tvTotalVendors = findViewById(R.id.tvTotalVendors);
        tvTotalBookings = findViewById(R.id.tvTotalBookings);
        cardTrucks = findViewById(R.id.cardTrucks);
        cardVendors = findViewById(R.id.cardVendors);
        cardBookings = findViewById(R.id.cardBookings);
        cardBilties = findViewById(R.id.cardBilties);
    }
    private void setupWelcome() {
        String name = prefManager.getUserName();
        if (tvWelcome != null) {
            tvWelcome.setText("Welcome, " + (name != null ? name : "Admin") + "!");
        }
    }
    private void setupListeners() {
        if (cardTrucks != null) {
            cardTrucks.setOnClickListener(v -> {
                startActivity(new Intent(this, AdminTruckListActivity.class));
            });
        }
        if (cardVendors != null) {
            cardVendors.setOnClickListener(v -> {
                startActivity(new Intent(this, AdminVendorListActivity.class));
            });
        }
        if (cardBookings != null) {
            cardBookings.setOnClickListener(v -> {
                startActivity(new Intent(this, AdminBookingListActivity.class));
            });
        }
        if (cardBilties != null) {
            cardBilties.setOnClickListener(v -> {
                startActivity(new Intent(this, AdminBiltyListActivity.class));
            });
        }
    }
    private void loadDashboardData() {
        // Load Total Trucks
        firestoreHelper.getAllTrucks(new FirestoreHelper.ListCallback<Truck>() {
            @Override
            public void onSuccess(List<Truck> trucks) {
                if (tvTotalTrucks != null) {
                    tvTotalTrucks.setText(String.valueOf(trucks.size()));
                }
            }
            @Override
            public void onFailure(String error) {
                if (tvTotalTrucks != null) {
                    tvTotalTrucks.setText("0");
                }
            }
        });
        // Load Total Vendors
        firestoreHelper.getUsersByRole(Constants.ROLE_VENDOR, new FirestoreHelper.ListCallback<User>() {
            @Override
            public void onSuccess(List<User> users) {
                if (tvTotalVendors != null) {
                    tvTotalVendors.setText(String.valueOf(users.size()));
                }
            }
            @Override
            public void onFailure(String error) {
                if (tvTotalVendors != null) {
                    tvTotalVendors.setText("0");
                }
            }
        });
        // Load Total Bookings
        firestoreHelper.getAllBookings(new FirestoreHelper.ListCallback<Booking>() {
            @Override
            public void onSuccess(List<Booking> bookings) {
                if (tvTotalBookings != null) {
                    tvTotalBookings.setText(String.valueOf(bookings.size()));
                }
            }
            @Override
            public void onFailure(String error) {
                if (tvTotalBookings != null) {
                    tvTotalBookings.setText("0");
                }
            }
        });
    }
    private void showLogoutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    authHelper.signOut();
                    prefManager.logout();
                    Intent intent = new Intent(this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("No", null)
                .show();
    }
    @Override
    protected void onResume() {
        super.onResume();
        loadDashboardData();
    }
}
