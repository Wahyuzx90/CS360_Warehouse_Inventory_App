package com.zybooks.cs360_warehouse_inventory_app;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class InventoryViewModel extends AndroidViewModel {

    private final InventoryDao inventoryDao;
    private final UserDao userDao;
    private final ExecutorService executorService;

    public InventoryViewModel(@NonNull Application application) {
        super(application);

        AppDatabase db = AppDatabase.getInstance(application);
        inventoryDao = db.inventoryDao();
        userDao = db.userDao();
        executorService = Executors.newSingleThreadExecutor();
    }

    // Inventory Item methods
    public void insert(InventoryItem item) {
        inventoryDao.insert(item);
    }

    public void update(InventoryItem item) {
        inventoryDao.update(item);
    }

    public void delete(InventoryItem item) {
        inventoryDao.delete(item);
    }

    public LiveData<List<InventoryItem>> getAllItems() {
        return inventoryDao.getAllItems();
    }

    // Barang Keluar methods
    public void insertBarangKeluar(BarangKeluar item) {
        inventoryDao.insertBarangKeluar(item);
    }

    public LiveData<List<BarangKeluar>> getAllBarangKeluar() {
        return inventoryDao.getAllBarangKeluar();
    }

    public void deleteBarangKeluar(BarangKeluar item) {
        inventoryDao.deleteBarangKeluar(item);
    }

    // User / Login methods
    public interface LoginCallback {
        void onResult(User user);
    }

    public interface CreateAccountCallback {
        void onResult(boolean success);
    }

    public void login(String username, String password, LoginCallback callback) {
        executorService.execute(() -> {
            User user = userDao.findByUsername(username);
            if (user != null && user.getPasswordHash().equals(password)) {
                callback.onResult(user);
            } else {
                callback.onResult(null);
            }
        });
    }

    public void createAccount(String username, String password, CreateAccountCallback callback) {
        executorService.execute(() -> {
            if (userDao.usernameExists(username) == 0) {
                User newUser = new User(username, password);
                userDao.insert(newUser);
                callback.onResult(true);
            } else {
                callback.onResult(false);
            }
        });
    }
}