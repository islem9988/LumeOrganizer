package com.lume.organizer.di

import android.content.Context
import androidx.room.Room
import com.lume.organizer.data.local.database.DatabaseProvider
import com.lume.organizer.data.local.database.LumeDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides @Singleton
    fun provideDb(@ApplicationContext ctx: Context): LumeDatabase {
        val db = Room.databaseBuilder(ctx, LumeDatabase::class.java, "lume_db")
            .fallbackToDestructiveMigration()
            .build()
        DatabaseProvider.setInstance(db)
        return db
    }

    @Provides fun taskDao(db: LumeDatabase) = db.taskDao()
    @Provides fun projectDao(db: LumeDatabase) = db.projectDao()
    @Provides fun ideaDao(db: LumeDatabase) = db.ideaDao()
    @Provides fun categoryDao(db: LumeDatabase) = db.categoryDao()
    @Provides fun habitDao(db: LumeDatabase) = db.habitDao()
    @Provides fun achievementDao(db: LumeDatabase) = db.achievementDao()
    @Provides fun noteDao(db: LumeDatabase) = db.noteDao()
    @Provides fun appointmentDao(db: LumeDatabase) = db.appointmentDao()
}
