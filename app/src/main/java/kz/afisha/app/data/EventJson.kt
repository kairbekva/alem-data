package kz.afisha.app.data

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.OffsetDateTime
import java.time.ZoneId
import org.json.JSONArray
import org.json.JSONObject

/**
 * JSON-ды [Event] тізіміне айналдырады. Түбірі массив те, {"events": [...]} те бола алады.
 *
 * Мәтіндер қарапайым жол немесе {"kk": "...", "ru": "..."} түрінде беріледі.
 * Уақыт "start": "2027-01-15T19:00" (сағат белдеуі қосылса да болады).
 * Ішкі үлгі тізім ескірмеуі үшін "start" орнына "inDays" пен "time" қолданады.
 */
object EventJson {

    fun parse(text: String, anchor: LocalDate, zone: ZoneId, stamp: Long): List<Event> {
        val body = text.trim().removePrefix("\uFEFF")
        val array = if (body.startsWith("[")) JSONArray(body) else JSONObject(body).getJSONArray("events")
        val result = ArrayList<Event>(array.length())
        for (i in 0 until array.length()) {
            val item = array.optJSONObject(i) ?: continue
            // Бір қате жазба бүкіл тізімді құлатпауы керек
            runCatching { event(item, anchor, zone, stamp) }.getOrNull()?.let(result::add)
        }
        require(result.isNotEmpty() || array.length() == 0) { "JSON ішінде жарамды іс-шара табылмады" }
        return result
    }

    private fun event(o: JSONObject, anchor: LocalDate, zone: ZoneId, stamp: Long): Event {
        val (titleKk, titleRu) = text(o, "title")
        require(titleKk.isNotBlank()) { "title жоқ" }
        val (cityKk, cityRu) = text(o, "city")
        val (venueKk, venueRu) = text(o, "venue")
        val (aboutKk, aboutRu) = text(o, "about")

        val relative = o.has("inDays")
        val start = if (relative) {
            val day = anchor.plusDays(o.getLong("inDays"))
            LocalDateTime.of(day, LocalTime.parse(o.getString("time"))).toMillis(zone)
        } else {
            time(o.getString("start"), zone)
        }
        val end = when {
            o.has("end") -> time(o.getString("end"), zone)
            else -> start + o.optLong("minutes", 120) * 60_000
        }
        val id = o.get("id").toString()
        return Event(
            id = if (relative) "s${anchor.toEpochDay()}-$id" else id,
            titleKk = titleKk, titleRu = titleRu,
            category = Category.of(o.optString("category")),
            cityKk = cityKk, cityRu = cityRu,
            venueKk = venueKk, venueRu = venueRu,
            aboutKk = aboutKk, aboutRu = aboutRu,
            startAt = start,
            endAt = maxOf(end, start),
            price = o.optInt("price", 0).coerceAtLeast(0),
            tags = tags(o.optJSONArray("tags")),
            lat = coordinate(o, "lat", 90.0),
            lng = coordinate(o, "lng", 180.0),
            photo = link(o, "image"),
            photoCredit = o.optString("imageCredit", "").ifBlank { null },
            photoPage = link(o, "imagePage"),
            loadedAt = stamp,
        )
    }

    private fun text(o: JSONObject, key: String): Pair<String, String> {
        val both = o.optJSONObject(key)
        if (both == null) {
            val one = o.optString(key, "")
            return one to one
        }
        val kk = both.optString("kk", "")
        val ru = both.optString("ru", "")
        return kk.ifBlank { ru } to ru.ifBlank { kk }
    }

    private fun coordinate(o: JSONObject, key: String, limit: Double): Double? =
        o.optDouble(key, Double.NaN).takeIf { it in -limit..limit }

    private fun link(o: JSONObject, key: String): String? =
        o.optString(key, "").takeIf { it.startsWith("https://") }

    private fun tags(a: JSONArray?): String {
        if (a == null) return ""
        return (0 until a.length()).map { a.optString(it).trim().lowercase() }
            .filter { it.isNotEmpty() }.joinToString(",")
    }

    private fun time(value: String, zone: ZoneId): Long =
        runCatching { OffsetDateTime.parse(value).toInstant().toEpochMilli() }
            .getOrElse { LocalDateTime.parse(value).toMillis(zone) }

    private fun LocalDateTime.toMillis(zone: ZoneId) = atZone(zone).toInstant().toEpochMilli()
}
