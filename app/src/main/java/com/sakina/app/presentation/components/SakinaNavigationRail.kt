package com.sakina.app.presentation.components

import com.sakina.app.ui.theme.SakinaColors

import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.sakina.app.data.user.UserRole
import com.sakina.app.navigation.destinationsForRole

import androidx.compose.runtime.getValue
@Composable
fun SakinaNavigationRail(
    navController: NavHostController,
    role: UserRole
) {
    val destinations = destinationsForRole(role)
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    NavigationRail(
        containerColor = SakinaColors.Background,
        contentColor = SakinaColors.PrimaryGreen,
        modifier = Modifier.fillMaxHeight()
    ) {
        destinations.forEach { destination ->
            NavigationRailItem(
                selected = currentRoute == destination.route,
                onClick = {
                    if (currentRoute != destination.route) {
                        navController.navigate(destination.route) {
                            popUpTo(navController.graph.startDestinationId) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                icon = {
                    Icon(
                        imageVector = destination.icon,
                        contentDescription = destination.label
                    )
                },
                label = { Text(destination.label) },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = SakinaColors.Background,
                    selectedTextColor = SakinaColors.PrimaryGreen,
                    indicatorColor = SakinaColors.PrimaryGreen,
                    unselectedIconColor = SakinaColors.SecondaryText,
                    unselectedTextColor = SakinaColors.SecondaryText
                )
            )
        }
    }
}
