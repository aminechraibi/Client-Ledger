package com.example.util

import androidx.compose.ui.graphics.Color
import com.example.data.UserPreferences
import com.example.ui.theme.AvatarAmberBg
import com.example.ui.theme.AvatarAmberFg
import com.example.ui.theme.AvatarBlueBg
import com.example.ui.theme.AvatarBlueFg
import com.example.ui.theme.AvatarGreenBg
import com.example.ui.theme.AvatarGreenFg
import com.example.ui.theme.AvatarLavenderBg
import com.example.ui.theme.AvatarLavenderFg
import com.example.ui.theme.AvatarPinkBg
import com.example.ui.theme.AvatarPinkFg
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Currency
import java.util.Date
import java.util.Locale
import kotlin.math.abs

object FormatUtils {

    fun formatCurrency(
        amount: Double,
        currencyCode: String = "USD",
        showDecimals: Boolean = true
    ): String {
        val locale = Locale.getDefault()
        val format = NumberFormat.getCurrencyInstance(locale)
        if (currencyCode != UserPreferences.CURRENCY_SYSTEM) {
            try {
                format.currency = Currency.getInstance(currencyCode)
            } catch (_: Exception) {
                // Keep locale default currency if code is unrecognized
            }
        }
        val fractionDigits = if (showDecimals) {
            if (currencyCode == "JPY") 0 else 2
        } else {
            0
        }
        format.maximumFractionDigits = fractionDigits
        format.minimumFractionDigits = fractionDigits
        return format.format(amount)
    }

    fun formatDate(
        timestamp: Long,
        pattern: String = "MMM dd, yyyy"
    ): String {
        return try {
            SimpleDateFormat(pattern, Locale.getDefault()).format(Date(timestamp))
        } catch (_: Exception) {
            SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(timestamp))
        }
    }

    fun formatDateTime(
        timestamp: Long,
        datePattern: String = "MMM dd, yyyy"
    ): String {
        return try {
            SimpleDateFormat("$datePattern · HH:mm", Locale.getDefault()).format(Date(timestamp))
        } catch (_: Exception) {
            SimpleDateFormat("MMM dd, yyyy · HH:mm", Locale.getDefault()).format(Date(timestamp))
        }
    }

    fun extractInitials(name: String): String {
        val parts = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        return when {
            parts.size >= 2 -> "${parts[0][0]}${parts[1][0]}".uppercase(Locale.getDefault())
            parts.size == 1 -> parts[0].take(2).uppercase(Locale.getDefault())
            else -> "??"
        }
    }

    private val pastelAvatarPalette = listOf(
        AvatarBlueBg to AvatarBlueFg,
        AvatarPinkBg to AvatarPinkFg,
        AvatarGreenBg to AvatarGreenFg,
        AvatarAmberBg to AvatarAmberFg,
        AvatarLavenderBg to AvatarLavenderFg
    )

    fun pastelAvatarColors(seed: String): Pair<Color, Color> {
        val idx = abs(seed.hashCode()) % pastelAvatarPalette.size
        return pastelAvatarPalette[idx]
    }
}
