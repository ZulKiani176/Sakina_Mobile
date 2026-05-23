package com.sakina.app.presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.PermanentNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.sakina.app.data.user.User
import com.sakina.app.presentation.components.library.SakinaAccessibilityProvider
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppShell(
    navController: NavHostController,
    user: User?,
    showBottomNav: Boolean = true,
    onNavigateToProfile: () -> Unit,
    onNavigateToNotes: () -> Unit,
    onNavigateToFindMosque: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onSignOut: () -> Unit,
    content: @Composable (openDrawer: () -> Unit) -> Unit
) {
    SakinaAccessibilityProvider(highContrastEnabled = user?.highContrastEnabled == true) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            when {
                maxWidth < 600.dp -> {
                    CompactShell(
                        navController = navController,
                        user = user,
                        showBottomNav = showBottomNav,
                        onNavigateToProfile = onNavigateToProfile,
                        onNavigateToNotes = onNavigateToNotes,
                        onNavigateToFindMosque = onNavigateToFindMosque,
                        onNavigateToSettings = onNavigateToSettings,
                        onSignOut = onSignOut,
                        content = content
                    )
                }
                maxWidth < 840.dp -> {
                    MediumShell(
                        navController = navController,
                        user = user,
                        showNavigationRail = showBottomNav,
                        onNavigateToProfile = onNavigateToProfile,
                        onNavigateToNotes = onNavigateToNotes,
                        onNavigateToFindMosque = onNavigateToFindMosque,
                        onNavigateToSettings = onNavigateToSettings,
                        onSignOut = onSignOut,
                        content = content
                    )
                }
                else -> {
                    ExpandedShell(
                        navController = navController,
                        user = user,
                        showNavigationRail = showBottomNav,
                        onNavigateToProfile = onNavigateToProfile,
                        onNavigateToNotes = onNavigateToNotes,
                        onNavigateToFindMosque = onNavigateToFindMosque,
                        onNavigateToSettings = onNavigateToSettings,
                        onSignOut = onSignOut,
                        content = content
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CompactShell(
    navController: NavHostController,
    user: User?,
    showBottomNav: Boolean,
    onNavigateToProfile: () -> Unit,
    onNavigateToNotes: () -> Unit,
    onNavigateToFindMosque: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onSignOut: () -> Unit,
    content: @Composable (openDrawer: () -> Unit) -> Unit
) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val openDrawer: () -> Unit = { scope.launch { drawerState.open() } }
    val closeDrawer: () -> Unit = { scope.launch { drawerState.close() } }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            SakinaDrawer(
                user = user,
                onProfileClick = { closeDrawer(); onNavigateToProfile() },
                onNotesClick = { closeDrawer(); onNavigateToNotes() },
                onFindMosqueClick = { closeDrawer(); onNavigateToFindMosque() },
                onSettingsClick = { closeDrawer(); onNavigateToSettings() },
                onSignOutClick = { closeDrawer(); onSignOut() }
            )
        }
    ) {
        Scaffold(
            bottomBar = {
                if (showBottomNav && user != null) {
                    BottomNavBar(navController = navController, role = user.role)
                }
            }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                content(openDrawer)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MediumShell(
    navController: NavHostController,
    user: User?,
    showNavigationRail: Boolean,
    onNavigateToProfile: () -> Unit,
    onNavigateToNotes: () -> Unit,
    onNavigateToFindMosque: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onSignOut: () -> Unit,
    content: @Composable (openDrawer: () -> Unit) -> Unit
) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val openDrawer: () -> Unit = { scope.launch { drawerState.open() } }
    val closeDrawer: () -> Unit = { scope.launch { drawerState.close() } }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            SakinaDrawer(
                user = user,
                onProfileClick = { closeDrawer(); onNavigateToProfile() },
                onNotesClick = { closeDrawer(); onNavigateToNotes() },
                onFindMosqueClick = { closeDrawer(); onNavigateToFindMosque() },
                onSettingsClick = { closeDrawer(); onNavigateToSettings() },
                onSignOutClick = { closeDrawer(); onSignOut() }
            )
        }
    ) {
        Scaffold { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showNavigationRail && user != null) {
                    SakinaNavigationRail(navController = navController, role = user.role)
                }
                Box(modifier = Modifier.weight(1f)) {
                    content(openDrawer)
                }
            }
        }
    }
}

@Composable
private fun ExpandedShell(
    navController: NavHostController,
    user: User?,
    showNavigationRail: Boolean,
    onNavigateToProfile: () -> Unit,
    onNavigateToNotes: () -> Unit,
    onNavigateToFindMosque: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onSignOut: () -> Unit,
    content: @Composable (openDrawer: () -> Unit) -> Unit
) {
    var drawerVisible by remember { mutableStateOf(true) }
    val toggleDrawer: () -> Unit = { drawerVisible = !drawerVisible }

    val screenContent: @Composable () -> Unit = {
        Scaffold { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showNavigationRail && user != null) {
                    SakinaNavigationRail(navController = navController, role = user.role)
                }
                Box(modifier = Modifier.weight(1f)) {
                    content(toggleDrawer)
                }
            }
        }
    }

    if (drawerVisible) {
        PermanentNavigationDrawer(
            drawerContent = {
                SakinaDrawer(
                    user = user,
                    onProfileClick = onNavigateToProfile,
                    onNotesClick = onNavigateToNotes,
                    onFindMosqueClick = onNavigateToFindMosque,
                    onSettingsClick = onNavigateToSettings,
                    onSignOutClick = onSignOut
                )
            },
            content = screenContent
        )
    } else {
        screenContent()
    }
}
