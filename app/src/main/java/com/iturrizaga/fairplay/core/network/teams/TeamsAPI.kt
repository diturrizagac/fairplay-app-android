package com.iturrizaga.fairplay.core.network.teams

import com.iturrizaga.fairplay.core.network.HttpTransport

interface TeamsAPI

class HttpTeamsAPI(transport: HttpTransport) : TeamsAPI
