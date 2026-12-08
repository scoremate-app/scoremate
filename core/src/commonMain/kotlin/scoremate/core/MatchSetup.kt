package scoremate.core

/** A Side of a Match. In this step every Side has exactly one Player. */
data class Side(val id: String, val playerId: String)

/** Everything agreed before the first Dart of a Match. */
data class MatchSetup(
    val startScore: Int,
    val legsToWin: Int,
    /** `null` when the Match is played in Legs only. */
    val setsToWin: Int?,
    val inRule: InRule,
    val outRule: OutRule,
    val sides: List<Side>,
    /** The id of the Side that starts the first Leg. */
    val starter: String,
) {
    /** Every rule this setup breaks; empty if the setup is valid. */
    fun rejections(): List<RejectionReason> = buildList {
        if (startScore !in VALID_START_SCORES) add(RejectionReason.InvalidStartScore)
        if (legsToWin < 1) add(RejectionReason.InvalidLegsToWin)
        if (setsToWin != null && setsToWin < 1) add(RejectionReason.InvalidSetsToWin)
        if (sides.size != 2 || sides.map { it.id }.toSet().size != sides.size) add(RejectionReason.InvalidSides)
        if (sides.map { it.playerId }.toSet().size != sides.size) add(RejectionReason.DuplicatePlayer)
        if (sides.none { it.id == starter }) add(RejectionReason.InvalidStarter)
    }

    private companion object {
        /** 101, 201, …, 1001. */
        val VALID_START_SCORES = (1..10).map { it * 100 + 1 }.toSet()
    }
}
