package com.zybooks.cs360_warehouse_inventory_app;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class RiwayatBarangKeluarActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private RiwayatBarangKeluarAdapter adapter;
    private InventoryViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_riwayat_barang_keluar);

        recyclerView = findViewById(R.id.recyclerViewRiwayat);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new RiwayatBarangKeluarAdapter(new ArrayList<>());
        recyclerView.setAdapter(adapter);

        viewModel = new ViewModelProvider(this).get(InventoryViewModel.class);
        viewModel.getAllBarangKeluar().observe(this, items -> {
            adapter.updateList(items);
        });
    }
}