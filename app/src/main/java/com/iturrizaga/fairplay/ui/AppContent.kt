package com.iturrizaga.fairplay.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import com.iturrizaga.fairplay.R
import com.iturrizaga.fairplay.core.app.AppAction
import com.iturrizaga.fairplay.core.app.AppState
import com.iturrizaga.fairplay.core.app.AppViewModel
import com.iturrizaga.fairplay.features.auth.AppSession
import com.iturrizaga.fairplay.features.auth.AuthAction
import com.iturrizaga.fairplay.features.matchcreation.MatchCreationAction
import com.iturrizaga.fairplay.features.matches.MatchListAction
import com.iturrizaga.fairplay.features.matchfinish.MatchFinishAction
import com.iturrizaga.fairplay.features.matchregistration.MatchRegistrationAction
import com.iturrizaga.fairplay.ui.screens.PasswordRecoveryScreen
import com.iturrizaga.fairplay.features.matchshare.MatchShareScreen
import com.iturrizaga.fairplay.ui.screens.PaymentSetupScreen
import com.iturrizaga.fairplay.features.paymentstatus.PaymentStatusScreen
import com.iturrizaga.fairplay.ui.screens.PaymentMethodsScreen
import com.iturrizaga.fairplay.features.editprofile.EditProfileScreen
import com.iturrizaga.fairplay.features.navigation.AppRoute
import com.iturrizaga.fairplay.features.navigation.paymentRoutes
import com.iturrizaga.fairplay.features.navigation.AppSheet
import com.iturrizaga.fairplay.features.pay.PayScreen
import com.iturrizaga.fairplay.features.navigation.NavigationAction
import com.iturrizaga.fairplay.features.players.PlayerDetailAction
import com.iturrizaga.fairplay.features.players.PlayerListAction
import com.iturrizaga.fairplay.features.teamarrangement.TeamArrangementAction
import com.iturrizaga.fairplay.ui.screens.AuthScreen
import com.iturrizaga.fairplay.ui.screens.HomeScreen
import com.iturrizaga.fairplay.ui.screens.HomeTab
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.iturrizaga.fairplay.ui.screens.MatchCreationScreen
import com.iturrizaga.fairplay.ui.screens.MatchFinishScreen
import com.iturrizaga.fairplay.ui.screens.MatchListScreen
import com.iturrizaga.fairplay.ui.screens.MatchRegistrationScreen
import com.iturrizaga.fairplay.ui.screens.OnboardingScreen
import com.iturrizaga.fairplay.ui.screens.PlayerDetailScreen
import com.iturrizaga.fairplay.ui.screens.PlayerListScreen
import com.iturrizaga.fairplay.ui.screens.ProfileScreen
import com.iturrizaga.fairplay.ui.screens.SignupScreen
import com.iturrizaga.fairplay.ui.screens.TeamArrangementScreen

@Composable
fun AppContent(viewModel: AppViewModel) {
    val state by viewModel.state.collectAsState()
    val send = viewModel::send

    LaunchedEffect(Unit) {
        send(AppAction.Auth(AuthAction.OnTask))
    }

    if (state.navigation.pendingPush != null) {
        send(AppAction.Navigation(NavigationAction.DidNavigate))
    }

    if (state.navigation.pendingPop) {
        send(AppAction.Navigation(NavigationAction.DidPop))
    }

    if (state.deepLink.error && state.auth.session == AppSession.AUTHENTICATED) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { send(AppAction.DeepLink(com.iturrizaga.fairplay.features.deeplink.DeepLinkAction.Dismiss)) },
            title = { androidx.compose.material3.Text(androidx.compose.ui.res.stringResource(if (state.deepLink.notFound) com.iturrizaga.fairplay.R.string.deep_link_not_found else com.iturrizaga.fairplay.R.string.deep_link_error)) },
            confirmButton = { androidx.compose.material3.TextButton(onClick = {
                send(AppAction.DeepLink(com.iturrizaga.fairplay.features.deeplink.DeepLinkAction.Dismiss))
                send(AppAction.Navigation(NavigationAction.ClearStack))
            }) { androidx.compose.material3.Text(androidx.compose.ui.res.stringResource(com.iturrizaga.fairplay.R.string.deep_link_go_matches)) } }
        )
    }
    val currentRoute = visibleRoute(state.navigation.stack.lastOrNull(), state.appConfig.config.features.payments)
    // Kept here because Home leaves the screen while a route is open. Another account starts on its matches.
    var homeTab by rememberSaveable(state.auth.currentUser?.id) { mutableStateOf(HomeTab.MATCHES) }
    // Onboarding can't be skipped: the account has no player profile yet.
    BackHandler(enabled = currentRoute != null && currentRoute != AppRoute.Onboarding) {
        if (currentRoute == AppRoute.MatchFinish && state.matchFinish.scorersStep) send(AppAction.MatchFinish(MatchFinishAction.Back))
        else if (currentRoute != AppRoute.TeamArrangement || com.iturrizaga.fairplay.features.teamarrangement.presentTeams(state.teamArrangement).canLeave) send(backAction(currentRoute))
    }

    androidx.compose.foundation.layout.Box(Modifier.fillMaxSize()) {
    when {
        state.auth.session == AppSession.RESTORING -> com.iturrizaga.fairplay.ui.screens.AccessSplash(state.auth.restoreError, state.auth.restoreErrorEvent) { send(AppAction.Auth(AuthAction.OnTask)) }
        currentRoute != null -> RenderRoute(currentRoute, state, { homeTab = HomeTab.MATCHES; send(AppAction.Navigation(NavigationAction.ClearStack)) }, send)
        state.auth.session == AppSession.UNAUTHENTICATED -> AuthScreen(
            state = state.auth,
            currentLanguage = state.language,
            onLogin = { email, password -> send(AppAction.Auth(AuthAction.Login(email, password))) },
            onClearError = { send(AppAction.Auth(AuthAction.ClearError)) },
            onSignupClick = { send(AppAction.Navigation(NavigationAction.Push(AppRoute.Signup))) },
            onRecoveryClick = { send(AppAction.Auth(AuthAction.OpenRecovery)) },
            onDismissRecoveryMessage = { send(AppAction.Auth(AuthAction.DismissRecoveryMessage)) },
            onLanguageChange = { send(AppAction.SetLanguage(it)) }
        )
        else -> Home(state, homeTab, { homeTab = it }, send)
    }

    var dismissedWarning by androidx.compose.runtime.remember { mutableStateOf<String?>(null) }
    var dismissedReported by androidx.compose.runtime.remember { mutableStateOf<String?>(null) }
    val messageId = state.paymentPreviousFeeWarningId?.takeIf { currentRoute == AppRoute.PaymentStatus && it != dismissedWarning }
        ?: state.paymentReportedId?.takeIf { currentRoute == AppRoute.MatchRegistration && it != dismissedReported }
    if (messageId != null) {
        val message = if (messageId == state.paymentPreviousFeeWarningId) R.string.payments_previous_fee else R.string.payments_reported_toast
        com.iturrizaga.fairplay.ui.components.ConfirmationSnackbar(
            stringResource(message), {
                if (message == R.string.payments_previous_fee) dismissedWarning = messageId else dismissedReported = messageId
            },
            Modifier.align(Alignment.BottomCenter).padding(start = 16.dp, end = 16.dp, bottom = 88.dp),
            eventKey = messageId
        )
    }
    }

    // Shared by several flows, so it is hosted here. Other sheets belong to their screen.
    if (state.appConfig.config.features.payments && state.navigation.sheet == AppSheet.Pay) {
        PayScreen(state.pay) { send(AppAction.Pay(it)) }
    }
}

/** Leaving a screen through its feature's own action lets the feature reset its state. */
private fun backAction(route: AppRoute?): AppAction = when (route) {
    AppRoute.PaymentMethods -> AppAction.PaymentMethods(com.iturrizaga.fairplay.features.paymentmethods.PaymentMethodsAction.Back)
    AppRoute.PaymentStatus -> AppAction.PaymentStatus(com.iturrizaga.fairplay.features.paymentstatus.PaymentStatusAction.Back)
    AppRoute.PaymentSetup -> AppAction.PaymentSetup(com.iturrizaga.fairplay.features.paymentsetup.PaymentSetupAction.Back)
    AppRoute.EditProfile -> AppAction.EditProfile(com.iturrizaga.fairplay.features.editprofile.EditProfileAction.Back)
    AppRoute.PasswordRecovery -> AppAction.PasswordRecovery(com.iturrizaga.fairplay.features.passwordrecovery.PasswordRecoveryAction.Back)
    AppRoute.MatchRegistration -> AppAction.MatchRegistration(MatchRegistrationAction.Cancel)
    AppRoute.MatchCreation -> AppAction.MatchCreation(MatchCreationAction.Cancel)
    AppRoute.MatchShare -> AppAction.MatchShare(com.iturrizaga.fairplay.features.matchshare.MatchShareAction.Close)
    AppRoute.TeamArrangement -> AppAction.TeamArrangement(TeamArrangementAction.Close)
    AppRoute.MatchFinish -> AppAction.MatchFinish(MatchFinishAction.Cancel)
    else -> AppAction.Navigation(NavigationAction.Pop)
}

@Composable
private fun Home(state: AppState, tab: HomeTab, onSelectTab: (HomeTab) -> Unit, send: (AppAction) -> Unit) {
    val user = state.auth.currentUser
    val player = state.playerList.players.firstOrNull { it.id == user?.playerId }
    val edit = { it: com.iturrizaga.fairplay.core.models.Player -> send(AppAction.EditProfile(com.iturrizaga.fairplay.features.editprofile.EditProfileAction.Open(it))) }
    HomeScreen(
        selected = tab,
        onSelect = onSelectTab,
        onEditProfile = player?.let { { edit(it) } },
        onRefreshPlayers = { send(AppAction.PlayerList(PlayerListAction.Refresh)) },
        matches = { padding ->
            val modifier = Modifier.padding(padding).consumeWindowInsets(padding)
            MatchListScreen(
                state = if (state.appConfig.config.features.payments) state.matchList else state.matchList.copy(matches = state.matchList.matches.map { it.copy(payment = null) }),
                onAction = { send(AppAction.MatchList(it)) },
                modifier = modifier,
                userName = user?.name,
                playerId = user?.playerId
            )
        },
        players = { padding ->
            val modifier = Modifier.padding(padding).consumeWindowInsets(padding)
            PlayerListScreen(state.playerList, { send(AppAction.PlayerList(it)) }, modifier)
        },
        profile = { padding ->
            val modifier = Modifier.padding(padding).consumeWindowInsets(padding)
            // The player list is the source of the player's stats; load it if the tab wasn't opened yet.
            LaunchedEffect(Unit) { send(AppAction.PlayerList(PlayerListAction.OnTask)) }
            ProfileScreen(
                user = user,
                player = player,
                language = state.language,
                profile = if (state.appConfig.config.features.payments) state.profile else state.profile.copy(payments = false),
                onLanguageChange = { send(AppAction.SetLanguage(it)) },
                onLogout = { send(AppAction.Auth(AuthAction.Logout)) },
                onEdit = edit,
                onPayments = { send(AppAction.Navigation(NavigationAction.Push(AppRoute.PaymentMethods))) },
                playerLoading = state.playerList.isLoading,
                playerLoadFailed = state.playerList.error != null,
                onRetryPlayers = { send(AppAction.PlayerList(PlayerListAction.Refresh)) },
                onProfileAction = { send(AppAction.Profile(it)) },
                modifier = modifier
            )
        }
    )
}

@Composable
private fun RenderRoute(route: AppRoute, state: AppState, onViewMatches: () -> Unit, send: (AppAction) -> Unit) {
    when (route) {
        AppRoute.PasswordRecovery -> PasswordRecoveryScreen(state.passwordRecovery) { send(AppAction.PasswordRecovery(it)) }
        AppRoute.MatchShare -> MatchShareScreen(state.matchShare) { send(AppAction.MatchShare(it)) }
        AppRoute.PaymentSetup -> PaymentSetupScreen(state.paymentSetup) { send(AppAction.PaymentSetup(it)) }
        AppRoute.PaymentStatus -> PaymentStatusScreen(state.paymentStatus) { send(AppAction.PaymentStatus(it)) }
        AppRoute.PaymentMethods -> PaymentMethodsScreen(state.paymentMethods) { send(AppAction.PaymentMethods(it)) }
        AppRoute.EditProfile -> EditProfileScreen(state.editProfile) { send(AppAction.EditProfile(it)) }
        AppRoute.Signup -> SignupScreen(
            state = state.auth,
            onSignup = { email, password, name -> send(AppAction.Auth(AuthAction.Signup(email, password, name))) },
            onClearError = { send(AppAction.Auth(AuthAction.ClearError)) },
            onBackClick = { send(AppAction.Navigation(NavigationAction.Pop)) },
            onLoginClick = { send(AppAction.Navigation(NavigationAction.Pop)) }
        )
        AppRoute.Onboarding -> OnboardingScreen(
            state = state.onboarding,
            onAction = { send(AppAction.Onboarding(it)) },
            // The account has no player profile yet, so leaving signs out. The next login opens onboarding again.
            onExit = { send(AppAction.Auth(AuthAction.Logout)) }
        )
        AppRoute.PlayerDetail -> PlayerDetailScreen(
            state = state.playerDetail,
            onAction = { send(AppAction.PlayerDetail(it)) },
            onBack = {
                send(AppAction.PlayerDetail(PlayerDetailAction.Dismiss))
                send(AppAction.Navigation(NavigationAction.Pop))
            }
        )
        AppRoute.MatchRegistration -> {
            val match = state.matchRegistration.match?.let { if (state.appConfig.config.features.payments) it else it.copy(payment = null) }
            val user = state.auth.currentUser
            MatchRegistrationScreen(
                state = if (state.appConfig.config.features.payments) state.matchRegistration else state.matchRegistration.copy(match = match, payments = false),
                isRegistered = match?.viewer?.isRegistered == true,
                onAction = { send(AppAction.MatchRegistration(it)) },
                currentMatch = match,
                currentUserId = user?.id,
                onViewMatches = onViewMatches,
                onArrangeTeams = if (user?.isAdmin == true && match != null) {
                    { send(AppAction.MatchList(MatchListAction.ShowArrangement(match))) }
                } else null,
                onViewTeams = if (match != null) {
                    { send(AppAction.MatchList(MatchListAction.ShowArrangement(match))) }
                } else null
            )
        }
        AppRoute.MatchCreation -> {
            LaunchedEffect(Unit) { state.auth.currentUser?.id?.let { send(AppAction.MatchCreation(MatchCreationAction.LoadMatchDates(it))) } }
            MatchCreationScreen(state = state.matchCreation, onAction = { send(AppAction.MatchCreation(it)) })
        }
        AppRoute.TeamArrangement -> TeamArrangementScreen(
            state = state.teamArrangement,
            onAction = { send(AppAction.TeamArrangement(it)) },
            currentUserId = state.auth.currentUser?.id
        )
        AppRoute.MatchFinish -> MatchFinishScreen(
            state = state.matchFinish,
            onAction = { send(AppAction.MatchFinish(it)) }
        )
    }
}

@Composable
private fun LaunchScreen() {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator()
    }
}

internal fun visibleRoute(route: AppRoute?, paymentsEnabled: Boolean): AppRoute? = route?.takeUnless { !paymentsEnabled && it in paymentRoutes }
