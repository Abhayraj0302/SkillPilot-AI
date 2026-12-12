package com.example.android.core.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.android.feature.assessment.presentation.assessmentlist.AssessmentListScreen
import com.example.android.feature.assessment.presentation.quiz.QuizScreen
import com.example.android.feature.assessment.presentation.result.ResultScreen
import com.example.android.feature.assistant.presentation.chat.ChatScreen
import com.example.android.feature.careergoal.presentation.careergoal.CareerGoalScreen
import com.example.android.feature.careergoal.presentation.jobdescription.JobDescriptionScreen
import com.example.android.feature.dashboard.presentation.dashboard.DashboardScreen
import com.example.android.feature.learning.presentation.learning.LearningScreen
import com.example.android.feature.learning.presentation.resourcedetail.ResourceDetailScreen
import com.example.android.feature.notifications.presentation.notifications.NotificationsScreen
import com.example.android.feature.opportunities.presentation.myapplications.MyApplicationsScreen
import com.example.android.feature.opportunities.presentation.opportunitydetail.OpportunityDetailScreen
import com.example.android.feature.opportunities.presentation.opportunitylist.OpportunityListScreen
import com.example.android.feature.portfolio.presentation.addproject.AddProjectScreen
import com.example.android.feature.portfolio.presentation.portfolio.PortfolioScreen
import com.example.android.feature.profile.presentation.academicdetails.AcademicDetailsScreen
import com.example.android.feature.profile.presentation.editprofile.EditProfileScreen
import com.example.android.feature.profile.presentation.profile.ProfileScreen
import com.example.android.feature.resume.presentation.parsedresumereview.ParsedResumeReviewScreen
import com.example.android.feature.resume.presentation.resume.ResumeScreen
import com.example.android.feature.roadmap.presentation.roadmap.RoadmapScreen
import com.example.android.feature.roadmap.presentation.roadmapitem.RoadmapItemScreen
import com.example.android.feature.settings.presentation.privacy.PrivacyScreen
import com.example.android.feature.settings.presentation.settings.SettingsScreen
import com.example.android.feature.skillgap.presentation.gapdetail.GapDetailScreen
import com.example.android.feature.skillgap.presentation.skillgap.SkillGapScreen
import com.example.android.feature.skills.presentation.skilldetail.SkillDetailScreen
import com.example.android.feature.skills.presentation.skills.SkillsScreen

fun NavGraphBuilder.mainNavGraph(navController: NavHostController) {
    topLevelComposable(Routes.Dashboard.route) {
        DashboardScreen(
            onNavigateToRoute = { route -> navController.navigateTo(route) },
            onLoggedOut = {
                navController.navigate(Routes.Login.route) {
                    popUpTo(0) { inclusive = true }
                }
            }
        )
    }
    topLevelComposable(Routes.Profile.route) {
        ProfileScreen(
            onNavigateToRoute = { route -> navController.navigateTo(route) },
            onLoggedOut = {
                navController.navigate(Routes.Login.route) {
                    popUpTo(0) { inclusive = true }
                }
            }
        )
    }
    composable(Routes.EditProfile.route) {
        EditProfileScreen(
            onNavigateBack = { navController.popBackStack() }
        )
    }
    composable(Routes.AcademicDetails.route) {
        AcademicDetailsScreen(
            onNavigateBack = { navController.popBackStack() }
        )
    }
    topLevelComposable(Routes.Skills.route) {
        SkillsScreen(
            onNavigateBack = { navController.popBackStack() },
            onNavigateToRoute = { route -> navController.navigateTo(route) }
        )
    }
    composable(
        route = Routes.SkillDetail.route,
        arguments = listOf(navArgument("skillId") { type = NavType.StringType; defaultValue = "skill_1" })
    ) {
        SkillDetailScreen()
    }
    composable(Routes.AssessmentList.route) {
        AssessmentListScreen()
    }
    composable(
        route = Routes.Quiz.route,
        arguments = listOf(navArgument("assessmentId") { type = NavType.StringType; defaultValue = "quiz_1" })
    ) {
        QuizScreen()
    }
    composable(
        route = Routes.Result.route,
        arguments = listOf(navArgument("attemptId") { type = NavType.StringType; defaultValue = "attempt_1" })
    ) {
        ResultScreen()
    }
    composable(Routes.Resume.route) {
        ResumeScreen(
            onNavigateBack = { navController.popBackStack() }
        )
    }
    composable(Routes.ParsedResumeReview.route) {
        ParsedResumeReviewScreen()
    }
    composable(Routes.CareerGoal.route) {
        CareerGoalScreen(
            onNavigateBack = { navController.popBackStack() },
            onNavigateToRoute = { route -> navController.navigateTo(route) }
        )
    }
    composable(Routes.JobDescription.route) {
        JobDescriptionScreen()
    }
    composable(Routes.SkillGap.route) {
        SkillGapScreen(
            onNavigateBack = { navController.popBackStack() }
        )
    }
    composable(
        route = Routes.GapDetail.route,
        arguments = listOf(navArgument("gapId") { type = NavType.StringType; defaultValue = "gap_1" })
    ) {
        GapDetailScreen()
    }
    topLevelComposable(Routes.Roadmap.route) {
        RoadmapScreen(
            onNavigateBack = { navController.popBackStack() },
            onNavigateToRoute = { route -> navController.navigateTo(route) }
        )
    }
    composable(
        route = Routes.RoadmapItem.route,
        arguments = listOf(navArgument("itemId") { type = NavType.StringType; defaultValue = "item_1" })
    ) {
        RoadmapItemScreen()
    }
    composable(Routes.Learning.route) {
        LearningScreen()
    }
    composable(
        route = Routes.ResourceDetail.route,
        arguments = listOf(navArgument("resourceId") { type = NavType.StringType; defaultValue = "res_1" })
    ) {
        ResourceDetailScreen()
    }
    topLevelComposable(Routes.OpportunityList.route) {
        OpportunityListScreen(
            onNavigateBack = { navController.popBackStack() },
            onNavigateToRoute = { route -> navController.navigateTo(route) }
        )
    }
    composable(
        route = Routes.OpportunityDetail.route,
        arguments = listOf(navArgument("opportunityId") { type = NavType.StringType; defaultValue = "opp_1" })
    ) {
        OpportunityDetailScreen(
            onNavigateBack = { navController.popBackStack() },
            onNavigateToRoute = { route -> navController.navigateTo(route) }
        )
    }
    composable(Routes.MyApplications.route) {
        MyApplicationsScreen(
            onNavigateBack = { navController.popBackStack() },
            onNavigateToRoute = { route -> navController.navigateTo(route) }
        )
    }
    composable(Routes.Portfolio.route) {
        PortfolioScreen()
    }
    composable(Routes.AddProject.route) {
        AddProjectScreen()
    }
    composable(Routes.Assistant.route) {
        ChatScreen()
    }
    composable(Routes.Notifications.route) {
        NotificationsScreen(
            onNavigateBack = { navController.popBackStack() },
            onNavigateToRoute = { route -> navController.navigateTo(route) }
        )
    }
    composable(Routes.Settings.route) {
        SettingsScreen(
            onNavigateBack = { navController.popBackStack() },
            onNavigateToRoute = { route -> navController.navigateTo(route) }
        )
    }
    composable(Routes.Privacy.route) {
        PrivacyScreen(
            onNavigateBack = { navController.popBackStack() },
            onAccountDeleted = {
                navController.navigate(Routes.Login.route) {
                    popUpTo(Routes.Dashboard.route) { inclusive = true }
                }
            }
        )
    }
}

private fun NavGraphBuilder.topLevelComposable(
    route: String,
    content: @Composable () -> Unit
) {
    composable(route) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = bottomNavigationReservedHeight)
        ) {
            content()
        }
    }
}
