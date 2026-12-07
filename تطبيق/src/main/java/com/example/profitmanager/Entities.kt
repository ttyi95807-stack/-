package com.example.profitmanager

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "capital_entries")
data class CapitalEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val amount: Double,
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "inventory_items")
data class InventoryItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val quantity: Int,
    val unitCost: Double,
    val unitPrice: Double
)

@Entity(tableName = "expense_entries")
data class ExpenseEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val amount: Double,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "sale_entries")
data class SaleEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val itemId: Int,
    val itemName: String,
    val quantitySold: Int,
    val unitCost: Double,
    val unitPrice: Double,
    val profit: Double,
    val timestamp: Long = System.currentTimeMillis()
)
