package scoremate.app.licences

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** The libraries in the app under one licence. */
data class LibraryLicence(
    /** The SPDX identifier, which is also the id of the text. */
    val id: String,
    /** The licence's name, the same in every language. */
    val name: String,
    /** How many modules are under it. */
    val modules: Int,
    /** The groups they belong to, such as `androidx.activity`. */
    val groups: List<String>,
)

/**
 * Reads the report that Licensee makes of everything in the app. A module under two licences is listed
 * under both. One without a known licence would be missing here, but the build fails for it
 * (`checkLicenceTexts`). Throws if [json] is not such a report.
 */
fun readLibraryReport(json: String): List<LibraryLicence> =
    format.decodeFromString<List<ReportModule>>(json)
        .flatMap { module -> module.spdxLicenses.map { it to module } }
        .groupBy({ (licence, _) -> licence.identifier }, { it })
        .map { (id, entries) ->
            val modules = entries.map { it.second }.distinct()
            LibraryLicence(id, entries.first().first.name, modules.size, modules.map { it.groupId }.distinct().sorted())
        }
        .sortedBy { it.name }

private val format = Json { ignoreUnknownKeys = true }

@Serializable
private data class ReportModule(val groupId: String, val artifactId: String, val spdxLicenses: List<ReportLicence> = emptyList())

@Serializable
private data class ReportLicence(val identifier: String, val name: String)
