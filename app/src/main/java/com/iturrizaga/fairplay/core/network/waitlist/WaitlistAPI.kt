package com.iturrizaga.fairplay.core.network.waitlist

import com.iturrizaga.fairplay.core.models.WaitlistEntry
import com.iturrizaga.fairplay.core.network.HttpTransport
import com.iturrizaga.fairplay.core.network.toWaitlistEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

interface WaitlistAPI {
    suspend fun joinWaitlist(matchId: String): WaitlistEntry
    suspend fun leaveWaitlist(matchId: String)
}

class HttpWaitlistAPI(private val transport: HttpTransport) : WaitlistAPI {
    override suspend fun joinWaitlist(matchId: String): WaitlistEntry = withContext(Dispatchers.IO) {
        transport.postObject("/matches/$matchId/waitlist", null).toWaitlistEntry()
    }
    override suspend fun leaveWaitlist(matchId: String): Unit = withContext(Dispatchers.IO) {
        transport.deleteRequest("/matches/$matchId/waitlist")
    }
}
