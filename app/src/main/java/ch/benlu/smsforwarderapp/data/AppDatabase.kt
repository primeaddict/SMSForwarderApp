package ch.benlu.smsforwarderapp.data

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import ch.benlu.smsforwarderapp.data.dao.ForwardLogDao
import ch.benlu.smsforwarderapp.data.dao.RuleDao
import ch.benlu.smsforwarderapp.data.model.ForwardLogEntry
import ch.benlu.smsforwarderapp.data.model.Rule

@Database(
    entities = [Rule::class, ForwardLogEntry::class],
    version = 6,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun ruleDao(): RuleDao
    abstract fun forwardLogDao(): ForwardLogDao
}
