package com.example.mailappp;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.Toast;

public class ComposeActivity extends AppCompatActivity {

    private ImageButton backButton;
    private EditText toInput;
    private EditText subjectInput;
    private EditText bodyInput;
    private Button sendButton;
    private ProgressBar progressBar;

    private MailHelper mailHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_compose);

        mailHelper = new MailHelper(this);

        initViews();
        handleIntent();
    }

    private void initViews() {
        backButton = findViewById(R.id.backButton);
        toInput = findViewById(R.id.toInput);
        subjectInput = findViewById(R.id.subjectInput);
        bodyInput = findViewById(R.id.bodyInput);
        sendButton = findViewById(R.id.sendButton);
        progressBar = findViewById(R.id.progressBar);

        backButton.setOnClickListener(v -> finish());
        sendButton.setOnClickListener(v -> sendEmail());
    }

    private void handleIntent() {
        // Для ответа на письмо
        if (getIntent().hasExtra("reply_to")) {
            toInput.setText(getIntent().getStringExtra("reply_to"));
            subjectInput.setText(getIntent().getStringExtra("subject"));
        }
    }

    private void sendEmail() {
        String to = toInput.getText().toString().trim();
        String subject = subjectInput.getText().toString().trim();
        String body = bodyInput.getText().toString().trim();

        if (to.isEmpty()) {
            toInput.setError("Введите email получателя");
            return;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(to).matches()) {
            toInput.setError("Неверный формат email");
            return;
        }

        if (subject.isEmpty()) {
            subject = "(Без темы)";
        }

        // Добавляем логирование
        android.util.Log.d("ComposeActivity", "Sending email to: " + to);
        android.util.Log.d("ComposeActivity", "Subject: " + subject);

        setLoading(true);

        mailHelper.sendEmail(to, subject, body, new MailHelper.SendCallback() {
            @Override
            public void onSuccess() {
                runOnUiThread(() -> {
                    android.util.Log.d("ComposeActivity", "Email sent successfully!");
                    setLoading(false);
                    Toast.makeText(ComposeActivity.this, "Письмо отправлено!", Toast.LENGTH_SHORT).show();
                    finish();
                });
            }

            @Override
            public void onError(String message) {
                runOnUiThread(() -> {
                    android.util.Log.e("ComposeActivity", "Send failed: " + message);
                    setLoading(false);
                    Toast.makeText(ComposeActivity.this, message, Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    private void setLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        sendButton.setEnabled(!loading);
        toInput.setEnabled(!loading);
        subjectInput.setEnabled(!loading);
        bodyInput.setEnabled(!loading);
    }
}