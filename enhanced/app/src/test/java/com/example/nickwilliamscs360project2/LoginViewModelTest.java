package com.example.nickwilliamscs360project2;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import com.example.nickwilliamscs360project2.data.UserRepository;
import com.example.nickwilliamscs360project2.fakes.FakeUserDataSource;
import com.example.nickwilliamscs360project2.ui.login.LoginViewModel;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

public class LoginViewModelTest {

    @Rule
    public InstantTaskExecutorRule instantRule = new InstantTaskExecutorRule();

    private LoginViewModel viewModel;

    @Before
    public void setUp() {
        viewModel = new LoginViewModel(new UserRepository(new FakeUserDataSource(), Runnable::run));
    }

    @Test
    public void createAccount_thenLogin_succeeds() {
        viewModel.onCreateAccount("nick", "password1", "Manager");
        assertEquals("Account created! You can now log in.", viewModel.getMessage().getValue().peekContent());

        viewModel.onLogin("nick", "password1");
        assertEquals("nick", viewModel.getLoggedInUser().getValue().peekContent().getUsername());
        assertEquals("Manager", viewModel.getLoggedInUser().getValue().peekContent().getRole());
        assertFalse(viewModel.isLoading().getValue());
    }

    @Test
    public void login_wrongPassword_showsGenericError() {
        viewModel.onCreateAccount("nick", "password1", "Manager");
        viewModel.onLogin("nick", "wrongpass9");
        assertNull(viewModel.getLoggedInUser().getValue());
        assertEquals("Invalid username or password", viewModel.getMessage().getValue().peekContent());
    }

    @Test
    public void createAccount_weakPassword_isRejected() {
        viewModel.onCreateAccount("nick", "abc", "Manager");
        assertEquals("Password must be 8-64 characters", viewModel.getMessage().getValue().peekContent());
    }

    @Test
    public void createAccount_duplicateUsername_isRejected() {
        viewModel.onCreateAccount("nick", "password1", "Manager");
        viewModel.onCreateAccount("nick", "password2", "Manager");
        assertEquals("Username already exists", viewModel.getMessage().getValue().peekContent());
    }

    @Test
    public void login_emptyFields_showValidationError() {
        viewModel.onLogin("", "");
        assertEquals("Username is required", viewModel.getMessage().getValue().peekContent());
    }
}
