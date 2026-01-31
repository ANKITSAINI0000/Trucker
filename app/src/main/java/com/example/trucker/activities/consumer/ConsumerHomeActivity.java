package com.example.trucker.activities.consumer;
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
import com.example.trucker.models.Booking;
import com.example.trucker.models.Truck;
import com.example.trucker.utils.Constants;
import com.example.trucker.utils.SharedPrefManager;
import java.util.List;
public class ConsumerHomeActivity extends AppCompatActivity {
    private TextView tvWelcome, tvAvailableTrucks, tvMyBookings, tvPendingBookings, tvDeliveredBookings;
    private CardView cardSearchTruck, cardBookTruck, cardMyBookings, cardTrackBooking, cardProfile, cardLogout;
    private SharedPrefManager prefManager;
    private FirestoreHelper firestoreHelper;
    private FirebaseAuthHelper authHelper;
    private String consumerId;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_consumer_home);
        initViews();
        prefManager = SharedPrefManager.getInstance(this);
        firestoreHelper =FirestoreHelper.getInstance();
        authHelper = new FirebaseAuthHelper();
        consumerId = prefManager.getUserId();
        setupWelcome();
        setupListeners();
        loadDashboardData();
    }
    private void initViews() {
        tvWelcome = findViewById(R.id.tvWelcome);
        tvAvailableTrucks = findViewById(R.id.tvAvailableTrucks);
        tvMyBookings = findViewById(R.id.tvMyBookings);
        tvPendingBookings = findViewById(R.id.tvPendingBookings);
        tvDeliveredBookings = findViewById(R.id.tvDeliveredBookings);
        cardSearchTruck = findViewById(R.id.cardSearchTruck);
        cardBookTruck = findViewById(R.id.cardBookTruck);
        cardMyBookings = findViewById(R.id.cardMyBookings);
        cardTrackBooking = findViewById(R.id.cardTrackBooking);
        cardProfile = findViewById(R.id.cardProfile);
        cardLogout = findViewById(R.id.cardLogout);
    }
    private void setupWelcome() {
        String name = prefManager.getUserName();
        tvWelcome.setText("Hello, " + (name != null ? name : "User") + "! 👋");
    }
    private void setupListeners() {
        cardSearchTruck.setOnClickListener(v -> {
            startActivity(new Intent(this, TruckSearchActivity.class));
        });
        cardBookTruck.setOnClickListener(v -> {
            startActivity(new Intent(this, BookingActivity.class));
        });
        cardMyBookings.setOnClickListener(v -> {
            startActivity(new Intent(this, MyBookingsActivity.class));
        });
        cardTrackBooking.setOnClickListener(v -> {
            Intent intent = new Intent(this, MyBookingsActivity.class);
            intent.putExtra("filter", "track");
            startActivity(intent);
        });
        cardProfile.setOnClickListener(v -> {
            showProfileDialog();
        });
        cardLogout.setOnClickListener(v -> showLogoutDialog());
    }
    private void loadDashboardData() {
        // Load Available Trucks
        firestoreHelper.getAvailableTrucks(new FirestoreHelper.ListCallback<Truck>() {
            @Override
            public void onSuccess(List<Truck> trucks) {
                tvAvailableTrucks.setText(String.valueOf(trucks.size()));
            }
            @Override
            public void onError(String error) {
                tvAvailableTrucks.setText("0");
            }
        });
        // Load My Bookings
        firestoreHelper.getBookingsByConsumer(consumerId, new FirestoreHelper.ListCallback<Booking>() {
            @Override
            public void onSuccess(List<Booking> bookings) {
                tvMyBookings.setText(String.valueOf(bookings.size()));
                int pending = 0, delivered = 0;
                for (Booking b : bookings) {
                    if (Constants.BOOKING_PENDING.equals(b.getStatus()) ||
                            Constants.BOOKING_CONFIRMED.equals(b.getStatus()) ||
                            Constants.BOOKING_IN_TRANSIT.equals(b.getStatus())) {
                        pending++;
                    }
                    if (Constants.BOOKING_DELIVERED.equals(b.getStatus())) {
                        delivered++;
                    }
                }
                tvPendingBookings.setText(pending + " Active");
                tvDeliveredBookings.setText(delivered + " Completed");
            }
            @Override
            public void onError(String error) {
                tvMyBookings.setText("0");
            }
        });
    }
    private void showProfileDialog() {
        String profile = "👤 Name: " + prefManager.getUserName() + "\n" +
                "📞 Phone: " + prefManager.getUserPhone() + "\n" +
                "📧 Email: " + prefManager.getUserEmail();
        new AlertDialog.Builder(this)
                .setTitle("My Profile")
                .setMessage(profile)
                .setPositiveButton("OK", null)
                .show();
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
