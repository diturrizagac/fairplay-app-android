package com.iturrizaga.fairplay.core.network.matchlink

import com.iturrizaga.fairplay.core.network.HttpTransport

interface MatchLinkAPI

class HttpMatchLinkAPI(transport: HttpTransport) : MatchLinkAPI
