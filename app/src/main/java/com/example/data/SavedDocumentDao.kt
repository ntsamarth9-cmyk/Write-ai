package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedDocumentDao {
    @Query("SELECT * FROM saved_documents ORDER BY timestamp DESC")
    fun getAllDocuments(): Flow<List<SavedDocument>>

    @Query("SELECT * FROM saved_documents WHERE isFavorite = 1 ORDER BY timestamp DESC")
    fun getFavoriteDocuments(): Flow<List<SavedDocument>>

    @Query("SELECT * FROM saved_documents WHERE category = :category ORDER BY timestamp DESC")
    fun getDocumentsByCategory(category: String): Flow<List<SavedDocument>>

    @Query("SELECT * FROM saved_documents WHERE id = :id")
    suspend fun getDocumentById(id: Int): SavedDocument?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDocument(document: SavedDocument): Long

    @Update
    suspend fun updateDocument(document: SavedDocument)

    @Query("DELETE FROM saved_documents WHERE id = :id")
    suspend fun deleteDocumentById(id: Int)

    @Query("SELECT * FROM saved_documents WHERE title LIKE '%' || :query || '%' OR content LIKE '%' || :query || '%' OR prompt LIKE '%' || :query || '%' ORDER BY timestamp DESC")
    fun searchDocuments(query: String): Flow<List<SavedDocument>>
}
