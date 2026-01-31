package com.example.trucker.adapters;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.trucker.R;
import com.example.trucker.models.Booking;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
public class BookingAdapter extends RecyclerView.Adapter<BookingAdapter.BookingViewHolder> {
    private Context context;
    private List<Booking> bookingList;
    private OnBookingClickListener listener;
    public interface OnBookingClickListener {
        void onBookingClick(Booking booking, int position);
    }
    public BookingAdapter(Context context, List<Booking> bookingList, OnBookingClickListener listener) {
        this.context = context;
        this.bookingList = bookingList;
        this.listener = listener;
    }
    @NonNull
    @Override
    public BookingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_booking, parent, false);
        return new BookingViewHolder(view);
    }
    @Override
    public void onBindViewHolder(@NonNull BookingViewHolder holder, int position) {
        Booking booking = bookingList.get(position);
        holder.bind(booking, position);
    }
    @Override
    public int getItemCount() {
        return bookingList != null ? bookingList.size() : 0;
    }
    class BookingViewHolder extends RecyclerView.ViewHolder {
        TextView tvBookingId, tvFromTo, tvDate, tvAmount, tvStatus, tvCustomerName;
        BookingViewHolder(@NonNull View itemView) {
            super(itemView);
            tvBookingId = itemView.findViewById(R.id.tvBookingId);
            tvFromTo = itemView.findViewById(R.id.tvFromTo);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvAmount = itemView.findViewById(R.id.tvAmount);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvCustomerName = itemView.findViewById(R.id.tvCustomerName);
        }
        void bind(Booking booking, int position) {
            // ✅ FIX 1: getBookingId() → getBookingNumber()
            if (tvBookingId != null) {
                tvBookingId.setText(booking.getBookingNumber() != null ? booking.getBookingNumber() : "N/A");
            }
            // ✅ FIX 2: tvFromTo.setText() missing tha
            if (tvFromTo != null) {
                String fromTo = (booking.getPickupAddress() != null ? booking.getPickupAddress() : "") +
                        " → " +
                        (booking.getDropAddress() != null ? booking.getDropAddress() : "");
                tvFromTo.setText(fromTo); // ← YEH LINE MISSING THI
            }
            // ✅ FIX 3: getCreatedAt() returns Date, not long
            if (tvDate != null && booking.getCreatedAt() != null) {
                SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
                tvDate.setText(sdf.format(booking.getCreatedAt()));
            }
            // ✅ FIX 4: getFinalPrice() → getTotalAmount()
            if (tvAmount != null) {
                tvAmount.setText("₹" + booking.getTotalAmount());
            }
            if (tvStatus != null) {
                tvStatus.setText(booking.getStatus() != null ? booking.getStatus() : "Pending");
            }
            if (tvCustomerName != null) {
                tvCustomerName.setText(booking.getConsumerName() != null ? booking.getConsumerName() : "N/A");
            }
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onBookingClick(booking, position);
                }
            });
        }
    }
}
