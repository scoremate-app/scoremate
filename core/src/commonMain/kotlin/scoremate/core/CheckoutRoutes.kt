package scoremate.core

/**
 * The fixed list of Checkout routes (checkout-routes spec). The three tables below are the rows
 * of docs/checkout-routes.md, character for character; a JVM test fails if the two differ.
 * To change a route, change the list there first, then copy the row here.
 */
object CheckoutRoutes {
    /**
     * The route for [remaining] under [outRule] with [dartsLeft] Darts left in the Visit, or `null`
     * when the score cannot be finished with them.
     */
    fun route(outRule: OutRule, remaining: Int, dartsLeft: Int): List<Dart>? = all[RouteKey(outRule, remaining, dartsLeft)]

    internal data class RouteKey(val outRule: OutRule, val remaining: Int, val dartsLeft: Int)

    /** The raw tables, row for row as in docs/checkout-routes.md. */
    internal val TABLES: Map<OutRule, String> = mapOf(
        OutRule.Double to DOUBLE_OUT,
        OutRule.Master to MASTER_OUT,
        OutRule.Straight to STRAIGHT_OUT,
    )

    /** Every route, parsed once on first use. */
    internal val all: Map<RouteKey, List<Dart>> by lazy {
        buildMap {
            for ((outRule, table) in TABLES) {
                for ((key, route) in parseTable(table)) put(RouteKey(outRule, key.first, key.second), route)
            }
        }
    }

    /**
     * Parses one table into (score, Darts left) → route. Accepts only the list's notation and
     * fails on anything else, so a typo cannot turn into a wrong route.
     */
    internal fun parseTable(table: String): Map<Pair<Int, Int>, List<Dart>> = buildMap {
        for (line in table.lines().filter { it.isNotBlank() }) {
            val match = ROW.matchEntire(line) ?: error("not a route row: '$line'")
            val score = match.groupValues[1].toInt()
            // Columns: 3, 2 and 1 Darts left.
            for ((column, dartsLeft) in listOf(2 to 3, 3 to 2, 4 to 1)) {
                val cell = match.groupValues[column]
                if (cell == NO_ROUTE) continue
                val key = score to dartsLeft
                check(key !in this) { "score $score listed twice" }
                put(key, cell.split(" ").map { parseDart(it) ?: error("unknown Dart '$it' in '$line'") })
            }
        }
    }

    private fun parseDart(text: String): Dart? {
        if (text == "Bullseye") return Dart.BULLSEYE
        if (text == "25") return Dart.SINGLE_BULL
        val match = DART.matchEntire(text) ?: return null
        val number = match.groupValues[2].toInt()
        if (number !in 1..20) return null
        return when (match.groupValues[1]) {
            "D" -> Dart.double(number)
            "T" -> Dart.treble(number)
            else -> Dart.single(number)
        }
    }

    private const val NO_ROUTE = "–"
    private val ROW = Regex("""\| ([1-9][0-9]*) \| ([^|]+) \| ([^|]+) \| ([^|]+) \|""")
    private val DART = Regex("""([DT]?)([1-9][0-9]?)""")
}

private const val DOUBLE_OUT = """
| 170 | T20 T20 Bullseye | – | – |
| 167 | T20 T19 Bullseye | – | – |
| 164 | T20 T18 Bullseye | – | – |
| 161 | T20 T17 Bullseye | – | – |
| 160 | T20 T20 D20 | – | – |
| 158 | T20 T20 D19 | – | – |
| 157 | T20 T19 D20 | – | – |
| 156 | T20 T20 D18 | – | – |
| 155 | T20 T19 D19 | – | – |
| 154 | T20 T18 D20 | – | – |
| 153 | T20 T19 D18 | – | – |
| 152 | T20 T20 D16 | – | – |
| 151 | T20 T17 D20 | – | – |
| 150 | T20 T20 D15 | – | – |
| 149 | T20 T19 D16 | – | – |
| 148 | T20 T20 D14 | – | – |
| 147 | T20 T17 D18 | – | – |
| 146 | T20 T18 D16 | – | – |
| 145 | T20 T15 D20 | – | – |
| 144 | T20 T20 D12 | – | – |
| 143 | T20 T17 D16 | – | – |
| 142 | T20 T14 D20 | – | – |
| 141 | T20 T19 D12 | – | – |
| 140 | T20 T20 D10 | – | – |
| 139 | T19 T14 D20 | – | – |
| 138 | T20 T18 D12 | – | – |
| 137 | T20 T19 D10 | – | – |
| 136 | T20 T20 D8 | – | – |
| 135 | 25 T20 Bullseye | – | – |
| 134 | T20 T14 D16 | – | – |
| 133 | T20 T19 D8 | – | – |
| 132 | 25 T19 Bullseye | – | – |
| 131 | T20 T13 D16 | – | – |
| 130 | T20 T18 D8 | – | – |
| 129 | 19 T20 Bullseye | – | – |
| 128 | 18 T20 Bullseye | – | – |
| 127 | T20 T17 D8 | – | – |
| 126 | T19 T19 D6 | – | – |
| 125 | 25 T20 D20 | – | – |
| 124 | T20 T16 D8 | – | – |
| 123 | T19 T14 D12 | – | – |
| 122 | T18 T20 D4 | – | – |
| 121 | T20 T15 D8 | – | – |
| 120 | T20 20 D20 | – | – |
| 119 | T19 T10 D16 | – | – |
| 118 | T20 18 D20 | – | – |
| 117 | T20 17 D20 | – | – |
| 116 | T20 16 D20 | – | – |
| 115 | T20 15 D20 | – | – |
| 114 | T20 14 D20 | – | – |
| 113 | T19 16 D20 | – | – |
| 112 | T20 20 D16 | – | – |
| 111 | T19 14 D20 | – | – |
| 110 | T20 10 D20 | T20 Bullseye | – |
| 109 | T20 17 D16 | – | – |
| 108 | T20 16 D16 | – | – |
| 107 | T19 10 D20 | T19 Bullseye | – |
| 106 | T20 6 D20 | – | – |
| 105 | T20 13 D16 | – | – |
| 104 | T16 16 D20 | T18 Bullseye | – |
| 103 | T19 6 D20 | – | – |
| 102 | T16 14 D20 | – | – |
| 101 | T20 9 D16 | T17 Bullseye | – |
| 100 | T20 D20 | T20 D20 | – |
| 99 | T19 10 D16 | – | – |
| 98 | T20 D19 | T20 D19 | – |
| 97 | T19 D20 | T19 D20 | – |
| 96 | T20 D18 | T20 D18 | – |
| 95 | T19 D19 | T19 D19 | – |
| 94 | T18 D20 | T18 D20 | – |
| 93 | T19 D18 | T19 D18 | – |
| 92 | T20 D16 | T20 D16 | – |
| 91 | T17 D20 | T17 D20 | – |
| 90 | T20 D15 | T20 D15 | – |
| 89 | T19 D16 | T19 D16 | – |
| 88 | T20 D14 | T20 D14 | – |
| 87 | T17 D18 | T17 D18 | – |
| 86 | T18 D16 | T18 D16 | – |
| 85 | T15 D20 | T15 D20 | – |
| 84 | T20 D12 | T20 D12 | – |
| 83 | T17 D16 | T17 D16 | – |
| 82 | T14 D20 | T14 D20 | – |
| 81 | T19 D12 | T19 D12 | – |
| 80 | T20 D10 | T20 D10 | – |
| 79 | T19 D11 | T19 D11 | – |
| 78 | T18 D12 | T18 D12 | – |
| 77 | T19 D10 | T19 D10 | – |
| 76 | T20 D8 | T20 D8 | – |
| 75 | T17 D12 | T17 D12 | – |
| 74 | T14 D16 | T14 D16 | – |
| 73 | T19 D8 | T19 D8 | – |
| 72 | T16 D12 | T16 D12 | – |
| 71 | T13 D16 | T13 D16 | – |
| 70 | T18 D8 | T18 D8 | – |
| 69 | T19 D6 | T19 D6 | – |
| 68 | T20 D4 | T20 D4 | – |
| 67 | T17 D8 | T17 D8 | – |
| 66 | T14 D12 | T14 D12 | – |
| 65 | T19 D4 | T19 D4 | – |
| 64 | T16 D8 | T16 D8 | – |
| 63 | T13 D12 | T13 D12 | – |
| 62 | T10 D16 | T10 D16 | – |
| 61 | T15 D8 | T15 D8 | – |
| 60 | 20 D20 | 20 D20 | – |
| 59 | 19 D20 | 19 D20 | – |
| 58 | 18 D20 | 18 D20 | – |
| 57 | 17 D20 | 17 D20 | – |
| 56 | 16 D20 | 16 D20 | – |
| 55 | 15 D20 | 15 D20 | – |
| 54 | 14 D20 | 14 D20 | – |
| 53 | 13 D20 | 13 D20 | – |
| 52 | 20 D16 | 20 D16 | – |
| 51 | 19 D16 | 19 D16 | – |
| 50 | 10 D20 | 10 D20 | Bullseye |
| 49 | 17 D16 | 17 D16 | – |
| 48 | 16 D16 | 16 D16 | – |
| 47 | 7 D20 | 7 D20 | – |
| 46 | 6 D20 | 6 D20 | – |
| 45 | 13 D16 | 13 D16 | – |
| 44 | 4 D20 | 4 D20 | – |
| 43 | 3 D20 | 3 D20 | – |
| 42 | 10 D16 | 10 D16 | – |
| 41 | 9 D16 | 9 D16 | – |
| 40 | D20 | D20 | D20 |
| 39 | 7 D16 | 7 D16 | – |
| 38 | D19 | D19 | D19 |
| 37 | 5 D16 | 5 D16 | – |
| 36 | D18 | D18 | D18 |
| 35 | 3 D16 | 3 D16 | – |
| 34 | D17 | D17 | D17 |
| 33 | 1 D16 | 1 D16 | – |
| 32 | D16 | D16 | D16 |
| 31 | 15 D8 | 15 D8 | – |
| 30 | D15 | D15 | D15 |
| 29 | 13 D8 | 13 D8 | – |
| 28 | D14 | D14 | D14 |
| 27 | 11 D8 | 11 D8 | – |
| 26 | D13 | D13 | D13 |
| 25 | 9 D8 | 9 D8 | – |
| 24 | D12 | D12 | D12 |
| 23 | 7 D8 | 7 D8 | – |
| 22 | D11 | D11 | D11 |
| 21 | 5 D8 | 5 D8 | – |
| 20 | D10 | D10 | D10 |
| 19 | 3 D8 | 3 D8 | – |
| 18 | D9 | D9 | D9 |
| 17 | 1 D8 | 1 D8 | – |
| 16 | D8 | D8 | D8 |
| 15 | 7 D4 | 7 D4 | – |
| 14 | D7 | D7 | D7 |
| 13 | 5 D4 | 5 D4 | – |
| 12 | D6 | D6 | D6 |
| 11 | 3 D4 | 3 D4 | – |
| 10 | D5 | D5 | D5 |
| 9 | 1 D4 | 1 D4 | – |
| 8 | D4 | D4 | D4 |
| 7 | 3 D2 | 3 D2 | – |
| 6 | D3 | D3 | D3 |
| 5 | 1 D2 | 1 D2 | – |
| 4 | D2 | D2 | D2 |
| 3 | 1 D1 | 1 D1 | – |
| 2 | D1 | D1 | D1 |
"""

private const val MASTER_OUT = """
| 180 | T20 T20 T20 | – | – |
| 177 | T20 T20 T19 | – | – |
| 174 | T20 T20 T18 | – | – |
| 171 | T20 T20 T17 | – | – |
| 170 | T20 T20 Bullseye | – | – |
| 168 | T20 T20 T16 | – | – |
| 167 | T20 T19 Bullseye | – | – |
| 165 | T20 T20 T15 | – | – |
| 164 | T20 T18 Bullseye | – | – |
| 162 | T20 T20 T14 | – | – |
| 161 | T20 T17 Bullseye | – | – |
| 160 | T20 T20 D20 | – | – |
| 159 | T20 T20 T13 | – | – |
| 158 | T20 T20 D19 | – | – |
| 157 | T20 T19 D20 | – | – |
| 156 | T20 T20 D18 | – | – |
| 155 | T20 T19 D19 | – | – |
| 154 | T20 T18 D20 | – | – |
| 153 | T20 T19 D18 | – | – |
| 152 | T20 T20 D16 | – | – |
| 151 | T20 T17 D20 | – | – |
| 150 | T20 T20 D15 | – | – |
| 149 | T20 T19 D16 | – | – |
| 148 | T20 T20 D14 | – | – |
| 147 | T20 T17 D18 | – | – |
| 146 | T20 T18 D16 | – | – |
| 145 | T20 T15 D20 | – | – |
| 144 | T20 T20 D12 | – | – |
| 143 | T20 T17 D16 | – | – |
| 142 | T20 T14 D20 | – | – |
| 141 | T20 T19 D12 | – | – |
| 140 | T20 20 T20 | – | – |
| 139 | T20 19 T20 | – | – |
| 138 | T20 18 T20 | – | – |
| 137 | T20 20 T19 | – | – |
| 136 | T20 19 T19 | – | – |
| 135 | T20 18 T19 | – | – |
| 134 | T20 20 T18 | – | – |
| 133 | T20 19 T18 | – | – |
| 132 | T20 18 T18 | – | – |
| 131 | T20 20 T17 | – | – |
| 130 | T20 19 T17 | – | – |
| 129 | T20 18 T17 | – | – |
| 128 | T20 20 T16 | – | – |
| 127 | T20 19 T16 | – | – |
| 126 | T20 18 T16 | – | – |
| 125 | T20 20 T15 | – | – |
| 124 | T20 19 T15 | – | – |
| 123 | T20 18 T15 | – | – |
| 122 | T20 20 T14 | – | – |
| 121 | T20 19 T14 | – | – |
| 120 | T20 T20 | T20 T20 | – |
| 119 | T20 19 D20 | – | – |
| 118 | T20 18 D20 | – | – |
| 117 | T20 T19 | T20 T19 | – |
| 116 | T20 16 D20 | – | – |
| 115 | T20 15 D20 | – | – |
| 114 | T20 T18 | T20 T18 | – |
| 113 | T19 16 D20 | – | – |
| 112 | T20 20 D16 | – | – |
| 111 | T20 T17 | T20 T17 | – |
| 110 | T20 Bullseye | T20 Bullseye | – |
| 109 | T20 17 D16 | – | – |
| 108 | T20 T16 | T20 T16 | – |
| 107 | T19 Bullseye | T19 Bullseye | – |
| 106 | T20 6 D20 | – | – |
| 105 | T20 T15 | T20 T15 | – |
| 104 | T18 Bullseye | T18 Bullseye | – |
| 103 | T19 6 D20 | – | – |
| 102 | T20 T14 | T20 T14 | – |
| 101 | T17 Bullseye | T17 Bullseye | – |
| 100 | T20 D20 | T20 D20 | – |
| 99 | T20 T13 | T20 T13 | – |
| 98 | T20 D19 | T20 D19 | – |
| 97 | T19 D20 | T19 D20 | – |
| 96 | T20 D18 | T20 D18 | – |
| 95 | T19 D19 | T19 D19 | – |
| 94 | T18 D20 | T18 D20 | – |
| 93 | T19 D18 | T19 D18 | – |
| 92 | T20 D16 | T20 D16 | – |
| 91 | T17 D20 | T17 D20 | – |
| 90 | T20 D15 | T20 D15 | – |
| 89 | T19 D16 | T19 D16 | – |
| 88 | T20 D14 | T20 D14 | – |
| 87 | T17 D18 | T17 D18 | – |
| 86 | T18 D16 | T18 D16 | – |
| 85 | T15 D20 | T15 D20 | – |
| 84 | T20 D12 | T20 D12 | – |
| 83 | T17 D16 | T17 D16 | – |
| 82 | T14 D20 | T14 D20 | – |
| 81 | T19 D12 | T19 D12 | – |
| 80 | 20 T20 | 20 T20 | – |
| 79 | 19 T20 | 19 T20 | – |
| 78 | 18 T20 | 18 T20 | – |
| 77 | 20 T19 | 20 T19 | – |
| 76 | 19 T19 | 19 T19 | – |
| 75 | 18 T19 | 18 T19 | – |
| 74 | 20 T18 | 20 T18 | – |
| 73 | 19 T18 | 19 T18 | – |
| 72 | 18 T18 | 18 T18 | – |
| 71 | 20 T17 | 20 T17 | – |
| 70 | 19 T17 | 19 T17 | – |
| 69 | 18 T17 | 18 T17 | – |
| 68 | 20 T16 | 20 T16 | – |
| 67 | 19 T16 | 19 T16 | – |
| 66 | 18 T16 | 18 T16 | – |
| 65 | 20 T15 | 20 T15 | – |
| 64 | 19 T15 | 19 T15 | – |
| 63 | 18 T15 | 18 T15 | – |
| 62 | 20 T14 | 20 T14 | – |
| 61 | 19 T14 | 19 T14 | – |
| 60 | T20 | T20 | T20 |
| 59 | 19 D20 | 19 D20 | – |
| 58 | 18 D20 | 18 D20 | – |
| 57 | T19 | T19 | T19 |
| 56 | 16 D20 | 16 D20 | – |
| 55 | 15 D20 | 15 D20 | – |
| 54 | T18 | T18 | T18 |
| 53 | 13 D20 | 13 D20 | – |
| 52 | 20 D16 | 20 D16 | – |
| 51 | T17 | T17 | T17 |
| 50 | Bullseye | Bullseye | Bullseye |
| 49 | 17 D16 | 17 D16 | – |
| 48 | T16 | T16 | T16 |
| 47 | 7 D20 | 7 D20 | – |
| 46 | 6 D20 | 6 D20 | – |
| 45 | T15 | T15 | T15 |
| 44 | 4 D20 | 4 D20 | – |
| 43 | 3 D20 | 3 D20 | – |
| 42 | T14 | T14 | T14 |
| 41 | 9 D16 | 9 D16 | – |
| 40 | D20 | D20 | D20 |
| 39 | T13 | T13 | T13 |
| 38 | D19 | D19 | D19 |
| 37 | 5 D16 | 5 D16 | – |
| 36 | D18 | D18 | D18 |
| 35 | 3 D16 | 3 D16 | – |
| 34 | D17 | D17 | D17 |
| 33 | T11 | T11 | T11 |
| 32 | D16 | D16 | D16 |
| 31 | 15 D8 | 15 D8 | – |
| 30 | D15 | D15 | D15 |
| 29 | 13 D8 | 13 D8 | – |
| 28 | D14 | D14 | D14 |
| 27 | T9 | T9 | T9 |
| 26 | D13 | D13 | D13 |
| 25 | 9 D8 | 9 D8 | – |
| 24 | D12 | D12 | D12 |
| 23 | 7 D8 | 7 D8 | – |
| 22 | D11 | D11 | D11 |
| 21 | T7 | T7 | T7 |
| 20 | D10 | D10 | D10 |
| 19 | 3 D8 | 3 D8 | – |
| 18 | D9 | D9 | D9 |
| 17 | 1 D8 | 1 D8 | – |
| 16 | D8 | D8 | D8 |
| 15 | T5 | T5 | T5 |
| 14 | D7 | D7 | D7 |
| 13 | 5 D4 | 5 D4 | – |
| 12 | D6 | D6 | D6 |
| 11 | 3 D4 | 3 D4 | – |
| 10 | D5 | D5 | D5 |
| 9 | T3 | T3 | T3 |
| 8 | D4 | D4 | D4 |
| 7 | 3 D2 | 3 D2 | – |
| 6 | D3 | D3 | D3 |
| 5 | 1 D2 | 1 D2 | – |
| 4 | D2 | D2 | D2 |
| 3 | T1 | T1 | T1 |
| 2 | D1 | D1 | D1 |
"""

private const val STRAIGHT_OUT = """
| 180 | T20 T20 T20 | – | – |
| 177 | T20 T20 T19 | – | – |
| 174 | T20 T20 T18 | – | – |
| 171 | T20 T20 T17 | – | – |
| 170 | T20 T20 Bullseye | – | – |
| 168 | T20 T20 T16 | – | – |
| 167 | T20 T19 Bullseye | – | – |
| 165 | T20 T20 T15 | – | – |
| 164 | T20 T18 Bullseye | – | – |
| 162 | T20 T20 T14 | – | – |
| 161 | T20 T17 Bullseye | – | – |
| 160 | T20 T20 D20 | – | – |
| 159 | T20 T20 T13 | – | – |
| 158 | T20 T20 D19 | – | – |
| 157 | T20 T19 D20 | – | – |
| 156 | T20 T20 D18 | – | – |
| 155 | T20 T19 D19 | – | – |
| 154 | T20 T18 D20 | – | – |
| 153 | T20 T19 D18 | – | – |
| 152 | T20 T20 D16 | – | – |
| 151 | T20 T17 D20 | – | – |
| 150 | T20 T20 D15 | – | – |
| 149 | T20 T19 D16 | – | – |
| 148 | T20 T20 D14 | – | – |
| 147 | T20 T17 D18 | – | – |
| 146 | T20 T18 D16 | – | – |
| 145 | T20 T15 D20 | – | – |
| 144 | T20 T20 D12 | – | – |
| 143 | T20 T17 D16 | – | – |
| 142 | T20 T14 D20 | – | – |
| 141 | T20 T19 D12 | – | – |
| 140 | T20 T20 20 | – | – |
| 139 | T20 T20 19 | – | – |
| 138 | T20 T20 18 | – | – |
| 137 | T20 T20 17 | – | – |
| 136 | T20 T20 16 | – | – |
| 135 | T20 T20 15 | – | – |
| 134 | T20 T20 14 | – | – |
| 133 | T20 T20 13 | – | – |
| 132 | T20 T20 12 | – | – |
| 131 | T20 T20 11 | – | – |
| 130 | T20 T20 10 | – | – |
| 129 | T20 T20 9 | – | – |
| 128 | T20 T20 8 | – | – |
| 127 | T20 T20 7 | – | – |
| 126 | T20 T20 6 | – | – |
| 125 | T20 T20 5 | – | – |
| 124 | T20 T20 4 | – | – |
| 123 | T20 T20 3 | – | – |
| 122 | T20 T20 2 | – | – |
| 121 | T20 T20 1 | – | – |
| 120 | T20 T20 | T20 T20 | – |
| 119 | T20 19 D20 | – | – |
| 118 | T20 18 D20 | – | – |
| 117 | T20 T19 | T20 T19 | – |
| 116 | T20 16 D20 | – | – |
| 115 | T20 15 D20 | – | – |
| 114 | T20 T18 | T20 T18 | – |
| 113 | T19 16 D20 | – | – |
| 112 | T20 20 D16 | – | – |
| 111 | T20 T17 | T20 T17 | – |
| 110 | T20 Bullseye | T20 Bullseye | – |
| 109 | T20 17 D16 | – | – |
| 108 | T20 T16 | T20 T16 | – |
| 107 | T19 Bullseye | T19 Bullseye | – |
| 106 | T20 6 D20 | – | – |
| 105 | T20 T15 | T20 T15 | – |
| 104 | T18 Bullseye | T18 Bullseye | – |
| 103 | T19 6 D20 | – | – |
| 102 | T20 T14 | T20 T14 | – |
| 101 | T17 Bullseye | T17 Bullseye | – |
| 100 | T20 D20 | T20 D20 | – |
| 99 | T20 T13 | T20 T13 | – |
| 98 | T20 D19 | T20 D19 | – |
| 97 | T19 D20 | T19 D20 | – |
| 96 | T20 D18 | T20 D18 | – |
| 95 | T19 D19 | T19 D19 | – |
| 94 | T18 D20 | T18 D20 | – |
| 93 | T19 D18 | T19 D18 | – |
| 92 | T20 D16 | T20 D16 | – |
| 91 | T17 D20 | T17 D20 | – |
| 90 | T20 D15 | T20 D15 | – |
| 89 | T19 D16 | T19 D16 | – |
| 88 | T20 D14 | T20 D14 | – |
| 87 | T17 D18 | T17 D18 | – |
| 86 | T18 D16 | T18 D16 | – |
| 85 | T15 D20 | T15 D20 | – |
| 84 | T20 D12 | T20 D12 | – |
| 83 | T17 D16 | T17 D16 | – |
| 82 | T14 D20 | T14 D20 | – |
| 81 | T19 D12 | T19 D12 | – |
| 80 | T20 20 | T20 20 | – |
| 79 | T20 19 | T20 19 | – |
| 78 | T20 18 | T20 18 | – |
| 77 | T20 17 | T20 17 | – |
| 76 | T20 16 | T20 16 | – |
| 75 | T20 15 | T20 15 | – |
| 74 | T20 14 | T20 14 | – |
| 73 | T20 13 | T20 13 | – |
| 72 | T20 12 | T20 12 | – |
| 71 | T20 11 | T20 11 | – |
| 70 | T20 10 | T20 10 | – |
| 69 | T20 9 | T20 9 | – |
| 68 | T20 8 | T20 8 | – |
| 67 | T20 7 | T20 7 | – |
| 66 | T20 6 | T20 6 | – |
| 65 | T20 5 | T20 5 | – |
| 64 | T20 4 | T20 4 | – |
| 63 | T20 3 | T20 3 | – |
| 62 | T20 2 | T20 2 | – |
| 61 | T20 1 | T20 1 | – |
| 60 | T20 | T20 | T20 |
| 59 | 19 D20 | 19 D20 | – |
| 58 | 18 D20 | 18 D20 | – |
| 57 | T19 | T19 | T19 |
| 56 | 16 D20 | 16 D20 | – |
| 55 | 15 D20 | 15 D20 | – |
| 54 | T18 | T18 | T18 |
| 53 | 13 D20 | 13 D20 | – |
| 52 | 20 D16 | 20 D16 | – |
| 51 | T17 | T17 | T17 |
| 50 | Bullseye | Bullseye | Bullseye |
| 49 | 17 D16 | 17 D16 | – |
| 48 | T16 | T16 | T16 |
| 47 | 7 D20 | 7 D20 | – |
| 46 | 6 D20 | 6 D20 | – |
| 45 | T15 | T15 | T15 |
| 44 | 25 19 | 25 19 | – |
| 43 | 25 18 | 25 18 | – |
| 42 | T14 | T14 | T14 |
| 41 | 25 16 | 25 16 | – |
| 40 | D20 | D20 | D20 |
| 39 | T13 | T13 | T13 |
| 38 | D19 | D19 | D19 |
| 37 | 20 17 | 20 17 | – |
| 36 | D18 | D18 | D18 |
| 35 | 20 15 | 20 15 | – |
| 34 | D17 | D17 | D17 |
| 33 | T11 | T11 | T11 |
| 32 | D16 | D16 | D16 |
| 31 | 20 11 | 20 11 | – |
| 30 | D15 | D15 | D15 |
| 29 | 20 9 | 20 9 | – |
| 28 | D14 | D14 | D14 |
| 27 | T9 | T9 | T9 |
| 26 | D13 | D13 | D13 |
| 25 | 25 | 25 | 25 |
| 24 | D12 | D12 | D12 |
| 23 | 20 3 | 20 3 | – |
| 22 | D11 | D11 | D11 |
| 21 | T7 | T7 | T7 |
| 20 | 20 | 20 | 20 |
| 19 | 19 | 19 | 19 |
| 18 | 18 | 18 | 18 |
| 17 | 17 | 17 | 17 |
| 16 | 16 | 16 | 16 |
| 15 | 15 | 15 | 15 |
| 14 | 14 | 14 | 14 |
| 13 | 13 | 13 | 13 |
| 12 | 12 | 12 | 12 |
| 11 | 11 | 11 | 11 |
| 10 | 10 | 10 | 10 |
| 9 | 9 | 9 | 9 |
| 8 | 8 | 8 | 8 |
| 7 | 7 | 7 | 7 |
| 6 | 6 | 6 | 6 |
| 5 | 5 | 5 | 5 |
| 4 | 4 | 4 | 4 |
| 3 | 3 | 3 | 3 |
| 2 | 2 | 2 | 2 |
| 1 | 1 | 1 | 1 |
"""
