package com.example.trucker.activities.vendor;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;
import com.example.trucker.R;
import com.example.trucker.firebase.FirestoreHelper;
import com.example.trucker.models.Truck;
import com.example.trucker.utils.Constants;
import com.example.trucker.utils.SharedPrefManager;
import com.example.trucker.utils.ValidationUtils;
public class VendorAddTruckActivity extends AppCompatActivity {
    private TextInputEditText etTruckNumber, etCapacity, etPricePerKm;
    private TextInputEditText etDriverName, etDriverPhone, etDriverLicense;
    private TextInputEditText etRcNumber, etInsuranceExpiry, etCurrentLocation;
    private AutoCompleteTextView spinnerTruckType;
    private Button btnSave;
    private ProgressBar progressBar;
    private View btnBack;
    private FirestoreHelper firestoreHelper;
    private SharedPrefManager prefManager;
    private Truck editTruck = null; // For edit mode
    private String[] truckTypes = {"Mini Truck", "Medium Truck", "Large Truck", "Trailer"};
    private String[] truckTypeValues = {Constants.TRUCK_MINI, Constants.TRUCK_MEDIUM, Constants.TRUCK_LARGE, Constants.TRUCK_TRAILER};
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vendor_add_truck);
        initViews();
        firestoreHelper =FirestoreHelper.getInstance();
        prefManager = SharedPrefManager.getInstance(this);
        setupSpinner();
        setupListeners();
        // Check if edit mode
        if (getIntent().hasExtra(Constants.INTENT_TRUCK)) {
            editTruck = (Truck) getIntent().getSerializableExtra(Constants.INTENT_TRUCK);
            prefillData();
        }
    }
    private void initViews() {
        etTruckNumber = findViewById(R.id.etTruckNumber);
        etCapacity = findViewById(R.id.etCapacity);
        etPricePerKm = findViewById(R.id.etPricePerKm);
        etDriverName = findViewById(R.id.etDriverName);
        etDriverPhone = findViewById(R.id.etDriverPhone);
        etDriverLicense = findViewById(R.id.etDriverLicense);
        etRcNumber = findViewById(R.id.etRcNumber);
        etInsuranceExpiry = findViewById(R.id.etInsuranceExpiry);
        etCurrentLocation = findViewById(R.id.etCurrentLocation);
        spinnerTruckType = findViewById(R.id.spinnerTruckType);
        btnSave = findViewById(R.id.btnSave);
        progressBar = findViewById(R.id.progressBar);
        btnBack = findViewById(R.id.btnBack);
    }
    private void setupSpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, truckTypes);
        spinnerTruckType.setAdapter(adapter);
    }
    private void prefillData() {
        if (editTruck != null) {
            etTruckNumber.setText(editTruck.getTruckNumber());
            etCapacity.setText(String.valueOf(editTruck.getCapacityTons()));
            etPricePerKm.setText(String.valueOf(editTruck.getPricePerKm()));
            etDriverName.setText(editTruck.getDriverName());
            etDriverPhone.setText(editTruck.getDriverPhone());
            etDriverLicense.setText(editTruck.getDriverLicense());
            etRcNumber.setText(editTruck.getRcNumber());
            etInsuranceExpiry.setText(editTruck.getInsuranceExpiry());
            etCurrentLocation.setText(editTruck.getCurrentLocation());
            // Set truck type
            for (int i = 0; i < truckTypeValues.length; i++) {
                if (truckTypeValues[i].equals(editTruck.getTruckType())) {
                    spinnerTruckType.setText(truckTypes[i], false);
                    break;
                }
            }
            btnSave.setText("Update Truck");
        }
    }
    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());
        btnSave.setOnClickListener(v -> saveTruck());
    }
    private void saveTruck() {
        String truckNumber = etTruckNumber.getText().toString().trim().toUpperCase();
        String capacityStr = etCapacity.getText().toString().trim();
        String priceStr = etPricePerKm.getText().toString().trim();
        String driverName = etDriverName.getText().toString().trim();
        String driverPhone = etDriverPhone.getText().toString().trim();
        String driverLicense = etDriverLicense.getText().toString().trim();
        String rcNumber = etRcNumber.getText().toString().trim();
        String insuranceExpiry = etInsuranceExpiry.getText().toString().trim();
        String currentLocation = etCurrentLocation.getText().toString().trim();
        String truckTypeDisplay = spinnerTruckType.getText().toString().trim();
        // Validation
        if (!ValidationUtils.isValidTruckNumber(truckNumber)) {
            etTruckNumber.setError("Enter valid truck number (e.g., DL01AB1234)");
            etTruckNumber.requestFocus();
            return;
        }
        if (ValidationUtils.isEmpty(truckTypeDisplay)) {
            Toast.makeText(this, "Select truck type", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!ValidationUtils.isValidAmount(capacityStr)) {
            etCapacity.setError("Enter valid capacity");
            etCapacity.requestFocus();
            return;
        }
        if (!ValidationUtils.isValidAmount(priceStr)) {
            etPricePerKm.setError("Enter valid price");
            etPricePerKm.requestFocus();
            return;
        }
        if (!ValidationUtils.isValidName(driverName)) {
            etDriverName.setError("Enter driver name");
            etDriverName.requestFocus();
            return;
        }
        if (!ValidationUtils.isValidPhone(driverPhone)) {
            etDriverPhone.setError("Enter valid phone number");
            etDriverPhone.requestFocus();
            return;
        }
        // Get truck type value
        String truckType = Constants.TRUCK_MEDIUM;
        for (int i = 0; i < truckTypes.length; i++) {
            if (truckTypes[i].equals(truckTypeDisplay)) {
                truckType = truckTypeValues[i];
                break;
            }
        }
        showLoading(true);
        // Create or update truck
        Truck truck;
        if (editTruck != null) {
            truck = editTruck;
        } else {
            truck = new Truck();
            truck.setVendorId(prefManager.getUserId());
            truck.setVendorName(prefManager.getUserName());
            truck.setStatus(Constants.TRUCK_AVAILABLE);
            truck.setCreatedAt(System.currentTimeMillis());
        }
        truck.setTruckNumber(ValidationUtils.formatTruckNumber(truckNumber));
        truck.setTruckType(truckType);
        truck.setCapacityTons(Double.parseDouble(capacityStr));
        truck.setPricePerKm(Double.parseDouble(priceStr));
        truck.setDriverName(driverName);
        truck.setDriverPhone(driverPhone);
        truck.setDriverLicense(driverLicense);
        truck.setRcNumber(rcNumber);
        truck.setInsuranceExpiry(insuranceExpiry);
        truck.setCurrentLocation(currentLocation);
        firestoreHelper.saveTruck(truck, new FirestoreHelper.DataCallback<String>() {
            @Override
            public void onSuccess(String truckId) {
                showLoading(false);
                String msg = editTruck != null ? "Truck updated successfully!" : "Truck added successfully!";
                Toast.makeText(VendorAddTruckActivity.this, msg, Toast.LENGTH_SHORT).show();
                finish();
            }
            @Override
            public void onError(String error) {
                showLoading(false);
                Toast.makeText(VendorAddTruckActivity.this, error, Toast.LENGTH_LONG).show();
            }
        });
    }
    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        btnSave.setEnabled(!show);
    }
}
