package com.example.nickwilliamscs360project2;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.example.nickwilliamscs360project2.data.AppDatabase;
import com.example.nickwilliamscs360project2.data.InventoryItem;
import com.example.nickwilliamscs360project2.data.Result;
import com.example.nickwilliamscs360project2.data.Roles;
import com.example.nickwilliamscs360project2.data.Session;
import com.example.nickwilliamscs360project2.data.User;
import com.example.nickwilliamscs360project2.data.WarehouseRepository;

import java.util.List;

public class InventoryActivity extends Activity {

    private LinearLayout inventoryContainer;
    private EditText etSearch;
    private WarehouseRepository repo;
    private User user;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // No signed-in user (e.g. app was restarted): send back to login
        user = Session.current();
        if (user == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_inventory);

        inventoryContainer = findViewById(R.id.inventoryContainer);
        etSearch = findViewById(R.id.etSearch);
        Button btnAddItem = findViewById(R.id.btnAddItem);
        Button btnLogout = findViewById(R.id.btnLogout);
        Button btnSmsSettings = findViewById(R.id.btnSmsSettings);
        TextView tvTitle = findViewById(R.id.tvInventoryTitle);

        repo = new WarehouseRepository(this);
        tvTitle.setText("Inventory (" + user.role + ")");

        // Only show actions the role is allowed to use (the repository checks again on every write)
        btnAddItem.setVisibility(Roles.canAddItems(user.role) ? View.VISIBLE : View.GONE);
        btnAddItem.setOnClickListener(v -> showAddItemDialog());

        btnSmsSettings.setOnClickListener(v ->
                startActivity(new Intent(InventoryActivity.this, SmsActivity.class)));

        btnLogout.setOnClickListener(v -> {
            Session.end();
            startActivity(new Intent(InventoryActivity.this, LoginActivity.class));
            finish();
        });

        // Search runs a parameterized query against the database
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void afterTextChanged(Editable s) { loadInventory(); }
        });

        loadInventory();
    }

    private void loadInventory() {
        String query = etSearch.getText().toString();
        AppDatabase.IO.execute(() -> {
            List<InventoryItem> items = repo.getItems(query);
            runOnUiThread(() -> {
                inventoryContainer.removeAllViews();
                for (InventoryItem item : items) addItemRow(item);
            });
        });
    }

    private void addItemRow(InventoryItem item) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(8, 8, 8, 8);

        TextView tvName = new TextView(this);
        tvName.setText(item.name);
        tvName.setLayoutParams(new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 2f));

        TextView tvQty = new TextView(this);
        tvQty.setText(String.valueOf(item.quantity));
        tvQty.setLayoutParams(new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        Button btnMinus = new Button(this);
        btnMinus.setText("-");
        btnMinus.setOnClickListener(v -> adjust(item, -1, tvQty));

        Button btnPlus = new Button(this);
        btnPlus.setText("+");
        btnPlus.setOnClickListener(v -> adjust(item, +1, tvQty));

        row.addView(tvName);
        row.addView(tvQty);
        row.addView(btnMinus);
        row.addView(btnPlus);

        if (Roles.canDeleteItems(user.role)) {
            Button btnDelete = new Button(this);
            btnDelete.setText("X");
            btnDelete.setOnClickListener(v -> confirmDelete(item, row));
            row.addView(btnDelete);
        }

        inventoryContainer.addView(row);
    }

    private void adjust(InventoryItem item, int delta, TextView tvQty) {
        AppDatabase.IO.execute(() -> {
            Result<InventoryItem> result = repo.adjustQuantity(user, item.id, delta);
            runOnUiThread(() -> {
                if (!result.ok) {
                    Toast.makeText(this, result.message, Toast.LENGTH_SHORT).show();
                    return;
                }
                tvQty.setText(String.valueOf(result.data.quantity));
                if (result.data.quantity == 0) {
                    Toast.makeText(this, item.name + " is out of stock!", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void confirmDelete(InventoryItem item, View row) {
        new AlertDialog.Builder(this)
                .setTitle("Delete " + item.name + "?")
                .setMessage("This can't be undone. The change will be recorded in the audit log.")
                .setPositiveButton("Delete", (d, w) -> AppDatabase.IO.execute(() -> {
                    Result<Void> result = repo.deleteItem(user, item.id);
                    runOnUiThread(() -> {
                        if (result.ok) inventoryContainer.removeView(row);
                        Toast.makeText(this, result.message, Toast.LENGTH_SHORT).show();
                    });
                }))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showAddItemDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Add New Item");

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

            int qty;
            try {
                qty = Integer.parseInt(qtyStr);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Quantity is too large", Toast.LENGTH_SHORT).show();
                return;
            }

            AppDatabase.IO.execute(() -> {
                Result<InventoryItem> result = repo.addItem(user, name, qty);
                runOnUiThread(() -> {
                    Toast.makeText(this, result.message, Toast.LENGTH_SHORT).show();
                    if (result.ok) loadInventory();
                });
            });
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }
}
