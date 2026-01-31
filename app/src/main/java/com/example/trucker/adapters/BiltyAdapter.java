package com.example.trucker.adapters;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.trucker.R;
import com.example.trucker.models.Bilty;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
public class BiltyAdapter extends RecyclerView.Adapter<BiltyAdapter.BiltyViewHolder> {
    private Context context;
    private List<Bilty> biltyList;
    private OnBiltyClickListener listener;
    public interface OnBiltyClickListener {
        void onBiltyClick(Bilty bilty);
        void onDownloadClick(Bilty bilty);
        void onShareClick(Bilty bilty);
    }
    public BiltyAdapter(Context context, List<Bilty> biltyList, OnBiltyClickListener listener) {
        this.context = context;
        this.biltyList = biltyList;
        this.listener = listener;
    }
    @NonNull
    @Override
    public BiltyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_bilty, parent, false);
        return new BiltyViewHolder(view);
    }
    @Override
    public void onBindViewHolder(@NonNull BiltyViewHolder holder, int position) {
        Bilty bilty = biltyList.get(position);
        holder.bind(bilty);
    }
    @Override
    public int getItemCount() {
        return biltyList != null ? biltyList.size() : 0;
    }
    class BiltyViewHolder extends RecyclerView.ViewHolder {
        TextView tvBiltyNumber, tvFromTo, tvDate, tvAmount, tvStatus;
        ImageView btnDownload, btnShare;
        BiltyViewHolder(@NonNull View itemView) {
            super(itemView);
            tvBiltyNumber = itemView.findViewById(R.id.tvBiltyNumber);
            tvFromTo = itemView.findViewById(R.id.tvFromTo);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvAmount = itemView.findViewById(R.id.tvAmount);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            btnDownload = itemView.findViewById(R.id.btnDownload);
            btnShare = itemView.findViewById(R.id.btnShare);
        }
        void bind(Bilty bilty) {
            if (tvBiltyNumber != null) {
                tvBiltyNumber.setText(bilty.getBiltyNumber() != null ? bilty.getBiltyNumber() : "N/A");
            }
            if (tvFromTo != null) {
                String fromTo = (bilty.getFromCity() != null ? bilty.getFromCity() : "") +
                        " → " +
                        (bilty.getToCity() != null ? bilty.getToCity() : "");
                tvFromTo.setText(fromTo);
            }
            if (tvDate != null && bilty.getCreatedAt() > 0) {
                SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
                tvDate.setText(sdf.format(new Date(bilty.getCreatedAt())));
            }
            if (tvAmount != null) {
                tvAmount.setText("₹" + bilty.getTotalAmount());
            }
            if (tvStatus != null) {
                tvStatus.setText(bilty.getStatus() != null ? bilty.getStatus() : "Pending");
            }
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onBiltyClick(bilty);
                }
            });
            if (btnDownload != null) {
                btnDownload.setOnClickListener(v -> {
                    if (listener != null) {
                        listener.onDownloadClick(bilty);
                    }
                });
            }
            if (btnShare != null) {
                btnShare.setOnClickListener(v -> {
                    if (listener != null) {
                        listener.onShareClick(bilty);
                    }
                });
            }
        }
    }
}
