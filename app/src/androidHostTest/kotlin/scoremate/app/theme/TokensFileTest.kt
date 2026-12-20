package scoremate.app.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.fail
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import scoremate.store.ColorTheme

/** colour-themes spec, "Eight variants": the code has the values of docs/design/tokens.json. */
class TokensFileTest {
    private val repository = System.getProperty("scoremate.repository") ?: fail("the build passes scoremate.repository")
    private val colours = Json.parseToJsonElement(File(repository, "docs/design/tokens.json").readText())
        .jsonObject.getValue("color").jsonObject.getValue("tokens").jsonArray.map { it.jsonObject }
        .associate { it.getValue("name").jsonPrimitive.content to it.getValue("value") }

    private val roles: Map<String, (ColorScheme) -> Color> = mapOf(
        "primary" to { it.primary },
        "on-primary" to { it.onPrimary },
        "primary-container" to { it.primaryContainer },
        "on-primary-container" to { it.onPrimaryContainer },
        "secondary" to { it.secondary },
        "on-secondary" to { it.onSecondary },
        "secondary-container" to { it.secondaryContainer },
        "on-secondary-container" to { it.onSecondaryContainer },
        "tertiary" to { it.tertiary },
        "on-tertiary" to { it.onTertiary },
        "tertiary-container" to { it.tertiaryContainer },
        "on-tertiary-container" to { it.onTertiaryContainer },
        "error" to { it.error },
        "on-error" to { it.onError },
        "error-container" to { it.errorContainer },
        "on-error-container" to { it.onErrorContainer },
        "surface" to { it.surface },
        "on-surface" to { it.onSurface },
        "on-surface-variant" to { it.onSurfaceVariant },
        "surface-container-lowest" to { it.surfaceContainerLowest },
        "surface-container-low" to { it.surfaceContainerLow },
        "surface-container" to { it.surfaceContainer },
        "surface-container-high" to { it.surfaceContainerHigh },
        "surface-container-highest" to { it.surfaceContainerHighest },
        "outline" to { it.outline },
        "outline-variant" to { it.outlineVariant },
        "inverse-surface" to { it.inverseSurface },
        "inverse-on-surface" to { it.inverseOnSurface },
        "inverse-primary" to { it.inversePrimary },
    )

    @Test
    fun allEightVariantsHaveTheirTokens() {
        val differences = ColorTheme.entries.flatMap { theme ->
            listOf(true, false).flatMap { dark ->
                val variant = "${theme.name.lowercase()}-${if (dark) "dark" else "light"}"
                val scheme = colorSchemeFor(theme, dark)
                assertEquals(scheme.surface, scheme.background, variant)
                assertEquals(scheme.onSurface, scheme.onBackground, variant)
                assertEquals(scheme.surfaceContainerHighest, scheme.surfaceVariant, variant)
                roles.mapNotNull { (name, role) ->
                    val token = colours.getValue(name).jsonObject.getValue(variant).jsonPrimitive.content
                    val code = role(scheme).hex()
                    if (code == token) null else "$variant $name: $code in the code, $token in tokens.json"
                }
            }
        }
        assertTrue(differences.isEmpty(), differences.joinToString("\n", prefix = "\n"))
    }

    @Test
    fun theBoardHasItsTokens() {
        val board = BoardColors()
        val inCode = mapOf(
            "board-black" to board.black,
            "board-cream" to board.cream,
            "board-red" to board.red,
            "board-green" to board.green,
            "board-white" to board.white,
            "board-wire" to board.wire,
        ).mapValues { it.value.hex() }
        assertEquals(inCode.keys.associateWith { colours.getValue(it).jsonPrimitive.content }, inCode)
        assertEquals(colours.keys, roles.keys + inCode.keys, "a token that no test compares")
    }

    private fun Color.hex() = "#%06x".format(toArgb() and 0xFFFFFF)
}
