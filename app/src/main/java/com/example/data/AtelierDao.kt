package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AtelierDao {
    @Query("SELECT * FROM style_dna WHERE id = 1")
    fun observeStyleDna(): Flow<StyleDnaEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStyleDna(dna: StyleDnaEntity)

    @Query("SELECT * FROM inspiration_refs ORDER BY createdAt DESC")
    fun observeInspirations(): Flow<List<InspirationRefEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInspiration(ref: InspirationRefEntity)

    @Delete
    suspend fun deleteInspiration(ref: InspirationRefEntity)

    @Query("SELECT * FROM wardrobe_items ORDER BY createdAt DESC")
    fun observeWardrobe(): Flow<List<WardrobeItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWardrobeItem(item: WardrobeItemEntity)

    @Delete
    suspend fun deleteWardrobeItem(item: WardrobeItemEntity)

    @Query("SELECT * FROM lookbook_entries ORDER BY createdAt DESC")
    fun observeLookbook(): Flow<List<LookbookEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLookbookEntry(entry: LookbookEntryEntity)

    @Delete
    suspend fun deleteLookbookEntry(entry: LookbookEntryEntity)
}
