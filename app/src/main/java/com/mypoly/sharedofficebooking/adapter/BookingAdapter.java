package com.mypoly.sharedofficebooking.adapter;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.mypoly.sharedofficebooking.R;
import com.mypoly.sharedofficebooking.model.Booking;
import com.mypoly.sharedofficebooking.model.BookingStatus;

import java.util.ArrayList;
import java.util.List;

public class BookingAdapter extends RecyclerView.Adapter<BookingAdapter.BookingViewHolder> {
    public interface OnCancelClickListener {
        void onCancelClicked(Booking booking);
    }

    private final List<Booking> bookings = new ArrayList<>();
    private final boolean managerMode;
    private final OnCancelClickListener listener;

    public BookingAdapter(boolean managerMode, OnCancelClickListener listener) {
        this.managerMode = managerMode;
        this.listener = listener;
    }

    public void submitList(List<Booking> newBookings) {
        bookings.clear();
        if (newBookings != null) {
            bookings.addAll(newBookings);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public BookingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_booking_card, parent, false);
        return new BookingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookingViewHolder holder, int position) {
        Booking booking = bookings.get(position);
        holder.tvBookingSlot.setText(booking.getBookingDate() + " [" + booking.getTimeSlot() + "]");
        holder.tvBookingStatus.setText(booking.getStatus().getDisplayLabel());
        holder.tvBookingStatus.setBackgroundColor(getStatusColor(booking.getStatus()));
        holder.tvBookingRoomName.setText(booking.getRoomName());
        holder.tvBookingCapacity.setText(booking.getRoomCapacity() + " Pax");

        if (managerMode) {
            holder.tvBookedForInfo.setVisibility(View.VISIBLE);
            holder.tvBookedForInfo.setText("Booked For: " + booking.getBookedForName()
                    + " (" + booking.getBookedForEmail() + ")");
            holder.btnCancelBooking.setText("Cancel Booking");
            holder.btnCancelBooking.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#DC2626")));
            holder.btnCancelBooking.setEnabled(true);
            holder.btnCancelBooking.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onCancelClicked(booking);
                }
            });
            return;
        }

        holder.tvBookedForInfo.setVisibility(View.GONE);
        if (booking.getStatus() == BookingStatus.CANCEL_REQUESTED) {
            holder.btnCancelBooking.setText("Cancel Pending");
            holder.btnCancelBooking.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#9CA3AF")));
            holder.btnCancelBooking.setEnabled(false);
            holder.btnCancelBooking.setOnClickListener(null);
        } else {
            String btnLabel;
            int btnColor;
            if (booking.getStatus() == BookingStatus.PENDING) {
                btnLabel = "Cancel Request";
                btnColor = Color.parseColor("#DC2626");
            } else if (booking.getStatus() == BookingStatus.REJECTED) {
                btnLabel = "Remove";
                btnColor = Color.parseColor("#64748B");
            } else {
                btnLabel = "Cancel Booking";
                btnColor = Color.parseColor("#DC2626");
            }
            holder.btnCancelBooking.setText(btnLabel);
            holder.btnCancelBooking.setBackgroundTintList(ColorStateList.valueOf(btnColor));
            holder.btnCancelBooking.setEnabled(true);
            holder.btnCancelBooking.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onCancelClicked(booking);
                }
            });
        }
    }

    private int getStatusColor(BookingStatus status) {
        switch (status) {
            case APPROVED:
                return Color.parseColor("#16A34A");
            case PENDING:
                return Color.parseColor("#EA580C");
            case CANCEL_REQUESTED:
                return Color.parseColor("#D97706");
            case REJECTED:
                return Color.parseColor("#DC2626");
            default:
                return Color.parseColor("#6B7280");
        }
    }

    @Override
    public int getItemCount() {
        return bookings.size();
    }

    static class BookingViewHolder extends RecyclerView.ViewHolder {
        final TextView tvBookingSlot;
        final TextView tvBookingStatus;
        final TextView tvBookingRoomName;
        final TextView tvBookingCapacity;
        final TextView tvBookedForInfo;
        final Button btnCancelBooking;

        BookingViewHolder(@NonNull View itemView) {
            super(itemView);
            tvBookingSlot = itemView.findViewById(R.id.tvBookingSlot);
            tvBookingStatus = itemView.findViewById(R.id.tvBookingStatus);
            tvBookingRoomName = itemView.findViewById(R.id.tvBookingRoomName);
            tvBookingCapacity = itemView.findViewById(R.id.tvBookingCapacity);
            tvBookedForInfo = itemView.findViewById(R.id.tvBookedForInfo);
            btnCancelBooking = itemView.findViewById(R.id.btnCancelBooking);
        }
    }
}