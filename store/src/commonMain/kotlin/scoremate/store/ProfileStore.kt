package scoremate.store

import scoremate.core.NameRejection
import scoremate.core.ProfileNames
import scoremate.store.db.ScoreMateDatabase

/** A Profile on the device. */
data class Profile(val id: String, val name: String)

/** Reads the device's Profiles. New Profiles are created only when a Match starts ([MatchStore.start]). */
class ProfileStore(private val db: ScoreMateDatabase) {
    /** All Profiles, the most recently played first. */
    fun recentFirst(): List<Profile> = db.profileQueries.recentFirst().executeAsList().map { Profile(it.id, it.name) }

    /**
     * All Profiles by the time of their last Match, the most recent first, then those without a Match,
     * by name ignoring case (match-storage, "Profiles by their last Match"). For the sheet on Stats.
     */
    fun byLastMatch(): List<Profile> = db.profileQueries.byLastMatch().executeAsList().map { Profile(it.id, it.name) }

    /** The Profile whose name is the same as [name] ignoring case, if any. */
    fun sameNameAs(name: String): Profile? =
        db.profileQueries.byKey(ProfileNames.key(name)).executeAsOneOrNull()?.let { Profile(it.id, it.name) }

    /** Why [name] cannot be a new Profile's name on this device, or `null` if it can. */
    fun check(name: String): NameRejection? = ProfileNames.check(name, db.profileQueries.allNames().executeAsList())
}
