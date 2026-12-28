package com.ceilingcraft.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.ui.graphics.vector.ImageVector
import com.ceilingcraft.app.R

sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Onboarding : Screen("onboarding")
    data object Home : Screen("home")
    data object Search : Screen("search")
    data object Favorites : Screen("favorites")
    data object Calculator : Screen("calculator")
    data object Settings : Screen("settings")

    data object DesignDetail : Screen("design/{designId}") {
        fun createRoute(designId: String): String = "design/$designId"
    }

    data object VideoPlayer : Screen("video/{designId}") {
        fun createRoute(designId: String): String = "video/$designId"
    }

    data object AdminLogin : Screen("admin/login")
    data object AdminDashboard : Screen("admin/dashboard")
    data object AdminContactSettings : Screen("admin/contact-settings")
    data object DxfImport : Screen("dxf/import")
    data object AdminDesignForm : Screen("admin/design?designId={designId}") {
        fun createRoute(designId: String? = null): String =
            if (designId == null) "admin/design" else "admin/design?designId=$designId"
    }
}

data class BottomNavItem(
    val screen: Screen,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

val BottomNavItems = listOf(
    BottomNavItem(
        screen = Screen.Home,
        labelRes = R.string.nav_home,
        selectedIcon = Icons.Rounded.Home,
        unselectedIcon = Icons.Outlined.Home
    ),
    BottomNavItem(
        screen = Screen.Search,
        labelRes = R.string.nav_search,
        selectedIcon = Icons.Rounded.Search,
        unselectedIcon = Icons.Outlined.Search
    ),
    BottomNavItem(
        screen = Screen.Favorites,
        labelRes = R.string.nav_favorites,
        selectedIcon = Icons.Rounded.Bookmark,
        unselectedIcon = Icons.Outlined.BookmarkBorder
    ),
    BottomNavItem(
        screen = Screen.Calculator,
        labelRes = R.string.nav_calculator,
        selectedIcon = Icons.Rounded.Calculate,
        unselectedIcon = Icons.Outlined.Calculate
    ),
    BottomNavItem(
        screen = Screen.Settings,
        labelRes = R.string.nav_settings,
        selectedIcon = Icons.Rounded.Settings,
        unselectedIcon = Icons.Outlined.Settings
    )
)
