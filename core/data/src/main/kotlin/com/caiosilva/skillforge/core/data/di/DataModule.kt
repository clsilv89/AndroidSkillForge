package com.caiosilva.skillforge.core.data.di

import android.content.Context
import androidx.room.Room
import com.caiosilva.skillforge.core.data.db.ProgressDao
import com.caiosilva.skillforge.core.data.db.SkillForgeDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): SkillForgeDatabase =
        Room.databaseBuilder(
            context,
            SkillForgeDatabase::class.java,
            "skillforge.db",
        ).build()

    @Provides
    fun provideProgressDao(database: SkillForgeDatabase): ProgressDao =
        database.progressDao()
}
