package com.sakina.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.sakina.app.data.auth.AppLogger
import com.sakina.app.data.auth.AuthRepository
import com.sakina.app.data.auth.Response
import com.sakina.app.data.user.User
import com.sakina.app.data.user.UserRepository
import com.sakina.app.data.user.UserRole
import com.sakina.app.data.verification.VerificationRepository
import com.sakina.app.presentation.components.AppShell
import com.sakina.app.presentation.screens.home.HomeScreen
import com.sakina.app.presentation.screens.login.LoginScreen
import com.sakina.app.presentation.screens.prayers.PrayersScreen
import com.sakina.app.presentation.screens.profile.ProfileScreen
import com.sakina.app.presentation.screens.settings.SettingsScreen
import com.sakina.app.presentation.screens.signup.SignupScreen
import com.sakina.app.presentation.screens.splash.SplashScreen
import com.sakina.app.presentation.screens.suspended.SuspendedScreen
import com.sakina.app.presentation.screens.tasbeeh.TasbeehHistoryScreen
import com.sakina.app.presentation.screens.tasbeeh.TasbeehScreen
import com.sakina.app.presentation.screens.verify.EmailVerifyScreen
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
@HiltViewModel
class ShellViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
    private val verificationRepository: VerificationRepository,
    private val logger: AppLogger
) : ViewModel() {

    var currentUser by mutableStateOf<User?>(null)
        private set

    var loginNavigationEventId by mutableStateOf(0)
        private set

    init {
        viewModelScope.launch {
            authRepository.authStateFlow().collectLatest { firebaseUser ->
                if (firebaseUser == null) {
                    currentUser = null
                } else {
                    userRepository.observeUserProfile(firebaseUser.uid).collectLatest { response ->
                        when (response) {
                            is Response.Success -> {
                                if (response.data.isDeletionTombstone()) {
                                    signOutDeletedProfile(firebaseUser.uid)
                                } else {
                                    loginNavigationEventId = 0
                                    currentUser = response.data
                                }
                            }
                            is Response.Failure -> Unit
                            Response.Loading -> Unit
                        }
                    }
                }
            }
        }
    }

    fun signOut() {
        authRepository.signOut()
        currentUser = null
    }

    fun resolveStartRoute(onResolved: (String) -> Unit) {
        val firebaseUser = authRepository.currentUser
        if (firebaseUser == null) {
            onResolved(NavScreen.Login.route)
            return
        }

        viewModelScope.launch {
            val route = when (val profileResponse = userRepository.getUserProfile(firebaseUser.uid)) {
                is Response.Success -> {
                    if (profileResponse.data.isDeletionTombstone()) {
                        signOutDeletedProfile(firebaseUser.uid)
                        onResolved(NavScreen.Login.route)
                        return@launch
                    }

                    loginNavigationEventId = 0
                    currentUser = profileResponse.data
                    if (profileResponse.data.suspended) {
                        NavScreen.Suspended.route
                    } else if (profileResponse.data.role == UserRole.PENDING_IMAM) {
                        when (val requestResponse = verificationRepository.getMyRequest(firebaseUser.uid)) {
                            is Response.Success -> {
                                if (requestResponse.data == null) {
                                    NavScreen.ImamApplication.route
                                } else {
                                    NavScreen.PendingVerification.route
                                }
                            }
                            else -> NavScreen.PendingVerification.route
                        }
                    } else {
                        NavScreen.Home.route
                    }
                }
                is Response.Failure -> {
                    if (profileResponse.e is NoSuchElementException) {
                        signOutDeletedProfile(firebaseUser.uid)
                        NavScreen.Login.route
                    } else {
                        NavScreen.Home.route
                    }
                }
                Response.Loading -> NavScreen.Home.route
            }
            onResolved(route)
        }
    }

    private fun signOutDeletedProfile(uid: String) {
        logger.info("ShellViewModel", "User profile deleted, signing out uid=$uid")
        loginNavigationEventId += 1
        authRepository.signOut()
        currentUser = null
    }

    private fun User.isDeletionTombstone(): Boolean {
        return suspended && role == UserRole.UNKNOWN
    }
}

@Composable
fun NavGraph(
    navController: NavHostController,
    shellViewModel: ShellViewModel = hiltViewModel()
) {
    NavHost(
        navController = navController,
        startDestination = NavScreen.Splash.route
    ) {
        

        composable(NavScreen.Splash.route) {
            SplashScreen(
                onNavigateToLogin = { navController.navigateAndReplace(NavScreen.Login.route) },
                onNavigateToVerify = { navController.navigateAndReplace(NavScreen.EmailVerify.route) },
                onNavigateToHome = {
                    shellViewModel.resolveStartRoute { route ->
                        navController.navigateAndReplace(route)
                    }
                }
            )
        }
        composable(NavScreen.Login.route) {
            LoginScreen(
                onNavigateToSignup = { navController.navigate(NavScreen.Signup.route) },
                onNavigateToVerify = { navController.navigateAndReplace(NavScreen.EmailVerify.route) },
                onNavigateToHome = {
                    shellViewModel.resolveStartRoute { route ->
                        navController.navigateAndReplace(route)
                    }
                }
            )
        }
        composable(NavScreen.Signup.route) {
            SignupScreen(
                onNavigateToVerify = { navController.navigateAndReplace(NavScreen.EmailVerify.route) },
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(NavScreen.EmailVerify.route) {
            EmailVerifyScreen(
                onVerified = {
                    shellViewModel.resolveStartRoute { route ->
                        navController.navigateAndReplace(route)
                    }
                },
                onSignOut = {
                    shellViewModel.signOut()
                    navController.navigateAndReplace(NavScreen.Login.route)
                }
            )
        }
        composable(NavScreen.Suspended.route) {
            SuspendedScreen(
                onSignOut = {
                    shellViewModel.signOut()
                    navController.navigateAndReplace(NavScreen.Login.route)
                }
            )
        }
        composable(NavScreen.ImamApplication.route) {
            com.sakina.app.presentation.screens.verify.ImamApplicationFormScreen(
                onNavigateBack = {
                    shellViewModel.signOut()
                    navController.navigateAndReplace(NavScreen.Login.route)
                },
                onSubmitted = { navController.navigateAndReplace(NavScreen.PendingVerification.route) }
            )
        }
        composable(NavScreen.PendingVerification.route) {
            com.sakina.app.presentation.screens.verify.PendingVerificationScreen(
                onNavigateBack = {
                    shellViewModel.signOut()
                    navController.navigateAndReplace(NavScreen.Login.route)
                },
                onNavigateHome = { navController.navigateAndReplace(NavScreen.Home.route) }
            )
        }

        

        composable(NavScreen.Home.route) {
            ShellWrapper(navController, shellViewModel) { openDrawer ->
                HomeScreen(
                    onOpenDrawer = openDrawer,
                    onNavigateToTasbeeh = { navController.navigate(NavScreen.Tasbeeh.route) },
                    onNavigateToQibla = { navController.navigate(NavScreen.Qibla.route) },
                    onNavigateToCommunity = { navController.navigate(NavScreen.Community.route) },
                    onNavigateToManage = { navController.navigate(NavScreen.ManageMosque.route) },
                    onNavigateToAdminHome = { navController.navigate(NavScreen.AdminHome.route) },
                    onNavigateToAdminQueue = { navController.navigate(NavScreen.AdminPendingQueue.route) },
                    onNavigateToAdminUsers = { navController.navigate(NavScreen.AdminUsers.route) }
                )
            }
        }
        composable(NavScreen.Tasbeeh.route) {
            ShellWrapper(navController, shellViewModel) { openDrawer ->
                TasbeehScreen(
                    onOpenDrawer = openDrawer,
                    onNavigateToHistory = { navController.navigate(NavScreen.TasbeehHistory.route) }
                )
            }
        }
        composable(NavScreen.TasbeehHistory.route) {
            TasbeehHistoryScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(NavScreen.Qibla.route) {
            ShellWrapper(navController, shellViewModel) { openDrawer ->
                com.sakina.app.presentation.screens.qibla.QiblaScreen(
                    onOpenDrawer = openDrawer
                )
            }
        }
        composable(NavScreen.Prayers.route) {
            ShellWrapper(navController, shellViewModel) { openDrawer ->
                PrayersScreen(onOpenDrawer = openDrawer)
            }
        }
        composable(NavScreen.Community.route) {
            ShellWrapper(navController, shellViewModel) { openDrawer ->
                com.sakina.app.presentation.screens.community.FindMosqueScreen(
                    onOpenDrawer = openDrawer,
                    onNavigateToDetail = { mosqueId ->
                        navController.navigate(NavScreen.MosqueDetail.createRoute(mosqueId))
                    }
                )
            }
        }
        composable(NavScreen.ManageMosque.route) {
            ShellWrapper(navController, shellViewModel) { openDrawer ->
                com.sakina.app.presentation.screens.manage.ManageMosqueScreen(
                    onOpenDrawer = openDrawer,
                    onCreateAnnouncement = { mosqueId ->
                        navController.navigate(NavScreen.AnnouncementEditor.createRoute(mosqueId))
                    },
                    onEditAnnouncement = { mosqueId, announcementId ->
                        navController.navigate(NavScreen.AnnouncementEditor.createRoute(mosqueId, announcementId))
                    }
                )
            }
        }
        composable(NavScreen.AdminHome.route) {
            ShellWrapper(navController, shellViewModel) { openDrawer ->
                com.sakina.app.presentation.screens.admin.AdminHomeScreen(
                    onOpenDrawer = openDrawer,
                    onNavigateToQueue = { navController.navigate(NavScreen.AdminPendingQueue.route) },
                    onNavigateToUsers = { navController.navigate(NavScreen.AdminUsers.route) }
                )
            }
        }
        composable(NavScreen.AdminPendingQueue.route) {
            ShellWrapper(navController, shellViewModel) { openDrawer ->
                com.sakina.app.presentation.screens.admin.AdminPendingQueueScreen(
                    onOpenDrawer = openDrawer,
                    onNavigateToReview = { requestId ->
                        navController.navigate(NavScreen.AdminReviewDetail.createRoute(requestId))
                    }
                )
            }
        }
        composable(NavScreen.AdminUsers.route) {
            ShellWrapper(navController, shellViewModel) { openDrawer ->
                com.sakina.app.presentation.screens.admin.AdminUsersScreen(
                    onOpenDrawer = openDrawer
                )
            }
        }

        

        composable(NavScreen.Profile.route) {
            ProfileScreen(onNavigateBack = { navController.popBackStack() })
        }
        composable(NavScreen.Settings.route) {
            ShellWrapper(
                navController = navController,
                shellViewModel = shellViewModel,
                showBottomNav = false
            ) {
                SettingsScreen(onNavigateBack = { navController.popBackStack() })
            }
        }
        composable(NavScreen.Notes.route) {
            ShellWrapper(navController, shellViewModel) { openDrawer ->
                com.sakina.app.presentation.screens.notes.NotesListScreen(
                    onOpenDrawer = openDrawer,
                    onNavigateToEditor = { noteId ->
                        navController.navigate(NavScreen.NoteEditor.createRoute(noteId))
                    }
                )
            }
        }

        composable(
            route = NavScreen.NoteEditor.route,
            arguments = listOf(
                androidx.navigation.navArgument("noteId") {
                    type = androidx.navigation.NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) {
            com.sakina.app.presentation.screens.notes.NoteEditorScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(NavScreen.FindMosque.route) {
            ShellWrapper(navController, shellViewModel) { openDrawer ->
                com.sakina.app.presentation.screens.community.FindMosqueScreen(
                    onOpenDrawer = openDrawer,
                    onNavigateToDetail = { mosqueId ->
                        navController.navigate(NavScreen.MosqueDetail.createRoute(mosqueId))
                    }
                )
            }
        }
        composable(
            route = NavScreen.MosqueDetail.route,
            arguments = listOf(
                androidx.navigation.navArgument("mosqueId") {
                    type = androidx.navigation.NavType.StringType
                }
            )
        ) {
            com.sakina.app.presentation.screens.community.MosqueDetailScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(
            route = NavScreen.AnnouncementEditor.route,
            arguments = listOf(
                androidx.navigation.navArgument("mosqueId") {
                    type = androidx.navigation.NavType.StringType
                },
                androidx.navigation.navArgument("announcementId") {
                    type = androidx.navigation.NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) {
            com.sakina.app.presentation.screens.manage.AnnouncementEditorScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(
            route = NavScreen.AdminReviewDetail.route,
            arguments = listOf(
                androidx.navigation.navArgument("requestId") {
                    type = androidx.navigation.NavType.StringType
                }
            )
        ) {
            com.sakina.app.presentation.screens.admin.AdminReviewDetailScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}

@Composable
private fun ShellWrapper(
    navController: NavHostController,
    shellViewModel: ShellViewModel,
    showBottomNav: Boolean = true,
    content: @Composable (openDrawer: () -> Unit) -> Unit
) {
    LaunchedEffect(shellViewModel.loginNavigationEventId) {
        if (shellViewModel.loginNavigationEventId > 0) {
            navController.navigateAndReplace(NavScreen.Login.route)
        }
    }

    if (shellViewModel.loginNavigationEventId > 0) {
        return
    }

    if (shellViewModel.currentUser?.suspended == true) {
        SuspendedScreen(
            onSignOut = {
                shellViewModel.signOut()
                navController.navigateAndReplace(NavScreen.Login.route)
            }
        )
        return
    }

    AppShell(
        navController = navController,
        user = shellViewModel.currentUser,
        onNavigateToProfile = { navController.navigate(NavScreen.Profile.route) },
        onNavigateToNotes = { navController.navigate(NavScreen.Notes.route) },
        onNavigateToFindMosque = { navController.navigate(NavScreen.FindMosque.route) },
        onNavigateToSettings = { navController.navigate(NavScreen.Settings.route) },
        onSignOut = {
            shellViewModel.signOut()
            navController.navigateAndReplace(NavScreen.Login.route)
        },
        showBottomNav = showBottomNav,
        content = content
    )
}

private fun NavHostController.navigateAndReplace(route: String) {
    navigate(route) {
        popUpTo(0) { inclusive = true }
        launchSingleTop = true
    }
}
