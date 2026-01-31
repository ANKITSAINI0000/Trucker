package com.example.trucker.activities.consumer;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;
import com.example.trucker.R;
import com.example.trucker.firebase.FirestoreHelper;
import com.example.trucker.models.Booking;
import com.example.trucker.models.Truck;
import com.example.trucker.utils.Constants;
import com.example.trucker.utils.DateUtils;
import com.example.trucker.utils.SharedPrefManager;
import com.example.trucker.utils.ValidationUtils;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
public class BookingActivity extends AppCompatActivity {
    private TextInputEditText etPickupAddress, etDropAddress, etPickupDate;
    private TextInputEditText etGoodsType, etGoodsWeight, etGoodsDescription, etRemarks;
    private AutoCompleteTextView spinnerTruck;
    private TextView tvEstimatedPrice, tvSelectedTruck;
    private Button btnBook;
    private ProgressBar progressBar;
    private View btnBack;
    private FirestoreHelper firestoreHelper;
    private SharedPrefManager prefManager;
    private List<Truck> availableTrucks;
    private Truck selectedTruck;
    private String[] goodsTypes = {"Electronics", "Furniture", "Machinery", "Food Items", "Clothes", "Construction Material", "Others"};
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking);
        initViews();
        firestoreHelper =FirestoreHelper.getInstance();
        prefManager = SharedPrefManager.getInstance(this);
        availableTrucks = new ArrayList<>();
        setupListeners();
        loadAvailableTrucks();
        // Check if truck passed from details
        if (getIntent().hasExtra(Constants.INTENT_TRUCK)) {
            selectedTruck = (Truck) getIntent().getSerializableExtra(Constants.INTENT_TRUCK);
            if (selectedTruck != null) {
                tvSelectedTruck.setText("Selected: " + selectedTruck.getTruckNumber());
                tvSelectedTruck.setVisibility(View.VISIBLE);
                updateEstimatedPrice();
            }
        }
    }
    private void initViews() {
        etPickupAddress = findViewById(R.id.etPickupAddress);
        etDropAddress = findViewById(R.id.etDropAddress);
        etPickupDate = findViewById(R.id.etPickupDate);
        etGoodsType = findViewById(R.id.etGoodsType);
        etGoodsWeight = findViewById(R.id.etGoodsWeight);
        etGoodsDescription = findViewById(R.id.etGoodsDescription);
        etRemarks = findViewById(R.id.etRemarks);
        spinnerTruck = findViewById(R.id.spinnerTruck);
        tvEstimatedPrice = findViewById(R.id.tvEstimatedPrice);
        tvSelectedTruck = findViewById(R.id.tvSelectedTruck);
        btnBook = findViewById(R.id.btnBook);
        progressBar = findViewById(R.id.progressBar);
        btnBack = findViewById(R.id.btnBack);
        // Setup goods type dropdown
        ArrayAdapter<String> goodsAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, goodsTypes);
        ((AutoCompleteTextView) findViewById(R.id.spinnerGoodsType)).setAdapter(goodsAdapter);
    }
    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());
        // Date picker
        etPickupDate.setOnClickListener(v -> showDatePicker());
        // Truck selection
        spinnerTruck.setOnItemClickListener((parent, view, position, id) -> {
            if (position < availableTrucks.size()) {
                selectedTruck = availableTrucks.get(position);
                tvSelectedTruck.setText("Selected: " + selectedTruck.getTruckNumber() +
                        " - ₹" + selectedTruck.getPricePerKm() + "/km");
                tvSelectedTruck.setVisibility(View.VISIBLE);
                updateEstimatedPrice();
            }
        });
        btnBook.setOnClickListener(v -> createBooking());
    }
    private void showDatePicker() {
        Calendar cal = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            String date = String.format("%02d-%02d-%d", dayOfMonth, month + 1, year);
            etPickupDate.setText(date);
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH));
        dialog.getDatePicker().setMinDate(System.currentTimeMillis());
        dialog.show();
    }
    private void loadAvailableTrucks() {
        firestoreHelper.getAvailableTrucks(new FirestoreHelper.ListCallback<Truck>() {
            @Override
            public void onSuccess(List<Truck> trucks) {
                availableTrucks.clear();
                availableTrucks.addAll(trucks);
                List<String> truckNames = new ArrayList<>();
                for (Truck t : trucks) {
                    truckNames.add(t.getTruckNumber() + " - " + t.getTruckType() + " (₹" + t.getPricePerKm() + "/km)");
                }
                ArrayAdapter<String> adapter = new ArrayAdapter<>(BookingActivity.this,
                        android.R.layout.simple_dropdown_item_1line, truckNames);
                spinnerTruck.setAdapter(adapter);
            }
            @Override
            public void onError(String error) {
                Toast.makeText(BookingActivity.this, "Failed to load trucks", Toast.LENGTH_SHORT).show();
            }
        });
    }
    private void updateEstimatedPrice() {
        if (selectedTruck != null) {
            // Dummy calculation - in real app, calculate based on distance
            double estimatedKm = 100; // Placeholder
            double price = selectedTruck.getPricePerKm() * estimatedKm;
            tvEstimatedPrice.setText("Estimated: ₹" + String.format("%.0f", price) + " (for ~100 km)");
            tvEstimatedPrice.setVisibility(View.VISIBLE);
        }
    }
    private void createBooking() {
        String pickupAddress = etPickupAddress.getText().toString().trim();
        String dropAddress = etDropAddress.getText().toString().trim();
        String pickupDate = etPickupDate.getText().toString().trim();
        String goodsType = ((AutoCompleteTextView) findViewById(R.id.spinnerGoodsType)).getText().toString().trim();
        String goodsWeightStr = etGoodsWeight.getText().toString().trim();
        String goodsDescription = etGoodsDescription.getText().toString().trim();
        String remarks = etRemarks.getText().toString().trim();
        // Validation
        if (ValidationUtils.isEmpty(pickupAddress)) {
            etPickupAddress.setError("Enter pickup address");
            etPickupAddress.requestFocus();
            return;
        }
        if (ValidationUtils.isEmpty(dropAddress)) {
            etDropAddress.setError("Enter drop address");
            etDropAddress.requestFocus();
            return;
        }
        if (ValidationUtils.isEmpty(pickupDate)) {
            etPickupDate.setError("Select pickup date");
            etPickupDate.requestFocus();
            return;
        }
        if (selectedTruck == null) {
            Toast.makeText(this, "Please select a truck", Toast.LENGTH_SHORT).show();
            return;
        }
        if (ValidationUtils.isEmpty(goodsType)) {
            Toast.makeText(this, "Select goods type", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!ValidationUtils.isValidAmount(goodsWeightStr)) {
            etGoodsWeight.setError("Enter valid weight");
            etGoodsWeight.requestFocus();
            return;
        }
        showLoading(true);
        // Create booking
        Booking booking = new Booking();
        booking.setBookingNumber(Booking.generateBookingNumber());
        booking.setConsumerId(prefManager.getUserId());
        booking.setConsumerName(prefManager.getUserName());
        booking.setConsumerPhone(prefManager.getUserPhone());
        booking.setVendorId(selectedTruck.getVendorId());
        booking.setVendorName(selectedTruck.getVendorName());
        booking.setTruckId(selectedTruck.getId());
        booking.setTruckNumber(selectedTruck.getTruckNumber());
        booking.setPickupAddress(pickupAddress);
        booking.setDropAddress(dropAddress);
        booking.setPickupDate(pickupDate);
        booking.setBookingDate(DateUtils.getCurrentDate());
        booking.setGoodsType(goodsType);
        booking.setGoodsWeight(Double.parseDouble(goodsWeightStr));
        booking.setGoodsDescription(goodsDescription);
        booking.setRemarks(remarks);
        booking.setStatus(Constants.BOOKING_PENDING);
        booking.setPaymentStatus(Constants.PAYMENT_PENDING);
        // Calculate estimated amount
        double estimatedKm = 100; // Placeholder
        booking.setDistanceKm(estimatedKm);
        booking.setTotalAmount(selectedTruck.getPricePerKm() * estimatedKm);
        booking.setCreatedAt(System.currentTimeMillis());
        firestoreHelper.saveBooking(booking, new FirestoreHelper.DataCallback<String>() {
            @Override
            public void onSuccess(String bookingId) {
                showLoading(false);
                showBookingSuccess(booking);
            }
            @Override
            public void onError(String error) {
                showLoading(false);
                Toast.makeText(BookingActivity.this, error, Toast.LENGTH_LONG).show();
            }
        });
    }
    private void showBookingSuccess(Booking booking) {
        new AlertDialog.Builder(this)
                .setTitle("🎉 Booking Successful!")
                .setMessage("Your booking has been placed!\n\n" +
                        "Booking ID: " + booking.getBookingNumber() + "\n\n" +
                        "The vendor will contact you soon to confirm.")
                .setPositiveButton("View My Bookings", (dialog, which) -> {
                    startActivity(new android.content.Intent(this, MyBookingsActivity.class));
                    finish();
                })
                .setNegativeButton("Done", (dialog, which) -> finish())
                .setCancelable(false)
                .show();
    }
    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        btnBook.setEnabled(!show);
    }
}
