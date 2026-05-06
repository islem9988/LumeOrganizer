package com.lume.organizer.data.repository

import com.lume.organizer.data.local.dao.CategoryDao
import com.lume.organizer.data.local.entity.CategoryEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class CategoryRepository @Inject constructor(private val dao: CategoryDao) {

    val allCategories: Flow<List<CategoryEntity>> = dao.getAllCategories()

    suspend fun getCategoryById(id: String): CategoryEntity? =
        dao.getCategoryById(id)

    suspend fun insertCategory(category: CategoryEntity): Long =
        dao.insertCategory(category)

    suspend fun updateCategory(category: CategoryEntity) =
        dao.updateCategory(category)

    suspend fun deleteCategory(category: CategoryEntity) =
        dao.deleteCategory(category)

    suspend fun deleteAllCategories() =
        dao.deleteAllCategories()
}
