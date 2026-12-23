package com.iturrizaga.fairplay.core.network.passwordrecovery

import com.iturrizaga.fairplay.core.network.HttpTransport

interface PasswordRecoveryAPI

class HttpPasswordRecoveryAPI(transport: HttpTransport) : PasswordRecoveryAPI
