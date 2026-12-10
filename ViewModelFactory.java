package com.example.nickwilliamscs360project2.ui;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.example.nickwilliamscs360project2.data.AppContainer;
import com.example.nickwilliamscs360project2.ui.inventory.InventoryViewModel;
import com.example.nickwilliamscs360project2.ui.login.LoginViewModel;

/** Creates ViewModels with their repositories injected. */
public class ViewModelFactory implements ViewModelProvider.Factory {

    private final AppContainer container;

    public ViewModelFactory(Context context) {
        this.container = AppContainer.get(context);
    }

    @NonNull
    @Override
    @SuppressWarnings("unchecked")
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass.isAssignableFrom(InventoryViewModel.class)) {
            return (T) new InventoryViewModel(container.getInventoryRepository());
        }
        if (modelClass.isAssignableFrom(LoginViewModel.class)) {
            return (T) new LoginViewModel(container.getUserRepository());
        }
        throw new IllegalArgumentException("Unknown ViewModel: " + modelClass.getName());
    }
}
