package com.example.profitmanager

import kotlinx.coroutines.flow.Flow

class FinanceRepository(private val dao: AppDao) {

    val allCapital: Flow<List<CapitalEntry>> = dao.getAllCapital()
    val allInventory: Flow<List<InventoryItem>> = dao.getAllInventory()
    val allExpenses: Flow<List<ExpenseEntry>> = dao.getAllExpenses()
    val allSales: Flow<List<SaleEntry>> = dao.getAllSales()

    suspend fun addCapital(amount: Double, note: String = "") {
        if (amount > 0.0) {
            dao.insertCapital(CapitalEntry(amount = amount, note = note.trim()))
        }
    }

    suspend fun addOrUpdateInventoryItem(
        name: String,
        quantity: Int,
        unitCost: Double,
        unitPrice: Double
    ) {
        val cleanName = name.trim()
        if (cleanName.isNotEmpty() && quantity > 0 && unitCost >= 0.0 && unitPrice >= 0.0) {
            dao.insertInventory(
                InventoryItem(
                    name = cleanName,
                    quantity = quantity,
                    unitCost = unitCost,
                    unitPrice = unitPrice
                )
            )
        }
    }

    suspend fun addExpense(title: String, amount: Double) {
        val cleanTitle = title.trim()
        if (cleanTitle.isNotEmpty() && amount > 0.0) {
            dao.insertExpense(ExpenseEntry(title = cleanTitle, amount = amount))
        }
    }

    suspend fun recordSale(itemId: Int, quantitySold: Int): Result<Unit> {
        if (quantitySold <= 0) {
            return Result.failure(IllegalArgumentException("الكمية المباعة يجب أن تكون أكبر من صفر"))
        }
        val currentItem = dao.getInventoryById(itemId)
            ?: return Result.failure(IllegalStateException("الصنف غير موجود في المخزون"))

        if (currentItem.quantity < quantitySold) {
            return Result.failure(IllegalStateException("الكمية المتوفرة في المخزون غير كافية"))
        }

        val updatedItem = currentItem.copy(quantity = currentItem.quantity - quantitySold)
        dao.updateInventory(updatedItem)

        val unitProfit = currentItem.unitPrice - currentItem.unitCost
        val totalProfit = unitProfit * quantitySold

        dao.insertSale(
            SaleEntry(
                itemId = currentItem.id,
                itemName = currentItem.name,
                quantitySold = quantitySold,
                unitCost = currentItem.unitCost,
                unitPrice = currentItem.unitPrice,
                profit = totalProfit
            )
        )
        return Result.success(Unit)
    }
}
