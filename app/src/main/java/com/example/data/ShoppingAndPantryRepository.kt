package com.example.data

import kotlinx.coroutines.flow.Flow
import java.util.concurrent.TimeUnit

class ShoppingAndPantryRepository(
    private val dao: ShoppingAndPantryDao
) {
    val lists: Flow<List<ShoppingListEntity>> = dao.observeLists()
    val allItems: Flow<List<ShoppingItemEntity>> = dao.observeAllItems()
    val completedLists: Flow<List<CompletedShoppingListEntity>> = dao.observeCompletedLists()
    val pantryIngredients: Flow<List<PantryIngredientEntity>> = dao.observePantryIngredients()

    suspend fun ensureDefaultListIfNeeded(alreadySeeded: Boolean, defaultName: String, onSeeded: () -> Unit): Long? {
        if (!alreadySeeded && dao.getListCount() == 0) {
            val id = dao.insertList(
                ShoppingListEntity(
                    name = defaultName,
                    isDefault = true,
                    createdAt = System.currentTimeMillis()
                )
            )
            onSeeded()
            return id
        }
        return null
    }

    suspend fun createList(name: String): Long =
        dao.insertList(
            ShoppingListEntity(
                name = name.trim(),
                isDefault = false,
                createdAt = System.currentTimeMillis()
            )
        )

    suspend fun deleteLists(listIds: List<Long>) {
        if (listIds.isNotEmpty()) {
            dao.deleteListsByIds(listIds)
        }
    }

    suspend fun addItem(listId: Long, name: String): AddItemResult {
        val clean = name.trim()
        if (clean.isEmpty()) return AddItemResult.EMPTY
        val count = dao.getItemCountForList(listId)
        if (count >= MAX_ITEMS_PER_LIST) return AddItemResult.LIMIT_REACHED
        dao.insertItem(
            ShoppingItemEntity(
                listId = listId,
                name = clean,
                isChecked = false,
                createdAt = System.currentTimeMillis()
            )
        )
        return AddItemResult.ADDED
    }

    suspend fun setItemChecked(itemId: Long, checked: Boolean) {
        dao.setItemChecked(itemId, checked)
    }

    suspend fun deleteItem(itemId: Long) {
        dao.deleteItemById(itemId)
    }

    suspend fun isListFullyCompleted(listId: Long): Boolean {
        val items = dao.getItemsForList(listId)
        return items.isNotEmpty() && items.all { it.isChecked }
    }

    /**
     * Archives a fully checked shopping list into completed_shopping_lists (24h retention)
     * and removes it from active shopping_lists (cascading items).
     */
    suspend fun completeAndArchiveList(listId: Long): CompletedShoppingListEntity? {
        val list = dao.getListById(listId) ?: return null
        val items = dao.getItemsForList(listId)
        if (items.isEmpty() || !items.all { it.isChecked }) return null

        val completed = CompletedShoppingListEntity(
            name = list.name,
            itemsSummary = items.joinToString(", ") { it.name },
            itemCount = items.size,
            completedAt = System.currentTimeMillis()
        )
        val completedId = dao.insertCompletedList(completed)
        dao.deleteListById(listId)
        purgeExpiredCompletedLists()
        return completed.copy(id = completedId)
    }

    suspend fun purgeExpiredCompletedLists() {
        val cutoff = System.currentTimeMillis() - TimeUnit.HOURS.toMillis(COMPLETED_RETENTION_HOURS)
        dao.deleteCompletedOlderThan(cutoff)
    }

    suspend fun deleteCompletedList(id: Long) {
        dao.deleteCompletedListById(id)
    }

    suspend fun clearAllCompletedLists() {
        dao.clearAllCompletedLists()
    }

    suspend fun addPantryIngredients(rawInput: String): Int {
        val tokens = rawInput
            .split(",", "\n", ";")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinctBy { it.lowercase() }
        var added = 0
        val now = System.currentTimeMillis()
        tokens.forEachIndexed { index, token ->
            if (dao.countPantryIngredientByName(token) == 0) {
                dao.insertPantryIngredient(
                    PantryIngredientEntity(
                        name = token,
                        createdAt = now + index
                    )
                )
                added++
            }
        }
        return added
    }

    suspend fun deletePantryIngredient(id: Long) {
        dao.deletePantryIngredientById(id)
    }

    enum class AddItemResult {
        ADDED,
        LIMIT_REACHED,
        EMPTY
    }

    companion object {
        const val MAX_ITEMS_PER_LIST = 60
        const val COMPLETED_RETENTION_HOURS = 24L
    }
}
