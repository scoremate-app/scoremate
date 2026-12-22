package scoremate.core

/*
 * Golden cases (rules-parity spec, design.md decision 8).
 *
 * A case is plain text: a name, a setup, intent lines with their expected result, then the
 * expected final state. Running a case re-renders every line from the real rules; the case
 * passes only if the rendered text equals the written text character for character.
 *
 *   case: <name>
 *   setup: <start score> legs=<n> sets=<n|-> in=<straight|double|master> out=<…> starter=<A|B>
 *   dart <D> -> ok | rejected <Reason>
 *   darts <D> <D> … -> ok            (several Darts, each accepted)
 *   undo -> ok | rejected <Reason>
 *   confirm -> ok | rejected <Reason>
 *   abandon -> ok | rejected <Reason>
 *   rematch -> starter <A|B> | rejected <Reason>   (asks for the Rematch setup; changes nothing)
 *   expect:
 *   phase <…> | set <n|-> | leg <n> | starter <A|B> | turn <A|B|-> | visit <Darts =points|-> | winner <A|B|-> | route <Darts|->
 *   last <A|B> <Darts> =<points> | last <A|B> <Darts> bust | last -
 *   A remaining <n> legs <n> sets <n> in <yes|no> | avg <de … en … es …|->
 *   B …
 *   a figures | f9 <de … en … es …|-> | co <checkouts>/<attempts> <de … en … es …|-> | hc <n|-> | bl <n|->
 *     | legs <n> | 100 <n> | 140 <n> | 180 <n> | bnb <n> | doubles <D20 hits/attempts …|->   (one line)
 *   b figures …
 *
 * The two figure lines (match-statistics, rules-parity) are optional: a case that has an "a figures"
 * line gets both rendered and compared, a case without gets none. f9 is the First 9 Average, co the
 * Checkout rate, hc the Highest Checkout, bl Best Leg, bnb Bed and Breakfast; DB is the Bullseye.
 * In a percentage, "_" stands for the no-break space (U+00A0) the core writes before "%".
 *
 * Darts: M (Miss), S1–S20, D1–D20, T1–T20, SB (Single Bull), DB (Bullseye); TB etc. parse
 * but are rejected by the rules. A Dart alone is Keypad input. A Dart with a position, such as
 * T20@0,1030 or M@-2000,0, is Board input at that position (x, y in tenths of a millimetre).
 * Phases: in-progress, awaiting-confirmation, finished, abandoned. The route is the Checkout
 * route shown to the Side to throw. `last` is the most recently finished Visit.
 *
 * Every intent's time is its index in the case (0, 1, 2, …): times never change the state.
 * Blank lines and lines starting with # are ignored. Sides are always A and B, with Players a and b.
 */

/** Runs a golden case; returns `null` if it matches, otherwise the case name and first differing line. */
fun checkGoldenCase(text: String): String? {
    val lines = text.lines().map { it.trim() }.filter { it.isNotEmpty() && !it.startsWith("#") }
    val name = lines.first().removePrefix("case:").trim()
    val actual = try {
        renderGoldenCase(lines)
    } catch (e: IllegalArgumentException) {
        return "golden case '$name': ${e.message}"
    }
    for (i in 0 until maxOf(lines.size, actual.size)) {
        val expected = lines.getOrNull(i)
        val got = actual.getOrNull(i)
        if (expected != got) {
            return "golden case '$name', line ${i + 1}:\n  expected: ${expected ?: "<nothing>"}\n  actual:   ${got ?: "<nothing>"}"
        }
    }
    return null
}

private fun renderGoldenCase(lines: List<String>): List<String> {
    require(lines.size >= 3 && lines[0].startsWith("case:") && lines[1].startsWith("setup:")) {
        "a case starts with 'case:' and 'setup:'"
    }
    val expectAt = lines.indexOf("expect:")
    require(expectAt > 1) { "missing 'expect:'" }
    var match = when (val started = Match.start(parseSetup(lines[1].removePrefix("setup:").trim()))) {
        is StartResult.Started -> started.match
        is StartResult.Rejected -> throw IllegalArgumentException("setup rejected: ${started.reasons}")
    }
    val out = mutableListOf(lines[0], lines[1])
    val clock = Clock()
    for (line in lines.subList(2, expectAt)) {
        val command = line.substringBefore("->").trim()
        val (next, result) = runCommand(match, command, clock)
        match = next
        out += "$command -> $result"
    }
    out += "expect:"
    out += renderState(match.state)
    if (lines.any { it.startsWith("a figures") }) out += renderFigures(match)
    return out
}

/** The Match a golden case ends with, for tests that check more than the rendered text. */
fun goldenMatch(text: String): Match {
    val lines = text.lines().map { it.trim() }.filter { it.isNotEmpty() && !it.startsWith("#") }
    var match = (Match.start(parseSetup(lines[1].removePrefix("setup:").trim())) as StartResult.Started).match
    val clock = Clock()
    for (line in lines.subList(2, lines.indexOf("expect:"))) match = runCommand(match, line.substringBefore("->").trim(), clock).first
    return match
}

/** Synthetic times: each intent's time is its index in the case, because times never change the state. */
private class Clock {
    private var next = 0L

    fun tick(): Long = next++
}

private fun runCommand(match: Match, command: String, clock: Clock): Pair<Match, String> {
    val words = command.split(Regex("\\s+"))
    val intents = when (words[0]) {
        "dart" -> listOf(parseThrow(words.single { it != "dart" }, clock.tick()))
        "darts" -> words.drop(1).map { parseThrow(it, clock.tick()) }
        "undo" -> listOf(Intent.Undo(clock.tick()))
        "confirm" -> listOf(Intent.ConfirmCheckout(clock.tick()))
        "abandon" -> listOf(Intent.Abandon(clock.tick()))
        "rematch" -> return match to when (val rematch = match.rematch()) {
            is RematchResult.Ready -> "starter ${rematch.setup.starter}"
            is RematchResult.Rejected -> "rejected ${rematch.reason}"
        }
        else -> throw IllegalArgumentException("unknown command '$command'")
    }
    var current = match
    for ((i, intent) in intents.withIndex()) {
        when (val result = current.apply(intent)) {
            is ApplyResult.Accepted -> current = result.match
            is ApplyResult.Rejected -> {
                val where = if (intents.size > 1) " at ${i + 1}" else ""
                return current to "rejected ${result.reason}$where"
            }
        }
    }
    return current to "ok"
}

private fun parseSetup(text: String): MatchSetup {
    val parts = text.split(Regex("\\s+"))
    val options = parts.drop(1).associate { it.substringBefore("=") to it.substringAfter("=") }
    fun option(key: String) = options[key] ?: throw IllegalArgumentException("setup needs '$key='")
    return MatchSetup(
        startScore = parts[0].toInt(),
        legsToWin = option("legs").toInt(),
        setsToWin = option("sets").let { if (it == "-") null else it.toInt() },
        inRule = InRule.entries.single { it.name.lowercase() == option("in") },
        outRule = OutRule.entries.single { it.name.lowercase() == option("out") },
        sides = listOf(Side("A", "a"), Side("B", "b")),
        starter = option("starter"),
    )
}

/** `T20` is Keypad input; `T20@0,1030` is Board input at (0, 1030). */
private fun parseThrow(text: String, at: Long): Intent.ThrowDart {
    val dart = parseDart(text.substringBefore("@"))
    if ("@" !in text) return Intent.ThrowDart(dart, InputMethod.Keypad, null, at)
    val coordinates = text.substringAfter("@").split(",").map { it.toIntOrNull() ?: throw IllegalArgumentException("bad position in '$text'") }
    require(coordinates.size == 2) { "bad position in '$text'" }
    return Intent.ThrowDart(dart, InputMethod.Board, BoardPosition(coordinates[0], coordinates[1]), at)
}

private fun parseDart(text: String): Dart {
    if (text == "M") return Dart.MISS
    val ring = when (text.first()) {
        'S' -> Ring.Single
        'D' -> Ring.Double
        'T' -> Ring.Treble
        else -> throw IllegalArgumentException("unknown Dart '$text'")
    }
    val segment = text.drop(1).let { if (it == "B") 25 else it.toIntOrNull() ?: throw IllegalArgumentException("unknown Dart '$text'") }
    return Dart(segment, ring)
}

private fun renderDart(dart: Dart): String = when {
    dart.isMiss -> "M"
    else -> dart.ring.name.first() + if (dart.segment == 25) "B" else dart.segment.toString()
}

private fun renderState(state: MatchState): List<String> {
    val phase = when (state.phase) {
        Phase.InProgress -> "in-progress"
        Phase.AwaitingConfirmation -> "awaiting-confirmation"
        Phase.Finished -> "finished"
        Phase.Abandoned -> "abandoned"
    }
    val visit = if (state.currentVisit.isEmpty()) "-" else state.currentVisit.joinToString(" ") { renderDart(it) } + " =${state.currentVisitPoints}"
    val last = state.lastVisit?.let { v ->
        "last ${v.sideId} " + v.darts.joinToString(" ") { renderDart(it) } + if (v.busted) " bust" else " =${v.points}"
    } ?: "last -"
    val route = state.checkoutRoute?.joinToString(" ") { renderDart(it) } ?: "-"
    val header = "phase $phase | set ${state.setNumber ?: "-"} | leg ${state.legNumber} | starter ${state.legStarter}" +
        " | turn ${state.sideToThrow ?: "-"} | visit $visit | winner ${state.winner ?: "-"} | route $route"
    return listOf(header, last) + state.sides.map { side ->
        val average = state.player(side.playerId).threeDartAverage
        val avg = if (average == null) "-" else Language.entries.joinToString(" ") { "${it.name.lowercase()} ${average.format(it)}" }
        "${side.sideId} remaining ${side.remaining} legs ${side.legsWon} sets ${side.setsWon} in ${if (side.isIn) "yes" else "no"} | avg $avg"
    }
}

private fun renderFigures(match: Match): List<String> = match.setup.sides.map { side ->
    val f = match.figures.player(side.playerId)
    fun inLanguages(value: Ratio?, write: (Ratio, Language) -> String) =
        if (value == null) "-" else Language.entries.joinToString(" ") { "${it.name.lowercase()} ${write(value, it).replace('\u00A0', '_')}" }
    val doubles = if (f.doubles.isEmpty()) "-" else f.doubles.joinToString(" ") {
        "D${if (it.segment == 25) "B" else it.segment.toString()} ${it.hits}/${it.attempts}"
    }
    "${side.playerId} figures | f9 ${inLanguages(f.firstNineAverage) { r, l -> r.format(l) }}" +
        " | co ${f.checkouts}/${f.checkoutAttempts} ${inLanguages(f.checkoutRate) { r, l -> r.formatPercent(l) }}" +
        " | hc ${f.highestCheckout ?: "-"} | bl ${f.bestLeg ?: "-"} | legs ${f.legsWon}" +
        " | 100 ${f.count100} | 140 ${f.count140} | 180 ${f.count180} | bnb ${f.bedAndBreakfast} | doubles $doubles"
}
