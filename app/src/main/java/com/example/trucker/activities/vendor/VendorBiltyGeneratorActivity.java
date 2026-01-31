package com.example.trucker.activities.vendor;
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
import com.example.trucker.models.Bilty;
import com.example.trucker.models.Booking;
import com.example.trucker.models.Truck;
import com.example.trucker.utils.Constants;
import com.example.trucker.utils.DateUtils;
import com.example.trucker.utils.SharedPrefManager;
import com.example.trucker.utils.ValidationUtils;
import java.util.ArrayList;
import java.util.List;
public class VendorBiltyGeneratorActivity extends AppCompatActivity {
    // Consigner Details
    private TextInputEditText etConsignerName, etConsignerAddress, etConsignerGST, etConsignerPhone;
    // Consignee Details
    private TextInputEditText etConsigneeName, etConsigneeAddress, etConsigneeGST, etConsigneePhone;
    // Route Details
    private TextInputEditText etFromLocation, etToLocation;
    // Truck & Driver Details
    private AutoCompleteTextView spinnerTruck;
    private TextInputEditText etDriverName, etDriverPhone, etDriverLicense;
    // Goods Details
    private TextInputEditText etGoodsDescription, etNumberOfPackages, etActualWeight;
    private TextInputEditText etChargedWeight, etGoodsValue, etPackagingType;
    // Charges
    private TextInputEditText etFreightAmount, etLoadingCharges, etUnloadingCharges;
    private TextInputEditText etGstAmount, etOtherCharges, etAdvanceAmount;
    private TextView tvTotalAmount, tvBalanceAmount;
    // Payment Mode
    private AutoCompleteTextView spinnerPaymentMode;
    // Others
    private TextInputEditText etDeliveryTerms, etRemarks;
    private Button btnGenerateBilty, btnPreview;
    private ProgressBar progressBar;
    private View btnBack;
    private TextView tvTitle;
    private FirestoreHelper firestoreHelper;
    private SharedPrefManager prefManager;
    private List<Truck> truckList;
    private Truck selectedTruck;
    private Booking linkedBooking;
    private String[] paymentModes = {"To Pay", "Paid", "To Be Billed"};
    private String[] paymentModeValues = {Constants.PAY_TO_PAY, Constants.PAY_PAID, Constants.PAY_TO_BE_BILLED};
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vendor_bilty_generator);
        initViews();
        firestoreHelper =FirestoreHelper.getInstance();
        prefManager = SharedPrefManager.getInstance(this);
        truckList = new ArrayList<>();
        setupSpinners();
        setupListeners();
        loadTrucks();
        // Check if linked to booking
        if (getIntent().hasExtra(Constants.INTENT_BOOKING)) {
            linkedBooking = (Booking) getIntent().getSerializableExtra(Constants.INTENT_BOOKING);
            prefillFromBooking();
        }
    }
    private void initViews() {
        // Consigner
        etConsignerName = findViewById(R.id.etConsignerName);
        etConsignerAddress = findViewById(R.id.etConsignerAddress);
        etConsignerGST = findViewById(R.id.etConsignerGST);
        etConsignerPhone = findViewById(R.id.etConsignerPhone);
        // Consignee
        etConsigneeName = findViewById(R.id.etConsigneeName);
        etConsigneeAddress = findViewById(R.id.etConsigneeAddress);
        etConsigneeGST = findViewById(R.id.etConsigneeGST);
        etConsigneePhone = findViewById(R.id.etConsigneePhone);
        // Route
        etFromLocation = findViewById(R.id.etFromLocation);
        etToLocation = findViewById(R.id.etToLocation);
        // Truck & Driver
        spinnerTruck = findViewById(R.id.spinnerTruck);
        etDriverName = findViewById(R.id.etDriverName);
        etDriverPhone = findViewById(R.id.etDriverPhone);
        etDriverLicense = findViewById(R.id.etDriverLicense);
        // Goods
        etGoodsDescription = findViewById(R.id.etGoodsDescription);
        etNumberOfPackages = findViewById(R.id.etNumberOfPackages);
        etActualWeight = findViewById(R.id.etActualWeight);
        etChargedWeight = findViewById(R.id.etChargedWeight);
        etGoodsValue = findViewById(R.id.etGoodsValue);
        etPackagingType = findViewById(R.id.etPackagingType);
        // Charges
        etFreightAmount = findViewById(R.id.etFreightAmount);
        etLoadingCharges = findViewById(R.id.etLoadingCharges);
        etUnloadingCharges = findViewById(R.id.etUnloadingCharges);
        etGstAmount = findViewById(R.id.etGstAmount);
        etOtherCharges = findViewById(R.id.etOtherCharges);
        etAdvanceAmount = findViewById(R.id.etAdvanceAmount);
        tvTotalAmount = findViewById(R.id.tvTotalAmount);
        tvBalanceAmount = findViewById(R.id.tvBalanceAmount);
        // Payment Mode
        spinnerPaymentMode = findViewById(R.id.spinnerPaymentMode);
        // Others
        etDeliveryTerms = findViewById(R.id.etDeliveryTerms);
        etRemarks = findViewById(R.id.etRemarks);
        btnGenerateBilty = findViewById(R.id.btnGenerateBilty);
        btnPreview = findViewById(R.id.btnPreview);
        progressBar = findViewById(R.id.progressBar);
        btnBack = findViewById(R.id.btnBack);
        tvTitle = findViewById(R.id.tvTitle);
        tvTitle.setText("Generate Bilty");
    }
    private void setupSpinners() {
        // Payment Mode Spinner
        ArrayAdapter<String> paymentAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, paymentModes);
        spinnerPaymentMode.setAdapter(paymentAdapter);
        spinnerPaymentMode.setText(paymentModes[0], false);
    }
    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());
        // Truck selection
        spinnerTruck.setOnItemClickListener((parent, view, position, id) -> {
            if (position < truckList.size()) {
                selectedTruck = truckList.get(position);
                fillTruckDetails();
            }
        });
        // Calculate total on charge change
        View.OnFocusChangeListener chargeListener = (v, hasFocus) -> {
            if (!hasFocus) calculateTotal();
        };
        etFreightAmount.setOnFocusChangeListener(chargeListener);
        etLoadingCharges.setOnFocusChangeListener(chargeListener);
        etUnloadingCharges.setOnFocusChangeListener(chargeListener);
        etGstAmount.setOnFocusChangeListener(chargeListener);
        etOtherCharges.setOnFocusChangeListener(chargeListener);
        etAdvanceAmount.setOnFocusChangeListener(chargeListener);
        btnPreview.setOnClickListener(v -> showPreview());
        btnGenerateBilty.setOnClickListener(v -> generateBilty());
    }
    private void loadTrucks() {
        firestoreHelper.getTrucksByVendor(prefManager.getUserId(), new FirestoreHelper.ListCallback<Truck>() {
            @Override
            public void onSuccess(List<Truck> trucks) {
                truckList.clear();
                truckList.addAll(trucks);
                List<String> truckNames = new ArrayList<>();
                for (Truck t : trucks) {
                    truckNames.add(t.getTruckNumber() + " - " + t.getTruckType());
                }
                ArrayAdapter<String> adapter = new ArrayAdapter<>(VendorBiltyGeneratorActivity.this,
                        android.R.layout.simple_dropdown_item_1line, truckNames);
                spinnerTruck.setAdapter(adapter);
            }
            @Override
            public void onError(String error) {
                Toast.makeText(VendorBiltyGeneratorActivity.this, "Failed to load trucks", Toast.LENGTH_SHORT).show();
            }
        });
    }
    private void prefillFromBooking() {
        if (linkedBooking == null) return;
        // Consigner (Customer who booked)
        etConsignerName.setText(linkedBooking.getConsumerName());
        etConsignerPhone.setText(linkedBooking.getConsumerPhone());
        // Route
        etFromLocation.setText(linkedBooking.getPickupAddress());
        etToLocation.setText(linkedBooking.getDropAddress());
        // Goods
        etGoodsDescription.setText(linkedBooking.getGoodsType());
        if (linkedBooking.getGoodsWeight() > 0) {
            etActualWeight.setText(String.valueOf(linkedBooking.getGoodsWeight()));
            etChargedWeight.setText(String.valueOf(linkedBooking.getGoodsWeight()));
        }
        // Amount
        if (linkedBooking.getTotalAmount() > 0) {
            etFreightAmount.setText(String.valueOf(linkedBooking.getTotalAmount()));
            calculateTotal();
        }
        // Find and select the truck
        if (linkedBooking.getTruckNumber() != null) {
            for (int i = 0; i < truckList.size(); i++) {
                if (truckList.get(i).getTruckNumber().equals(linkedBooking.getTruckNumber())) {
                    selectedTruck = truckList.get(i);
                    spinnerTruck.setText(selectedTruck.getTruckNumber() + " - " + selectedTruck.getTruckType(), false);
                    fillTruckDetails();
                    break;
                }
            }
        }
    }
    private void fillTruckDetails() {
        if (selectedTruck == null) return;
        etDriverName.setText(selectedTruck.getDriverName());
        etDriverPhone.setText(selectedTruck.getDriverPhone());
        etDriverLicense.setText(selectedTruck.getDriverLicense());
    }
    private void calculateTotal() {
        double freight = parseDouble(etFreightAmount.getText().toString());
        double loading = parseDouble(etLoadingCharges.getText().toString());
        double unloading = parseDouble(etUnloadingCharges.getText().toString());
        double gst = parseDouble(etGstAmount.getText().toString());
        double other = parseDouble(etOtherCharges.getText().toString());
        double advance = parseDouble(etAdvanceAmount.getText().toString());
        double total = freight + loading + unloading + gst + other;
        double balance = total - advance;
        tvTotalAmount.setText("Total: ₹" + String.format("%.2f", total));
        tvBalanceAmount.setText("Balance: ₹" + String.format("%.2f", balance));
    }
    private double parseDouble(String value) {
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
    private void showPreview() {
        if (!validateInputs()) return;
        Bilty bilty = createBiltyObject();
        String preview = "═══════════════════════════════\n" +
                "         🚚 TRANSPORT BILTY\n" +
                "═══════════════════════════════\n\n" +
                "📋 Bilty No: " + bilty.getBiltyNumber() + "\n" +
                "📅 Date: " + bilty.getBiltyDate() + "\n\n" +
                "───────────────────────────────\n" +
                "📦 CONSIGNER (From)\n" +
                "───────────────────────────────\n" +
                "Name: " + bilty.getConsignerName() + "\n" +
                "Address: " + bilty.getConsignerAddress() + "\n" +
                "GST: " + (bilty.getConsignerGST() != null ? bilty.getConsignerGST() : "N/A") + "\n" +
                "Phone: " + bilty.getConsignerPhone() + "\n\n" +
                "───────────────────────────────\n" +
                "📦 CONSIGNEE (To)\n" +
                "───────────────────────────────\n" +
                "Name: " + bilty.getConsigneeName() + "\n" +
                "Address: " + bilty.getConsigneeAddress() + "\n" +
                "GST: " + (bilty.getConsigneeGST() != null ? bilty.getConsigneeGST() : "N/A") + "\n" +
                "Phone: " + bilty.getConsigneePhone() + "\n\n" +
                "───────────────────────────────\n" +
                "🚛 TRUCK DETAILS\n" +
                "───────────────────────────────\n" +
                "Truck No: " + bilty.getTruckNumber() + "\n" +
                "Driver: " + bilty.getDriverName() + "\n" +
                "Phone: " + bilty.getDriverPhone() + "\n" +
                "License: " + bilty.getDriverLicense() + "\n\n" +
                "───────────────────────────────\n" +
                "📍 ROUTE\n" +
                "───────────────────────────────\n" +
                "From: " + bilty.getFromLocation() + "\n" +
                "To: " + bilty.getToLocation() + "\n\n" +
                "───────────────────────────────\n" +
                "📦 GOODS DETAILS\n" +
                "───────────────────────────────\n" +
                "Description: " + bilty.getGoodsDescription() + "\n" +
                "Packages: " + bilty.getNumberOfPackages() + "\n" +
                "Weight: " + bilty.getActualWeight() + " Kg\n" +
                "Value: ₹" + bilty.getGoodsValue() + "\n\n" +
                "───────────────────────────────\n" +
                "💰 CHARGES\n" +
                "───────────────────────────────\n" +
                "Freight: ₹" + bilty.getFreightAmount() + "\n" +
                "Loading: ₹" + bilty.getLoadingCharges() + "\n" +
                "Unloading: ₹" + bilty.getUnloadingCharges() + "\n" +
                "GST: ₹" + bilty.getGstAmount() + "\n" +
                "Other: ₹" + bilty.getOtherCharges() + "\n" +
                "───────────────────────────────\n" +
                "TOTAL: ₹" + bilty.getTotalAmount() + "\n" +
                "Advance: ₹" + bilty.getAdvanceAmount() + "\n" +
                "BALANCE: ₹" + bilty.getBalanceAmount() + "\n" +
                "Payment: " + bilty.getPaymentMode() + "\n" +
                "═══════════════════════════════";
        new AlertDialog.Builder(this)
                .setTitle("Bilty Preview")
                .setMessage(preview)
                .setPositiveButton("Generate", (dialog, which) -> generateBilty())
                .setNegativeButton("Edit", null)
                .show();
    }
    private boolean validateInputs() {
        // Consigner validation
        if (ValidationUtils.isEmpty(etConsignerName.getText().toString())) {
            etConsignerName.setError("Enter consigner name");
            etConsignerName.requestFocus();
            return false;
        }
        if (ValidationUtils.isEmpty(etConsignerAddress.getText().toString())) {
            etConsignerAddress.setError("Enter consigner address");
            etConsignerAddress.requestFocus();
            return false;
        }
        if (ValidationUtils.isEmpty(etConsignerPhone.getText().toString())) {
            etConsignerPhone.setError("Enter consigner phone");
            etConsignerPhone.requestFocus();
            return false;
        }
        // Consignee validation
        if (ValidationUtils.isEmpty(etConsigneeName.getText().toString())) {
            etConsigneeName.setError("Enter consignee name");
            etConsigneeName.requestFocus();
            return false;
        }
        if (ValidationUtils.isEmpty(etConsigneeAddress.getText().toString())) {
            etConsigneeAddress.setError("Enter consignee address");
            etConsigneeAddress.requestFocus();
            return false;
        }
        if (ValidationUtils.isEmpty(etConsigneePhone.getText().toString())) {
            etConsigneePhone.setError("Enter consignee phone");
            etConsigneePhone.requestFocus();
            return false;
        }
        // Route validation
        if (ValidationUtils.isEmpty(etFromLocation.getText().toString())) {
            etFromLocation.setError("Enter from location");
            etFromLocation.requestFocus();
            return false;
        }
        if (ValidationUtils.isEmpty(etToLocation.getText().toString())) {
            etToLocation.setError("Enter to location");
            etToLocation.requestFocus();
            return false;
        }
        // Truck validation
        if (selectedTruck == null) {
            Toast.makeText(this, "Please select a truck", Toast.LENGTH_SHORT).show();
            return false;
        }
        // Goods validation
        if (ValidationUtils.isEmpty(etGoodsDescription.getText().toString())) {
            etGoodsDescription.setError("Enter goods description");
            etGoodsDescription.requestFocus();
            return false;
        }
        if (ValidationUtils.isEmpty(etActualWeight.getText().toString())) {
            etActualWeight.setError("Enter weight");
            etActualWeight.requestFocus();
            return false;
        }
        // Charges validation
        if (ValidationUtils.isEmpty(etFreightAmount.getText().toString())) {
            etFreightAmount.setError("Enter freight amount");
            etFreightAmount.requestFocus();
            return false;
        }
        return true;
    }
    private Bilty createBiltyObject() {
        Bilty bilty = new Bilty();
        // Generate bilty number
        bilty.setBiltyNumber(Bilty.generateBiltyNumber());
        bilty.setBiltyDate(DateUtils.getBiltyDate());
        bilty.setVendorId(prefManager.getUserId());
        // Link to booking if exists
        if (linkedBooking != null) {
            bilty.setBookingId(linkedBooking.getId());
        }
        // Consigner
        bilty.setConsignerName(etConsignerName.getText().toString().trim());
        bilty.setConsignerAddress(etConsignerAddress.getText().toString().trim());
        bilty.setConsignerGST(etConsignerGST.getText().toString().trim().toUpperCase());
        bilty.setConsignerPhone(etConsignerPhone.getText().toString().trim());
        // Consignee
        bilty.setConsigneeName(etConsigneeName.getText().toString().trim());
        bilty.setConsigneeAddress(etConsigneeAddress.getText().toString().trim());
        bilty.setConsigneeGST(etConsigneeGST.getText().toString().trim().toUpperCase());
        bilty.setConsigneePhone(etConsigneePhone.getText().toString().trim());
        // Route
        bilty.setFromLocation(etFromLocation.getText().toString().trim());
        bilty.setToLocation(etToLocation.getText().toString().trim());
        // Truck & Driver
        bilty.setTruckNumber(selectedTruck.getTruckNumber());
        bilty.setDriverName(etDriverName.getText().toString().trim());
        bilty.setDriverPhone(etDriverPhone.getText().toString().trim());
        bilty.setDriverLicense(etDriverLicense.getText().toString().trim());
        // Goods
        bilty.setGoodsDescription(etGoodsDescription.getText().toString().trim());
        bilty.setNumberOfPackages((int) parseDouble(etNumberOfPackages.getText().toString()));
        bilty.setActualWeight(parseDouble(etActualWeight.getText().toString()));
        bilty.setChargedWeight(parseDouble(etChargedWeight.getText().toString()));
        bilty.setGoodsValue(parseDouble(etGoodsValue.getText().toString()));
        bilty.setPackagingType(etPackagingType.getText().toString().trim());
        // Charges
        bilty.setFreightAmount(parseDouble(etFreightAmount.getText().toString()));
        bilty.setLoadingCharges(parseDouble(etLoadingCharges.getText().toString()));
        bilty.setUnloadingCharges(parseDouble(etUnloadingCharges.getText().toString()));
        bilty.setGstAmount(parseDouble(etGstAmount.getText().toString()));
        bilty.setOtherCharges(parseDouble(etOtherCharges.getText().toString()));
        bilty.setAdvanceAmount(parseDouble(etAdvanceAmount.getText().toString()));
        // Calculate totals
        bilty.calculateTotal();
        // Payment mode
        String selectedPaymentMode = spinnerPaymentMode.getText().toString();
        for (int i = 0; i < paymentModes.length; i++) {
            if (paymentModes[i].equals(selectedPaymentMode)) {
                bilty.setPaymentMode(paymentModeValues[i]);
                break;
            }
        }
        // Others
        bilty.setDeliveryTerms(etDeliveryTerms.getText().toString().trim());
        bilty.setRemarks(etRemarks.getText().toString().trim());
        bilty.setStatus(Constants.BILTY_GENERATED);
        bilty.setCreatedAt(System.currentTimeMillis());
        return bilty;
    }
    private void generateBilty() {
        if (!validateInputs()) return;
        showLoading(true);
        Bilty bilty = createBiltyObject();
        firestoreHelper.saveBilty(bilty, new FirestoreHelper.DataCallback<String>() {
            @Override
            public void onSuccess(String biltyId) {
                // Update booking with bilty ID if linked
                if (linkedBooking != null) {
                    linkedBooking.setBiltyId(biltyId);
                    firestoreHelper.saveBooking(linkedBooking, new FirestoreHelper.DataCallback<String>() {
                        @Override
                        public void onSuccess(String data) {
                            showLoading(false);
                            showSuccessDialog(bilty);
                        }
                        @Override
                        public void onError(String error) {
                            showLoading(false);
                            showSuccessDialog(bilty);
                        }
                    });
                } else {
                    showLoading(false);
                    showSuccessDialog(bilty);
                }
            }
            @Override
            public void onError(String error) {
                showLoading(false);
                Toast.makeText(VendorBiltyGeneratorActivity.this, error, Toast.LENGTH_LONG).show();
            }
        });
    }
    private void showSuccessDialog(Bilty bilty) {
        new AlertDialog.Builder(this)
                .setTitle("✅ Bilty Generated!")
                .setMessage("Bilty has been generated successfully!\n\n" +
                        "📋 Bilty No: " + bilty.getBiltyNumber() + "\n" +
                        "📅 Date: " + bilty.getBiltyDate() + "\n" +
                        "💰 Total: ₹" + bilty.getTotalAmount())
                .setPositiveButton("View History", (dialog, which) -> {
                    finish();
                    startActivity(new android.content.Intent(this, VendorBiltyHistoryActivity.class));
                })
                .setNegativeButton("Done", (dialog, which) -> finish())
                .setCancelable(false)
                .show();
    }
    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        btnGenerateBilty.setEnabled(!show);
        btnPreview.setEnabled(!show);
    }
}
