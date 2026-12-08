package com.example.android.core.navigation

sealed class Routes(val route: String) {
    object Splash : Routes("splash")
    object Login : Routes("login")
    object Register : Routes("register")
    object ProfileSetup : Routes("profile_setup")
    object Welcome : Routes("welcome")
    object Consent : Routes("consent")
    object CollegeSelect : Routes("college_select")
    object Interests : Routes("interests")
    object Dashboard : Routes("dashboard")
    object Profile : Routes("profile")
    object EditProfile : Routes("edit_profile")
    object AcademicDetails : Routes("academic_details")
    object Skills : Routes("skills")
    object SkillDetail : Routes("skill_detail/{skillId}") {
        fun createRoute(skillId: String) = "skill_detail/$skillId"
    }
    object AddSkill : Routes("add_skill")
    object AssessmentList : Routes("assessment_list")
    object Quiz : Routes("quiz/{assessmentId}") {
        fun createRoute(assessmentId: String) = "quiz/$assessmentId"
    }
    object Result : Routes("result/{attemptId}") {
        fun createRoute(attemptId: String) = "result/$attemptId"
    }
    object Resume : Routes("resume")
    object ParsedResumeReview : Routes("parsed_resume_review")
    object CareerGoal : Routes("career_goal")
    object JobDescription : Routes("job_description")
    object SkillGap : Routes("skill_gap")
    object GapDetail : Routes("gap_detail/{gapId}") {
        fun createRoute(gapId: String) = "gap_detail/$gapId"
    }
    object Roadmap : Routes("roadmap")
    object RoadmapItem : Routes("roadmap_item/{itemId}") {
        fun createRoute(itemId: String) = "roadmap_item/$itemId"
    }
    object Learning : Routes("learning")
    object ResourceDetail : Routes("resource_detail/{resourceId}") {
        fun createRoute(resourceId: String) = "resource_detail/$resourceId"
    }
    object OpportunityList : Routes("opportunity_list")
    object OpportunityDetail : Routes("opportunity_detail/{opportunityId}") {
        fun createRoute(opportunityId: String) = "opportunity_detail/$opportunityId"
    }
    object MyApplications : Routes("my_applications")
    object Portfolio : Routes("portfolio")
    object AddProject : Routes("add_project")
    object Assistant : Routes("assistant")
    object Notifications : Routes("notifications")
    object Settings : Routes("settings")
    object Privacy : Routes("privacy")
}
