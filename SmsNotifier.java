package com.example.nickwilliamscs360project2.ui.sms;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.telephony.SmsManager;

/**
 * Sends low-stock SMS alerts. Moved out of SmsActivity so the alert logic is not
 * tied to one screen and can be called from anywhere that has a Context.
 */
public final class SmsNotifier {

    private SmsNotifier() { }

    /** Returns true if a message was sent, false if permission is missing or the number is blank. */
    public static boolean sendOutOfStockAlert(Context context, String phoneNumber, String itemName) {
        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            return false;
        }
        if (context.checkSelfPermission(Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) {
            return false;
        }
        SmsManager smsManager = context.getSystemService(SmsManager.class);
        smsManager.sendTextMessage(phoneNumber.trim(), null, itemName + " is out of stock!", null, null);
        return true;
    }
}
