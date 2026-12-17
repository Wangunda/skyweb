package com.beicode.skyweb.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.beicode.skyweb.data.Category
import com.beicode.skyweb.data.SampleStoryRepository
import com.beicode.skyweb.data.Session
import com.beicode.skyweb.data.SessionManager
import com.beicode.skyweb.data.Story
import com.beicode.skyweb.data.remote.AuthResult
import com.beicode.skyweb.data.remote.ProfileRepository
import com.beicode.skyweb.data.remote.SavedStoriesRepository
import com.beicode.skyweb.data.remote.SupabaseAuthRepository
import com.beicode.skyweb.data.remote.DeviceRepository
import com.beicode.skyweb.data.remote.SupabaseStoryRepository
import com.beicode.skyweb.data.remote.isSupabaseConfigured
import com.beicode.skyweb.notifications.currentFcmToken
import com.beicode.skyweb.ui.screens.CountryFilterScreen
import com.beicode.skyweb.ui.screens.MorningBriefScreen
import com.beicode.skyweb.ui.screens.SavedStoriesScreen
import com.beicode.skyweb.ui.screens.SignInScreen
import com.beicode.skyweb.ui.screens.StorySummaryScreen
import kotlinx.coroutines.launch

private object Routes {
    const val SIGN_IN = "sign_in"
    const val BRIEF = "brief"
    const val COUNTRY_FILTER = "country_filter"
    const val STORY = "story/{storyId}"
    const val SAVED = "saved"
    fun story(storyId: String) = "story/$storyId"
}

@Composable
fun SkywebNavHost(
    sessionManager: SessionManager,
    navController: NavHostController = rememberNavController(),
) {
    var session by remember { mutableStateOf(sessionManager.load()) }
    var authLoading by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }
    var authInfo by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    var selectedCountry by remember { mutableStateOf("Kenya") }
    var selectedCategory by remember { mutableStateOf(Category.ALL) }
    var stories by remember { mutableStateOf<List<Story>>(emptyList()) }
    var isLoadingStories by remember { mutableStateOf(true) }
    var usingFallback by remember { mutableStateOf(false) }

    var savedStoryIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var savedStories by remember { mutableStateOf<List<Story>>(emptyList()) }
    var isLoadingSaved by remember { mutableStateOf(false) }

    suspend fun refreshSavedIds(current: Session) {
        savedStoryIds = SavedStoriesRepository.listSavedStoryIds(current)
    }

    fun handleAuthResult(result: AuthResult) {
        authLoading = false
        when (result) {
            is AuthResult.Success -> {
                authError = null
                authInfo = null
                sessionManager.save(result.session)
                session = result.session
                scope.launch {
                    ProfileRepository.ensureProfile(result.session)
                    refreshSavedIds(result.session)
                }
                navController.navigate(Routes.BRIEF) {
                    popUpTo(Routes.SIGN_IN) { inclusive = true }
                }
            }
            is AuthResult.NeedsEmailConfirmation -> {
                authError = null
                authInfo = "Check your email to confirm your account, then sign in."
            }
            is AuthResult.Failure -> {
                authInfo = null
                authError = result.message
            }
        }
    }

    LaunchedEffect(session) {
        val current = session ?: return@LaunchedEffect
        val token = currentFcmToken() ?: return@LaunchedEffect
        DeviceRepository.registerToken(current, token)
    }

    LaunchedEffect(selectedCountry) {
        isLoadingStories = true
        stories = if (isSupabaseConfigured) {
            try {
                usingFallback = false
                SupabaseStoryRepository.storiesFor(selectedCountry)
            } catch (t: Throwable) {
                usingFallback = true
                SampleStoryRepository.storiesFor(selectedCountry)
            }
        } else {
            usingFallback = true
            SampleStoryRepository.storiesFor(selectedCountry)
        }
        isLoadingStories = false
    }

    NavHost(
        navController = navController,
        startDestination = if (session != null) Routes.BRIEF else Routes.SIGN_IN,
    ) {
        composable(Routes.SIGN_IN) {
            SignInScreen(
                isLoading = authLoading,
                errorMessage = authError,
                infoMessage = authInfo,
                onSignIn = { email, password ->
                    authLoading = true
                    scope.launch { handleAuthResult(SupabaseAuthRepository.signIn(email, password)) }
                },
                onSignUp = { email, password ->
                    authLoading = true
                    scope.launch { handleAuthResult(SupabaseAuthRepository.signUp(email, password)) }
                },
                onContinueAsGuest = {
                    authLoading = true
                    scope.launch { handleAuthResult(SupabaseAuthRepository.signInAnonymously()) }
                },
            )
        }
        composable(Routes.BRIEF) {
            MorningBriefScreen(
                selectedCountry = selectedCountry,
                selectedCategory = selectedCategory,
                stories = stories,
                isLoading = isLoadingStories,
                usingSampleData = usingFallback,
                onCategorySelected = { selectedCategory = it },
                onCountryClick = { navController.navigate(Routes.COUNTRY_FILTER) },
                onStoryClick = { story -> navController.navigate(Routes.story(story.id)) },
                onSavedClick = { navController.navigate(Routes.SAVED) },
                onSignOutClick = {
                    sessionManager.clear()
                    session = null
                    savedStoryIds = emptySet()
                    savedStories = emptyList()
                    navController.navigate(Routes.SIGN_IN) {
                        popUpTo(0)
                    }
                },
            )
        }
        composable(Routes.COUNTRY_FILTER) {
            CountryFilterScreen(
                currentCountry = selectedCountry,
                onCountryChosen = { country -> selectedCountry = country.name },
                onShowBrief = { navController.popBackStack() },
            )
        }
        composable(Routes.STORY) { backStackEntry ->
            val storyId = backStackEntry.arguments?.getString("storyId")
            val story = stories.firstOrNull { it.id == storyId } ?: savedStories.firstOrNull { it.id == storyId }
            val currentSession = session
            if (story != null) {
                StorySummaryScreen(
                    story = story,
                    isSaved = savedStoryIds.contains(story.id),
                    onToggleSave = {
                        if (currentSession == null) return@StorySummaryScreen
                        val nowSaved = !savedStoryIds.contains(story.id)
                        savedStoryIds = if (nowSaved) savedStoryIds + story.id else savedStoryIds - story.id
                        scope.launch {
                            if (nowSaved) {
                                SavedStoriesRepository.save(currentSession, story.id)
                            } else {
                                SavedStoriesRepository.unsave(currentSession, story.id)
                            }
                        }
                    },
                    onBack = { navController.popBackStack() },
                )
            }
        }
        composable(Routes.SAVED) {
            val currentSession = session
            LaunchedEffect(currentSession) {
                if (currentSession != null) {
                    isLoadingSaved = true
                    savedStories = SavedStoriesRepository.listSavedStories(currentSession)
                    isLoadingSaved = false
                }
            }
            SavedStoriesScreen(
                stories = savedStories,
                isLoading = isLoadingSaved,
                onStoryClick = { story -> navController.navigate(Routes.story(story.id)) },
                onBack = { navController.popBackStack() },
            )
        }
    }
}
