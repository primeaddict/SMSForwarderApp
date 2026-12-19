package ch.benlu.smsforwarderapp.di

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import ch.benlu.smsforwarderapp.data.AppDatabase
import ch.benlu.smsforwarderapp.data.dao.ForwardLogDao
import ch.benlu.smsforwarderapp.data.dao.RuleDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt module for providing Room database and DAOs.
 *
 * This module will provide:
 * - AppDatabase instance
 * - RuleDao
 * - ForwardLogDao
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    /**
     * Adds sender/content match types and content exclusion to rules, and creates the
     * local forwarding log table. Existing rules are preserved with "Contains" matching
     * (the previous behavior) and no exclusion.
     */
    private val MIGRATION_5_6 = object : Migration(5, 6) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `rules_new` (
                    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `name` TEXT NOT NULL,
                    `enabled` INTEGER NOT NULL,
                    `forwardingMode` TEXT NOT NULL,
                    `recipients` TEXT NOT NULL,
                    `filterAllMessages` INTEGER NOT NULL,
                    `filterBySender` TEXT,
                    `filterByContent` TEXT,
                    `filterBySenderMatchType` TEXT NOT NULL,
                    `filterByContentMatchType` TEXT NOT NULL,
                    `excludeContent` TEXT,
                    `filterLogic` TEXT NOT NULL,
                    `priority` INTEGER NOT NULL,
                    `createdAt` INTEGER NOT NULL,
                    `updatedAt` INTEGER NOT NULL
                )
                """.trimIndent()
            )
            db.execSQL(
                """
                INSERT INTO `rules_new` (
                    `id`, `name`, `enabled`, `forwardingMode`, `recipients`, `filterAllMessages`,
                    `filterBySender`, `filterByContent`, `filterBySenderMatchType`,
                    `filterByContentMatchType`, `excludeContent`, `filterLogic`, `priority`,
                    `createdAt`, `updatedAt`
                )
                SELECT
                    `id`, `name`, `enabled`, `forwardingMode`, `recipients`, `filterAllMessages`,
                    `filterBySender`, `filterByContent`, 'CONTAINS', 'CONTAINS', NULL,
                    `filterLogic`, `priority`, `createdAt`, `updatedAt`
                FROM `rules`
                """.trimIndent()
            )
            db.execSQL("DROP TABLE `rules`")
            db.execSQL("ALTER TABLE `rules_new` RENAME TO `rules`")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `forward_log` (
                    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `forwardedAt` INTEGER NOT NULL,
                    `messageTimestamp` INTEGER NOT NULL,
                    `sender` TEXT NOT NULL,
                    `messagePreview` TEXT NOT NULL,
                    `ruleName` TEXT NOT NULL,
                    `recipients` TEXT NOT NULL,
                    `source` TEXT NOT NULL,
                    `success` INTEGER NOT NULL,
                    `errorMessage` TEXT
                )
                """.trimIndent()
            )
        }
    }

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
            .addMigrations(MIGRATION_5_6)
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    @Singleton
    fun provideRuleDao(database: AppDatabase): RuleDao {
        return database.ruleDao()
    }

    @Provides
    @Singleton
    fun provideForwardLogDao(database: AppDatabase): ForwardLogDao {
        return database.forwardLogDao()
    }
}
