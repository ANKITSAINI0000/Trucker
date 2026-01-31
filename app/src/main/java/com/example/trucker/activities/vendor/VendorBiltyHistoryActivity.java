package com.example.trucker.activities.vendor;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.example.trucker.R;
import com.example.trucker.adapters.BiltyAdapter;
import com.example.trucker.models.Bilty;
import java.util.ArrayList;
import java.util.List;
public class VendorBiltyHistoryActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private SwipeRefreshLayout swipeRefreshLayout;
    private View emptyView;
    private TextView tvEmpty;
    private ImageView btnBack;
    private TextView tvTitle;
    private BiltyAdapter adapter;
    private List<Bilty> biltyList;
    private FirebaseFirestore db;
    private FirebaseAuth auth;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bilty_history);
        initViews();
        setupFirebase();
        setupRecyclerView();
        setupListeners();
        loadBiltyHistory();
    }
    private void initViews() {
        recyclerView = findViewById(R.id.recyclerView);
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout);
        emptyView = findViewById(R.id.emptyView);
        tvEmpty = findViewById(R.id.tvEmpty);
        btnBack = findViewById(R.id.btnBack);
        tvTitle = findViewById(R.id.tvTitle);
        tvTitle.setText("Bilty History");
    }
    private void setupFirebase() {
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
    }
    private void setupRecyclerView() {
        biltyList = new ArrayList<>();
        adapter = new BiltyAdapter(this, biltyList, new BiltyAdapter.OnBiltyClickListener() {
            @Override
            public void onBiltyClick(Bilty bilty) {
                viewBiltyDetails(bilty);
            }
            @Override
            public void onDownloadClick(Bilty bilty) {
                downloadBilty(bilty);
            }
            @Override
            public void onShareClick(Bilty bilty) {
                shareBilty(bilty);
            }
        });
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }
    private void setupListeners() {
        btnBack.setOnClickListener(v -> onBackPressed());
        swipeRefreshLayout.setOnRefreshListener(this::loadBiltyHistory);
        swipeRefreshLayout.setColorSchemeResources(
                R.color.primary,
                R.color.primary_dark,
                R.color.accent
        );
    }
    private void loadBiltyHistory() {
        if (auth.getCurrentUser() == null) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
            return;
        }
        String vendorId = auth.getCurrentUser().getUid();
        swipeRefreshLayout.setRefreshing(true);
        db.collection("bilties")
                .whereEqualTo("vendorId", vendorId)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    biltyList.clear();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Bilty bilty = doc.toObject(Bilty.class);
                        bilty.setBiltyId(doc.getId());
                        biltyList.add(bilty);
                    }
                    adapter.notifyDataSetChanged();
                    swipeRefreshLayout.setRefreshing(false);
                    updateEmptyView();
                })
                .addOnFailureListener(e -> {
                    swipeRefreshLayout.setRefreshing(false);
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    updateEmptyView();
                });
    }
    private void updateEmptyView() {
        if (biltyList.isEmpty()) {
            emptyView.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
            tvEmpty.setText("No bilties generated yet");
        } else {
            emptyView.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }
    private void viewBiltyDetails(Bilty bilty) {
        Toast.makeText(this, "Bilty: " + bilty.getBiltyNumber(), Toast.LENGTH_SHORT).show();
    }
    private void downloadBilty(Bilty bilty) {
        Toast.makeText(this, "Downloading bilty...", Toast.LENGTH_SHORT).show();
    }
    private void shareBilty(Bilty bilty) {
        Toast.makeText(this, "Sharing bilty...", Toast.LENGTH_SHORT).show();
    }
}
