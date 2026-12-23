package com.iturrizaga.fairplay.support

import com.iturrizaga.fairplay.core.models.WaitlistEntry
import com.iturrizaga.fairplay.core.network.waitlist.WaitlistAPI

class FakeWaitlistAPI : WaitlistAPI {
    override suspend fun joinWaitlist(matchId: String): WaitlistEntry = error("Unexpected waitlist join")
    override suspend fun leaveWaitlist(matchId: String) { error("Unexpected waitlist leave") }
}
