package ch.benlu.smsforwarderapp.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import ch.benlu.smsforwarderapp.data.model.Rule
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for Rule entities
 */
@Dao
interface RuleDao {

    /**
     * Get all rules ordered by priority (ascending)
     */
    @Query("SELECT * FROM rules ORDER BY priority ASC, createdAt DESC")
    fun getAllRules(): Flow<List<Rule>>

    /**
     * Get all enabled rules ordered by priority
     */
    @Query("SELECT * FROM rules WHERE enabled = 1 ORDER BY priority ASC, createdAt DESC")
    fun getEnabledRules(): Flow<List<Rule>>

    /**
     * Get a specific rule by ID
     */
    @Query("SELECT * FROM rules WHERE id = :id")
    suspend fun getRuleById(id: Long): Rule?

    /**
     * Insert a new rule
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(rule: Rule): Long

    /**
     * Update an existing rule
     */
    @Update
    suspend fun update(rule: Rule)

    /**
     * Delete a rule
     */
    @Delete
    suspend fun delete(rule: Rule)

    /**
     * Toggle rule enabled state
     */
    @Query("UPDATE rules SET enabled = :enabled WHERE id = :id")
    suspend fun setEnabled(id: Long, enabled: Boolean)

    /**
     * Get count of all rules
     */
    @Query("SELECT COUNT(*) FROM rules")
    suspend fun getRuleCount(): Int

    /**
     * Delete all rules
     */
    @Query("DELETE FROM rules")
    suspend fun deleteAll()
}
