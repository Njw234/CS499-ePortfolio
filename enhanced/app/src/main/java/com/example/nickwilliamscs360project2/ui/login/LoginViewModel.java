package com.example.nickwilliamscs360project2.ui.login;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.nickwilliamscs360project2.data.RepositoryCallback;
import com.example.nickwilliamscs360project2.data.UserRepository;
import com.example.nickwilliamscs360project2.model.User;
import com.example.nickwilliamscs360project2.ui.Event;
import com.example.nickwilliamscs360project2.validation.ValidationException;

/** ViewModel for login and account creation. */
public class LoginViewModel extends ViewModel {

    private final UserRepository repository;
    private final MutableLiveData<Event<String>> message = new MutableLiveData<>();
    private final MutableLiveData<Event<User>> loggedInUser = new MutableLiveData<>();
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);

    public LoginViewModel(UserRepository repository) {
        this.repository = repository;
    }

    public LiveData<Event<String>> getMessage() { return message; }
    public LiveData<Event<User>> getLoggedInUser() { return loggedInUser; }

    /** True while a request is running, so the View can disable the buttons. */
    public LiveData<Boolean> isLoading() { return loading; }

    public void onLogin(String username, String password) {
        try {
            loading.setValue(true);
            repository.login(username, password, new RepositoryCallback<User>() {
                @Override
                public void onSuccess(User user) {
                    loading.postValue(false);
                    loggedInUser.postValue(new Event<>(user));
                }
                @Override
                public void onError(String error) {
                    loading.postValue(false);
                    message.postValue(new Event<>(error));
                }
            });
        } catch (ValidationException e) {
            loading.setValue(false);
            message.setValue(new Event<>(e.getMessage()));
        }
    }

    public void onCreateAccount(String username, String password, String role) {
        try {
            loading.setValue(true);
            repository.register(username, password, role, new RepositoryCallback<String>() {
                @Override
                public void onSuccess(String name) {
                    loading.postValue(false);
                    message.postValue(new Event<>("Account created! You can now log in."));
                }
                @Override
                public void onError(String error) {
                    loading.postValue(false);
                    message.postValue(new Event<>(error));
                }
            });
        } catch (ValidationException e) {
            loading.setValue(false);
            message.setValue(new Event<>(e.getMessage()));
        }
    }
}
