package com.example.trucker.activities.consumer;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.example.trucker.R;
import com.example.trucker.adapters.TruckAdapter;
import com.example.trucker.firebase.FirestoreHelper;
import com.example.trucker.models.Truck;
import com.example.trucker.utils.Constants;
import java.util.ArrayList;
import java.util.List;
public class TruckSearchActivity extends AppCompatActivity implements TruckAdapter.OnTruckClickListener {
    private EditText etSearch;
    private ChipGroup chipGroup;
    private Chip chipAll, chipMini, chipMedium, chipLarge, chipTrailer;
    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private TextView tvEmpty, tvTitle;
    private View btnBack;
    private TruckAdapter adapter;
    private List<Truck> truckList;
    private List<Truck> filteredList;
    private FirestoreHelper firestoreHelper;
    private String selectedType = "all";
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_truck_search);
        initViews();
        firestoreHelper =FirestoreHelper.getInstance();
        setupRecyclerView();
        setupListeners();
        loadTrucks();
    }
    private void initViews() {
        etSearch = findViewById(R.id.etSearch);
        chipGroup = findViewById(R.id.chipGroup);
        chipAll = findViewById(R.id.chipAll);
        chipMini = findViewById(R.id.chipMini);
        chipMedium = findViewById(R.id.chipMedium);
        chipLarge = findViewById(R.id.chipLarge);
        chipTrailer = findViewById(R.id.chipTrailer);
        recyclerView = findViewById(R.id.recyclerView);
        progressBar = findViewById(R.id.progressBar);
        tvEmpty = findViewById(R.id.tvEmpty);
        tvTitle = findViewById(R.id.tvTitle);
        btnBack = findViewById(R.id.btnBack);
        tvTitle.setText("Search Trucks");
    }
    private void setupRecyclerView() {
        truckList = new ArrayList<>();
        filteredList = new ArrayList<>();
        adapter = new TruckAdapter(this, filteredList, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }
    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());
        // Search listener
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterTrucks();
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });
        // Chip listeners
        chipAll.setOnClickListener(v -> {
            selectedType = "all";
            filterTrucks();
        });
        chipMini.setOnClickListener(v -> {
            selectedType = Constants.TRUCK_MINI;
            filterTrucks();
        });
        chipMedium.setOnClickListener(v -> {
            selectedType = Constants.TRUCK_MEDIUM;
            filterTrucks();
        });
        chipLarge.setOnClickListener(v -> {
            selectedType = Constants.TRUCK_LARGE;
            filterTrucks();
        });
        chipTrailer.setOnClickListener(v -> {
            selectedType = Constants.TRUCK_TRAILER;
            filterTrucks();
        });
    }
    private void loadTrucks() {
        showLoading(true);
        firestoreHelper.getAvailableTrucks(new FirestoreHelper.ListCallback<Truck>() {
            @Override
            public void onSuccess(List<Truck> trucks) {
                showLoading(false);
                truckList.clear();
                truckList.addAll(trucks);
                filterTrucks();
            }
            @Override
            public void onError(String error) {
                showLoading(false);
                Toast.makeText(TruckSearchActivity.this, error, Toast.LENGTH_SHORT).show();
            }
        });
    }
    private void filterTrucks() {
        String searchText = etSearch.getText().toString().toLowerCase().trim();
        filteredList.clear();
        for (Truck truck : truckList) {
            boolean matchesType = selectedType.equals("all") || selectedType.equals(truck.getTruckType());
            boolean matchesSearch = searchText.isEmpty() ||
                    truck.getTruckNumber().toLowerCase().contains(searchText) ||
                    (truck.getDriverName() != null && truck.getDriverName().toLowerCase().contains(searchText)) ||
                    (truck.getCurrentLocation() != null && truck.getCurrentLocation().toLowerCase().contains(searchText));
            if (matchesType && matchesSearch) {
                filteredList.add(truck);
            }
        }
        adapter.notifyDataSetChanged();
        tvEmpty.setVisibility(filteredList.isEmpty() ? View.VISIBLE : View.GONE);
    }
    @Override
    public void onTruckClick(Truck truck, int position) {
        Intent intent = new Intent(this, TruckDetailsActivity.class);
        intent.putExtra(Constants.INTENT_TRUCK, truck);
        startActivity(intent);
    }
    @Override
    public void onTruckLongClick(Truck truck, int position) {
        onTruckClick(truck, position);
    }
    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
    }
}
