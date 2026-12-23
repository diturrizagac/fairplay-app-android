package com.iturrizaga.fairplay.core.network.waitlist

import com.iturrizaga.fairplay.core.network.HttpTransport

interface WaitlistAPI

class HttpWaitlistAPI(transport: HttpTransport) : WaitlistAPI
