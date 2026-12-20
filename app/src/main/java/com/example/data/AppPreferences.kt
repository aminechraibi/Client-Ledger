package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "client_ledger_settings")

data class UserPreferences(
    val themeMode: String = THEME_LIGHT,
    val currencyCode: String = "USD",
    val dateFormat: String = "MMM dd, yyyy",
    val showDecimals: Boolean = true,
    val defaultOperationType: String = "GIVEN",
    val recentOperationsLimit: Int = 5,
    val sampleDataSeeded: Boolean = false
) {
    companion object {
        const val THEME_LIGHT = "LIGHT"
        const val THEME_DARK = "DARK"
        const val THEME_SYSTEM = "SYSTEM"
        const val CURRENCY_SYSTEM = "SYSTEM"

        val SUPPORTED_CURRENCIES = listOf(
            "USD" to "US Dollar ($)",
            "EUR" to "Euro (€)",
            "GBP" to "British Pound (£)",
            "CAD" to "Canadian Dollar (CA$)",
            "AUD" to "Australian Dollar (A$)",
            "CHF" to "Swiss Franc (CHF)",
            "MAD" to "Moroccan Dirham (MAD)",
            "AED" to "UAE Dirham (AED)",
            "SAR" to "Saudi Riyal (SAR)",
            "INR" to "Indian Rupee (₹)",
            "JPY" to "Japanese Yen (¥)",
            CURRENCY_SYSTEM to "Device Default"
        )

        val SUPPORTED_DATE_FORMATS = listOf(
            "MMM dd, yyyy",
            "yyyy-MM-dd",
            "dd/MM/yyyy",
            "MM/dd/yyyy"
        )
    }
}

class AppPreferences(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val CURRENCY_CODE = stringPreferencesKey("currency_code")
        val DATE_FORMAT = stringPreferencesKey("date_format")
        val SHOW_DECIMALS = booleanPreferencesKey("show_decimals")
        val DEFAULT_OP_TYPE = stringPreferencesKey("default_operation_type")
        val RECENT_OPS_LIMIT = intPreferencesKey("recent_operations_limit")
        val SAMPLE_DATA_SEEDED = booleanPreferencesKey("sample_data_seeded")
    }

    val userPreferencesFlow: Flow<UserPreferences> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(androidx.datastore.preferences.core.emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            UserPreferences(
                themeMode = prefs[Keys.THEME_MODE] ?: UserPreferences.THEME_LIGHT,
                currencyCode = prefs[Keys.CURRENCY_CODE] ?: "USD",
                dateFormat = prefs[Keys.DATE_FORMAT] ?: "MMM dd, yyyy",
                showDecimals = prefs[Keys.SHOW_DECIMALS] ?: true,
                defaultOperationType = prefs[Keys.DEFAULT_OP_TYPE] ?: "GIVEN",
                recentOperationsLimit = prefs[Keys.RECENT_OPS_LIMIT] ?: 5,
                sampleDataSeeded = prefs[Keys.SAMPLE_DATA_SEEDED] ?: false
            )
        }

    suspend fun setThemeMode(mode: String) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode }
    }

    suspend fun setCurrencyCode(code: String) {
        context.dataStore.edit { it[Keys.CURRENCY_CODE] = code }
    }

    suspend fun setDateFormat(pattern: String) {
        context.dataStore.edit { it[Keys.DATE_FORMAT] = pattern }
    }

    suspend fun setShowDecimals(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_DECIMALS] = show }
    }

    suspend fun setDefaultOperationType(type: String) {
        context.dataStore.edit { it[Keys.DEFAULT_OP_TYPE] = type }
    }

    suspend fun setRecentOperationsLimit(limit: Int) {
        context.dataStore.edit { it[Keys.RECENT_OPS_LIMIT] = limit }
    }

    suspend fun setSampleDataSeeded(seeded: Boolean) {
        context.dataStore.edit { it[Keys.SAMPLE_DATA_SEEDED] = seeded }
    }
}
