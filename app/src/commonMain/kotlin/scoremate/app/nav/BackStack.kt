package scoremate.app.nav

import androidx.navigation3.runtime.NavKey

/** The three tabs, in their order (tab-navigation, "Three tabs"). */
enum class Tab(val route: NavKey) {
    Play(PlayRoute),
    Tournaments(TournamentsRoute),
    Stats(StatsRoute),
}

/**
 * The tab whose page is at the bottom of the stack (design 1): the stack always starts with Play,
 * and a Turniere or Statistik page can only be the entry right above it.
 */
val List<NavKey>.tab: Tab
    get() = Tab.entries.firstOrNull { it != Tab.Play && getOrNull(1) == it.route } ?: Tab.Play

/**
 * Shows [tab]'s page (design 1): cuts the stack back to Play and puts the tab page on it. So
 * switching never piles up, and back from any tab page leads to Play.
 */
fun MutableList<NavKey>.select(tab: Tab) {
    while (size > 1) removeAt(lastIndex)
    if (isEmpty()) add(PlayRoute)
    if (tab != Tab.Play) add(tab.route)
}

/** Opens [route] once, also when it is tapped twice before it is shown. */
fun MutableList<NavKey>.open(route: NavKey) {
    if (lastOrNull() != route) add(route)
}

/** Puts [new] where [old] is; does nothing if [old] is gone already, so a repeated call is harmless. */
fun MutableList<NavKey>.replace(old: NavKey, new: NavKey) {
    val index = indexOf(old)
    if (index >= 0) set(index, new)
}
