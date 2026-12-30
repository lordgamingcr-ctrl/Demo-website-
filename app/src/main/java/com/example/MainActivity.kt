package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bed
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Bed
import androidx.compose.material.icons.outlined.Collections
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.LocalAdminAuthStore
import com.example.data.LocalArchiveAuthStore
import com.example.data.LocalLiveInnStore
import com.example.data.PlaceholderHotelAiRepository
import com.example.data.RoomItem
import com.example.data.SupabaseBookingClient
import com.example.ui.screens.AdminAuthScreen
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.ContactScreen
import com.example.ui.screens.GalleryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.HotelAiScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RoomsScreen
import com.example.ui.theme.AntiqueBrass
import com.example.ui.theme.DeepPine
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.LiveInnStayTheme
import com.example.ui.theme.SageTint
import com.example.ui.theme.SoftIvory
import com.example.viewmodel.LiveInnViewModel

private const val ROUTE_HOME = "home"
private const val ROUTE_ROOMS = "rooms"
private const val ROUTE_GALLERY = "gallery"
private const val ROUTE_CONTACT = "contact"
private const val ROUTE_PROFILE = "profile"
private const val ROUTE_ADMIN = "admin"
private const val ROUTE_AI = "hotel_ai"

private data class NavDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

private val mainDestinations = listOf(
    NavDestination(ROUTE_HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home),
    NavDestination(ROUTE_ROOMS, "Rooms", Icons.Filled.Bed, Icons.Outlined.Bed),
    NavDestination(ROUTE_GALLERY, "Gallery", Icons.Filled.Collections, Icons.Outlined.Collections),
    NavDestination(ROUTE_CONTACT, "Contact", Icons.Filled.LocationOn, Icons.Outlined.LocationOn),
    NavDestination(ROUTE_PROFILE, "Profile", Icons.Filled.Person, Icons.Outlined.Person),
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LiveInnStayTheme {
                LiveInnApp()
            }
        }
    }
}

@Composable
private fun LiveInnApp() {
    val snackbarHostState = remember { SnackbarHostState() }

    val viewModel: LiveInnViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val store = LocalLiveInnStore(app.applicationContext)
                LiveInnViewModel(
                    store = store,
                    supabaseClient = SupabaseBookingClient(app.applicationContext),
                    adminAuthStore = LocalAdminAuthStore(app.applicationContext),
                    archiveAuthStore = LocalArchiveAuthStore(app.applicationContext),
                    aiRepository = PlaceholderHotelAiRepository(
                        settingsProvider = { store.settings.value },
                        roomsProvider = { store.rooms.value },
                    ),
                )
            }
        },
    )

    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val rooms by viewModel.rooms.collectAsStateWithLifecycle()
    val bookings by viewModel.bookings.collectAsStateWithLifecycle()
    val availability by viewModel.availability.collectAsStateWithLifecycle()
    val reviews by viewModel.reviews.collectAsStateWithLifecycle()
    val gallery by viewModel.gallery.collectAsStateWithLifecycle()
    val enquiries by viewModel.enquiries.collectAsStateWithLifecycle()
    val customers by viewModel.customers.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val customerData by viewModel.customerData.collectAsStateWithLifecycle()
    val previousCustomersData by viewModel.previousCustomersData.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val isSyncingSupabase by viewModel.isSyncingSupabase.collectAsStateWithLifecycle()
    val supabaseSyncStatus by viewModel.supabaseSyncStatus.collectAsStateWithLifecycle()
    val isAdminAccountCreated by viewModel.isAdminAccountCreated.collectAsStateWithLifecycle()
    val isAdminLoggedIn by viewModel.isAdminLoggedIn.collectAsStateWithLifecycle()
    val adminAuthError by viewModel.adminAuthError.collectAsStateWithLifecycle()
    val isPreviousDataPasswordSet by viewModel.isPreviousDataPasswordSet.collectAsStateWithLifecycle()
    val isPreviousDataUnlocked by viewModel.isPreviousDataUnlocked.collectAsStateWithLifecycle()
    val previousDataAuthError by viewModel.previousDataAuthError.collectAsStateWithLifecycle()
    val aiMessages by viewModel.aiMessages.collectAsStateWithLifecycle()
    val isAiThinking by viewModel.isAiThinking.collectAsStateWithLifecycle()
    val lastCreatedBooking by viewModel.lastCreatedBooking.collectAsStateWithLifecycle()
    val searchQuery by viewModel.roomSearch.collectAsStateWithLifecycle()
    val roomTypeFilter by viewModel.roomTypeFilter.collectAsStateWithLifecycle()
    val filterCheckIn by viewModel.filterCheckIn.collectAsStateWithLifecycle()
    val filterCheckOut by viewModel.filterCheckOut.collectAsStateWithLifecycle()

    val activeRooms = remember(rooms) { rooms.filter { it.active } }
    val approvedReviews = remember(reviews) { reviews.filter { it.approved } }
    val guestNotifications = remember(notifications) { notifications.filter { it.audience == "guest" } }
    val adminNotifications = remember(notifications) { notifications.filter { it.audience == "admin" } }

    var selectedRoomForBooking by remember { mutableStateOf<RoomItem?>(null) }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: ROUTE_HOME
    val hideBottomBar = currentRoute == ROUTE_ADMIN || currentRoute == ROUTE_AI

    fun navigateTab(route: String) {
        navController.navigate(route) {
            popUpTo(ROUTE_HOME) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            floatingActionButton = {
                if (!hideBottomBar) {
                    ExtendedFloatingActionButton(
                        onClick = { navController.navigate(ROUTE_AI) },
                        icon = { Icon(Icons.Filled.AutoAwesome, contentDescription = null) },
                        text = { Text("Hotel AI") },
                        containerColor = DeepPine,
                        contentColor = AntiqueBrass,
                        modifier = Modifier.padding(bottom = 2.dp),
                    )
                }
            },
            bottomBar = {
                AnimatedVisibility(
                    visible = !useRail && !hideBottomBar,
                    enter = slideInVertically(animationSpec = tween(240)) { it } + fadeIn(tween(200)),
                    exit = slideOutVertically(animationSpec = tween(200)) { it } + fadeOut(tween(160)),
                ) {
                    NavigationBar(containerColor = SoftIvory) {
                        mainDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            val iconScale by animateFloatAsState(
                                targetValue = if (selected) 1.12f else 1.0f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMediumLow,
                                ),
                                label = "nav_icon_scale_${dest.route}",
                            )
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTab(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label,
                                        modifier = Modifier.graphicsLayer {
                                            scaleX = iconScale
                                            scaleY = iconScale
                                        },
                                    )
                                },
                                label = { Text(dest.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = ForestGreen,
                                    selectedTextColor = ForestGreen,
                                    indicatorColor = SageTint,
                                    unselectedIconColor = DeepPine.copy(alpha = 0.6f),
                                ),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                AnimatedVisibility(
                    visible = useRail && !hideBottomBar,
                    enter = expandHorizontally(animationSpec = tween(220)) + fadeIn(tween(200)),
                    exit = shrinkHorizontally(animationSpec = tween(180)) + fadeOut(tween(150)),
                ) {
                    NavigationRail(containerColor = SoftIvory) {
                        mainDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            val iconScale by animateFloatAsState(
                                targetValue = if (selected) 1.12f else 1.0f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMediumLow,
                                ),
                                label = "rail_icon_scale_${dest.route}",
                            )
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTab(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label,
                                        modifier = Modifier.graphicsLayer {
                                            scaleX = iconScale
                                            scaleY = iconScale
                                        },
                                    )
                                },
                                label = { Text(dest.label) },
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = ROUTE_HOME,
                        enterTransition = {
                            fadeIn(tween(240)) + slideInHorizontally(
                                animationSpec = tween(260),
                                initialOffsetX = { it / 16 },
                            )
                        },
                        exitTransition = {
                            fadeOut(tween(180)) + slideOutHorizontally(
                                animationSpec = tween(220),
                                targetOffsetX = { -it / 24 },
                            )
                        },
                        popEnterTransition = {
                            fadeIn(tween(240)) + slideInHorizontally(
                                animationSpec = tween(260),
                                initialOffsetX = { -it / 20 },
                            )
                        },
                        popExitTransition = {
                            fadeOut(tween(180)) + slideOutHorizontally(
                                animationSpec = tween(220),
                                targetOffsetX = { it / 16 },
                            )
                        },
                    ) {
                        composable(ROUTE_HOME) {
                            HomeScreen(
                                settings = settings,
                                rooms = activeRooms,
                                gallery = gallery,
                                reviews = approvedReviews,
                                hasSeededRooms = activeRooms.isNotEmpty(),
                                onBookStayClick = { navigateTab(ROUTE_ROOMS) },
                                onRoomSelected = { room ->
                                    selectedRoomForBooking = room
                                    navigateTab(ROUTE_ROOMS)
                                },
                                onNavigateRooms = { navigateTab(ROUTE_ROOMS) },
                                onNavigateGallery = { navigateTab(ROUTE_GALLERY) },
                                onNavigateContact = { navigateTab(ROUTE_CONTACT) },
                                isAdmin = isAdminLoggedIn,
                                adminFooterLabel = when {
                                    isAdminLoggedIn -> "Open Admin Panel"
                                    isAdminAccountCreated -> "Admin Login"
                                    else -> "Admin Sign Up / Login"
                                },
                                onNavigateAdmin = { navController.navigate(ROUTE_ADMIN) },
                            )
                        }
                        composable(ROUTE_ROOMS) {
                            RoomsScreen(
                                rooms = activeRooms,
                                availability = availability,
                                hasSeededRooms = activeRooms.isNotEmpty(),
                                settings = settings,
                                userProfile = userProfile,
                                userEmail = userProfile.email,
                                searchQuery = searchQuery,
                                selectedType = roomTypeFilter,
                                filterCheckIn = filterCheckIn,
                                filterCheckOut = filterCheckOut,
                                isBusy = isBusy,
                                lastCreatedBooking = lastCreatedBooking,
                                onDismissLastBooking = viewModel::dismissLastBooking,
                                isRoomAvailable = viewModel::isRoomAvailable,
                                onSearchChange = viewModel::updateSearch,
                                onTypeChange = viewModel::updateRoomTypeFilter,
                                onDatesChange = viewModel::updateFilterDates,
                                selectedRoomForBooking = selectedRoomForBooking,
                                onSelectRoomForBooking = { selectedRoomForBooking = it },
                                onSubmitBooking = viewModel::submitBooking,
                                onMessage = viewModel::emitMessage,
                            )
                        }
                        composable(ROUTE_GALLERY) {
                            GalleryScreen(items = gallery)
                        }
                        composable(ROUTE_CONTACT) {
                            ContactScreen(
                                settings = settings,
                                userProfile = userProfile,
                                userEmail = userProfile.email,
                                isBusy = isBusy,
                                onSubmitEnquiry = viewModel::submitEnquiry,
                            )
                        }
                        composable(ROUTE_PROFILE) {
                            ProfileScreen(
                                userProfile = userProfile,
                                userEmail = userProfile.email,
                                isAdmin = false,
                                bookings = bookings,
                                guestNotifications = guestNotifications,
                                settings = settings,
                                isBusy = isBusy,
                                onUpdateProfile = viewModel::updateProfile,
                                onCancelBooking = viewModel::cancelBooking,
                                onSubmitReview = viewModel::submitReview,
                                onMarkGuestNotificationsRead = { viewModel.markNotificationsRead("guest") },
                                onOpenAdmin = {},
                                onSignOut = null,
                            )
                        }
                        composable(ROUTE_AI) {
                            HotelAiScreen(
                                messages = aiMessages,
                                isThinking = isAiThinking,
                                requiresFirebaseSetup = viewModel.aiRequiresFirebaseSetup,
                                onSendMessage = viewModel::sendAiMessage,
                                onBack = { navController.popBackStack() },
                            )
                        }
                        composable(ROUTE_ADMIN) {
                            if (!isAdminLoggedIn) {
                                AdminAuthScreen(
                                    isAccountCreated = isAdminAccountCreated,
                                    authError = adminAuthError,
                                    onCreateSingleAdmin = viewModel::createSingleAdminAccount,
                                    onLogin = viewModel::loginAdmin,
                                    onClearError = viewModel::clearAdminAuthError,
                                    onBack = { navController.popBackStack() },
                                )
                            } else {
                                AdminScreen(
                                    bookings = bookings,
                                    rooms = rooms,
                                    availability = availability,
                                    users = customers,
                                    customerData = customerData,
                                    previousCustomersData = previousCustomersData,
                                    isPreviousDataPasswordSet = isPreviousDataPasswordSet,
                                    isPreviousDataUnlocked = isPreviousDataUnlocked,
                                    previousDataAuthError = previousDataAuthError,
                                    isBusy = isBusy,
                                    onRefreshPreviousDataLockStatus = viewModel::refreshPreviousDataLockStatus,
                                    onSetPreviousDataPassword = viewModel::setPreviousDataOneTimePassword,
                                    onUnlockPreviousData = viewModel::unlockPreviousData,
                                    onLockPreviousData = viewModel::lockPreviousData,
                                    gallery = gallery,
                                    reviews = reviews,
                                    enquiries = enquiries,
                                    settings = settings,
                                    adminNotifications = adminNotifications,
                                    onMarkAdminNotificationsRead = { viewModel.markNotificationsRead("admin") },
                                    csvBuilder = viewModel.store::buildBookingsCsv,
                                    bookingsFileProvider = viewModel.store::getBookingsCsvFile,
                                    guestLogsCsvBuilder = viewModel.store::buildGuestLogsCsv,
                                    guestLogsFileProvider = viewModel.store::getGuestLogsCsvFile,
                                    customerDataCsvBuilder = viewModel.store::buildCustomerDataCsv,
                                    customerDataFileProvider = viewModel.store::getCustomerDataFile,
                                    previousDataCsvBuilder = viewModel.store::buildPreviousCustomersCsv,
                                    previousDataFileProvider = viewModel.store::getPreviousCustomersDataFile,
                                    onSeedDemo = viewModel::resetDemoCatalog,
                                    onSaveRoom = viewModel::saveRoom,
                                    onDeleteRoom = viewModel::deleteRoom,
                                    onUpdateBooking = { booking, status, payment, onDone ->
                                        viewModel.adminUpdateBooking(booking, status, payment, onDone)
                                    },
                                    onRejectBooking = viewModel::rejectBooking,
                                    onCheckOutBooking = viewModel::checkOutBooking,
                                    onSetAvailability = viewModel::setRoomAvailability,
                                    onSaveGallery = viewModel::saveGalleryItem,
                                    onDeleteGallery = viewModel::deleteGalleryItem,
                                    onToggleReview = viewModel::toggleReviewApproval,
                                    onDeleteReview = viewModel::deleteReview,
                                    onUpdateEnquiryStatus = viewModel::updateEnquiryStatus,
                                    onSaveSettings = viewModel::saveSettings,
                                    onSignOut = viewModel::logoutAdmin,
                                    isSyncingSupabase = isSyncingSupabase,
                                    supabaseSyncStatus = supabaseSyncStatus,
                                    onSyncSupabase = { viewModel.syncFromSupabase(silent = false) },
                                    onBack = { navController.popBackStack() },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
