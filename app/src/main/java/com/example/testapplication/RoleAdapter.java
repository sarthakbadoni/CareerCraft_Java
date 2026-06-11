package com.example.testapplication;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;

public class RoleAdapter extends RecyclerView.Adapter<RoleAdapter.RoleViewHolder> {

    Context context;
    ArrayList<String> roles;
    RoleClickListener listener;

    public interface RoleClickListener {
        void onClick(String role);
    }

    public RoleAdapter(Context context, ArrayList<String> roles, RoleClickListener listener) {
        this.context = context;
        this.roles = roles;
        this.listener = listener;
    }

    @Override
    public RoleViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_role_card, parent, false);

        return new RoleViewHolder(view);
    }

    @Override
    public void onBindViewHolder(RoleViewHolder holder, int position) {

        String role = roles.get(position);

        holder.tvRole.setText(role);

        holder.card.setOnClickListener(v -> listener.onClick(role));
    }

    @Override
    public int getItemCount() {
        return roles.size();
    }

    static class RoleViewHolder extends RecyclerView.ViewHolder {

        TextView tvRole;
        MaterialCardView card;

        public RoleViewHolder(View itemView) {
            super(itemView);

            tvRole = itemView.findViewById(R.id.tvRole);
            card = itemView.findViewById(R.id.roleCard);
        }
    }
}