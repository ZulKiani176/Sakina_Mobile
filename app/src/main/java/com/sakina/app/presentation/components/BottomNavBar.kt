package com.sakina.app.presentation.components

import com.sakina.app.ui.theme.SakinaColors

import androidx.compose.foundation.layout.height
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.sakina.app.data.user.UserRole
import com.sakina.app.navigation.destinationsForRole

import androidx.compose.runtime.getValue
@Composable
fun BottomNavBar(
    navController: NavHostController,
    role: UserRole
) {
    val destinations = destinationsForRole(role)
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    NavigationBar(
        containerColor = SakinaColors.Background,
        contentColor = SakinaColors.PrimaryGreen,
        modifier = Modifier.height(80.dp)
    ) {
        destinations.forEach { destination ->
            val selected = currentRoute == destination.route
            NavigationBarItem(
                selected = selected,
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
                modifier = Modifier.semantics {
                    contentDescription = destination.label
                    stateDescription = if (selected) "Selected" else "Not selected"
                },
                icon = {
                    Icon(
                        imageVector = destination.icon,
                        contentDescription = destination.label
                    )
                },
                label = { Text(destination.label) },
                colors = NavigationBarItemDefaults.colors(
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
