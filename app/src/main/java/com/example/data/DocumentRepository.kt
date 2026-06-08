package com.example.data

import kotlinx.coroutines.flow.Flow

class DocumentRepository(private val dao: SavedDocumentDao) {
    val allDocuments: Flow<List<SavedDocument>> = dao.getAllDocuments()
    val favoriteDocuments: Flow<List<SavedDocument>> = dao.getFavoriteDocuments()

    fun getDocumentsByCategory(category: String): Flow<List<SavedDocument>> {
        return dao.getDocumentsByCategory(category)
    }

    suspend fun getDocumentById(id: Int): SavedDocument? {
        return dao.getDocumentById(id)
    }

    suspend fun insertDocument(document: SavedDocument): Long {
        return dao.insertDocument(document)
    }

    suspend fun updateDocument(document: SavedDocument) {
        dao.updateDocument(document)
    }

    suspend fun deleteDocumentById(id: Int) {
        dao.deleteDocumentById(id)
    }

    fun searchDocuments(query: String): Flow<List<SavedDocument>> {
        return dao.searchDocuments(query)
    }
}
