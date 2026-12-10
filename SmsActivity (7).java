package com.example.nickwilliamscs360project2;

import android.Manifest;
import android.app.Activity;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

public class SmsActivity extends Activity {

    private static final int SMS_PERMISSION_CODE = 100;
    private TextView tvSmsStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sms);

        tvSmsStatus = findViewById(R.id.tvSmsStatus);
        Button btnGrant = findViewById(R.id.btnGrantSms);
        Button btnDeny = findViewById(R.id.btnDenySms);
        Button btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v ->finish());

        // Grant button — request SMS permission
        btnGrant.setOnClickListener(v -> {
            if (checkSelfPermission(Manifest.permission.SEND_SMS)
                    == PackageManager.PERMISSION_GRANTED) {
                tvSmsStatus.setText("SMS notifications are enabled.");
            } else {
                requestPermissions(
                        new String[]{Manifest.permission.SEND_SMS},
                        SMS_PERMISSION_CODE);
            }
        });

        // Deny button — continue without SMS
        btnDeny.setOnClickListener(v -> {
            tvSmsStatus.setText("SMS notifications disabled. App will continue without them.");
        });
    }

    // Handle permission result
    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == SMS_PERMISSION_CODE) {
            if (grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                tvSmsStatus.setText("SMS notifications are enabled.");
                Toast.makeText(this, "Permission granted", Toast.LENGTH_SHORT).show();
            } else {
                tvSmsStatus.setText("Permission denied. App will continue without SMS notifications.");
                Toast.makeText(this, "Permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }

    // Send SMS alert — called when inventory hits zero
    public static void sendSmsAlert(Activity activity, String phoneNumber, String itemName) {
        if (activity.checkSelfPermission(Manifest.permission.SEND_SMS)
                == PackageManager.PERMISSION_GRANTED) {
            SmsManager smsManager = SmsManager.getDefault();
            smsManager.sendTextMessage(phoneNumber, null,
                    itemName + " is out of stock!", null, null);
        }
    }
}