package kz.afisha.app.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Upsert
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Dao
interface AfishaDao {
    @Query("SELECT * FROM events ORDER BY startAt")
    fun events(): Flow<List<Event>>

    @Query("SELECT * FROM tickets ORDER BY addedAt")
    fun tickets(): Flow<List<Ticket>>

    @Query("SELECT * FROM notes")
    fun notes(): Flow<List<Note>>

    @Query("SELECT * FROM marks")
    fun marks(): Flow<List<Mark>>

    @Query("SELECT * FROM events WHERE id = :id")
    suspend fun event(id: String): Event?

    @Query("SELECT * FROM marks WHERE eventId = :eventId")
    suspend fun mark(eventId: String): Mark?

    @Query("SELECT * FROM marks WHERE remind = 1")
    suspend fun marksToRemind(): List<Mark>

    @Upsert
    suspend fun saveEvents(events: List<Event>)

    /** Жаңа тізімде жоқ іс-шараларды өшіреді, бірақ билеті, заметкасы не белгісі барын қалдырады. */
    @Query(
        "DELETE FROM events WHERE loadedAt < :stamp " +
            "AND id NOT IN (SELECT eventId FROM tickets) " +
            "AND id NOT IN (SELECT eventId FROM notes) " +
            "AND id NOT IN (SELECT eventId FROM marks WHERE favorite = 1 OR remind = 1)"
    )
    suspend fun deleteStale(stamp: Long)

    @Insert
    suspend fun addTicket(ticket: Ticket)

    @Delete
    suspend fun deleteTicket(ticket: Ticket)

    @Upsert
    suspend fun saveNote(note: Note)

    @Query("DELETE FROM notes WHERE eventId = :eventId")
    suspend fun deleteNote(eventId: String)

    @Upsert
    suspend fun saveMark(mark: Mark)
}

@Database(
    entities = [Event::class, Ticket::class, Note::class, Mark::class],
    version = 2,
    exportSchema = false,
)
abstract class AppDb : RoomDatabase() {
    abstract fun dao(): AfishaDao

    companion object {
        /** Координата мен фото қосылды. Сақталған билеттер мен заметкалар орнында қалады. */
        private val ADD_PLACES = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE events ADD COLUMN lat REAL")
                db.execSQL("ALTER TABLE events ADD COLUMN lng REAL")
                db.execSQL("ALTER TABLE events ADD COLUMN photo TEXT")
                db.execSQL("ALTER TABLE events ADD COLUMN photoCredit TEXT")
                db.execSQL("ALTER TABLE events ADD COLUMN photoPage TEXT")
            }
        }

        fun create(context: Context): AppDb =
            Room.databaseBuilder(context, AppDb::class.java, "afisha.db").addMigrations(ADD_PLACES).build()
    }
}
