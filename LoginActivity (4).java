package com.example.nickwilliamscs360project2;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import com.example.nickwilliamscs360project2.data.AppDatabase;
import com.example.nickwilliamscs360project2.data.Result;
import com.example.nickwilliamscs360project2.data.Session;
import com.example.nickwilliamscs360project2.data.User;
import com.example.nickwilliamscs360project2.data.WarehouseRepository;

public class LoginActivity extends Activity {

    private EditText etUsername, etPassword;
    private Spinner spinnerRole;
    private Button btnLogin, btnCreateAccount;
    private WarehouseRepository repo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        spinnerRole = findViewById(R.id.spinnerRole);
        btnLogin = findViewById(R.id.btnLogin);
        btnCreateAccount = findViewById(R.id.btnCreateAccount);

        repo = new WarehouseRepository(this);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, R.array.roles_array, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerRole.setAdapter(adapter);

        btnLogin.setOnClickListener(v -> {
            String username = etUsername.getText().toString().trim();
            char[] password = readPassword();
            if (username.isEmpty() || password.length == 0) {
                Toast.makeText(this, "Please enter username and password", Toast.LENGTH_SHORT).show();
                return;
            }
            setBusy(true);
            // Hashing and queries run off the main thread
            AppDatabase.IO.execute(() -> {
                Result<User> result = repo.login(username, password);
                runOnUiThread(() -> {
                    setBusy(false);
                    if (result.ok) {
                        Session.start(result.data);
                        etPassword.setText("");
                        startActivity(new Intent(LoginActivity.this, InventoryActivity.class));
                        finish();
                    } else {
                        Toast.makeText(this, result.message, Toast.LENGTH_SHORT).show();
                    }
                });
            });
        });

        btnCreateAccount.setOnClickListener(v -> {
            String username = etUsername.getText().toString().trim();
            char[] password = readPassword();
            String role = spinnerRole.getSelectedItem().toString();
            if (username.isEmpty() || password.length == 0) {
                Toast.makeText(this, "Please enter username and password", Toast.LENGTH_SHORT).show();
                return;
            }
            setBusy(true);
            AppDatabase.IO.execute(() -> {
                Result<User> result = repo.register(username, password, role);
                runOnUiThread(() -> {
                    setBusy(false);
                    Toast.makeText(this, result.message, Toast.LENGTH_LONG).show();
                });
            });
        });
    }

    /** Copies the password into a char[] that the repository wipes after use. */
    private char[] readPassword() {
        Editable e = etPassword.getText();
        char[] out = new char[e.length()];
        e.getChars(0, e.length(), out, 0);
        return out;
    }

    private void setBusy(boolean busy) {
        btnLogin.setEnabled(!busy);
        btnCreateAccount.setEnabled(!busy);
    }
}
