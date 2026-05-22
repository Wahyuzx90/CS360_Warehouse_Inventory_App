package com.zybooks.cs360_warehouse_inventory_app;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "inventory_table")
public class InventoryItem {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String name;
    private String invoiceNumber;
    private int quantity;
    private String notes;
    private String location;

    public InventoryItem(String name,
                         String invoiceNumber,
                         int quantity,
                         String notes,
                         String location) {

        this.name = name;
        this.invoiceNumber = invoiceNumber;
        this.quantity = quantity;
        this.notes = notes;
        this.location = location;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public String getInvoiceNumber() {
        return invoiceNumber;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getNotes() {
        return notes;
    }

    public String getLocation() {
        return location;
    }
}