package com.dangtho.quizeme.navigation

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.vector.ImageVector
import com.dangtho.quizeme.R
import com.dangtho.quizeme.core.designsystem.icon.VibeIcons

enum class TopLevelDestination(
    val route: String,
    @param:StringRes val labelRes: Int,
    val icon: ImageVector,
) {
    Home(
        route = AppRoute.Home,
        labelRes = R.string.nav_home,
        icon = VibeIcons.Home,
    ),
    Explore(
        route = AppRoute.Explore,
        labelRes = R.string.nav_explore,
        icon = VibeIcons.Explore,
    ),
    Profile(
        route = AppRoute.Profile,
        labelRes = R.string.nav_profile,
        icon = VibeIcons.Profile,
    ),
}
