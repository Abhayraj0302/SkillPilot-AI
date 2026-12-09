package com.example.android.core.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.AltRoute
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

data class BottomNavItem(
    val route: String,
    val title: String,
    val icon: ImageVector
)

val bottomNavItems = listOf(
    BottomNavItem(Routes.Dashboard.route, "Home", Icons.Rounded.Home),
    BottomNavItem(Routes.Skills.route, "Skills", Icons.Rounded.Psychology),
    BottomNavItem(Routes.Roadmap.route, "Roadmap", Icons.AutoMirrored.Rounded.AltRoute),
    BottomNavItem(Routes.OpportunityList.route, "Opportunities", Icons.Rounded.WorkOutline),
    BottomNavItem(Routes.Profile.route, "Profile", Icons.Rounded.Person)
)

val bottomNavigationReservedHeight = 96.dp
