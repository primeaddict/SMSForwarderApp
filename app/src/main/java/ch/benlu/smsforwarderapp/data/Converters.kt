package ch.benlu.smsforwarderapp.data

import androidx.room.TypeConverter
import ch.benlu.smsforwarderapp.data.model.FilterLogic
import ch.benlu.smsforwarderapp.data.model.ForwardingMode
import org.json.JSONArray

/**
 * Room type converters for custom types
 */
class Converters {

    @TypeConverter
    fun fromForwardingMode(value: ForwardingMode): String {
        return value.name
    }

    @TypeConverter
    fun toForwardingMode(value: String): ForwardingMode {
        return try {
            ForwardingMode.valueOf(value)
        } catch (e: IllegalArgumentException) {
            ForwardingMode.SMS
        }
    }

    @TypeConverter
    fun fromFilterLogic(value: FilterLogic): String {
        return value.name
    }

    @TypeConverter
    fun toFilterLogic(value: String): FilterLogic {
        return try {
            FilterLogic.valueOf(value)
        } catch (e: IllegalArgumentException) {
            FilterLogic.AND
        }
    }

    @TypeConverter
    fun fromStringList(value: List<String>): String {
        return JSONArray(value).toString()
    }

    @TypeConverter
    fun toStringList(value: String): List<String> {
        if (value.isBlank()) return emptyList()
        return try {
            val jsonArray = JSONArray(value)
            List(jsonArray.length()) { jsonArray.getString(it) }
        } catch (e: Exception) {
            // Fallback for legacy comma-separated format
            value.split(",").map { it.trim() }
        }
    }
}
