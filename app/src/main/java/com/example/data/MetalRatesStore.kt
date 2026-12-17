package com.example.data

import android.content.Context
import com.example.util.IndianFormatters

enum class MetalPurityOption(
    val displayLabel: String,
    val shortLabel: String,
    val storedPurity: String
) {
    GOLD_24K("24K Gold", "24K", "24K"),
    GOLD_22K("22K Gold", "22K", "22K"),
    GOLD_18K("18K Gold", "18K", "18K"),
    SILVER("Silver", "Silver", "Silver");

    companion object {
        fun fromStoredPurity(purity: String): MetalPurityOption = when {
            purity.contains("24", ignoreCase = true) -> GOLD_24K
            purity.contains("18", ignoreCase = true) -> GOLD_18K
            purity.contains("silver", ignoreCase = true) || purity.contains("chandi", ignoreCase = true) -> SILVER
            else -> GOLD_22K
        }
    }
}

data class DailyMetalRates(
    val gold24kPerGram: Double = 8250.0,
    val gold22kPerGram: Double = 7560.0,
    val gold18kPerGram: Double = 6190.0,
    val silverPerGram: Double = 98.0,
    val updatedDateMillis: Long = IndianFormatters.todayMillis()
) {
    fun rateFor(option: MetalPurityOption): Double = when (option) {
        MetalPurityOption.GOLD_24K -> gold24kPerGram
        MetalPurityOption.GOLD_22K -> gold22kPerGram
        MetalPurityOption.GOLD_18K -> gold18kPerGram
        MetalPurityOption.SILVER -> silverPerGram
    }
}

class MetalRatesStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(
        "abhishek_jewellers_rates",
        Context.MODE_PRIVATE
    )

    fun loadRates(): DailyMetalRates {
        val defaults = DailyMetalRates()
        return DailyMetalRates(
            gold24kPerGram = prefs.getFloat(KEY_24K, defaults.gold24kPerGram.toFloat()).toDouble(),
            gold22kPerGram = prefs.getFloat(KEY_22K, defaults.gold22kPerGram.toFloat()).toDouble(),
            gold18kPerGram = prefs.getFloat(KEY_18K, defaults.gold18kPerGram.toFloat()).toDouble(),
            silverPerGram = prefs.getFloat(KEY_SILVER, defaults.silverPerGram.toFloat()).toDouble(),
            updatedDateMillis = prefs.getLong(KEY_UPDATED_AT, defaults.updatedDateMillis)
        )
    }

    fun saveRates(rates: DailyMetalRates): DailyMetalRates {
        val updated = rates.copy(updatedDateMillis = IndianFormatters.todayMillis())
        prefs.edit()
            .putFloat(KEY_24K, updated.gold24kPerGram.toFloat())
            .putFloat(KEY_22K, updated.gold22kPerGram.toFloat())
            .putFloat(KEY_18K, updated.gold18kPerGram.toFloat())
            .putFloat(KEY_SILVER, updated.silverPerGram.toFloat())
            .putLong(KEY_UPDATED_AT, updated.updatedDateMillis)
            .apply()
        return updated
    }

    companion object {
        private const val KEY_24K = "rate_gold_24k"
        private const val KEY_22K = "rate_gold_22k"
        private const val KEY_18K = "rate_gold_18k"
        private const val KEY_SILVER = "rate_silver"
        private const val KEY_UPDATED_AT = "rate_updated_millis"
    }
}
