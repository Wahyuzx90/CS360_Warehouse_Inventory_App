package com.zybooks.cs360_warehouse_inventory_app;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class InventoryActivity extends AppCompatActivity {

    private RecyclerView recyclerView;

    private InventoryAdapter adapter;

    private InventoryViewModel viewModel;

    private Button addButton;
    private Button historyButton;

    private static final String CHANNEL_ID = "stock_channel";

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);

        setContentView(R.layout.activity_inventory);

        initViews();

        setupViewModel();

        setupRecyclerView();

        setupButtons();

        createNotificationChannel();

        requestNotificationPermission();
    }

    private void initViews() {

        recyclerView = findViewById(R.id.recyclerView);

        addButton = findViewById(R.id.addButton);

        historyButton = findViewById(R.id.historyButton);
    }

    private void setupViewModel() {

        viewModel = new ViewModelProvider(this)
                .get(InventoryViewModel.class);
    }

    private void setupRecyclerView() {

        adapter = new InventoryAdapter(
                new ArrayList<>(),
                viewModel,
                this
        );

        recyclerView.setLayoutManager(
                new LinearLayoutManager(this)
        );

        recyclerView.setAdapter(adapter);

        viewModel.getAllItems().observe(this, items -> {
            adapter.updateList(items);
        });
    }

    private void setupButtons() {

        addButton.setOnClickListener(v -> {
            showBarangMasukDialog();
        });

        historyButton.setOnClickListener(v -> {

            Intent intent =
                    new Intent(
                            InventoryActivity.this,
                            RiwayatBarangKeluarActivity.class
                    );

            startActivity(intent);
        });
    }

    private void showBarangMasukDialog() {

        View dialogView =
                LayoutInflater.from(this)
                        .inflate(
                                R.layout.dialog_barang_masuk,
                                null
                        );

        EditText editNamaBarang =
                dialogView.findViewById(
                        R.id.editNamaBarang
                );

        EditText editJumlah =
                dialogView.findViewById(
                        R.id.editJumlah
                );

        EditText editCatatan =
                dialogView.findViewById(
                        R.id.editCatatan
                );

        Spinner spinnerLokasi =
                dialogView.findViewById(
                        R.id.spinnerLokasi
                );

        TextView textInvoice =
                dialogView.findViewById(
                        R.id.textInvoice
                );

        ArrayAdapter<CharSequence> lokasiAdapter =
                ArrayAdapter.createFromResource(
                        this,
                        R.array.lokasi_barang,
                        android.R.layout.simple_spinner_item
                );

        lokasiAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerLokasi.setAdapter(lokasiAdapter);

        String invoice = generateInvoiceNumber();

        textInvoice.setText(
                "Invoice : " + invoice
        );

        new AlertDialog.Builder(this)
                .setTitle("Barang Masuk")
                .setView(dialogView)
                .setPositiveButton(
                        "Simpan",
                        (dialog, which) -> {

                            String nama =
                                    editNamaBarang
                                            .getText()
                                            .toString()
                                            .trim();

                            String jumlahStr =
                                    editJumlah
                                            .getText()
                                            .toString()
                                            .trim();

                            String catatan =
                                    editCatatan
                                            .getText()
                                            .toString()
                                            .trim();

                            String lokasi =
                                    spinnerLokasi
                                            .getSelectedItem()
                                            .toString();

                            if (nama.isEmpty()
                                    || jumlahStr.isEmpty()) {

                                Toast.makeText(
                                        this,
                                        "Isi semua data",
                                        Toast.LENGTH_SHORT
                                ).show();

                                return;
                            }

                            int jumlah =
                                    Integer.parseInt(
                                            jumlahStr
                                    );

                            InventoryItem item =
                                    new InventoryItem(
                                            nama,
                                            invoice,
                                            jumlah,
                                            catatan,
                                            lokasi
                                    );

                            viewModel.insert(item);

                            Toast.makeText(
                                    this,
                                    "Barang berhasil ditambahkan",
                                    Toast.LENGTH_SHORT
                            ).show();

                            checkLowStock(item);
                        })
                .setNegativeButton(
                        "Batal",
                        null
                )
                .show();
    }

    @NonNull
    private String generateInvoiceNumber() {

        SimpleDateFormat sdf =
                new SimpleDateFormat(
                        "yyyyMMddHHmmss",
                        Locale.getDefault()
                );

        return "INV-" + sdf.format(new Date());
    }

    private void createNotificationChannel() {

        if (Build.VERSION.SDK_INT
                >= Build.VERSION_CODES.O) {

            NotificationChannel channel =
                    new NotificationChannel(
                            CHANNEL_ID,
                            "Stock Notification",
                            NotificationManager.IMPORTANCE_HIGH
                    );

            NotificationManager manager =
                    getSystemService(
                            NotificationManager.class
                    );

            manager.createNotificationChannel(channel);
        }
    }

    private void checkLowStock(InventoryItem item) {

        if (item.getQuantity() <= 5) {

            NotificationCompat.Builder builder =
                    new NotificationCompat.Builder(
                            this,
                            CHANNEL_ID
                    )
                            .setSmallIcon(
                                    android.R.drawable.ic_dialog_alert
                            )
                            .setContentTitle(
                                    "Stok Rendah"
                            )
                            .setContentText(
                                    item.getName()
                                            + " hampir habis"
                            )
                            .setPriority(
                                    NotificationCompat.PRIORITY_HIGH
                            );

            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED) {

                NotificationManagerCompat
                        .from(this)
                        .notify(1, builder.build());
            }
        }
    }

    private void requestNotificationPermission() {

        if (Build.VERSION.SDK_INT
                >= Build.VERSION_CODES.TIRAMISU) {

            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(
                        this,
                        new String[]{
                                Manifest.permission.POST_NOTIFICATIONS
                        },
                        100
                );
            }
        }
    }
}