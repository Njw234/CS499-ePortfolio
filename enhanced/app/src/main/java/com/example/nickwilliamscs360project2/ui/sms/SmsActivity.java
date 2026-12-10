package com.example.nickwilliamscs360project2.ui.sms;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.nickwilliamscs360project2.R;

/**
 * SMS permission screen. Uses the Activity Result API in place of the
 * deprecated requestPermissions / onRequestPermissionsResult pair.
 */
public class SmsActivity extends AppCompatActivity {

    private TextView tvSmsStatus;

    private final ActivityResultLauncher<String> permissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted) {
                    tvSmsStatus.setText("SMS notifications are enabled.");
                    Toast.makeText(this, "Permission granted", Toast.LENGTH_SHORT).show();
                } else {
                    tvSmsStatus.setText("Permission denied. App will continue without SMS notifications.");
                    Toast.makeText(this, "Permission denied", Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sms);

        tvSmsStatus = findViewById(R.id.tvSmsStatus);
        Button btnGrant = findViewById(R.id.btnGrantSms);
        Button btnDeny = findViewById(R.id.btnDenySms);
        Button btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> finish());

        btnGrant.setOnClickListener(v -> {
            if (checkSelfPermission(Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED) {
                tvSmsStatus.setText("SMS notifications are enabled.");
            } else {
                permissionLauncher.launch(Manifest.permission.SEND_SMS);
            }
        });

        btnDeny.setOnClickListener(v ->
                tvSmsStatus.setText("SMS notifications disabled. App will continue without them."));
    }
}
