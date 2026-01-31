package com.example.trucker.activities.vendor;
import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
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
import com.example.trucker.utils.Constants;
import com.example.trucker.utils.SharedPrefManager;
import java.util.List;
public class VendorDashboardActivity extends AppCompatActivity {
    private TextView tvWelcome, tvCompanyName;
    private TextView tvTotalTrucks, tvActiveTrucks, tvTotalBookings, tvPendingBookings, tvTotalBilties;
    private CardView cardMyTrucks, cardAddTruck, cardBookingRequests, cardGenerateBilty, cardBiltyHistory, cardLogout;
    private SharedPrefManager prefManager;
    private FirestoreHelper firestoreHelper;
    private FirebaseAuthHelper authHelper;
    private String vendorId;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vendor_dashboard);
        initViews();
        prefManager = SharedPrefManager.getInstance(this);
        firestoreHelper =FirestoreHelper.getInstance();
        authHelper = new FirebaseAuthHelper();
        vendorId = prefManager.getUserId();
        setupWelcome();
        setupListeners();
        loadDashboardData();
    }
    private void initViews() {
        tvWelcome = findViewById(R.id.tvWelcome);
        tvCompanyName = findViewById(R.id.tvCompanyName);
        tvTotalTrucks = findViewById(R.id.tvTotalTrucks);
        tvActiveTrucks = findViewById(R.id.tvActiveTrucks);
        tvTotalBookings = findViewById(R.id.tvTotalBookings);
        tvPendingBookings = findViewById(R.id.tvPendingBookings);
        tvTotalBilties = findViewById(R.id.tvTotalBilties);
        cardMyTrucks = findViewById(R.id.cardMyTrucks);
        cardAddTruck = findViewById(R.id.cardAddTruck);
        cardBookingRequests = findViewById(R.id.cardBookingRequests);
        cardGenerateBilty = findViewById(R.id.cardGenerateBilty);
        cardBiltyHistory = findViewById(R.id.cardBiltyHistory);
        cardLogout = findViewById(R.id.cardLogout);
    }
    private void setupWelcome() {
        String name = prefManager.getUserName();
        String company = prefManager.getCompanyName();
        tvWelcome.setText("Welcome, " + (name != null ? name : "Vendor") + "!");
        if (company != null && !company.isEmpty()) {
            tvCompanyName.setText(company);
        } else {
            tvCompanyName.setText("Complete your profile");
        }
    }
    private void setupListeners() {
        cardMyTrucks.setOnClickListener(v -> {
            startActivity(new Intent(this, VendorMyTrucksActivity.class));
        });
        cardAddTruck.setOnClickListener(v -> {
            startActivity(new Intent(this, VendorAddTruckActivity.class));
        });
        cardBookingRequests.setOnClickListener(v -> {
            startActivity(new Intent(this, VendorBookingRequestsActivity.class));
        });
        cardGenerateBilty.setOnClickListener(v -> {
            startActivity(new Intent(this, VendorBiltyGeneratorActivity.class));
        });
        cardBiltyHistory.setOnClickListener(v -> {
            startActivity(new Intent(this, VendorBiltyHistoryActivity.class));
        });
        cardLogout.setOnClickListener(v -> showLogoutDialog());
    }
    private void loadDashboardData() {
        // Load Trucks
        firestoreHelper.getTrucksByVendor(vendorId, new FirestoreHelper.ListCallback<Truck>() {
            @Override
            public void onSuccess(List<Truck> trucks) {
                tvTotalTrucks.setText(String.valueOf(trucks.size()));
                int active = 0;
                for (Truck t : trucks) {
                    if (Constants.TRUCK_AVAILABLE.equals(t.getStatus())) active++;
                }
                tvActiveTrucks.setText(active + " Available");
            }
            @Override
            public void onError(String error) {
                tvTotalTrucks.setText("0");
            }
        });
        // Load Bookings
        firestoreHelper.getBookingsByVendor(vendorId, new FirestoreHelper.ListCallback<Booking>() {
            @Override
            public void onSuccess(List<Booking> bookings) {
                tvTotalBookings.setText(String.valueOf(bookings.size()));
                int pending = 0;
                for (Booking b : bookings) {
                    if (Constants.BOOKING_PENDING.equals(b.getStatus())) pending++;
                }
                tvPendingBookings.setText(pending + " Pending");
            }
            @Override
            public void onError(String error) {
                tvTotalBookings.setText("0");
            }
        });
        // Load Bilties
        firestoreHelper.getBiltiesByVendor(vendorId, new FirestoreHelper.ListCallback<Bilty>() {
            @Override
            public void onSuccess(List<Bilty> bilties) {
                tvTotalBilties.setText(String.valueOf(bilties.size()));
            }
            @Override
            public void onError(String error) {
                tvTotalBilties.setText("0");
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
