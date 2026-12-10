package com.example.nickwilliamscs360project2.ui.login;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.nickwilliamscs360project2.R;
import com.example.nickwilliamscs360project2.model.User;
import com.example.nickwilliamscs360project2.ui.ViewModelFactory;
import com.example.nickwilliamscs360project2.ui.inventory.InventoryActivity;

/**
 * View: reads input, forwards it to the ViewModel, and reacts to what it observes.
 * It no longer creates a DatabaseHelper or contains any validation logic.
 */
public class LoginActivity extends AppCompatActivity {

    private LoginViewModel viewModel;
    private EditText etUsername;
    private EditText etPassword;
    private Spinner spinnerRole;
    private Button btnLogin;
    private Button btnCreateAccount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        spinnerRole = findViewById(R.id.spinnerRole);
        btnLogin = findViewById(R.id.btnLogin);
        btnCreateAccount = findViewById(R.id.btnCreateAccount);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, R.array.roles_array, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerRole.setAdapter(adapter);

        viewModel = new ViewModelProvider(this, new ViewModelFactory(this)).get(LoginViewModel.class);

        btnLogin.setOnClickListener(v -> viewModel.onLogin(
                etUsername.getText().toString(),
                etPassword.getText().toString()));

        btnCreateAccount.setOnClickListener(v -> viewModel.onCreateAccount(
                etUsername.getText().toString(),
                etPassword.getText().toString(),
                spinnerRole.getSelectedItem().toString()));

        observeViewModel();
    }

    private void observeViewModel() {
        viewModel.getMessage().observe(this, event -> {
            String text = event.getContentIfNotHandled();
            if (text != null) {
                Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.isLoading().observe(this, loading -> {
            btnLogin.setEnabled(!loading);
            btnCreateAccount.setEnabled(!loading);
        });

        viewModel.getLoggedInUser().observe(this, event -> {
            User user = event.getContentIfNotHandled();
            if (user != null) {
                etPassword.setText("");
                startActivity(InventoryActivity.newIntent(this, user));
                finish();
            }
        });
    }
}
