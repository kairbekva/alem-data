package kz.afisha.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class Kind { CULTURE, SPORT }

enum class Category(val kind: Kind) {
    CONCERT(Kind.CULTURE),
    THEATRE(Kind.CULTURE),
    EXHIBITION(Kind.CULTURE),
    FESTIVAL(Kind.CULTURE),
    FOOTBALL(Kind.SPORT),
    HOCKEY(Kind.SPORT),
    BASKETBALL(Kind.SPORT),
    FIGHT(Kind.SPORT),
    RUN(Kind.SPORT),
    OTHER(Kind.CULTURE);

    companion object {
        fun of(code: String?): Category =
            entries.firstOrNull { it.name.equals(code?.trim(), ignoreCase = true) } ?: OTHER
    }
}

/** Іс-шара. API-ден немесе JSON файлдан келіп, интернетсіз көру үшін Room-да сақталады. */
@Entity(tableName = "events")
data class Event(
    @PrimaryKey val id: String,
    val titleKk: String,
    val titleRu: String,
    val category: Category,
    val cityKk: String,
    val cityRu: String,
    val venueKk: String,
    val venueRu: String,
    val aboutKk: String,
    val aboutRu: String,
    /** Басталу және аяқталу уақыты, epoch миллисекунд. */
    val startAt: Long,
    val endAt: Long,
    /** Ең төменгі баға, теңге. 0 болса кіру тегін. */
    val price: Int,
    /** Үтірмен бөлінген белгілер: "jazz,live". Ұсыныс алгоритмі қолданады. */
    val tags: String,
    /** Карта үшін координата. Белгісіз болса, іс-шара картада көрсетілмейді. */
    val lat: Double? = null,
    val lng: Double? = null,
    /** Өтетін жердің фотосы, авторы мен лицензиясы, түпнұсқа беті. */
    val photo: String? = null,
    val photoCredit: String? = null,
    val photoPage: String? = null,
    /** Соңғы жүктелген сәт: тізімнен жоғалған ескі іс-шараларды тазалауға керек. */
    val loadedAt: Long,
) {
    val tagList: List<String> get() = tags.split(',').filter { it.isNotBlank() }
}

/** Пайдаланушы сақтаған билет. */
@Entity(tableName = "tickets")
data class Ticket(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val eventId: String,
    /** QR немесе штрихкодтың мазмұны. */
    val code: String,
    /** ZXing пішімінің атауы: QR_CODE, EAN_13, CODE_128... */
    val format: String,
    val seat: String,
    val addedAt: Long,
)

/** Іс-шараға жазылған заметка. */
@Entity(tableName = "notes")
data class Note(
    @PrimaryKey val eventId: String,
    val text: String,
    val updatedAt: Long,
)

/** Таңдаулы және еске салу белгілері. */
@Entity(tableName = "marks")
data class Mark(
    @PrimaryKey val eventId: String,
    val favorite: Boolean = false,
    val remind: Boolean = false,
    /** Хабарлама қай басталу уақыты үшін жіберілді. Екі рет жібермеу үшін. */
    val remindedFor: Long = 0,
)
