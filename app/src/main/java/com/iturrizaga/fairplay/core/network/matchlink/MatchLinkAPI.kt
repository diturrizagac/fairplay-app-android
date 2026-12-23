package com.iturrizaga.fairplay.core.network.matchlink
import com.iturrizaga.fairplay.core.models.Match
import com.iturrizaga.fairplay.core.network.HttpTransport
import com.iturrizaga.fairplay.core.network.HttpCoreAPI
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
interface MatchLinkAPI { suspend fun fetchMatchBySlug(slug: String): Match }
class HttpMatchLinkAPI(private val transport: HttpTransport) : MatchLinkAPI {
    override suspend fun fetchMatchBySlug(slug: String): Match = withContext(Dispatchers.IO) {
        with(HttpCoreAPI(transport)) { transport.getObject("/matches/by-slug/$slug").toMatch() }
    }
}
