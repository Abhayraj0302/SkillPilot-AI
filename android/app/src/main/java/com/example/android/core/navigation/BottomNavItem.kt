package com.example.android.core.navigation

data class BottomNavItem(
    val route: String,
    val title: String
)

val bottomNavItems = listOf(
    BottomNavItem(Routes.Dashboard.route, "Dashboard"),
    BottomNavItem(Routes.Skills.route, "Skills"),
    BottomNavItem(Routes.Roadmap.route, "Roadmap"),
    BottomNavItem(Routes.OpportunityList.route, "Opportunities"),
    BottomNavItem(Routes.Profile.route, "Profile")
)
