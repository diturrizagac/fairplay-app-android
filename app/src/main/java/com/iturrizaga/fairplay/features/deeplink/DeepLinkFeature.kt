package com.iturrizaga.fairplay.features.deeplink

import com.iturrizaga.fairplay.core.models.Match
import com.iturrizaga.fairplay.core.network.matchlink.MatchLinkAPI
import java.net.URI

fun slugFromUrl(url: String): String? = try {
    val uri = URI(url)
    val path = uri.rawPath ?: ""
    val slug = when {
        uri.scheme.equals("https", true) && uri.host != null && path.startsWith("/m/") -> path.removePrefix("/m/")
        uri.scheme.equals("convocados", true) && uri.host == "m" && path.startsWith("/") -> path.removePrefix("/")
        else -> ""
    }
    slug.takeIf { Regex("^[A-Za-z0-9]{8,16}$").matches(it) && uri.rawQuery == null && uri.rawFragment == null && uri.userInfo == null && uri.port == -1 }
} catch (_: Exception) { null }

sealed class DeepLinkAction {
    data class Open(val url: String) : DeepLinkAction()
    data class Fetch(val slug: String) : DeepLinkAction()
    data class Found(val slug: String, val match: Match) : DeepLinkAction()
    data class Failed(val slug: String, val notFound: Boolean) : DeepLinkAction()
    data object Dismiss : DeepLinkAction()
    data object Reset : DeepLinkAction()
}
data class DeepLinkState(val pendingSlug: String? = null, val error: Boolean = false, val notFound: Boolean = false)
fun deepLinkReducer(state: DeepLinkState, action: DeepLinkAction): DeepLinkState = when (action) {
    is DeepLinkAction.Open -> slugFromUrl(action.url)?.let { DeepLinkState(pendingSlug = it) } ?: state
    is DeepLinkAction.Fetch -> if (state.pendingSlug == action.slug) state.copy(error = false) else state
    is DeepLinkAction.Found -> state
    is DeepLinkAction.Failed -> if (state.pendingSlug == action.slug) state.copy(error = true, notFound = action.notFound) else state
    DeepLinkAction.Dismiss, DeepLinkAction.Reset -> DeepLinkState()
}
suspend fun deepLinkEffect(state: DeepLinkState, action: DeepLinkAction, api: MatchLinkAPI): List<DeepLinkAction> =
    if (action is DeepLinkAction.Fetch && state.pendingSlug == action.slug) try {
        listOf(DeepLinkAction.Found(action.slug, api.fetchMatchBySlug(action.slug)))
    } catch (e: kotlinx.coroutines.CancellationException) { throw e }
    // The session is ending; the slug stays pending and is replayed after login.
    catch (_: com.iturrizaga.fairplay.core.network.APIError.Unauthorized) { emptyList() }
    catch (e: Exception) { listOf(DeepLinkAction.Failed(action.slug, e is com.iturrizaga.fairplay.core.network.APIError.NotFound)) } else emptyList()
