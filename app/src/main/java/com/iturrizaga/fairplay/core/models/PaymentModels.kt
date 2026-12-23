package com.iturrizaga.fairplay.core.models

data class PaymentMethod(val kind: String, val phone: String, val displayName: String, val enabled: Boolean, val updatedAt: String)
data class PaymentSetup(val courtTotalCents: Int, val feePerPlayerCents: Int, val currency: String, val methods: List<PaymentMethodPublic>, val hasPaymentsAtPreviousFee: Boolean)
data class MyPayment(val status: String, val amountCents: Int?, val reportedAt: String?, val confirmedAt: String?)
data class PaymentItem(val playerId: String, val name: String, val status: String, val amountCents: Int?, val reportedAt: String?, val confirmedAt: String?, val refundPending: Boolean)
data class PaymentStatus(val currency: String, val courtTotalCents: Int, val feePerPlayerCents: Int, val collectedCents: Int, val confirmedCount: Int, val reportedCount: Int, val registeredCount: Int, val items: List<PaymentItem>)
