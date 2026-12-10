package com.example.nickwilliamscs360project2.ui.inventory;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.nickwilliamscs360project2.R;
import com.example.nickwilliamscs360project2.algorithms.SortOption;
import com.example.nickwilliamscs360project2.model.Item;
import com.example.nickwilliamscs360project2.model.User;
import com.example.nickwilliamscs360project2.ui.ViewModelFactory;
import com.example.nickwilliamscs360project2.ui.login.LoginActivity;
import com.example.nickwilliamscs360project2.ui.sms.SmsActivity;

import java.util.List;

/**
 * View: observes the item list and messages from the ViewModel and displays them.
 * All database calls and quantity math moved out of this class.
 */
public class InventoryActivity extends AppCompatActivity implements InventoryAdapter.ItemActionListener {

    private static final String EXTRA_USERNAME = "extra_username";
    private static final String EXTRA_ROLE = "extra_role";

    private InventoryViewModel viewModel;

    /** Starts this screen for a logged-in user. The role is passed on for role-based checks. */
    public static Intent newIntent(Context context, User user) {
        Intent intent = new Intent(context, InventoryActivity.class);
        intent.putExtra(EXTRA_USERNAME, user.getUsername());
        intent.putExtra(EXTRA_ROLE, user.getRole());
        return intent;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inventory);

        viewModel = new ViewModelProvider(this, new ViewModelFactory(this)).get(InventoryViewModel.class);

        InventoryAdapter adapter = new InventoryAdapter(this);
        RecyclerView recyclerView = findViewById(R.id.recyclerInventory);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        Button btnAddItem = findViewById(R.id.btnAddItem);
        Button btnLogout = findViewById(R.id.btnLogout);
        Button btnSmsSettings = findViewById(R.id.btnSmsSettings);

        btnAddItem.setOnClickListener(v -> showAddItemDialog());
        btnSmsSettings.setOnClickListener(v -> startActivity(new Intent(this, SmsActivity.class)));
        btnLogout.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });

        setUpSearchAndSort();

        // The View only observes. Search, sort and low-stock picks all happen in the ViewModel.
        viewModel.getVisibleItems().observe(this, adapter::submitList);

        TextView tvLowStock = findViewById(R.id.tvLowStock);
        viewModel.getLowStock().observe(this, low -> showLowStock(tvLowStock, low));

        viewModel.getMessage().observe(this, event -> {
            String text = event.getContentIfNotHandled();
            if (text != null) {
                Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.getOutOfStock().observe(this, event -> {
            Item item = event.getContentIfNotHandled();
            if (item != null) {
                Toast.makeText(this, item.getName() + " is out of stock!", Toast.LENGTH_LONG).show();
            }
        });
    }

    private void setUpSearchAndSort() {
        EditText etSearch = findViewById(R.id.etSearch);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                viewModel.onSearchChanged(s.toString());
            }
            @Override public void afterTextChanged(Editable s) { }
        });

        Spinner spinnerSort = findViewById(R.id.spinnerSort);
        ArrayAdapter<SortOption> sortAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, SortOption.values());
        sortAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSort.setAdapter(sortAdapter);
        // Restore the saved choice after rotation
        SortOption current = viewModel.getSortOption().getValue();
        if (current != null) {
            spinnerSort.setSelection(current.ordinal());
        }
        spinnerSort.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                viewModel.onSortSelected(SortOption.values()[position]);
            }
            @Override public void onNothingSelected(AdapterView<?> parent) { }
        });
    }

    private void showLowStock(TextView banner, List<Item> low) {
        if (low == null || low.isEmpty()) {
            banner.setVisibility(View.GONE);
            return;
        }
        StringBuilder text = new StringBuilder("Restock soon: ");
        for (int i = 0; i < low.size(); i++) {
            if (i > 0) text.append(", ");
            text.append(low.get(i).getName()).append(" (").append(low.get(i).getQuantity()).append(")");
        }
        banner.setText(text);
        banner.setVisibility(View.VISIBLE);
    }

    // --- Row actions are forwarded straight to the ViewModel ---

    @Override
    public void onIncrement(Item item) { viewModel.onIncrement(item); }

    @Override
    public void onDecrement(Item item) { viewModel.onDecrement(item); }

    @Override
    public void onDelete(Item item) {
        new AlertDialog.Builder(this)
                .setTitle("Delete item")
                .setMessage("Remove " + item.getName() + " from inventory?")
                .setPositiveButton("Delete", (d, w) -> viewModel.onDelete(item))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showAddItemDialog() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 20);

        EditText etName = new EditText(this);
        etName.setHint("Item name");
        layout.addView(etName);

        EditText etQty = new EditText(this);
        etQty.setHint("Quantity");
        etQty.setInputType(InputType.TYPE_CLASS_NUMBER);
        layout.addView(etQty);

        new AlertDialog.Builder(this)
                .setTitle("Add New Item")
                .setView(layout)
                .setPositiveButton("Add", (dialog, which) -> viewModel.onAddItem(
                        etName.getText().toString(), etQty.getText().toString()))
                .setNegativeButton("Cancel", null)
                .show();
    }
}
