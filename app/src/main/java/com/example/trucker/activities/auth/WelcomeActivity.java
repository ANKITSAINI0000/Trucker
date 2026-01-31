package com.example.trucker.activities.auth;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.example.trucker.R;
import com.example.trucker.adapters.OnboardingAdapter;
import java.util.ArrayList;
import java.util.List;
public class WelcomeActivity extends AppCompatActivity {
    private ViewPager2 viewPager;
    private TabLayout tabIndicator;
    private Button btnNext, btnGetStarted;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_welcome);
        initViews();
        setupViewPager();
        setupListeners();
    }
    private void initViews() {
        viewPager = findViewById(R.id.viewPager);
        tabIndicator = findViewById(R.id.tabIndicator);
        btnNext = findViewById(R.id.btnNext);
        btnGetStarted = findViewById(R.id.btnGetStarted);
    }
    private void setupViewPager() {
        List<OnboardingAdapter.OnboardingItem> items = new ArrayList<>();
        items.add(new OnboardingAdapter.OnboardingItem(
                R.drawable.ic_onboarding_1,
                "Book Trucks Easily",
                "Find and book trucks for your goods transportation with just a few taps"
        ));
        items.add(new OnboardingAdapter.OnboardingItem(
                R.drawable.ic_onboarding_2,
                "Track Your Shipment",
                "Real-time tracking of your goods from pickup to delivery"
        ));
        items.add(new OnboardingAdapter.OnboardingItem(
                R.drawable.ic_onboarding_3,
                "Digital Bilty",
                "Generate and manage bilties digitally with QR codes"
        ));
        OnboardingAdapter adapter = new OnboardingAdapter(items);
        viewPager.setAdapter(adapter);
        new TabLayoutMediator(tabIndicator, viewPager, (tab, position) -> {}).attach();
        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                if (position == items.size() - 1) {
                    btnNext.setVisibility(View.GONE);
                    btnGetStarted.setVisibility(View.VISIBLE);
                } else {
                    btnNext.setVisibility(View.VISIBLE);
                    btnGetStarted.setVisibility(View.GONE);
                }
            }
        });
    }
    private void setupListeners() {
        btnNext.setOnClickListener(v -> {
            int current = viewPager.getCurrentItem();
            viewPager.setCurrentItem(current + 1);
        });
        btnGetStarted.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }
}
