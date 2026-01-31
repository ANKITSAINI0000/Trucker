package com.example.trucker.activities.vendor;
import android.content.Intent;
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
public class VendorBookingRequestsActivity extends AppCompatActivity implements BookingAdapter.OnBookingClickListener {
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
        setContentView(R.layout.activity_vendor_booking_requests);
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
        tvTitle.setText("Booking Requests");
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
        firestoreHelper.getBookingsByVendor(prefManager.getUserId(), new FirestoreHelper.ListCallback<Booking>() {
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
                Toast.makeText(VendorBookingRequestsActivity.this, error, Toast.LENGTH_SHORT).show();
            }
        });
    }
    @Override
    public void onBookingClick(Booking booking, int position) {
        showBookingOptions(booking);
    }
    private void showBookingOptions(Booking booking) {
        String[] options;
        switch (booking.getStatus()) {
            case Constants.BOOKING_PENDING:
                options = new String[]{"View Details", "Accept Booking", "Reject Booking"};
                break;
            case Constants.BOOKING_CONFIRMED:
                options = new String[]{"View Details", "Start Trip (In Transit)", "Generate Bilty"};
                break;
            case Constants.BOOKING_IN_TRANSIT:
                options = new String[]{"View Details", "Mark Delivered", "Generate Bilty"};
                break;
            default:
                options = new String[]{"View Details", "Generate Bilty"};
                break;
        }
        new AlertDialog.Builder(this)
                .setTitle(booking.getBookingNumber())
                .setItems(options, (dialog, which) -> {
                    switch (booking.getStatus()) {
                        case Constants.BOOKING_PENDING:
                            if (which == 0) showBookingDetails(booking);
                            else if (which == 1) updateStatus(booking, Constants.BOOKING_CONFIRMED);
                            else if (which == 2) updateStatus(booking, Constants.BOOKING_CANCELLED);
                            break;
                        case Constants.BOOKING_CONFIRMED:
                            if (which == 0) showBookingDetails(booking);
                            else if (which == 1) updateStatus(booking, Constants.BOOKING_IN_TRANSIT);
                            else if (which == 2) generateBilty(booking);
                            break;
                        case Constants.BOOKING_IN_TRANSIT:
                            if (which == 0) showBookingDetails(booking);
                            else if (which == 1) updateStatus(booking, Constants.BOOKING_DELIVERED);
                            else if (which == 2) generateBilty(booking);
                            break;
                        default:
                            if (which == 0) showBookingDetails(booking);
                            else if (which == 1) generateBilty(booking);
                            break;
                    }
                })
                .show();
    }
    private void showBookingDetails(Booking booking) {
        String details = "Booking: " + booking.getBookingNumber() + "\n\n" +
                "📍 From: " + booking.getPickupAddress() + "\n" +
                "📍 To: " + booking.getDropAddress() + "\n\n" +
                "👤 Customer: " + booking.getConsumerName() + "\n" +
                "📞 Phone: " + booking.getConsumerPhone() + "\n\n" +
                "📦 Goods: " + booking.getGoodsType() + "\n" +
                "⚖️ Weight: " + booking.getGoodsWeight() + " kg\n\n" +
                "💰 Amount: ₹" + booking.getTotalAmount() + "\n" +
                "📋 Status: " + booking.getStatus().toUpperCase();
        new AlertDialog.Builder(this)
                .setTitle("Booking Details")
                .setMessage(details)
                .setPositiveButton("OK", null)
                .show();
    }
    private void updateStatus(Booking booking, String status) {
        firestoreHelper.updateBookingStatus(booking.getId(), status, new FirestoreHelper.DataCallback<Boolean>() {
            @Override
            public void onSuccess(Boolean data) {
                String msg;
                switch (status) {
                    case Constants.BOOKING_CONFIRMED:
                        msg = "Booking accepted!";
                        break;
                    case Constants.BOOKING_CANCELLED:
                        msg = "Booking rejected!";
                        break;
                    case Constants.BOOKING_IN_TRANSIT:
                        msg = "Trip started!";
                        break;
                    case Constants.BOOKING_DELIVERED:
                        msg = "Marked as delivered!";
                        break;
                    default:
                        msg = "Status updated!";
                }
                Toast.makeText(VendorBookingRequestsActivity.this, msg, Toast.LENGTH_SHORT).show();
                loadBookings();
            }
            @Override
            public void onError(String error) {
                Toast.makeText(VendorBookingRequestsActivity.this, error, Toast.LENGTH_SHORT).show();
            }
        });
    }
    private void generateBilty(Booking booking) {
        Intent intent = new Intent(this, VendorBiltyGeneratorActivity.class);
        intent.putExtra(Constants.INTENT_BOOKING, booking);
        startActivity(intent);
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
