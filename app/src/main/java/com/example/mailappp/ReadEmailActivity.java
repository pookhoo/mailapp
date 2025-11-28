package com.example.mailappp;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Locale;

public class ReadEmailActivity extends AppCompatActivity {

    private ImageButton backButton;
    private TextView avatarText;
    private TextView senderText;
    private TextView dateText;
    private TextView subjectText;
    private TextView bodyText;
    private Button replyButton;

    private Email email;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_read_email);

        email = (Email) getIntent().getSerializableExtra("email");

        if (email == null) {
            finish();
            return;
        }

        initViews();
        displayEmail();
    }

    private void initViews() {
        backButton = findViewById(R.id.backButton);
        avatarText = findViewById(R.id.avatarText);
        senderText = findViewById(R.id.senderText);
        dateText = findViewById(R.id.dateText);
        subjectText = findViewById(R.id.subjectText);
        bodyText = findViewById(R.id.bodyText);
        replyButton = findViewById(R.id.replyButton);

        backButton.setOnClickListener(v -> finish());

        replyButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, ComposeActivity.class);
            intent.putExtra("reply_to", email.getFrom());
            intent.putExtra("subject", "Re: " + email.getSubject());
            startActivity(intent);
        });
    }

    private void displayEmail() {
        avatarText.setText(email.getInitial());
        senderText.setText(email.getFrom());
        subjectText.setText(email.getSubject());
        bodyText.setText(email.getBody());

        if (email.getDate() != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("d MMMM yyyy, HH:mm", new Locale("ru"));
            dateText.setText(sdf.format(email.getDate()));
        }

        int[] colors = {0xFF1976D2, 0xFF388E3C, 0xFFF57C00, 0xFF7B1FA2, 0xFFC2185B, 0xFF00796B};
        int colorIndex = Math.abs(email.getFrom() != null ? email.getFrom().hashCode() : 0) % colors.length;
        avatarText.getBackground().setTint(colors[colorIndex]);
    }
}