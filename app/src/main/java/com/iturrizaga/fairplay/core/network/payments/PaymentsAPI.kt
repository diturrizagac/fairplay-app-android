package com.iturrizaga.fairplay.core.network.payments

import com.iturrizaga.fairplay.core.network.HttpTransport

interface PaymentsAPI

class HttpPaymentsAPI(transport: HttpTransport) : PaymentsAPI
