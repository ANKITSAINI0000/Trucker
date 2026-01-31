package com.example.trucker.activities.consumer;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.trucker.R;
import com.example.trucker.models.Truck;
import com.example.trucker.utils.Constants;
public class TruckDetailsActivity extends AppCompatActivity {
    private TextView tvTruckNumber, tvTruckType, tvCapacity, tvPricePerKm;
    private TextView tvDriverName, tvDriverPhone, tvDriverLicense;
    private TextView tvRcNumber, tvInsuranceExpiry, tvCurrentLocation, tvStatus;
    private Button btnBook, btnCallDriver;
    private View btnBack;
    private Truck truck;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_truck_details);
        truck = (Truck) getIntent().getSerializableExtra(Constants.INTENT_TRUCK);
        if (truck == null) {
            finish();
            return;
        }
        initViews();
        displayTruckDetails();
        setupListeners();
    }
    private void initViews() {
        tvTruckNumber = findViewById(R.id.tvTruckNumber);
        tvTruckType = findViewById(R.id.tvTruckType);
        tvCapacity = findViewById(R.id.tvCapacity);
        tvPricePerKm = findViewById(R.id.tvPricePerKm);
        tvDriverName = findViewById(R.id.tvDriverName);
        tvDriverPhone = findViewById(R.id.tvDriverPhone);
        tvDriverLicense = findViewById(R.id.tvDriverLicense);
        tvRcNumber = findViewById(R.id.tvRcNumber);
        tvInsuranceExpiry = findViewById(R.id.tvInsuranceExpiry);
        tvCurrentLocation = findViewById(R.id.tvCurrentLocation);
        tvStatus = findViewById(R.id.tvStatus);
        btnBook = findViewById(R.id.btnBook);
        btnCallDriver = findViewById(R.id.btnCallDriver);
        btnBack = findViewById(R.id.btnBack);
    }
    private void displayTruckDetails() {
        tvTruckNumber.setText(truck.getTruckNumber());
        tvTruckType.setText(getTruckTypeDisplay(truck.getTruckType()));
        tvCapacity.setText(truck.getCapacityTons() + " Ton");
        tvPricePerKm.setText("₹" + truck.getPricePerKm() + "/km");
        tvDriverName.setText(truck.getDriverName() != null ? truck.getDriverName() : "N/A");
        tvDriverPhone.setText(truck.getDriverPhone() != null ? truck.getDriverPhone() : "N/A");
        tvDriverLicense.setText(truck.getDriverLicense() != null ? truck.getDriverLicense() : "N/A");
        tvRcNumber.setText(truck.getRcNumber() != null ? truck.getRcNumber() : "N/A");
        tvInsuranceExpiry.setText(truck.getInsuranceExpiry() != null ? truck.getInsuranceExpiry() : "N/A");
        tvCurrentLocation.setText(truck.getCurrentLocation() != null ? truck.getCurrentLocation() : "N/A");
        tvStatus.setText(truck.getStatus().toUpperCase());
        // Set status color
        if (Constants.TRUCK_AVAILABLE.equals(truck.getStatus())) {
            tvStatus.setTextColor(getResources().getColor(R.color.status_available));
            btnBook.setEnabled(true);
        } else {
            tvStatus.setTextColor(getResources().getColor(R.color.status_booked));
            btnBook.setEnabled(false);
            btnBook.setText("Not Available");
        }
    }
    private String getTruckTypeDisplay(String type) {
        if (type == null) return "Unknown";
        switch (type) {
            case Constants.TRUCK_MINI: return "🚛 Mini Truck (1-2 Ton)";
            case Constants.TRUCK_MEDIUM: return "🚚 Medium Truck (3-5 Ton)";
            case Constants.TRUCK_LARGE: return "🚛 Large Truck (8-10 Ton)";
            case Constants.TRUCK_TRAILER: return "🚛 Trailer (15+ Ton)";
            default: return type;
        }
    }
    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());
        btnBook.setOnClickListener(v -> {
            Intent intent = new Intent(this, BookingActivity.class);
            intent.putExtra(Constants.INTENT_TRUCK, truck);
            startActivity(intent);
        });
        btnCallDriver.setOnClickListener(v -> {
            if (truck.getDriverPhone() != null && !truck.getDriverPhone().isEmpty()) {
                Intent intent = new Intent(Intent.ACTION_DIAL);
                intent.setData(Uri.parse("tel:" + truck.getDriverPhone()));
                startActivity(intent);
            }
        });
    }
}
