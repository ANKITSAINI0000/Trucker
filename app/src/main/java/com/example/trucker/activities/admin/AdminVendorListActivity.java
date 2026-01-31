package com.example.trucker.activities.admin;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.trucker.R;
import com.example.trucker.firebase.FirestoreHelper;
import com.example.trucker.models.User;
import com.example.trucker.utils.Constants;
import java.util.ArrayList;
import java.util.List;
public class AdminVendorListActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private TextView tvEmpty, tvTitle;
    private View btnBack;
    private VendorAdapter adapter;
    private List<User> vendorList;
    private FirestoreHelper firestoreHelper;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_vendor_list);
        initViews();
        firestoreHelper =FirestoreHelper.getInstance();
        setupRecyclerView();
        loadVendors();
    }
    private void initViews() {
        recyclerView = findViewById(R.id.recyclerView);
        progressBar = findViewById(R.id.progressBar);
        tvEmpty = findViewById(R.id.tvEmpty);
        tvTitle = findViewById(R.id.tvTitle);
        btnBack = findViewById(R.id.btnBack);
        tvTitle.setText("All Vendors");
        btnBack.setOnClickListener(v -> finish());
    }
    private void setupRecyclerView() {
        vendorList = new ArrayList<>();
        adapter = new VendorAdapter();
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }
    private void loadVendors() {
        showLoading(true);
        firestoreHelper.getUsersByRole(Constants.ROLE_VENDOR, new FirestoreHelper.ListCallback<User>() {
            @Override
            public void onSuccess(List<User> users) {
                showLoading(false);
                vendorList.clear();
                vendorList.addAll(users);
                adapter.notifyDataSetChanged();
                tvEmpty.setVisibility(users.isEmpty() ? View.VISIBLE : View.GONE);
            }
            @Override
            public void onError(String error) {
                showLoading(false);
                Toast.makeText(AdminVendorListActivity.this, error, Toast.LENGTH_SHORT).show();
            }
        });
    }
    private void showVendorOptions(User vendor, int position) {
        String[] options = vendor.getStatus().equals(Constants.STATUS_BLOCKED) ?
                new String[]{"View Details", "Unblock Vendor"} :
                new String[]{"View Details", "Block Vendor"};
        new AlertDialog.Builder(this)
                .setTitle(vendor.getName())
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        showVendorDetails(vendor);
                    } else {
                        String newStatus = vendor.getStatus().equals(Constants.STATUS_BLOCKED) ?
                                Constants.STATUS_ACTIVE : Constants.STATUS_BLOCKED;
                        updateVendorStatus(vendor, newStatus);
                    }
                })
                .show();
    }
    private void showVendorDetails(User vendor) {
        String details = "Name: " + vendor.getName() + "\n" +
                "Phone: " + vendor.getPhone() + "\n" +
                "Email: " + vendor.getEmail() + "\n" +
                "Company: " + vendor.getCompanyName() + "\n" +
                "GST: " + vendor.getGstNumber() + "\n" +
                "Status: " + vendor.getStatus();
        new AlertDialog.Builder(this)
                .setTitle("Vendor Details")
                .setMessage(details)
                .setPositiveButton("OK", null)
                .show();
    }
    private void updateVendorStatus(User vendor, String status) {
        firestoreHelper.updateUserStatus(vendor.getId(), status, new FirestoreHelper.DataCallback<Boolean>() {
            @Override
            public void onSuccess(Boolean data) {
                String msg = status.equals(Constants.STATUS_BLOCKED) ? "Vendor blocked!" : "Vendor unblocked!";
                Toast.makeText(AdminVendorListActivity.this, msg, Toast.LENGTH_SHORT).show();
                loadVendors();
            }
            @Override
            public void onError(String error) {
                Toast.makeText(AdminVendorListActivity.this, error, Toast.LENGTH_SHORT).show();
            }
        });
    }
    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
    }
    // Inner Adapter Class
    class VendorAdapter extends RecyclerView.Adapter<VendorAdapter.VendorViewHolder> {
        @NonNull
        @Override
        public VendorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_vendor, parent, false);
            return new VendorViewHolder(view);
        }
        @Override
        public void onBindViewHolder(@NonNull VendorViewHolder holder, int position) {
            User vendor = vendorList.get(position);
            holder.bind(vendor, position);
        }
        @Override
        public int getItemCount() {
            return vendorList.size();
        }
        class VendorViewHolder extends RecyclerView.ViewHolder {
            TextView tvName, tvPhone, tvCompany, tvStatus;
            VendorViewHolder(View itemView) {
                super(itemView);
                tvName = itemView.findViewById(R.id.tvName);
                tvPhone = itemView.findViewById(R.id.tvPhone);
                tvCompany = itemView.findViewById(R.id.tvCompany);
                tvStatus = itemView.findViewById(R.id.tvStatus);
            }
            void bind(User vendor, int position) {
                tvName.setText(vendor.getName());
                tvPhone.setText(vendor.getPhone());
                tvCompany.setText(vendor.getCompanyName() != null ? vendor.getCompanyName() : "N/A");
                tvStatus.setText(vendor.getStatus().toUpperCase());
                itemView.setOnClickListener(v -> showVendorOptions(vendor, position));
            }
        }
    }
}
