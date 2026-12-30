package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ShoppingAndPantryDao {
    // Active Shopping Lists
    @Query("SELECT * FROM shopping_lists ORDER BY createdAt ASC, id ASC")
    fun observeLists(): Flow<List<ShoppingListEntity>>

    @Query("SELECT COUNT(*) FROM shopping_lists")
    suspend fun getListCount(): Int

    @Query("SELECT * FROM shopping_lists WHERE id = :listId LIMIT 1")
    suspend fun getListById(listId: Long): ShoppingListEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertList(list: ShoppingListEntity): Long

    @Query("DELETE FROM shopping_lists WHERE id = :listId")
    suspend fun deleteListById(listId: Long)

    @Query("DELETE FROM shopping_lists WHERE id IN (:listIds)")
    suspend fun deleteListsByIds(listIds: List<Long>)

    // Shopping Items
    @Query("SELECT * FROM shopping_items ORDER BY createdAt ASC, id ASC")
    fun observeAllItems(): Flow<List<ShoppingItemEntity>>

    @Query("SELECT * FROM shopping_items WHERE listId = :listId ORDER BY createdAt ASC, id ASC")
    suspend fun getItemsForList(listId: Long): List<ShoppingItemEntity>

    @Query("SELECT COUNT(*) FROM shopping_items WHERE listId = :listId")
    suspend fun getItemCountForList(listId: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: ShoppingItemEntity): Long

    @Query("UPDATE shopping_items SET isChecked = :checked WHERE id = :itemId")
    suspend fun setItemChecked(itemId: Long, checked: Boolean)

    @Query("DELETE FROM shopping_items WHERE id = :itemId")
    suspend fun deleteItemById(itemId: Long)

    // Completed Shopping Lists (auto-deleted after 24 hours)
    @Query("SELECT * FROM completed_shopping_lists ORDER BY completedAt DESC LIMIT 50")
    fun observeCompletedLists(): Flow<List<CompletedShoppingListEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompletedList(list: CompletedShoppingListEntity): Long

    @Query("DELETE FROM completed_shopping_lists WHERE id = :id")
    suspend fun deleteCompletedListById(id: Long)

    @Query("DELETE FROM completed_shopping_lists WHERE completedAt < :cutoffTimestamp")
    suspend fun deleteCompletedOlderThan(cutoffTimestamp: Long)

    @Query("DELETE FROM completed_shopping_lists")
    suspend fun clearAllCompletedLists()

    // Pantry Ingredients
    @Query("SELECT * FROM pantry_ingredients ORDER BY createdAt DESC, id DESC")
    fun observePantryIngredients(): Flow<List<PantryIngredientEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertPantryIngredient(ingredient: PantryIngredientEntity): Long

    @Query("SELECT COUNT(*) FROM pantry_ingredients WHERE LOWER(name) = LOWER(:name)")
    suspend fun countPantryIngredientByName(name: String): Int

    @Query("DELETE FROM pantry_ingredients WHERE id = :id")
    suspend fun deletePantryIngredientById(id: Long)
}
