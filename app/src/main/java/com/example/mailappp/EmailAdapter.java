package com.example.mailappp;

import android.graphics.Color;
import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class EmailAdapter extends RecyclerView.Adapter<EmailAdapter.ViewHolder> {

    private List<Email> emails = new ArrayList<>();
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Email email);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void setEmails(List<Email> emails) {
        this.emails = emails;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_email, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Email email = emails.get(position);
        holder.bind(email);
    }

    @Override
    public int getItemCount() {
        return emails.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {

        TextView avatarText;
        TextView senderText;
        TextView subjectText;
        TextView previewText;
        TextView dateText;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            avatarText = itemView.findViewById(R.id.avatarText);
            senderText = itemView.findViewById(R.id.senderText);
            subjectText = itemView.findViewById(R.id.subjectText);
            previewText = itemView.findViewById(R.id.previewText);
            dateText = itemView.findViewById(R.id.dateText);

            itemView.setOnClickListener(v -> {
                int pos = getAdapterPosition();
                if (pos != RecyclerView.NO_POSITION && listener != null) {
                    listener.onItemClick(emails.get(pos));
                }
            });
        }

        void bind(Email email) {
            avatarText.setText(email.getInitial());
            senderText.setText(email.getSenderName());
            subjectText.setText(email.getSubject());

            String preview = email.getBody();
            if (preview != null && preview.length() > 80) {
                preview = preview.substring(0, 80) + "...";
            }
            previewText.setText(preview != null ? preview.trim() : "");

            dateText.setText(formatDate(email.getDate()));

            // Стиль для непрочитанных
            int style = email.isRead() ? Typeface.NORMAL : Typeface.BOLD;
            senderText.setTypeface(null, style);
            subjectText.setTypeface(null, style);

            // Цвет аватара
            int[] colors = {
                    Color.parseColor("#1976D2"),
                    Color.parseColor("#388E3C"),
                    Color.parseColor("#F57C00"),
                    Color.parseColor("#7B1FA2"),
                    Color.parseColor("#C2185B"),
                    Color.parseColor("#00796B")
            };
            int colorIndex = Math.abs(email.getFrom() != null ? email.getFrom().hashCode() : 0) % colors.length;
            avatarText.getBackground().setTint(colors[colorIndex]);
        }

        String formatDate(Date date) {
            if (date == null) return "";

            Calendar today = Calendar.getInstance();
            Calendar emailDate = Calendar.getInstance();
            emailDate.setTime(date);

            if (today.get(Calendar.YEAR) == emailDate.get(Calendar.YEAR) &&
                    today.get(Calendar.DAY_OF_YEAR) == emailDate.get(Calendar.DAY_OF_YEAR)) {
                return new SimpleDateFormat("HH:mm", Locale.getDefault()).format(date);
            } else {
                return new SimpleDateFormat("d MMM", new Locale("ru")).format(date);
            }
        }
    }
}