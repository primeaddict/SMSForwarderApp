package ch.benlu.smsforwarderapp.data.repository

import ch.benlu.smsforwarderapp.data.dao.RuleDao
import ch.benlu.smsforwarderapp.data.model.Rule
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository interface for Rule operations
 */
interface RuleRepository {
    fun getAllRules(): Flow<List<Rule>>
    fun getEnabledRules(): Flow<List<Rule>>
    suspend fun getRuleById(id: Long): Rule?
    suspend fun insert(rule: Rule): Long
    suspend fun update(rule: Rule)
    suspend fun delete(rule: Rule)
    suspend fun setEnabled(id: Long, enabled: Boolean)
    suspend fun getRuleCount(): Int
}

/**
 * Implementation of RuleRepository
 */
@Singleton
class RuleRepositoryImpl @Inject constructor(
    private val ruleDao: RuleDao
) : RuleRepository {

    override fun getAllRules(): Flow<List<Rule>> =
        ruleDao.getAllRules()

    override fun getEnabledRules(): Flow<List<Rule>> =
        ruleDao.getEnabledRules()

    override suspend fun getRuleById(id: Long): Rule? =
        ruleDao.getRuleById(id)

    override suspend fun insert(rule: Rule): Long =
        ruleDao.insert(rule)

    override suspend fun update(rule: Rule) =
        ruleDao.update(rule)

    override suspend fun delete(rule: Rule) =
        ruleDao.delete(rule)

    override suspend fun setEnabled(id: Long, enabled: Boolean) =
        ruleDao.setEnabled(id, enabled)

    override suspend fun getRuleCount(): Int =
        ruleDao.getRuleCount()
}
