package com.zybooks.cs360_warehouse_inventory_app;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "barang_keluar_table")
public class BarangKeluar {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String nama;
    private String invoice;
    private int jumlah;
    private String catatan;
    private String lokasi;

    public BarangKeluar(String nama,
                        String invoice,
                        int jumlah,
                        String catatan,
                        String lokasi) {

        this.nama = nama;
        this.invoice = invoice;
        this.jumlah = jumlah;
        this.catatan = catatan;
        this.lokasi = lokasi;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNama() {
        return nama;
    }

    public String getInvoice() {
        return invoice;
    }

    public int getJumlah() {
        return jumlah;
    }

    public String getCatatan() {
        return catatan;
    }

    public String getLokasi() {
        return lokasi;
    }
}