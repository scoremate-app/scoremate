package scoremate.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.WideNavigationRail
import androidx.compose.material3.WideNavigationRailDefaults
import androidx.compose.material3.WideNavigationRailItem
import androidx.compose.material3.WideNavigationRailItemDefaults
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.CollectionInfo
import androidx.compose.ui.semantics.CollectionItemInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.collectionInfo
import androidx.compose.ui.semantics.collectionItemInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import scoremate.app.nav.Tab
import scoremate.app.resources.Res
import scoremate.app.resources.ic_bar_chart
import scoremate.app.resources.ic_settings
import scoremate.app.resources.ic_target
import scoremate.app.resources.ic_trophy
import scoremate.app.resources.ic_trophy_filled
import scoremate.app.resources.play_title
import scoremate.app.resources.settings
import scoremate.app.resources.tab_stats
import scoremate.app.resources.tab_tournaments
import scoremate.app.theme.tokens

/** The floating bar, from the artboards: 296 dp wide, 64 dp high, three tabs side by side. */
private val BAR_WIDTH = 296.dp
private val BAR_HEIGHT = 64.dp

/**
 * A tab page with the tabs (design 2): in portrait a floating bar at the bottom centre, in front of
 * the page; in landscape, when the window is wider than it is high, a collapsed rail at the left.
 * [content] gets the room it must leave below its last entry, so that nothing hides behind the bar.
 * Only the three tab pages use this, so no other screen can show the tabs.
 */
@Composable
fun TabScaffold(selected: Tab, onSelect: (Tab) -> Unit, content: @Composable (bottom: Dp) -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        if (maxWidth > maxHeight) {
            val railSides = WindowInsets.safeDrawing.only(WindowInsetsSides.Start + WindowInsetsSides.Vertical)
            Row(Modifier.fillMaxSize()) {
                TabRail(selected, onSelect, railSides)
                // The rail keeps the start edge, and a camera cutout there, clear of the page.
                Box(Modifier.weight(1f).fillMaxHeight().consumeWindowInsets(railSides.only(WindowInsetsSides.Start))) {
                    content(0.dp)
                }
            }
        } else {
            val t = tokens
            // The bar, with space-4 below and above it; the page adds the navigation bar itself.
            content(BAR_HEIGHT + t.space4 * 2)
            TabBar(
                selected,
                onSelect,
                Modifier
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom))
                    .padding(bottom = t.space4),
            )
        }
        StatusBarProtection()
    }
}

/**
 * Edge-to-edge, the page scrolls under the status bar. A strip in `surface` behind the status bar
 * keeps the clock and the icons readable over the content, as Android recommends; over an
 * unscrolled page it is surface on surface and so not seen. It takes no touches.
 */
@Composable
private fun StatusBarProtection() {
    Box(
        Modifier
            .fillMaxWidth()
            .windowInsetsTopHeight(WindowInsets.safeDrawing.only(WindowInsetsSides.Top))
            .background(MaterialTheme.colorScheme.surface),
    )
}

/**
 * The title row of a tab page, with the gear at its right end (tab-navigation, "The gear on every
 * tab"). It is the same on all three, so the gear stays at the same place.
 */
@Composable
fun TabHeader(title: String, onSettings: () -> Unit) {
    Row(verticalAlignment = Alignment.Top) {
        Text(
            title,
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.weight(1f).height(48.dp).padding(top = 6.dp),
        )
        // As in the artboards: the 48 dp button reaches 12 dp into the margin.
        IconButton(onClick = onSettings, modifier = Modifier.offset(x = 12.dp)) {
            Icon(
                painterResource(Res.drawable.ic_settings),
                contentDescription = stringResource(Res.string.settings),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** A tab's name and its two icons: outlined, and filled for the selected tab (docs/design, Foundations). */
private val Tab.label
    get() = when (this) {
        Tab.Play -> Res.string.play_title
        Tab.Tournaments -> Res.string.tab_tournaments
        Tab.Stats -> Res.string.tab_stats
    }

/** Material Symbols has no filled form of `target` and `bar_chart`; both icons stay the same. */
private fun Tab.icon(selected: Boolean): DrawableResource = when (this) {
    Tab.Play -> Res.drawable.ic_target
    Tab.Tournaments -> if (selected) Res.drawable.ic_trophy_filled else Res.drawable.ic_trophy
    Tab.Stats -> Res.drawable.ic_bar_chart
}

/**
 * The bar is read by screen readers as a row of tabs, as Compose's own `TabRow`: each entry a tab,
 * selected or not, and its place among the three ("Tab, 2 of 3").
 */
private val tabGroup = Modifier.selectableGroup().semantics { collectionInfo = CollectionInfo(rowCount = 1, columnCount = Tab.entries.size) }

private fun Modifier.tabPosition(tab: Tab) = semantics {
    collectionItemInfo = CollectionItemInfo(rowIndex = 0, rowSpan = 1, columnIndex = tab.ordinal, columnSpan = 1)
}

/** The tab's name: bold when selected, and on one line, smaller if a large font asks for it. */
@Composable
private fun TabName(tab: Tab, selected: Boolean, color: Color = Color.Unspecified) = OneLine(
    stringResource(tab.label),
    MaterialTheme.typography.labelSmall.copy(color = color, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium),
    min = 8.sp,
)

/**
 * The floating bar in portrait: Material 3's `HorizontalFloatingToolbar`, used for the tabs on purpose
 * (docs/design/navigation.md). It has no scroll behaviour, so it stays where it is.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun TabBar(selected: Tab, onSelect: (Tab) -> Unit, modifier: Modifier) {
    val t = tokens
    val colors = MaterialTheme.colorScheme
    HorizontalFloatingToolbar(
        expanded = true,
        modifier = modifier.then(tabGroup),
        colors = FloatingToolbarDefaults.standardFloatingToolbarColors(toolbarContainerColor = colors.surfaceContainerHighest),
        contentPadding = PaddingValues(horizontal = t.space2),
        expandedShadowElevation = 0.dp,
        collapsedShadowElevation = 0.dp,
    ) {
        val itemWidth = (BAR_WIDTH - t.space2 * 2) / Tab.entries.size
        for (tab in Tab.entries) {
            val on = tab == selected
            Column(
                Modifier
                    .width(itemWidth)
                    .height(BAR_HEIGHT)
                    .selectable(
                        selected = on,
                        onClick = { onSelect(tab) },
                        role = Role.Tab,
                        interactionSource = null,
                        indication = ripple(bounded = false, radius = BAR_HEIGHT / 2),
                    )
                    .tabPosition(tab),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
            ) {
                Box(
                    Modifier
                        .size(width = 56.dp, height = 32.dp)
                        .then(
                            if (on) Modifier.background(colors.secondaryContainer, RoundedCornerShape(50)) else Modifier,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painterResource(tab.icon(on)),
                        contentDescription = null,
                        tint = if (on) colors.onSecondaryContainer else colors.onSurfaceVariant,
                        modifier = Modifier.size(24.dp),
                    )
                }
                TabName(tab, on, color = if (on) colors.onSurface else colors.onSurfaceVariant)
            }
        }
    }
}

/** The collapsed rail in landscape, at the left edge instead of the bar. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun TabRail(selected: Tab, onSelect: (Tab) -> Unit, insets: WindowInsets) {
    val t = tokens
    val colors = MaterialTheme.colorScheme
    // The rail gives its entries the tab semantics and their place itself, as a list of three.
    WideNavigationRail(
        colors = WideNavigationRailDefaults.colors(containerColor = colors.surface),
        windowInsets = insets,
        // 12 dp between the entries as in the artboard: each entry brings 4 dp of its own.
        arrangement = Arrangement.spacedBy(t.space2),
        contentPadding = PaddingValues(top = t.space6),
    ) {
        for (tab in Tab.entries) {
            val on = tab == selected
            WideNavigationRailItem(
                selected = on,
                onClick = { onSelect(tab) },
                icon = { Icon(painterResource(tab.icon(on)), contentDescription = null) },
                label = { TabName(tab, on) },
                railExpanded = false,
                colors = WideNavigationRailItemDefaults.colors(
                    selectedIconColor = colors.onSecondaryContainer,
                    selectedTextColorTopIconPosition = colors.onSurface,
                    selectedIndicatorColor = colors.secondaryContainer,
                    unselectedIconColor = colors.onSurfaceVariant,
                    unselectedTextColor = colors.onSurfaceVariant,
                ),
            )
        }
    }
}
