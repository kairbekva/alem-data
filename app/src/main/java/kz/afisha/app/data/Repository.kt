package kz.afisha.app.data

import android.content.Context
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kz.afisha.app.remind.Reminders

class Repository(private val context: Context, val dao: AfishaDao, val prefs: Prefs) {

    /** Тізімді API-ден (сілтеме берілсе) немесе ішкі JSON файлдан жүктеп, Room-ға жазады. */
    suspend fun refresh() = withContext(Dispatchers.IO) {
        val url = prefs.apiUrl.value
        val text = if (url.isEmpty()) sample() else download(url)
        val stamp = System.currentTimeMillis()
        val events = EventJson.parse(text, prefs.sampleAnchor(LocalDate.now()), ZoneId.systemDefault(), stamp)
        dao.saveEvents(events)
        dao.deleteStale(stamp)
        // Іс-шараның уақыты өзгерсе, еске салу да жылжиды
        for (mark in dao.marksToRemind()) {
            dao.event(mark.eventId)?.let { Reminders.schedule(context, it, mark) }
        }
    }

    private fun sample(): String =
        context.assets.open("events.json").bufferedReader().use { it.readText() }

    private fun download(address: String): String {
        val connection = URL(address).openConnection() as? HttpURLConnection
            ?: throw IOException("HTTPS сілтеме керек")
        connection.connectTimeout = 10_000
        connection.readTimeout = 15_000
        connection.setRequestProperty("Accept", "application/json")
        try {
            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                throw IOException("HTTP ${connection.responseCode}")
            }
            return connection.inputStream.bufferedReader().use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }

    suspend fun addTicket(event: Event, code: String, format: String, seat: String) {
        dao.addTicket(
            Ticket(
                eventId = event.id, code = code, format = format, seat = seat,
                addedAt = System.currentTimeMillis(),
            )
        )
        // Билет сақталса, еске салу өзі қосылады
        if (dao.mark(event.id)?.remind != true) setRemind(event, true)
    }

    suspend fun saveNote(eventId: String, text: String) {
        if (text.isBlank()) dao.deleteNote(eventId)
        else dao.saveNote(Note(eventId, text.trim(), System.currentTimeMillis()))
    }

    suspend fun toggleFavorite(eventId: String) {
        val mark = dao.mark(eventId) ?: Mark(eventId)
        dao.saveMark(mark.copy(favorite = !mark.favorite))
    }

    suspend fun setRemind(event: Event, on: Boolean) {
        val mark = (dao.mark(event.id) ?: Mark(event.id)).copy(remind = on, remindedFor = 0)
        dao.saveMark(mark)
        if (on) Reminders.schedule(context, event, mark) else Reminders.cancel(context, event.id)
    }
}
