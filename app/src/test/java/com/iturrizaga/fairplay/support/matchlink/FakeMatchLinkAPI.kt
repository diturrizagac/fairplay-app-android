package com.iturrizaga.fairplay.support

import com.iturrizaga.fairplay.core.network.matchlink.MatchLinkAPI

class FakeMatchLinkAPI : MatchLinkAPI { override suspend fun fetchMatchBySlug(slug: String): com.iturrizaga.fairplay.core.models.Match = throw IllegalStateException("not stubbed") }
