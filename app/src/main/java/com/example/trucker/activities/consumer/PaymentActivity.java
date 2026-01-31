package com.example.trucker.activities.consumer;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;
import com.example.trucker.R;
import com.example.trucker.firebase.FirestoreHelper;
import com.example.trucker.models.Booking;
import com.example.trucker.utils.Constants;
import com.example.trucker.utils.ValidationUtils;
public class PaymentActivity extends AppCompatActivity {
    private TextView tvBookingNumber, tvAmount, tvPickup, tvDrop;
    private RadioGroup rgPaymentMode;
    private RadioButton rbCash, rbOnline, rbUPI;
    private TextInputEditText etTransactionId;
    private Button btnPay;
    private ProgressBar progressBar;
    private View btnBack;
    private Booking booking;
    private FirestoreHelper firestoreHelper;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);
        booking = (Booking) getIntent().getSerializableExtra(Constants.INTENT_BOOKING);
        if (booking == null) {
            Toast.makeText(this, "Booking not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        initViews();
        firestoreHelper =FirestoreHelper.getInstance();
        displayBookingInfo();
        setupListeners();
    }
    private void initViews() {
        tvBookingNumber = findViewById(R.id.tvBookingNumber);
        tvAmount = findViewById(R.id.tvAmount);
        tvPickup = findViewById(R.id.tvPickup);
        tvDrop = findViewById(R.id.tvDrop);
        rgPaymentMode = findViewById(R.id.rgPaymentMode);
        rbCash = findViewById(R.id.rbCash);
        rbOnline = findViewById(R.id.rbOnline);
        rbUPI = findViewById(R.id.rbUPI);
        etTransactionId = findViewById(R.id.etTransactionId);
        btnPay = findViewById(R.id.btnPay);
        progressBar = findViewById(R.id.progressBar);
        btnBack = findViewById(R.id.btnBack);
    }
    private void displayBookingInfo() {
        tvBookingNumber.setText("Booking: " + booking.getBookingNumber());
        tvAmount.setText("₹" + String.format("%.2f", booking.getTotalAmount()));
        tvPickup.setText("From: " + booking.getPickupAddress());
        tvDrop.setText("To: " + booking.getDropAddress());
    }
    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());
        rgPaymentMode.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbOnline || checkedId == R.id.rbUPI) {
                etTransactionId.setVisibility(View.VISIBLE);
            } else {
                etTransactionId.setVisibility(View.GONE);
            }
        });
        btnPay.setOnClickListener(v -> processPayment());
    }
    private void processPayment() {
        int selectedId = rgPaymentMode.getCheckedRadioButtonId();
        if (selectedId == -1) {
            Toast.makeText(this, "Please select payment mode", Toast.LENGTH_SHORT).show();
            return;
        }
        String paymentMode;
        if (selectedId == R.id.rbCash) {
            paymentMode = Constants.PAY_CASH;
        } else if (selectedId == R.id.rbOnline) {
            paymentMode = Constants.PAY_ONLINE;
        } else {
            paymentMode = "upi";
        }
        // Validate transaction ID for online payments
        if (!paymentMode.equals(Constants.PAY_CASH)) {
            String transactionId = etTransactionId.getText().toString().trim();
            if (ValidationUtils.isEmpty(transactionId)) {
                etTransactionId.setError("Enter transaction ID");
                etTransactionId.requestFocus();
                return;
            }
        }
        showLoading(true);
        // Update booking with payment info
        booking.setPaymentMode(paymentMode);
        booking.setPaymentStatus(Constants.PAYMENT_PAID);
        booking.setAdvancePaid(booking.getTotalAmount());
        booking.setUpdatedAt(System.currentTimeMillis());
        firestoreHelper.saveBooking(booking, new FirestoreHelper.DataCallback<String>() {
            @Override
            public void onSuccess(String bookingId) {
                showLoading(false);
                showPaymentSuccess();
            }
            @Override
            public void onError(String error) {
                showLoading(false);
                Toast.makeText(PaymentActivity.this, error, Toast.LENGTH_LONG).show();
            }
        });
    }
    private void showPaymentSuccess() {
        new AlertDialog.Builder(this)
                .setTitle("✅ Payment Successful!")
                .setMessage("Your payment of ₹" + String.format("%.2f", booking.getTotalAmount()) +
                        " has been recorded.\n\n" +
                        "Booking: " + booking.getBookingNumber())
                .setPositiveButton("Done", (dialog, which) -> {
                    setResult(RESULT_OK);
                    finish();
                })
                .setCancelable(false)
                .show();
    }
    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        btnPay.setEnabled(!show);
    }
}
