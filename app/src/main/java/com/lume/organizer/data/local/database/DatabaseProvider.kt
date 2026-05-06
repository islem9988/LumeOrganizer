package com.lume.organizer.data.local.database

object DatabaseProvider {
    @Volatile
    private var database: LumeDatabase? = null

    fun setInstance(db: LumeDatabase) {
        database = db
    }

    fun isInitialized(): Boolean {
        return database != null
    }

    fun getInstance(): LumeDatabase {
        return database ?: throw IllegalStateException("Database not initialized. Hilt has not provided the database yet.")
    }
}
