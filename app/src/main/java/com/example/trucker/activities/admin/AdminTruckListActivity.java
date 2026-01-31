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
import com.example.trucker.adapters.TruckAdapter;
import com.example.trucker.firebase.FirestoreHelper;
import com.example.trucker.models.Truck;
import com.example.trucker.utils.Constants;
import java.util.ArrayList;
import java.util.List;
public class AdminTruckListActivity extends AppCompatActivity implements TruckAdapter.OnTruckClickListener {
    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private TextView tvEmpty, tvTitle;
    private View btnBack;
    private TruckAdapter adapter;
    private List<Truck> truckList;
    private FirestoreHelper firestoreHelper;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_truck_list);
        initViews();
        firestoreHelper = FirestoreHelper.getInstance();
        setupRecyclerView();
        loadTrucks();
    }
    private void initViews() {
        recyclerView = findViewById(R.id.recyclerView);
        progressBar = findViewById(R.id.progressBar);
        tvEmpty = findViewById(R.id.tvEmpty);
        tvTitle = findViewById(R.id.tvTitle);
        btnBack = findViewById(R.id.btnBack);
        tvTitle.setText("All Trucks");
        btnBack.setOnClickListener(v -> finish());
    }
    private void setupRecyclerView() {
        truckList = new ArrayList<>();
        adapter = new TruckAdapter(this, truckList, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }
    private void loadTrucks() {
        showLoading(true);
        firestoreHelper.getAllTrucks(new FirestoreHelper.ListCallback<Truck>() {
            @Override
            public void onSuccess(List<Truck> trucks) {
                showLoading(false);
                truckList.clear();
                truckList.addAll(trucks);
                adapter.notifyDataSetChanged();
                tvEmpty.setVisibility(trucks.isEmpty() ? View.VISIBLE : View.GONE);
            }
            @Override
            public void onFailure(String error) {  // ✅ FIXED: onError → onFailure
                showLoading(false);
                Toast.makeText(AdminTruckListActivity.this, error, Toast.LENGTH_SHORT).show();
            }
        });
    }
    @Override
    public void onTruckClick(Truck truck, int position) {
        showTruckDetails(truck);
    }
    private void showTruckDetails(Truck truck) {
        String details = "Truck Number: " + truck.getTruckNumber() + "\n" +
                "Type: " + truck.getTruckType() + "\n" +
                "Capacity: " + truck.getCapacityTons() + " Ton\n" +
                "Price: ₹" + truck.getPricePerKm() + "/km\n" +
                "Vendor: " + (truck.getVendorName() != null ? truck.getVendorName() : "N/A") + "\n" +  // ✅ FIXED
                "Status: " + truck.getStatus();
        new AlertDialog.Builder(this)
                .setTitle("Truck Details")
                .setMessage(details)
                .setPositiveButton("OK", null)
                .show();
    }
    private void showTruckOptions(Truck truck, int position) {
        String[] options = {"Mark Available", "Mark Booked", "Mark Maintenance", "Delete"};
        new AlertDialog.Builder(this)
                .setTitle(truck.getTruckNumber())
                .setItems(options, (dialog, which) -> {
                    switch (which) {
                        case 0:
                            updateTruckStatus(truck, Constants.TRUCK_AVAILABLE);
                            break;
                        case 1:
                            updateTruckStatus(truck, Constants.TRUCK_BOOKED);
                            break;
                        case 2:
                            updateTruckStatus(truck, Constants.TRUCK_MAINTENANCE);
                            break;
                        case 3:
                            confirmDelete(truck, position);
                            break;
                    }
                })
                .show();
    }
    private void updateTruckStatus(Truck truck, String status) {
        firestoreHelper.updateTruckStatus(truck.getId(), status, new FirestoreHelper.DataCallback<Boolean>() {
            @Override
            public void onSuccess(Boolean data) {
                Toast.makeText(AdminTruckListActivity.this, "Status updated!", Toast.LENGTH_SHORT).show();
                loadTrucks();
            }
            @Override
            public void onFailure(String error) {  // ✅ FIXED: onError → onFailure
                Toast.makeText(AdminTruckListActivity.this, error, Toast.LENGTH_SHORT).show();
            }
        });
    }
    private void confirmDelete(Truck truck, int position) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Truck")
                .setMessage("Are you sure you want to delete " + truck.getTruckNumber() + "?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    firestoreHelper.deleteTruck(truck.getId(), new FirestoreHelper.DataCallback<Boolean>() {
                        @Override
                        public void onSuccess(Boolean data) {
                            Toast.makeText(AdminTruckListActivity.this, "Truck deleted!", Toast.LENGTH_SHORT).show();
                            adapter.removeItem(position);  // ✅ This will work now
                        }
                        @Override
                        public void onFailure(String error) {  // ✅ FIXED: onError → onFailure
                            Toast.makeText(AdminTruckListActivity.this, error, Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
    }
}
