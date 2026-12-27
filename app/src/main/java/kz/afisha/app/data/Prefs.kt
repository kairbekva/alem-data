package kz.afisha.app.data

import android.content.Context
import java.time.LocalDate
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

enum class ThemeMode { SYSTEM, LIGHT, DARK }

/** Қарапайым баптаулар: тіл, API сілтемесі, қызығушылықтар. */
class Prefs(context: Context) {
    private val store = context.getSharedPreferences("afisha", Context.MODE_PRIVATE)

    private val _russian = MutableStateFlow(
        store.getBoolean("russian", Locale.getDefault().language == "ru")
    )
    val russian: StateFlow<Boolean> = _russian

    private val _interests = MutableStateFlow(
        store.getStringSet("interests", emptySet()).orEmpty().map { Category.of(it) }.toSet()
    )
    val interests: StateFlow<Set<Category>> = _interests

    private val _apiUrl = MutableStateFlow(store.getString("apiUrl", "").orEmpty())
    val apiUrl: StateFlow<String> = _apiUrl

    private val _theme = MutableStateFlow(
        ThemeMode.entries.firstOrNull { it.name == store.getString("theme", null) } ?: ThemeMode.SYSTEM
    )
    val theme: StateFlow<ThemeMode> = _theme

    fun setTheme(value: ThemeMode) {
        store.edit().putString("theme", value.name).apply()
        _theme.value = value
    }

    fun setRussian(value: Boolean) {
        store.edit().putBoolean("russian", value).apply()
        _russian.value = value
    }

    fun toggleInterest(category: Category) {
        val next = _interests.value.let { if (category in it) it - category else it + category }
        store.edit().putStringSet("interests", next.map { it.name }.toSet()).apply()
        _interests.value = next
    }

    fun setApiUrl(value: String) {
        store.edit().putString("apiUrl", value.trim()).apply()
        _apiUrl.value = value.trim()
    }

    /** Үлгі тізім санайтын күн. Екі аптадан соң жаңарады, сонда тізім әрқашан алдағы күндерді көрсетеді. */
    fun sampleAnchor(today: LocalDate): LocalDate {
        val saved = store.getLong("sampleAnchor", Long.MIN_VALUE)
        if (saved != Long.MIN_VALUE) {
            val day = LocalDate.ofEpochDay(saved)
            if (!today.isBefore(day) && today.isBefore(day.plusDays(14))) return day
        }
        store.edit().putLong("sampleAnchor", today.toEpochDay()).apply()
        return today
    }
}
