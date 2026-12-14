package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.model.FeedSection
import com.example.ui.ClassHubViewModel
import com.example.ui.navigation.AdminRoute
import com.example.ui.navigation.ChapterDetailRoute
import com.example.ui.navigation.ExamsRoute
import com.example.ui.navigation.FeedRoute
import com.example.ui.navigation.HomeRoute
import com.example.ui.navigation.PostDetailRoute
import com.example.ui.navigation.SearchRoute
import com.example.ui.navigation.SubjectDetailRoute
import com.example.ui.navigation.SubjectsRoute
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.ChapterDetailScreen
import com.example.ui.screens.ExamsScreen
import com.example.ui.screens.FeedSectionScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PostDetailScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SubjectDetailScreen
import com.example.ui.screens.SubjectsScreen
import com.example.ui.theme.BlueAccent
import com.example.ui.theme.BlueTint
import com.example.ui.theme.CardWhite
import com.example.ui.theme.ClassHubTheme
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate600
import com.example.ui.theme.SurfaceBg

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ClassHubTheme {
                ClassHubAppRoot()
            }
        }
    }
}

private enum class TopNavTab(
    val key: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("home", R.string.nav_home, Icons.Filled.Home, Icons.Outlined.Home),
    VIRTUAL_CLASS(FeedSection.VIRTUAL_CLASS.key, R.string.nav_virtual_class, Icons.Filled.School, Icons.Outlined.School),
    HOMEWORK(FeedSection.HOMEWORK.key, R.string.nav_homework, Icons.AutoMirrored.Filled.Assignment, Icons.AutoMirrored.Outlined.Assignment),
    NEWS(FeedSection.NEWS.key, R.string.nav_news, Icons.Filled.Campaign, Icons.Outlined.Campaign),
    SEARCH("search", R.string.nav_search, Icons.Filled.Search, Icons.Outlined.Search)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ClassHubAppRoot(
    viewModel: ClassHubViewModel = viewModel()
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDest = backStackEntry?.destination

    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val feedItems by viewModel.feedItems.collectAsStateWithLifecycle()
    val mediaItems by viewModel.mediaItems.collectAsStateWithLifecycle()
    val subjects by viewModel.subjects.collectAsStateWithLifecycle()
    val chapters by viewModel.chapters.collectAsStateWithLifecycle()
    val posts by viewModel.posts.collectAsStateWithLifecycle()
    val exams by viewModel.exams.collectAsStateWithLifecycle()
    val adminLoggedIn by viewModel.adminLoggedIn.collectAsStateWithLifecycle()
    val adminUsername by viewModel.adminUsername.collectAsStateWithLifecycle()
    val authStatus by viewModel.authStatus.collectAsStateWithLifecycle()
    val authError by viewModel.authError.collectAsStateWithLifecycle()
    val authBusy by viewModel.authBusy.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()
    val searchResult by viewModel.searchResult.collectAsStateWithLifecycle()
    val searchLoading by viewModel.searchLoading.collectAsStateWithLifecycle()

    val currentFeedSection = if (currentDest?.hasRoute<FeedRoute>() == true) {
        runCatching { backStackEntry?.toRoute<FeedRoute>()?.section }.getOrNull()
    } else null

    val isAdminRoute = currentDest?.hasRoute<AdminRoute>() == true

    fun isTabSelected(tab: TopNavTab): Boolean {
        return when (tab) {
            TopNavTab.HOME -> currentDest?.hasRoute<HomeRoute>() == true
            TopNavTab.VIRTUAL_CLASS -> currentFeedSection == FeedSection.VIRTUAL_CLASS.key
            TopNavTab.HOMEWORK -> currentFeedSection == FeedSection.HOMEWORK.key
            TopNavTab.NEWS -> currentFeedSection == FeedSection.NEWS.key
            TopNavTab.SEARCH -> currentDest?.hasRoute<SearchRoute>() == true
        }
    }

    fun navigateTopTab(tab: TopNavTab) {
        when (tab) {
            TopNavTab.HOME -> navController.navigateSingleTop(HomeRoute)
            TopNavTab.VIRTUAL_CLASS -> navController.navigateSingleTop(FeedRoute(FeedSection.VIRTUAL_CLASS.key))
            TopNavTab.HOMEWORK -> navController.navigateSingleTop(FeedRoute(FeedSection.HOMEWORK.key))
            TopNavTab.NEWS -> navController.navigateSingleTop(FeedRoute(FeedSection.NEWS.key))
            TopNavTab.SEARCH -> navController.navigateSingleTop(SearchRoute(""))
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 840.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = SurfaceBg,
            topBar = {
                Column {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = CardWhite,
                            titleContentColor = NavyPrimary
                        ),
                        title = {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { navController.navigateSingleTop(HomeRoute) }
                                    .padding(vertical = 4.dp, horizontal = 2.dp)
                                    .testTag("topbar_brand_button"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = NavyPrimary,
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "ک",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = CardWhite,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }
                                Column {
                                    Text(
                                        text = stringResource(R.string.app_name),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = NavyPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${settings.schoolName} · ${settings.className}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Slate500,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        },
                        actions = {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isAdminRoute || adminLoggedIn) NavyPrimary else SurfaceBg,
                                border = BorderStroke(
                                    1.dp,
                                    if (isAdminRoute || adminLoggedIn) NavyPrimary else Slate200
                                ),
                                modifier = Modifier
                                    .padding(end = 12.dp)
                                    .heightIn(min = 42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { navController.navigateSingleTop(AdminRoute) }
                                    .testTag("topbar_admin_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AdminPanelSettings,
                                        contentDescription = stringResource(
                                            if (adminLoggedIn) R.string.nav_admin_active else R.string.nav_admin
                                        ),
                                        tint = if (isAdminRoute || adminLoggedIn) CardWhite else NavyPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = stringResource(
                                            if (adminLoggedIn) R.string.nav_admin_active else R.string.nav_admin
                                        ),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isAdminRoute || adminLoggedIn) CardWhite else NavyPrimary
                                    )
                                }
                            }
                        }
                    )
                    HorizontalDivider(color = Slate200)
                }
            },
            bottomBar = {
                if (!useNavRail) {
                    Column {
                        HorizontalDivider(color = Slate200)
                        NavigationBar(
                            containerColor = CardWhite,
                            tonalElevation = 0.dp
                        ) {
                            TopNavTab.entries.forEach { tab ->
                                val selected = isTabSelected(tab)
                                val label = stringResource(tab.labelRes)
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTopTab(tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = NavyPrimary,
                                        selectedTextColor = NavyPrimary,
                                        indicatorColor = BlueTint,
                                        unselectedIconColor = Slate500,
                                        unselectedTextColor = Slate600
                                    ),
                                    modifier = Modifier.testTag("nav_bar_${tab.key}")
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Row(modifier = Modifier.fillMaxSize()) {
                    if (useNavRail) {
                        NavigationRail(
                            containerColor = CardWhite,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            Spacer(Modifier.size(8.dp))
                            TopNavTab.entries.forEach { tab ->
                                val selected = isTabSelected(tab)
                                val label = stringResource(tab.labelRes)
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTopTab(tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = label
                                        )
                                    },
                                    label = {
                                        Text(label, style = MaterialTheme.typography.labelSmall)
                                    },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = NavyPrimary,
                                        selectedTextColor = NavyPrimary,
                                        indicatorColor = BlueTint,
                                        unselectedIconColor = Slate500,
                                        unselectedTextColor = Slate600
                                    ),
                                    modifier = Modifier.testTag("nav_rail_${tab.key}")
                                )
                            }
                        }
                    }

                    NavHost(
                        navController = navController,
                        startDestination = HomeRoute,
                        modifier = Modifier.weight(1f)
                    ) {
                        composable<HomeRoute> {
                            HomeScreen(
                                settings = settings.toPublic(),
                                feedItems = feedItems,
                                subjects = subjects,
                                exams = exams,
                                onNavigateToFeed = { sec -> navController.navigateSingleTop(FeedRoute(sec)) },
                                onNavigateToSearch = { q -> navController.navigate(SearchRoute(q)) },
                                onNavigateToSubjects = { navController.navigate(SubjectsRoute) },
                                onNavigateToExams = { navController.navigate(ExamsRoute) },
                                onNavigateToAdmin = { navController.navigateSingleTop(AdminRoute) }
                            )
                        }

                        composable<FeedRoute> { entry ->
                            val route = entry.toRoute<FeedRoute>()
                            FeedSectionScreen(
                                section = route.section,
                                allFeedItems = feedItems,
                                adminLoggedIn = adminLoggedIn,
                                viewModel = viewModel
                            )
                        }

                        composable<SearchRoute> { entry ->
                            val route = entry.toRoute<SearchRoute>()
                            SearchScreen(
                                initialQuery = route.query,
                                searchResult = searchResult,
                                searchLoading = searchLoading,
                                onSearch = { q -> viewModel.runSearch(q) },
                                onNavigateToFeed = { sec -> navController.navigateSingleTop(FeedRoute(sec)) },
                                onNavigateToPost = { postId -> navController.navigate(PostDetailRoute(postId)) },
                                onNavigateToSubject = { subjId -> navController.navigate(SubjectDetailRoute(subjId)) },
                                onNavigateToChapter = { chapId -> navController.navigate(ChapterDetailRoute(chapId)) }
                            )
                        }

                        composable<AdminRoute> {
                            AdminScreen(
                                adminLoggedIn = adminLoggedIn,
                                adminUsername = adminUsername,
                                authStatus = authStatus,
                                authError = authError,
                                authBusy = authBusy,
                                settings = settings,
                                feedItems = feedItems,
                                mediaItems = mediaItems,
                                viewModel = viewModel,
                                onBackToSite = { navController.navigateSingleTop(HomeRoute) }
                            )
                        }

                        composable<SubjectsRoute> {
                            SubjectsScreen(
                                subjects = subjects,
                                chapters = chapters,
                                posts = posts,
                                onBack = { navController.popBackStack() },
                                onSelectSubject = { subjId -> navController.navigate(SubjectDetailRoute(subjId)) }
                            )
                        }

                        composable<SubjectDetailRoute> { entry ->
                            val route = entry.toRoute<SubjectDetailRoute>()
                            SubjectDetailScreen(
                                subjectId = route.subjectId,
                                subjects = subjects,
                                chapters = chapters,
                                posts = posts,
                                onBack = { navController.popBackStack() },
                                onSelectChapter = { chapId -> navController.navigate(ChapterDetailRoute(chapId)) },
                                onSelectPost = { postId -> navController.navigate(PostDetailRoute(postId)) }
                            )
                        }

                        composable<ChapterDetailRoute> { entry ->
                            val route = entry.toRoute<ChapterDetailRoute>()
                            ChapterDetailScreen(
                                chapterId = route.chapterId,
                                subjects = subjects,
                                chapters = chapters,
                                posts = posts,
                                onBack = { navController.popBackStack() },
                                onSelectSubject = { subjId -> navController.navigate(SubjectDetailRoute(subjId)) },
                                onSelectPost = { postId -> navController.navigate(PostDetailRoute(postId)) }
                            )
                        }

                        composable<PostDetailRoute> { entry ->
                            val route = entry.toRoute<PostDetailRoute>()
                            PostDetailScreen(
                                postId = route.postId,
                                subjects = subjects,
                                chapters = chapters,
                                posts = posts,
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() },
                                onSelectSubject = { subjId -> navController.navigate(SubjectDetailRoute(subjId)) },
                                onSelectChapter = { chapId -> navController.navigate(ChapterDetailRoute(chapId)) }
                            )
                        }

                        composable<ExamsRoute> {
                            ExamsScreen(
                                exams = exams,
                                subjects = subjects,
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }

                // Floating Toast Banner
                AnimatedVisibility(
                    visible = toastMessage != null,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(16.dp)
                ) {
                    toastMessage?.let { msg ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = NavyPrimary,
                            shadowElevation = 6.dp
                        ) {
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.labelLarge,
                                color = CardWhite,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun <T : Any> NavHostController.navigateSingleTop(route: T) {
    navigate(route) {
        launchSingleTop = true
    }
}
