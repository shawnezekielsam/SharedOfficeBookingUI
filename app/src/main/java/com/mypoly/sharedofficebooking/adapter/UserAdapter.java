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
import com.mypoly.sharedofficebooking.model.User;
import com.mypoly.sharedofficebooking.model.UserRole;

import java.util.ArrayList;
import java.util.List;

public class UserAdapter extends RecyclerView.Adapter<UserAdapter.UserViewHolder> {
    public interface OnUserActionListener {
        void onEditUser(User user);

        void onDeleteUser(User user);
    }

    private final List<User> users = new ArrayList<>();
    private final String currentUsername;
    private final OnUserActionListener listener;

    public UserAdapter(String currentUsername, OnUserActionListener listener) {
        this.currentUsername = currentUsername != null ? currentUsername : "";
        this.listener = listener;
    }

    public void submitList(List<User> newUsers) {
        users.clear();
        if (newUsers != null) {
            users.addAll(newUsers);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_user_card, parent, false);
        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        User user = users.get(position);
        holder.tvStaffName.setText(user.getFullName());
        holder.tvStaffUsername.setText("Username: " + user.getUsername());
        holder.tvStaffEmail.setText("Email: " + user.getEmail());
        holder.tvStaffContact.setText("Contact: " + user.getContact());

        boolean isManager = user.getRole() == UserRole.MANAGER;
        holder.tvStaffRoleBadge.setText(isManager ? "MANAGER" : "EMPLOYEE");
        holder.tvStaffRoleBadge.setBackgroundColor(Color.parseColor(isManager ? "#16A34A" : "#1D4ED8"));

        holder.btnEditStaff.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEditUser(user);
            }
        });

        boolean isCurrentUser = user.getUsername().equalsIgnoreCase(currentUsername);
        holder.btnDeleteStaff.setEnabled(!isCurrentUser);
        holder.btnDeleteStaff.setAlpha(isCurrentUser ? 0.5f : 1.0f);
        holder.btnDeleteStaff.setText(isCurrentUser ? "Current User" : "Delete");
        holder.btnDeleteStaff.setOnClickListener(v -> {
            if (!isCurrentUser && listener != null) {
                listener.onDeleteUser(user);
            }
        });
    }

    @Override
    public int getItemCount() {
        return users.size();
    }

    static class UserViewHolder extends RecyclerView.ViewHolder {
        final TextView tvStaffName;
        final TextView tvStaffRoleBadge;
        final TextView tvStaffUsername;
        final TextView tvStaffEmail;
        final TextView tvStaffContact;
        final Button btnEditStaff;
        final Button btnDeleteStaff;

        UserViewHolder(@NonNull View itemView) {
            super(itemView);
            tvStaffName = itemView.findViewById(R.id.tvStaffName);
            tvStaffRoleBadge = itemView.findViewById(R.id.tvStaffRoleBadge);
            tvStaffUsername = itemView.findViewById(R.id.tvStaffUsername);
            tvStaffEmail = itemView.findViewById(R.id.tvStaffEmail);
            tvStaffContact = itemView.findViewById(R.id.tvStaffContact);
            btnEditStaff = itemView.findViewById(R.id.btnEditStaff);
            btnDeleteStaff = itemView.findViewById(R.id.btnDeleteStaff);
        }
    }
}