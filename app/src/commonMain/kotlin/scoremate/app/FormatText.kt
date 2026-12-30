package scoremate.app

import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import scoremate.app.resources.Res
import scoremate.app.resources.first_to_legs
import scoremate.app.resources.first_to_sets
import scoremate.app.resources.in_double
import scoremate.app.resources.in_master
import scoremate.app.resources.legs_per_set
import scoremate.app.resources.out_double
import scoremate.app.resources.out_master
import scoremate.app.resources.out_straight
import scoremate.core.InRule
import scoremate.core.OutRule
import scoremate.store.Format

/**
 * The parts of a format as shown on Play and the summary: Start score, Legs (and Sets), the In Rule
 * when it is not Straight, and the Out Rule. For example 501 · First to 3 Legs · Double Out.
 */
@Composable
fun formatParts(format: Format): List<String> = buildList {
    addAll(formatLength(format))
    when (format.inRule) {
        InRule.Straight -> Unit
        InRule.Double -> add(stringResource(Res.string.in_double))
        InRule.Master -> add(stringResource(Res.string.in_master))
    }
    add(
        when (format.outRule) {
            OutRule.Straight -> stringResource(Res.string.out_straight)
            OutRule.Double -> stringResource(Res.string.out_double)
            OutRule.Master -> stringResource(Res.string.out_master)
        },
    )
}

/**
 * The Start score and the Legs (and Sets) of a format, without its rules: 501 · First to 3 Legs. The
 * rows of a Match history show only these (match-history, rows).
 */
@Composable
fun formatLength(format: Format): List<String> = buildList {
    add(format.startScore.toString())
    val sets = format.setsToWin
    if (sets == null) {
        add(pluralStringResource(Res.plurals.first_to_legs, format.legsToWin, format.legsToWin))
    } else {
        add(pluralStringResource(Res.plurals.first_to_sets, sets, sets))
        add(pluralStringResource(Res.plurals.legs_per_set, format.legsToWin, format.legsToWin))
    }
}
