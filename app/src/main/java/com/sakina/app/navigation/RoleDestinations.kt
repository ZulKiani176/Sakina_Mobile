package com.sakina.app.navigation

import com.sakina.app.data.user.UserRole

internal fun destinationsForRole(role: UserRole): List<BottomNavDestination> = when (role) {
    UserRole.IMAM -> listOf(
        NavScreen.Home,
        NavScreen.Tasbeeh,
        NavScreen.Qibla,
        NavScreen.Prayers,
        NavScreen.ManageMosque
    )
    UserRole.ADMIN -> listOf(
        NavScreen.Home,
        NavScreen.AdminHome,
        NavScreen.AdminPendingQueue,
        NavScreen.AdminUsers
    )
    else -> listOf(
        NavScreen.Home,
        NavScreen.Tasbeeh,
        NavScreen.Qibla,
        NavScreen.Prayers,
        NavScreen.Community
    )
}
