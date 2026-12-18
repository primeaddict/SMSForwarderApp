package ch.benlu.smsforwarderapp.data

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import ch.benlu.smsforwarderapp.data.dao.RuleDao
import ch.benlu.smsforwarderapp.data.model.Rule

@Database(
    entities = [Rule::class],
    version = 5,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun ruleDao(): RuleDao
}
