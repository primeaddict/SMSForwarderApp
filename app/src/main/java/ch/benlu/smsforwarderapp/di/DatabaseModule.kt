package ch.benlu.smsforwarderapp.di

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

import androidx.room.Room
import ch.benlu.smsforwarderapp.data.AppDatabase
import ch.benlu.smsforwarderapp.data.dao.RuleDao

/**
 * Hilt module for providing Room database and DAOs.
 *
 * This module will provide:
 * - AppDatabase instance
 * - RuleDao
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context
    ): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "sms_forwarder_database"
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    @Singleton
    fun provideRuleDao(database: AppDatabase): RuleDao {
        return database.ruleDao()
    }
}
