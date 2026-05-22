package com.zybooks.cs360_warehouse_inventory_app;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class RiwayatBarangKeluarAdapter extends RecyclerView.Adapter<RiwayatBarangKeluarAdapter.ViewHolder> {

    private List<BarangKeluar> itemList;

    public RiwayatBarangKeluarAdapter(List<BarangKeluar> itemList) {
        this.itemList = itemList;
    }

    public void updateList(List<BarangKeluar> newList) {
        this.itemList = newList;
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textNama, textInvoice, textQty, textLokasi, textCatatan;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            textNama = itemView.findViewById(R.id.textNamaRiwayat);
            textInvoice = itemView.findViewById(R.id.textInvoiceRiwayat);
            textQty = itemView.findViewById(R.id.textQtyRiwayat);
            textLokasi = itemView.findViewById(R.id.textLokasiRiwayat);
            textCatatan = itemView.findViewById(R.id.textCatatanRiwayat);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_riwayat_keluar, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        BarangKeluar item = itemList.get(position);
        holder.textNama.setText(item.getNama());
        holder.textInvoice.setText("Invoice: " + item.getInvoice());
        holder.textQty.setText("Jumlah: " + item.getJumlah());
        holder.textLokasi.setText("Lokasi: " + item.getLokasi());
        holder.textCatatan.setText("Catatan: " + item.getCatatan());
    }

    @Override
    public int getItemCount() {
        return itemList.size();
    }
}