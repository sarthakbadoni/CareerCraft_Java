package com.example.testapplication;

import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class ChatMessageAdapter
        extends RecyclerView.Adapter<ChatMessageAdapter.ViewHolder> {

    ArrayList<ChatMessage> messages;

    public ChatMessageAdapter(ArrayList<ChatMessage> messages) {
        this.messages = messages;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {

        View view = LayoutInflater.from(
                parent.getContext()
        ).inflate(
                R.layout.chat_item,
                parent,
                false
        );

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ViewHolder holder,
            int position
    ) {

        ChatMessage message =
                messages.get(position);

        holder.tvMessage.setText(
                message.message
        );

        LinearLayout.LayoutParams params =
                (LinearLayout.LayoutParams)
                        holder.tvMessage.getLayoutParams();

        if(message.isUser){

            holder.container.setGravity(Gravity.END);

            holder.tvMessage.setBackgroundResource(
                    R.drawable.bg_user_message
            );

            holder.tvMessage.setTextColor(
                    0xFFFFFFFF
            );

        }
        else{

            holder.container.setGravity(Gravity.START);

            holder.tvMessage.setBackgroundResource(
                    R.drawable.bg_ai_message
            );

            holder.tvMessage.setTextColor(
                    0xFFFFFFFF
            );
        }

        holder.tvMessage.setLayoutParams(params);
    }

    @Override
    public int getItemCount() {
        return messages.size();
    }

    static class ViewHolder
            extends RecyclerView.ViewHolder {

        TextView tvMessage;

        LinearLayout container;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            tvMessage =
                    itemView.findViewById(R.id.tvMessage);

            container =
                    itemView.findViewById(R.id.chatContainer);
        }
    }
}