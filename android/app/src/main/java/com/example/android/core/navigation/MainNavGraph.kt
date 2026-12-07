package com.example.android.core.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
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
    composable(Routes.Dashboard.route) {
        DashboardScreen(
            onNavigateToRoute = { route -> navController.navigateTo(route) },
            onLoggedOut = {
                navController.navigate(Routes.Login.route) {
                    popUpTo(0) { inclusive = true }
                }
            }
        )
    }
    composable(Routes.Profile.route) {
        ProfileScreen(
            onLoggedOut = {
                navController.navigate(Routes.Login.route) {
                    popUpTo(0) { inclusive = true }
                }
            }
        )
    }
    composable(Routes.EditProfile.route) {
        EditProfileScreen()
    }
    composable(Routes.AcademicDetails.route) {
        AcademicDetailsScreen()
    }
    composable(Routes.Skills.route) {
        SkillsScreen(
            onNavigateBack = { navController.popBackStack() },
            onNavigateToRoute = { route -> navController.navigateTo(route) }
        )
    }
    composable(Routes.SkillDetail.route) {
        SkillDetailScreen()
    }
    composable(Routes.AssessmentList.route) {
        AssessmentListScreen()
    }
    composable(Routes.Quiz.route) {
        QuizScreen()
    }
    composable(Routes.Result.route) {
        ResultScreen()
    }
    composable(Routes.Resume.route) {
        ResumeScreen()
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
    composable(Routes.GapDetail.route) {
        GapDetailScreen()
    }
    composable(Routes.Roadmap.route) {
        RoadmapScreen(
            onNavigateBack = { navController.popBackStack() },
            onNavigateToRoute = { route -> navController.navigateTo(route) }
        )
    }
    composable(Routes.RoadmapItem.route) {
        RoadmapItemScreen()
    }
    composable(Routes.Learning.route) {
        LearningScreen()
    }
    composable(Routes.ResourceDetail.route) {
        ResourceDetailScreen()
    }
    composable(Routes.OpportunityList.route) {
        OpportunityListScreen()
    }
    composable(Routes.OpportunityDetail.route) {
        OpportunityDetailScreen()
    }
    composable(Routes.MyApplications.route) {
        MyApplicationsScreen()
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
        NotificationsScreen()
    }
    composable(Routes.Settings.route) {
        SettingsScreen()
    }
    composable(Routes.Privacy.route) {
        PrivacyScreen()
    }
}
