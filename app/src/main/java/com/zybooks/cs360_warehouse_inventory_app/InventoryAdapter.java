package com.zybooks.cs360_warehouse_inventory_app;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class InventoryAdapter
        extends RecyclerView.Adapter<
        InventoryAdapter.ViewHolder> {

    private List<InventoryItem> itemList;

    private final InventoryViewModel viewModel;

    private final Context context;

    public InventoryAdapter(
            List<InventoryItem> itemList,
            InventoryViewModel viewModel,
            Context context
    ) {

        this.itemList = itemList;
        this.viewModel = viewModel;
        this.context = context;
    }

    public void updateList(
            List<InventoryItem> newList
    ) {

        itemList = newList;

        notifyDataSetChanged();
    }

    public static class ViewHolder
            extends RecyclerView.ViewHolder {

        TextView invItemName;
        TextView textInvoice;
        TextView textQty;
        TextView textLokasi;

        Button buttonKeluar;
        Button buttonDelete;

        public ViewHolder(
                @NonNull View itemView
        ) {

            super(itemView);

            invItemName =
                    itemView.findViewById(
                            R.id.invItemName
                    );

            textInvoice =
                    itemView.findViewById(
                            R.id.textInvoice
                    );

            textQty =
                    itemView.findViewById(
                            R.id.textQty
                    );

            textLokasi =
                    itemView.findViewById(
                            R.id.textLokasi
                    );

            buttonKeluar =
                    itemView.findViewById(
                            R.id.buttonKeluar
                    );

            buttonDelete =
                    itemView.findViewById(
                            R.id.buttonDelete
                    );
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {

        View view =
                LayoutInflater.from(
                        parent.getContext()
                ).inflate(
                        R.layout.item_inventory,
                        parent,
                        false
                );

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ViewHolder holder,
            int position
    ) {

        InventoryItem item =
                itemList.get(position);

        holder.invItemName.setText(
                item.getName()
        );

        holder.textInvoice.setText(
                "Invoice : "
                        + item.getInvoiceNumber()
        );

        holder.textQty.setText(
                "Qty : "
                        + item.getQuantity()
        );

        holder.textLokasi.setText(
                "Lokasi : "
                        + item.getLocation()
        );

        holder.itemView.setOnClickListener(v -> {

            String detail =
                    "Nama Barang : "
                            + item.getName()
                            + "\n\nInvoice : "
                            + item.getInvoiceNumber()
                            + "\n\nJumlah : "
                            + item.getQuantity()
                            + "\n\nLokasi : "
                            + item.getLocation()
                            + "\n\nCatatan : "
                            + item.getNotes();

            new AlertDialog.Builder(context)
                    .setTitle("Detail Barang")
                    .setMessage(detail)
                    .setPositiveButton(
                            "OK",
                            null
                    )
                    .show();
        });

        holder.buttonKeluar.setOnClickListener(v -> {

            showBarangKeluarDialog(item);
        });

        holder.buttonDelete.setOnClickListener(v -> {

            new AlertDialog.Builder(context)
                    .setTitle("Hapus Barang")
                    .setMessage(
                            "Yakin ingin menghapus barang?"
                    )
                    .setPositiveButton(
                            "Hapus",
                            (dialog, which) -> {

                                viewModel.delete(item);

                                Toast.makeText(
                                        context,
                                        "Barang dihapus",
                                        Toast.LENGTH_SHORT
                                ).show();
                            })
                    .setNegativeButton(
                            "Batal",
                            null
                    )
                    .show();
        });
    }

    private void showBarangKeluarDialog(
            InventoryItem item
    ) {

        View dialogView =
                LayoutInflater.from(context)
                        .inflate(
                                R.layout.dialog_barang_keluar,
                                null
                        );

        TextView textNamaBarang =
                dialogView.findViewById(
                        R.id.textNamaBarang
                );

        TextView textInvoice =
                dialogView.findViewById(
                        R.id.textInvoiceKeluar
                );

        TextView textLokasi =
                dialogView.findViewById(
                        R.id.textLokasiBarang
                );

        EditText editJumlahKeluar =
                dialogView.findViewById(
                        R.id.editJumlahKeluar
                );

        EditText editCatatanKeluar =
                dialogView.findViewById(
                        R.id.editCatatanKeluar
                );

        textNamaBarang.setText(
                item.getName()
        );

        textInvoice.setText(
                "Invoice : "
                        + item.getInvoiceNumber()
        );

        textLokasi.setText(
                "Lokasi : "
                        + item.getLocation()
        );

        new AlertDialog.Builder(context)
                .setTitle("Barang Keluar")
                .setView(dialogView)
                .setPositiveButton(
                        "Keluarkan",
                        (dialog, which) -> {

                            String jumlahStr =
                                    editJumlahKeluar
                                            .getText()
                                            .toString();

                            String catatan =
                                    editCatatanKeluar
                                            .getText()
                                            .toString();

                            if (jumlahStr.isEmpty()) {

                                Toast.makeText(
                                        context,
                                        "Isi jumlah",
                                        Toast.LENGTH_SHORT
                                ).show();

                                return;
                            }

                            int jumlahKeluar =
                                    Integer.parseInt(
                                            jumlahStr
                                    );

                            if (jumlahKeluar
                                    > item.getQuantity()) {

                                Toast.makeText(
                                        context,
                                        "Stok tidak cukup",
                                        Toast.LENGTH_SHORT
                                ).show();

                                return;
                            }

                            item.setQuantity(
                                    item.getQuantity()
                                            - jumlahKeluar
                            );

                            viewModel.update(item);

                            BarangKeluar barangKeluar =
                                    new BarangKeluar(
                                            item.getName(),
                                            item.getInvoiceNumber(),
                                            jumlahKeluar,
                                            catatan,
                                            item.getLocation()
                                    );

                            viewModel.insertBarangKeluar(
                                    barangKeluar
                            );

                            Toast.makeText(
                                    context,
                                    "Barang berhasil dikeluarkan",
                                    Toast.LENGTH_SHORT
                            ).show();
                        })
                .setNegativeButton(
                        "Batal",
                        null
                )
                .show();
    }

    @Override
    public int getItemCount() {

        return itemList.size();
    }
}