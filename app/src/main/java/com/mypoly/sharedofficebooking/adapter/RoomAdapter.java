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
import com.mypoly.sharedofficebooking.model.Room;

import java.util.ArrayList;
import java.util.List;

public class RoomAdapter extends RecyclerView.Adapter<RoomAdapter.RoomViewHolder> {
    public interface OnRoomClickListener {
        void onRoomClicked(Room room);
    }

    private final List<Room> rooms = new ArrayList<>();
    private final boolean managerMode;
    private final OnRoomClickListener listener;

    public RoomAdapter(boolean managerMode, OnRoomClickListener listener) {
        this.managerMode = managerMode;
        this.listener = listener;
    }

    public void submitList(List<Room> newRooms) {
        rooms.clear();
        if (newRooms != null) {
            rooms.addAll(newRooms);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RoomViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_room_card, parent, false);
        return new RoomViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RoomViewHolder holder, int position) {
        Room room = rooms.get(position);
        holder.tvRoomName.setText(room.getRoomName());

        if (room.isBooked()) {
            String statusText = "PENDING".equalsIgnoreCase(room.getOccupiedStatus())
                    ? "Pending"
                    : "Occupied";
            holder.tvRoomMeta.setText(room.getCapacity() + " Pax • " + statusText);
            String label = room.getOccupiedByName().isEmpty()
                    ? statusText
                    : statusText + ": " + room.getOccupiedByName();
            holder.btnRoomAction.setText(label);
            holder.btnRoomAction.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#DC2626")));
            holder.btnRoomAction.setEnabled(false);
            holder.btnRoomAction.setOnClickListener(null);
        } else {
            holder.tvRoomMeta.setText(room.getCapacity() + " Pax • Vacant");
            holder.btnRoomAction.setText(managerMode ? "Book" : "Request Booking");
            holder.btnRoomAction.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#16A34A")));
            holder.btnRoomAction.setEnabled(true);
            holder.btnRoomAction.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onRoomClicked(room);
                }
            });
        }
    }

    @Override
    public int getItemCount() {
        return rooms.size();
    }

    static class RoomViewHolder extends RecyclerView.ViewHolder {
        final TextView tvRoomName;
        final TextView tvRoomMeta;
        final Button btnRoomAction;

        RoomViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRoomName = itemView.findViewById(R.id.tvRoomName);
            tvRoomMeta = itemView.findViewById(R.id.tvRoomMeta);
            btnRoomAction = itemView.findViewById(R.id.btnRoomAction);
        }
    }
}