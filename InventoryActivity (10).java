package com.example.nickwilliamscs360project2;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class InventoryActivity extends Activity {

    private LinearLayout inventoryContainer;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inventory);

        // Initialize views
        inventoryContainer = findViewById(R.id.inventoryContainer);
        Button btnAddItem = findViewById(R.id.btnAddItem);
        Button btnLogout = findViewById(R.id.btnLogout);
        Button btnSmsSettings = findViewById(R.id.btnSmsSettings);
        btnSmsSettings.setOnClickListener(v -> {
            Intent intent = new Intent(InventoryActivity.this, SmsActivity.class);
            startActivity(intent);

        });

        // Initialize database
        dbHelper = new DatabaseHelper(this);

        // Load inventory on start
        loadInventory();

        // Add item button
        btnAddItem.setOnClickListener(v -> showAddItemDialog());

        // Logout button
        btnLogout.setOnClickListener(v -> {
            Intent intent = new Intent(InventoryActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });
    }

    // Load all items from database and display them
    private void loadInventory() {
        inventoryContainer.removeAllViews();
        Cursor cursor = dbHelper.getAllItems();

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(0);
                String name = cursor.getString(1);
                int qty = cursor.getInt(2);
                addItemRow(id, name, qty);
            } while (cursor.moveToNext());
        }
        cursor.close();
    }

    // Dynamically add a row for each inventory item
    private void addItemRow(int id, String name, int qty) {
        // Create row layout
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(8, 8, 8, 8);

        // Item name
        TextView tvName = new TextView(this);
        tvName.setText(name);
        tvName.setLayoutParams(new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 2f));

        // Quantity
        TextView tvQty = new TextView(this);
        tvQty.setText(String.valueOf(qty));
        tvQty.setLayoutParams(new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        // Decrement button
        Button btnMinus = new Button(this);
        btnMinus.setText("-");
        btnMinus.setOnClickListener(v -> {
            int currentQty = Integer.parseInt(tvQty.getText().toString());
            if (currentQty > 0) {
                int newQty = currentQty - 1;
                dbHelper.updateQuantity(id, newQty);
                tvQty.setText(String.valueOf(newQty));
                // Check for zero quantity
                if (newQty == 0) {
                    Toast.makeText(this, name + " is out of stock!", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Increment button
        Button btnPlus = new Button(this);
        btnPlus.setText("+");
        btnPlus.setOnClickListener(v -> {
            int currentQty = Integer.parseInt(tvQty.getText().toString());
            int newQty = currentQty + 1;
            dbHelper.updateQuantity(id, newQty);
            tvQty.setText(String.valueOf(newQty));
        });

        // Delete button
        Button btnDelete = new Button(this);
        btnDelete.setText("X");
        btnDelete.setOnClickListener(v -> {
            dbHelper.deleteItem(id);
            inventoryContainer.removeView(row);
            Toast.makeText(this, name + " removed", Toast.LENGTH_SHORT).show();
        });

        // Add all views to row
        row.addView(tvName);
        row.addView(tvQty);
        row.addView(btnMinus);
        row.addView(btnPlus);
        row.addView(btnDelete);

        // Add row to container
        inventoryContainer.addView(row);
    }

    // Dialog to add a new item
    private void showAddItemDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Add New Item");

        // Input fields
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 20);

        EditText etName = new EditText(this);
        etName.setHint("Item name");
        layout.addView(etName);

        EditText etQty = new EditText(this);
        etQty.setHint("Quantity");
        etQty.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        layout.addView(etQty);

        builder.setView(layout);

        builder.setPositiveButton("Add", (dialog, which) -> {
            String name = etName.getText().toString().trim();
            String qtyStr = etQty.getText().toString().trim();

            if (name.isEmpty() || qtyStr.isEmpty()) {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            int qty = Integer.parseInt(qtyStr);
            dbHelper.addItem(name, qty);
            loadInventory();
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }
}