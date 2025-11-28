package com.example.mailappp;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    private TabLayout tabLayout;
    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private TextView emptyText;
    private TextView userEmailText;
    private Button logoutButton;
    private FloatingActionButton fabCompose;

    private EmailAdapter adapter;
    private MailHelper mailHelper;

    private String currentFolder = "INBOX";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mailHelper = new MailHelper(this);

        initViews();
        setupRecyclerView();
        setupTabs();
        setupListeners();

        loadEmails();
    }

    private void initViews() {
        tabLayout = findViewById(R.id.tabLayout);
        recyclerView = findViewById(R.id.recyclerView);
        progressBar = findViewById(R.id.progressBar);
        emptyText = findViewById(R.id.emptyText);
        userEmailText = findViewById(R.id.userEmailText);
        logoutButton = findViewById(R.id.logoutButton);
        fabCompose = findViewById(R.id.fabCompose);

        userEmailText.setText(mailHelper.getEmail());
    }

    private void setupRecyclerView() {
        adapter = new EmailAdapter();
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        adapter.setOnItemClickListener(email -> {
            Intent intent = new Intent(this, ReadEmailActivity.class);
            intent.putExtra("email", email);
            startActivity(intent);
        });
    }

    private void setupTabs() {
        tabLayout.addTab(tabLayout.newTab().setText("Входящие"));
        tabLayout.addTab(tabLayout.newTab().setText("Отправленные"));

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                if (tab.getPosition() == 0) {
                    currentFolder = "INBOX";
                } else {
                    currentFolder = "Sent";
                }
                loadEmails();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
                loadEmails();
            }
        });
    }

    private void setupListeners() {
        fabCompose.setOnClickListener(v -> {
            startActivity(new Intent(this, com.example.mailappp.ComposeActivity.class));
        });

        logoutButton.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Выход")
                    .setMessage("Выйти из аккаунта?")
                    .setPositiveButton("Да", (d, w) -> {
                        mailHelper.logout();
                        startActivity(new Intent(this, com.example.mailappp.LoginActivity.class));
                        finish();
                    })
                    .setNegativeButton("Нет", null)
                    .show();
        });
    }

    private void loadEmails() {
        progressBar.setVisibility(View.VISIBLE);
        emptyText.setVisibility(View.GONE);
        recyclerView.setVisibility(View.GONE);

        mailHelper.fetchEmails(currentFolder, 30, new MailHelper.EmailListCallback() {
            @Override
            public void onSuccess(List<Email> emails) {
                runOnUiThread(() -> {
                    progressBar.setVisibility(View.GONE);

                    if (emails.isEmpty()) {
                        emptyText.setVisibility(View.VISIBLE);
                        recyclerView.setVisibility(View.GONE);
                    } else {
                        emptyText.setVisibility(View.GONE);
                        recyclerView.setVisibility(View.VISIBLE);
                        adapter.setEmails(emails);
                    }
                });
            }

            @Override
            public void onError(String message) {
                runOnUiThread(() -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(MainActivity.this, message, Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
    }
}