package com.app.lab.rcelab_nowsecure;

import android.os.Bundle;
import android.support.v4.content.ContextCompat;
import android.support.v7.app.AppCompatActivity;
import android.widget.TextView;

import java.io.File;


public class MainActivity extends AppCompatActivity {
    private TextView statusTextView;
    private TextView titleTextView;
    private Thread monitoringThread;
    private boolean isMonitoring = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        titleTextView = findViewById(R.id.title_text);
        statusTextView = findViewById(R.id.status_text);

        if (titleTextView == null || statusTextView == null) {
            createSimpleLayout();
        }

        startSecurityMonitoring();
    }

    private void createSimpleLayout() {
        android.widget.LinearLayout layout = new android.widget.LinearLayout(this);
        layout.setOrientation(android.widget.LinearLayout.VERTICAL);
        layout.setGravity(android.view.Gravity.CENTER);
        layout.setPadding(32, 32, 32, 32);

        titleTextView = new TextView(this);
        titleTextView.setText("RCE Lab");
        titleTextView.setTextSize(36);
        titleTextView.setGravity(android.view.Gravity.CENTER);
        titleTextView.setPadding(0, 0, 0, 48);

        statusTextView = new TextView(this);
        statusTextView.setTextSize(24);
        statusTextView.setGravity(android.view.Gravity.CENTER);

        layout.addView(titleTextView);
        layout.addView(statusTextView);

        setContentView(layout);
    }

    private void startSecurityMonitoring() {
        isMonitoring = true;
        monitoringThread = new Thread(() -> {
            while (isMonitoring) {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        updateSecurityStatus();
                    }
                });
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException e) {
                    break;
                }
            }
        });
        monitoringThread.start();
    }

    private void updateSecurityStatus() {
        File pwnedFile = new File(getFilesDir(), "pwned.txt");
        boolean isSecure = !pwnedFile.exists();

        if (statusTextView != null) {
            if (isSecure) {
                statusTextView.setText("SECURE");
                statusTextView.setTextColor(ContextCompat.getColor(this, R.color.secure_color));
                statusTextView.setTypeface(null, android.graphics.Typeface.BOLD);
            } else {
                statusTextView.setText("COMPROMISED");
                statusTextView.setTextColor(ContextCompat.getColor(this, R.color.compromised_color));
                statusTextView.setTypeface(null, android.graphics.Typeface.BOLD);
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        isMonitoring = false;
        if (monitoringThread != null) {
            monitoringThread.interrupt();
        }
    }
}