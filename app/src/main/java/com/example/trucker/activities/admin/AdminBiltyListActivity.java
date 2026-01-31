package com.example.trucker.activities.admin;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.example.trucker.R;
import com.example.trucker.adapters.BiltyAdapter;
import com.example.trucker.models.Bilty;
import java.util.ArrayList;
import java.util.List;
public class AdminBiltyListActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private SwipeRefreshLayout swipeRefreshLayout;
    private View emptyView;
    private TextView tvEmpty;
    private ImageView btnBack;
    private TextView tvTitle;
    private BiltyAdapter adapter;
    private List<Bilty> biltyList;
    private FirebaseFirestore db;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bilty_list);
        initViews();
        setupFirebase();
        setupRecyclerView();
        setupListeners();
        loadBilties();
    }
    private void initViews() {
        recyclerView = findViewById(R.id.recyclerView);
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout);
        emptyView = findViewById(R.id.emptyView);
        tvEmpty = findViewById(R.id.tvEmpty);
        btnBack = findViewById(R.id.btnBack);
        tvTitle = findViewById(R.id.tvTitle);
        tvTitle.setText("All Bilties");
    }
    private void setupFirebase() {
        db = FirebaseFirestore.getInstance();
    }
    private void setupRecyclerView() {
        biltyList = new ArrayList<>();
        adapter = new BiltyAdapter(this, biltyList, new BiltyAdapter.OnBiltyClickListener() {
            @Override
            public void onBiltyClick(Bilty bilty) {
                showBiltyDetails(bilty);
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
        swipeRefreshLayout.setOnRefreshListener(this::loadBilties);
        swipeRefreshLayout.setColorSchemeResources(
                R.color.primary,
                R.color.primary_dark,
                R.color.accent
        );
    }
    private void loadBilties() {
        swipeRefreshLayout.setRefreshing(true);
        db.collection("bilties")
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
            tvEmpty.setText("No bilties found");
        } else {
            emptyView.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }
    private void showBiltyDetails(Bilty bilty) {
        String[] options = {"View Details", "Download PDF", "Share"};
        new AlertDialog.Builder(this)
                .setTitle("Bilty: " + bilty.getBiltyNumber())
                .setItems(options, (dialog, which) -> {
                    switch (which) {
                        case 0:
                            viewBiltyDetails(bilty);
                            break;
                        case 1:
                            downloadBilty(bilty);
                            break;
                        case 2:
                            shareBilty(bilty);
                            break;
                    }
                })
                .show();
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
