package scoremate.app

import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.stringResource
import scoremate.app.resources.Res
import scoremate.app.resources.guest_number
import scoremate.store.MatchPlayer
import scoremate.store.PlayerChoice

/** How a Player is named on screen: by their name, or as a numbered Guest. */
sealed interface PlayerName {
    data class Given(val name: String) : PlayerName

    /** An unnamed Guest: "Gast 1", "Gast 2", counted in Side order among the unnamed Guests. */
    data class Guest(val number: Int) : PlayerName
}

/** The names of [players] in Side order, numbering the unnamed Guests. */
fun namesOf(players: List<MatchPlayer>): List<PlayerName> = number(players.map { it.name })

/** The names of the Players chosen on the Setup, in Side order; `null` for a Side without a Player. */
fun namesOfChoices(choices: List<PlayerChoice?>): List<PlayerName?> {
    val names = number(choices.map { choice ->
        when (choice) {
            is PlayerChoice.Existing -> choice.name
            is PlayerChoice.NewProfile -> choice.name
            is PlayerChoice.Guest -> choice.name
            null -> null
        }
    })
    return names.mapIndexed { i, name -> if (choices[i] == null) null else name }
}

private fun number(names: List<String?>): List<PlayerName> {
    var guests = 0
    return names.map { name -> if (name != null) PlayerName.Given(name) else PlayerName.Guest(++guests) }
}

@Composable
fun PlayerName.text(): String = when (this) {
    is PlayerName.Given -> name
    is PlayerName.Guest -> stringResource(Res.string.guest_number, number)
}
