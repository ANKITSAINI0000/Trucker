package com.example.trucker.activities.consumer;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.trucker.R;
import com.example.trucker.adapters.BookingAdapter;
import com.example.trucker.firebase.FirestoreHelper;
import com.example.trucker.models.Booking;
import com.example.trucker.utils.Constants;
import com.example.trucker.utils.SharedPrefManager;
import java.util.ArrayList;
import java.util.List;
public class MyBookingsActivity extends AppCompatActivity implements BookingAdapter.OnBookingClickListener {
    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private TextView tvEmpty, tvTitle;
    private View btnBack;
    private BookingAdapter adapter;
    private List<Booking> bookingList;
    private FirestoreHelper firestoreHelper;
    private SharedPrefManager prefManager;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_bookings);
        initViews();
        firestoreHelper =FirestoreHelper.getInstance();
        prefManager = SharedPrefManager.getInstance(this);
        setupRecyclerView();
        loadBookings();
    }
    private void initViews() {
        recyclerView = findViewById(R.id.recyclerView);
        progressBar = findViewById(R.id.progressBar);
        tvEmpty = findViewById(R.id.tvEmpty);
        tvTitle = findViewById(R.id.tvTitle);
        btnBack = findViewById(R.id.btnBack);
        tvTitle.setText("My Bookings");
        btnBack.setOnClickListener(v -> finish());
    }
    private void setupRecyclerView() {
        bookingList = new ArrayList<>();
        adapter = new BookingAdapter(this, bookingList, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }
    private void loadBookings() {
        showLoading(true);
        firestoreHelper.getBookingsByConsumer(prefManager.getUserId(), new FirestoreHelper.ListCallback<Booking>() {
            @Override
            public void onSuccess(List<Booking> bookings) {
                showLoading(false);
                bookingList.clear();
                bookingList.addAll(bookings);
                adapter.notifyDataSetChanged();
                tvEmpty.setVisibility(bookings.isEmpty() ? View.VISIBLE : View.GONE);
            }
            @Override
            public void onError(String error) {
                showLoading(false);
                Toast.makeText(MyBookingsActivity.this, error, Toast.LENGTH_SHORT).show();
            }
        });
    }
    @Override
    public void onBookingClick(Booking booking, int position) {
        showBookingOptions(booking);
    }
    private void showBookingOptions(Booking booking) {
        List<String> optionsList = new ArrayList<>();
        optionsList.add("View Details");
        if (booking.getVendorId() != null) {
            optionsList.add("Call Vendor");
        }
        if (Constants.BOOKING_PENDING.equals(booking.getStatus())) {
            optionsList.add("Cancel Booking");
        }
        if (Constants.BOOKING_IN_TRANSIT.equals(booking.getStatus())) {
            optionsList.add("Track Shipment");
        }
        if (Constants.BOOKING_DELIVERED.equals(booking.getStatus())) {
            optionsList.add("View Bilty");
            optionsList.add("Rate & Review");
        }
        String[] options = optionsList.toArray(new String[0]);
        new AlertDialog.Builder(this)
                .setTitle(booking.getBookingNumber())
                .setItems(options, (dialog, which) -> {
                    String selected = options[which];
                    switch (selected) {
                        case "View Details":
                            showBookingDetails(booking);
                            break;
                        case "Call Vendor":
                            callVendor(booking);
                            break;
                        case "Cancel Booking":
                            confirmCancelBooking(booking);
                            break;
                        case "Track Shipment":
                            trackShipment(booking);
                            break;
                        case "View Bilty":
                            viewBilty(booking);
                            break;
                        case "Rate & Review":
                            showRatingDialog(booking);
                            break;
                    }
                })
                .show();
    }
    private void showBookingDetails(Booking booking) {
        String statusEmoji = getStatusEmoji(booking.getStatus());
        String details = "📋 Booking: " + booking.getBookingNumber() + "\n\n" +
                "📍 From: " + booking.getPickupAddress() + "\n" +
                "📍 To: " + booking.getDropAddress() + "\n\n" +
                "🚚 Truck: " + booking.getTruckNumber() + "\n" +
                "👤 Vendor: " + (booking.getVendorName() != null ? booking.getVendorName() : "N/A") + "\n\n" +
                "📦 Goods: " + booking.getGoodsType() + "\n" +
                "⚖️ Weight: " + booking.getGoodsWeight() + " kg\n\n" +
                "📅 Pickup Date: " + booking.getPickupDate() + "\n" +
                "💰 Amount: ₹" + booking.getTotalAmount() + "\n\n" +
                statusEmoji + " Status: " + booking.getStatus().toUpperCase();
        new AlertDialog.Builder(this)
                .setTitle("Booking Details")
                .setMessage(details)
                .setPositiveButton("OK", null)
                .show();
    }
    private String getStatusEmoji(String status) {
        if (status == null) return "📋";
        switch (status) {
            case Constants.BOOKING_PENDING: return "⏳";
            case Constants.BOOKING_CONFIRMED: return "✅";
            case Constants.BOOKING_IN_TRANSIT: return "🚚";
            case Constants.BOOKING_DELIVERED: return "📦";
            case Constants.BOOKING_CANCELLED: return "❌";
            default: return "📋";
        }
    }
    private void callVendor(Booking booking) {
        // In real app, get vendor phone from Firestore
        Toast.makeText(this, "Calling vendor...", Toast.LENGTH_SHORT).show();
        // Intent intent = new Intent(Intent.ACTION_DIAL);
        // intent.setData(Uri.parse("tel:" + vendorPhone));
        // startActivity(intent);
    }
    private void confirmCancelBooking(Booking booking) {
        new AlertDialog.Builder(this)
                .setTitle("Cancel Booking")
                .setMessage("Are you sure you want to cancel this booking?\n\n" +
                        "Booking: " + booking.getBookingNumber())
                .setPositiveButton("Yes, Cancel", (dialog, which) -> {
                    cancelBooking(booking);
                })
                .setNegativeButton("No", null)
                .show();
    }
    private void cancelBooking(Booking booking) {
        showLoading(true);
        firestoreHelper.updateBookingStatus(booking.getId(), Constants.BOOKING_CANCELLED,
                new FirestoreHelper.DataCallback<Boolean>() {
                    @Override
                    public void onSuccess(Boolean data) {
                        showLoading(false);
                        Toast.makeText(MyBookingsActivity.this, "Booking cancelled!", Toast.LENGTH_SHORT).show();
                        loadBookings();
                    }
                    @Override
                    public void onError(String error) {
                        showLoading(false);
                        Toast.makeText(MyBookingsActivity.this, error, Toast.LENGTH_SHORT).show();
                    }
                });
    }
    private void trackShipment(Booking booking) {
        String trackingInfo = "🚚 Tracking: " + booking.getBookingNumber() + "\n\n" +
                "📍 Current Status: IN TRANSIT\n\n" +
                "🚛 Truck: " + booking.getTruckNumber() + "\n" +
                "📍 From: " + booking.getPickupAddress() + "\n" +
                "📍 To: " + booking.getDropAddress() + "\n\n" +
                "📞 Contact driver for live location";
        new AlertDialog.Builder(this)
                .setTitle("Track Shipment")
                .setMessage(trackingInfo)
                .setPositiveButton("OK", null)
                .setNeutralButton("Call Driver", (dialog, which) -> {
                    // Call driver
                    Toast.makeText(this, "Calling driver...", Toast.LENGTH_SHORT).show();
                })
                .show();
    }
    private void viewBilty(Booking booking) {
        if (booking.getBiltyId() != null) {
            // Open bilty view
            Toast.makeText(this, "Loading bilty...", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Bilty not generated yet", Toast.LENGTH_SHORT).show();
        }
    }
    private void showRatingDialog(Booking booking) {
        new AlertDialog.Builder(this)
                .setTitle("Rate Your Experience")
                .setMessage("How was your experience with this delivery?")
                .setPositiveButton("⭐⭐⭐⭐⭐ Excellent", (dialog, which) -> {
                    Toast.makeText(this, "Thank you for your feedback!", Toast.LENGTH_SHORT).show();
                })
                .setNeutralButton("⭐⭐⭐ Average", (dialog, which) -> {
                    Toast.makeText(this, "Thank you for your feedback!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("⭐ Poor", (dialog, which) -> {
                    Toast.makeText(this, "We're sorry! We'll improve.", Toast.LENGTH_SHORT).show();
                })
                .show();
    }
    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
    }
    @Override
    protected void onResume() {
        super.onResume();
        loadBookings();
    }
}
