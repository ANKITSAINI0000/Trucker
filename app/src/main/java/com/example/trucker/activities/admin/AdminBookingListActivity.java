package com.example.trucker.activities.admin;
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
import java.util.ArrayList;
import java.util.List;
public class AdminBookingListActivity extends AppCompatActivity implements BookingAdapter.OnBookingClickListener {
    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private TextView tvEmpty, tvTitle;
    private View btnBack;
    private BookingAdapter adapter;
    private List<Booking> bookingList;
    private FirestoreHelper firestoreHelper;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_booking_list);
        initViews();
        firestoreHelper = FirestoreHelper.getInstance(); // ✅ FIXED
        setupRecyclerView();
        loadBookings();
    }
    private void initViews() {
        recyclerView = findViewById(R.id.recyclerView);
        progressBar = findViewById(R.id.progressBar);
        tvEmpty = findViewById(R.id.tvEmpty);
        tvTitle = findViewById(R.id.tvTitle);
        btnBack = findViewById(R.id.btnBack);
        tvTitle.setText("All Bookings");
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
        firestoreHelper.getAllBookings(new FirestoreHelper.ListCallback<Booking>() {
            @Override
            public void onSuccess(List<Booking> bookings) {
                showLoading(false);
                bookingList.clear();
                bookingList.addAll(bookings);
                adapter.notifyDataSetChanged();
                tvEmpty.setVisibility(bookings.isEmpty() ? View.VISIBLE : View.GONE);
            }
            @Override
            public void onFailure(String error) { // ✅ FIXED: onError → onFailure
                showLoading(false);
                Toast.makeText(AdminBookingListActivity.this, error, Toast.LENGTH_SHORT).show();
            }
        });
    }
    @Override
    public void onBookingClick(Booking booking, int position) {
        showBookingOptions(booking);
    }
    private void showBookingOptions(Booking booking) {
        String[] options = {"View Details", "Mark Confirmed", "Mark In Transit", "Mark Delivered", "Cancel Booking"};
        new AlertDialog.Builder(this)
                .setTitle(booking.getBookingNumber()) // ✅ FIXED: getBookingId → getBookingNumber
                .setItems(options, (dialog, which) -> {
                    switch (which) {
                        case 0:
                            showBookingDetails(booking);
                            break;
                        case 1:
                            updateBookingStatus(booking, Constants.BOOKING_CONFIRMED);
                            break;
                        case 2:
                            updateBookingStatus(booking, Constants.BOOKING_IN_TRANSIT);
                            break;
                        case 3:
                            updateBookingStatus(booking, Constants.BOOKING_DELIVERED);
                            break;
                        case 4:
                            updateBookingStatus(booking, Constants.BOOKING_CANCELLED);
                            break;
                    }
                })
                .show();
    }
    private void showBookingDetails(Booking booking) {
        String details = "Booking: " + booking.getBookingNumber() + "\n\n" + // ✅ FIXED
                "From: " + booking.getPickupAddress() + "\n" + // ✅ FIXED: getFromAddress → getPickupAddress
                "To: " + booking.getDropAddress() + "\n\n" + // ✅ FIXED: getToAddress → getDropAddress
                "Customer: " + booking.getConsumerName() + "\n" +
                "Phone: " + booking.getConsumerPhone() + "\n\n" +
                "Goods: " + booking.getGoodsType() + "\n" +
                "Weight: " + booking.getGoodsWeight() + " kg\n\n" +
                "Amount: ₹" + booking.getTotalAmount() + "\n" + // ✅ FIXED: getFinalPrice → getTotalAmount
                "Status: " + booking.getStatus();
        new AlertDialog.Builder(this)
                .setTitle("Booking Details")
                .setMessage(details)
                .setPositiveButton("OK", null)
                .show();
    }
    private void updateBookingStatus(Booking booking, String status) {
        firestoreHelper.updateBookingStatus(booking.getId(), status, new FirestoreHelper.DataCallback<Boolean>() { // ✅ FIXED: getBookingId → getId
            @Override
            public void onSuccess(Boolean data) {
                Toast.makeText(AdminBookingListActivity.this, "Status updated!", Toast.LENGTH_SHORT).show();
                loadBookings();
            }
            @Override
            public void onFailure(String error) { // ✅ FIXED: onError → onFailure
                Toast.makeText(AdminBookingListActivity.this, error, Toast.LENGTH_SHORT).show();
            }
        });
    }
    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
    }
}
