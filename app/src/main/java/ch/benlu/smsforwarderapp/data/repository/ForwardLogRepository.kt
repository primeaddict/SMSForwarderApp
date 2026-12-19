package ch.benlu.smsforwarderapp.data.repository

import ch.benlu.smsforwarderapp.data.dao.ForwardLogDao
import ch.benlu.smsforwarderapp.data.model.ForwardLogEntry
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for the local forwarding history shown in the in-app Forwarding Log.
 */
interface ForwardLogRepository {
    fun getRecentEntries(): Flow<List<ForwardLogEntry>>
    suspend fun add(entry: ForwardLogEntry)
    suspend fun clear()
}

@Singleton
class ForwardLogRepositoryImpl @Inject constructor(
    private val forwardLogDao: ForwardLogDao
) : ForwardLogRepository {

    override fun getRecentEntries(): Flow<List<ForwardLogEntry>> =
        forwardLogDao.getRecentEntries(MAX_LOG_ENTRIES)

    override suspend fun add(entry: ForwardLogEntry) {
        forwardLogDao.insert(entry)
        // Keep only the newest entries so local storage stays bounded.
        forwardLogDao.trimTo(MAX_LOG_ENTRIES)
    }

    override suspend fun clear() = forwardLogDao.clear()

    companion object {
        /** Maximum number of forwarding history entries kept on device. */
        const val MAX_LOG_ENTRIES = 200
    }
}
