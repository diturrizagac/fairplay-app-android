package com.iturrizaga.fairplay.support

import com.iturrizaga.fairplay.core.models.*
import com.iturrizaga.fairplay.core.network.payments.PaymentsAPI

class FakePaymentsAPI : PaymentsAPI {
    override suspend fun reportPayment(matchId: String) = MyPayment("reported", 1000, "2026-12-08T16:00:00Z", null)
    override suspend fun getPaymentStatus(matchId: String) = PaymentStatus("PEN", 14000, 1000, 0, 0, 0, 0, emptyList())
    override suspend fun setPaymentStatus(matchId: String, playerId: String, status: String) = PaymentItem(playerId, "Player", status, 1000, null, null, false)
    val methods = mutableMapOf<String, PaymentMethod>()
    override suspend fun getPaymentMethods() = methods.values.toList()
    override suspend fun putPaymentMethod(kind: String, phone: String, displayName: String, enabled: Boolean) = PaymentMethod(kind, phone, displayName, enabled, "2026-12-08T15:00:00Z").also { methods[kind] = it }
    override suspend fun putPaymentSetup(matchId: String, courtTotalCents: Int, methods: List<String>) = PaymentSetup(courtTotalCents, 1000, "PEN", methods.map { kind -> this.methods.getValue(kind).let { PaymentMethodPublic(it.kind, it.phone, it.displayName) } }, false)
}
