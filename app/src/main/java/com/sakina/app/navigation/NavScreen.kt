package com.sakina.app.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.ui.graphics.vector.ImageVector

sealed class NavScreen(val route: String) {

    
    object Splash : NavScreen("splash")
    object Login : NavScreen("login")
    object Signup : NavScreen("signup")
    object EmailVerify : NavScreen("email_verify")
    object Suspended : NavScreen("suspended")
    object PendingVerification : NavScreen("pending_verification")
    object ImamApplication : NavScreen("imam_application")

    
    object Home : BottomNavDestination(
        route = "home",
        label = "Home",
        icon = Icons.Outlined.Home
    )
    object Tasbeeh : BottomNavDestination(
        route = "tasbeeh",
        label = "Tasbeeh",
        icon = Icons.Outlined.SelfImprovement
    )
    object TasbeehHistory : NavScreen("tasbeeh_history")
    object Qibla : BottomNavDestination(
        route = "qibla",
        label = "Qibla",
        icon = Icons.Outlined.Explore
    )
    object Prayers : BottomNavDestination(
        route = "prayers",
        label = "Prayers",
        icon = Icons.Outlined.Schedule
    )
    object Community : BottomNavDestination(
        route = "community",
        label = "Community",
        icon = Icons.Outlined.Groups
    )

    
    object ManageMosque : BottomNavDestination(
        route = "manage_mosque",
        label = "Manage",
        icon = Icons.Outlined.Groups
    )

    
    object AdminHome : BottomNavDestination(
        route = "admin_home",
        label = "Admin",
        icon = Icons.Outlined.VerifiedUser
    )
    object AdminPendingQueue : BottomNavDestination(
        route = "admin_pending_queue",
        label = "Queue",
        icon = Icons.Outlined.Campaign
    )
    object AdminUsers : BottomNavDestination(
        route = "admin_users",
        label = "Users",
        icon = Icons.Outlined.Person
    )

    
    object Profile : NavScreen("profile")
    object Settings : NavScreen("settings")
    object Notes : NavScreen("notes")
    object FindMosque : NavScreen("find_mosque")

    
    object MosqueDetail : NavScreen("mosque_detail/{mosqueId}") {
        fun createRoute(mosqueId: String) = "mosque_detail/$mosqueId"
    }

    object NoteEditor : NavScreen("note_editor?noteId={noteId}") {
        fun createRoute(noteId: String? = null): String {
            return if (noteId == null) {
                "note_editor"
            } else {
                "note_editor?noteId=$noteId"
            }
        }
    }

    object AnnouncementEditor : NavScreen("announcement_editor/{mosqueId}?announcementId={announcementId}") {
        fun createRoute(mosqueId: String, announcementId: String? = null): String {
            return if (announcementId == null) {
                "announcement_editor/$mosqueId"
            } else {
                "announcement_editor/$mosqueId?announcementId=$announcementId"
            }
        }
    }

    object AdminReviewDetail : NavScreen("admin_review_detail/{requestId}") {
        fun createRoute(requestId: String) = "admin_review_detail/$requestId"
    }
}

sealed class BottomNavDestination(
    route: String,
    val label: String,
    val icon: ImageVector
) : NavScreen(route)
