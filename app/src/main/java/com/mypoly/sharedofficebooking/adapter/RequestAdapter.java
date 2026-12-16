package com.mypoly.sharedofficebooking.adapter;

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

public class RequestAdapter extends RecyclerView.Adapter<RequestAdapter.RequestViewHolder> {
    public interface OnRequestActionListener {
        void onReviewDecision(Booking booking, boolean approve);
    }

    private final List<Booking> requests = new ArrayList<>();
    private final OnRequestActionListener listener;

    public RequestAdapter(OnRequestActionListener listener) {
        this.listener = listener;
    }

    public void submitList(List<Booking> newRequests) {
        requests.clear();
        if (newRequests != null) {
            requests.addAll(newRequests);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RequestViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_request_card, parent, false);
        return new RequestViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RequestViewHolder holder, int position) {
        Booking booking = requests.get(position);
        boolean isCancelRequest = booking.getStatus() == BookingStatus.CANCEL_REQUESTED;

        holder.tvRequestTypeBanner.setText(isCancelRequest
                ? "Pending Cancellation Request"
                : "Pending Booking Approval");
        holder.tvRequestTypeBanner.setBackgroundColor(Color.parseColor(isCancelRequest ? "#D97706" : "#EA580C"));
        holder.tvRequestSlot.setText(booking.getBookingDate() + " [" + booking.getTimeSlot() + "]");
        holder.tvRequestRoomName.setText(booking.getRoomName());
        holder.tvRequestCapacity.setText(booking.getRoomCapacity() + " Pax");
        holder.tvRequestedBy.setText("Requested by: " + booking.getBookedForName()
                + " (" + booking.getBookedForEmail() + ")");

        holder.btnApproveRequest.setText(isCancelRequest ? "Approve Cancellation" : "Approve Booking");
        holder.btnRejectRequest.setText(isCancelRequest ? "Reject Cancellation" : "Reject Booking");

        holder.btnApproveRequest.setOnClickListener(v -> {
            if (listener != null) {
                listener.onReviewDecision(booking, true);
            }
        });
        holder.btnRejectRequest.setOnClickListener(v -> {
            if (listener != null) {
                listener.onReviewDecision(booking, false);
            }
        });
    }

    @Override
    public int getItemCount() {
        return requests.size();
    }

    static class RequestViewHolder extends RecyclerView.ViewHolder {
        final TextView tvRequestTypeBanner;
        final TextView tvRequestSlot;
        final TextView tvRequestRoomName;
        final TextView tvRequestCapacity;
        final TextView tvRequestedBy;
        final Button btnApproveRequest;
        final Button btnRejectRequest;

        RequestViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRequestTypeBanner = itemView.findViewById(R.id.tvRequestTypeBanner);
            tvRequestSlot = itemView.findViewById(R.id.tvRequestSlot);
            tvRequestRoomName = itemView.findViewById(R.id.tvRequestRoomName);
            tvRequestCapacity = itemView.findViewById(R.id.tvRequestCapacity);
            tvRequestedBy = itemView.findViewById(R.id.tvRequestedBy);
            btnApproveRequest = itemView.findViewById(R.id.btnApproveRequest);
            btnRejectRequest = itemView.findViewById(R.id.btnRejectRequest);
        }
    }
}