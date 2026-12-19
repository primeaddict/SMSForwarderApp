package ch.benlu.smsforwarderapp.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import ch.benlu.smsforwarderapp.data.model.ForwardLogEntry
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for the local forwarding history (latest entries only).
 */
@Dao
interface ForwardLogDao {

    @Query("SELECT * FROM forward_log ORDER BY id DESC LIMIT :limit")
    fun getRecentEntries(limit: Int): Flow<List<ForwardLogEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: ForwardLogEntry): Long

    @Query("DELETE FROM forward_log WHERE id NOT IN (SELECT id FROM forward_log ORDER BY id DESC LIMIT :maxEntries)")
    suspend fun trimTo(maxEntries: Int)

    @Query("DELETE FROM forward_log")
    suspend fun clear()
}
