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
import com.example.trucker.models.Truck;
import java.util.List;
public class TruckAdapter extends RecyclerView.Adapter<TruckAdapter.TruckViewHolder> {
    private Context context;
    private List<Truck> truckList;
    private OnTruckClickListener listener;
    public interface OnTruckClickListener {
        void onTruckClick(Truck truck, int position);
    }
    public TruckAdapter(Context context, List<Truck> truckList, OnTruckClickListener listener) {
        this.context = context;
        this.truckList = truckList;
        this.listener = listener;
    }
    @NonNull
    @Override
    public TruckViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_truck, parent, false);
        return new TruckViewHolder(view);
    }
    @Override
    public void onBindViewHolder(@NonNull TruckViewHolder holder, int position) {
        Truck truck = truckList.get(position);
        holder.bind(truck, position);
    }
    @Override
    public int getItemCount() {
        return truckList != null ? truckList.size() : 0;
    }
    // ✅ ADDED: removeItem method
    public void removeItem(int position) {
        if (position >= 0 && position < truckList.size()) {
            truckList.remove(position);
            notifyItemRemoved(position);
        }
    }
    // ✅ ADDED: updateList method
    public void updateList(List<Truck> newList) {
        truckList.clear();
        truckList.addAll(newList);
        notifyDataSetChanged();
    }
    class TruckViewHolder extends RecyclerView.ViewHolder {
        ImageView ivTruck;
        TextView tvTruckNumber, tvTruckType, tvCapacity, tvPrice, tvStatus;
        TruckViewHolder(@NonNull View itemView) {
            super(itemView);
            ivTruck = itemView.findViewById(R.id.ivTruck);
            tvTruckNumber = itemView.findViewById(R.id.tvTruckNumber);
            tvTruckType = itemView.findViewById(R.id.tvTruckType);
            tvCapacity = itemView.findViewById(R.id.tvCapacity);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvStatus = itemView.findViewById(R.id.tvStatus);
        }
        void bind(Truck truck, int position) {
            if (tvTruckNumber != null) {
                tvTruckNumber.setText(truck.getTruckNumber() != null ? truck.getTruckNumber() : "N/A");
            }
            if (tvTruckType != null) {
                tvTruckType.setText(truck.getTruckType() != null ? truck.getTruckType() : "N/A");
            }
            if (tvCapacity != null) {
                tvCapacity.setText(truck.getCapacityTons() + " Ton");  // ✅ FIXED: getCapacity → getCapacityTons
            }
            if (tvPrice != null) {
                tvPrice.setText("₹" + truck.getPricePerKm() + "/km");
            }
            if (tvStatus != null) {
                tvStatus.setText(truck.getStatus() != null ? truck.getStatus() : "N/A");  // ✅ FIXED
            }
            if (ivTruck != null && truck.getImageUrl() != null && !truck.getImageUrl().isEmpty()) {  // ✅ FIXED: getTruckImage → getImageUrl
                // Glide removed - add if needed
            }
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onTruckClick(truck, position);
                }
            });
        }
    }
}
