package ch.benlu.smsforwarderapp.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

import ch.benlu.smsforwarderapp.data.dao.ForwardLogDao
import ch.benlu.smsforwarderapp.data.dao.RuleDao
import ch.benlu.smsforwarderapp.data.repository.ForwardLogRepository
import ch.benlu.smsforwarderapp.data.repository.ForwardLogRepositoryImpl
import ch.benlu.smsforwarderapp.data.repository.RuleRepository
import ch.benlu.smsforwarderapp.data.repository.RuleRepositoryImpl

/**
 * Hilt module for providing repository instances.
 *
 * This module will provide:
 * - RuleRepository
 */
@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideRuleRepository(
        ruleDao: RuleDao
    ): RuleRepository {
        return RuleRepositoryImpl(ruleDao)
    }

    @Provides
    @Singleton
    fun provideForwardLogRepository(
        forwardLogDao: ForwardLogDao
    ): ForwardLogRepository {
        return ForwardLogRepositoryImpl(forwardLogDao)
    }
}
