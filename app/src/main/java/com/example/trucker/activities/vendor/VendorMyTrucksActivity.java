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
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.example.trucker.R;
import com.example.trucker.adapters.TruckAdapter;
import com.example.trucker.firebase.FirestoreHelper;
import com.example.trucker.models.Truck;
import com.example.trucker.utils.Constants;
import com.example.trucker.utils.SharedPrefManager;
import java.util.ArrayList;
import java.util.List;
public class VendorMyTrucksActivity extends AppCompatActivity implements TruckAdapter.OnTruckClickListener {
    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private TextView tvEmpty, tvTitle;
    private View btnBack;
    private FloatingActionButton fabAdd;
    private TruckAdapter adapter;
    private List<Truck> truckList;
    private FirestoreHelper firestoreHelper;
    private SharedPrefManager prefManager;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vendor_my_trucks);
        initViews();
        firestoreHelper =FirestoreHelper.getInstance();
        prefManager = SharedPrefManager.getInstance(this);
        setupRecyclerView();
        setupListeners();
        loadTrucks();
    }
    private void initViews() {
        recyclerView = findViewById(R.id.recyclerView);
        progressBar = findViewById(R.id.progressBar);
        tvEmpty = findViewById(R.id.tvEmpty);
        tvTitle = findViewById(R.id.tvTitle);
        btnBack = findViewById(R.id.btnBack);
        fabAdd = findViewById(R.id.fabAdd);
        tvTitle.setText("My Trucks");
    }
    private void setupRecyclerView() {
        truckList = new ArrayList<>();
        adapter = new TruckAdapter(this, truckList, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }
    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());
        fabAdd.setOnClickListener(v -> {
            startActivity(new Intent(this, VendorAddTruckActivity.class));
        });
    }
    private void loadTrucks() {
        showLoading(true);
        firestoreHelper.getTrucksByVendor(prefManager.getUserId(), new FirestoreHelper.ListCallback<Truck>() {
            @Override
            public void onSuccess(List<Truck> trucks) {
                showLoading(false);
                truckList.clear();
                truckList.addAll(trucks);
                adapter.notifyDataSetChanged();
                tvEmpty.setVisibility(trucks.isEmpty() ? View.VISIBLE : View.GONE);
            }
            @Override
            public void onError(String error) {
                showLoading(false);
                Toast.makeText(VendorMyTrucksActivity.this, error, Toast.LENGTH_SHORT).show();
            }
        });
    }
    @Override
    public void onTruckClick(Truck truck, int position) {
        showTruckOptions(truck, position);
    }
    @Override
    public void onTruckLongClick(Truck truck, int position) {
        showTruckOptions(truck, position);
    }
    private void showTruckOptions(Truck truck, int position) {
        String[] options = {"Edit Truck", "Mark Available", "Mark Booked", "Mark Maintenance", "Delete"};
        new AlertDialog.Builder(this)
                .setTitle(truck.getTruckNumber())
                .setItems(options, (dialog, which) -> {
                    switch (which) {
                        case 0:
                            editTruck(truck);
                            break;
                        case 1:
                            updateStatus(truck, Constants.TRUCK_AVAILABLE);
                            break;
                        case 2:
                            updateStatus(truck, Constants.TRUCK_BOOKED);
                            break;
                        case 3:
                            updateStatus(truck, Constants.TRUCK_MAINTENANCE);
                            break;
                        case 4:
                            confirmDelete(truck, position);
                            break;
                    }
                })
                .show();
    }
    private void editTruck(Truck truck) {
        Intent intent = new Intent(this, VendorAddTruckActivity.class);
        intent.putExtra(Constants.INTENT_TRUCK, truck);
        startActivity(intent);
    }
    private void updateStatus(Truck truck, String status) {
        firestoreHelper.updateTruckStatus(truck.getId(), status, new FirestoreHelper.DataCallback<Boolean>() {
            @Override
            public void onSuccess(Boolean data) {
                Toast.makeText(VendorMyTrucksActivity.this, "Status updated!", Toast.LENGTH_SHORT).show();
                loadTrucks();
            }
            @Override
            public void onError(String error) {
                Toast.makeText(VendorMyTrucksActivity.this, error, Toast.LENGTH_SHORT).show();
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
                            Toast.makeText(VendorMyTrucksActivity.this, "Truck deleted!", Toast.LENGTH_SHORT).show();
                            adapter.removeItem(position);
                            tvEmpty.setVisibility(truckList.isEmpty() ? View.VISIBLE : View.GONE);
                        }
                        @Override
                        public void onError(String error) {
                            Toast.makeText(VendorMyTrucksActivity.this, error, Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
    }
    @Override
    protected void onResume() {
        super.onResume();
        loadTrucks();
    }
}
