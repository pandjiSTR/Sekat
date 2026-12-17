package id.sekat.app.data

import androidx.room.*
import java.util.UUID

@Entity(indices = [Index(value = ["slot"], unique = true)])
data class Profile(
    @PrimaryKey val id: String,
    val slot: Int?,
    val name: String,
    val avatarKey: String,
    val pending: Boolean = false,
) {
    fun markPending() = copy(pending = true)
    fun replacement(): Profile {
        check(pending && slot != null)
        return copy(id = UUID.randomUUID().toString(), pending = false)
    }
}

@Dao
abstract class Profiles {
    @Query("SELECT * FROM Profile ORDER BY slot")
    abstract suspend fun all(): List<Profile>

    @Insert
    protected abstract suspend fun insert(profile: Profile)

    @Update
    abstract suspend fun update(profile: Profile)

    @Transaction
    open suspend fun initialize(): List<Profile> {
        if (all().isEmpty()) {
            insert(Profile(UUID.randomUUID().toString(), 0, "Profil A", "glasses"))
            insert(Profile(UUID.randomUUID().toString(), 1, "Profil B", "astronaut"))
        }
        return all()
    }

    // Keep the old UUID in the cleanup journal, even after its visible slot is reused.
    @Transaction
    open suspend fun replace(old: Profile) {
        val fresh = old.replacement()
        update(old.copy(slot = null, name = "", avatarKey = ""))
        insert(fresh)
    }
}

@Database(entities = [Profile::class], version = 1, exportSchema = false)
abstract class ProfileDatabase : RoomDatabase() {
    abstract fun profiles(): Profiles
}
