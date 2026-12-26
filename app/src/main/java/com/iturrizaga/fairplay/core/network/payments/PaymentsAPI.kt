package com.iturrizaga.fairplay.core.network.payments

import com.iturrizaga.fairplay.core.models.*
import com.iturrizaga.fairplay.core.network.HttpTransport
import com.iturrizaga.fairplay.core.network.toPaymentMethod
import com.iturrizaga.fairplay.core.network.toPaymentSetup
import com.iturrizaga.fairplay.core.network.toMyPayment
import com.iturrizaga.fairplay.core.network.toPaymentItem
import com.iturrizaga.fairplay.core.network.toPaymentStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

interface PaymentsAPI {
    suspend fun reportPayment(matchId: String): MyPayment
    suspend fun getPaymentStatus(matchId: String): PaymentStatus
    suspend fun setPaymentStatus(matchId: String, playerId: String, status: String): PaymentItem
    suspend fun getPaymentMethods(): List<PaymentMethod>
    suspend fun putPaymentMethod(kind: String, phone: String, displayName: String, enabled: Boolean): PaymentMethod
    suspend fun putPaymentSetup(matchId: String, courtTotalCents: Int, methods: List<String>): PaymentSetup
}

internal fun JSONObject.toPaymentMethods(): List<PaymentMethod> = getJSONArray("methods").let { a -> (0 until a.length()).map { a.getJSONObject(it).toPaymentMethod() } }

class HttpPaymentsAPI(private val transport: HttpTransport) : PaymentsAPI {
    override suspend fun reportPayment(matchId: String) = withContext(Dispatchers.IO) { transport.postObject("/matches/$matchId/payments/me/report", null).toMyPayment() }
    override suspend fun getPaymentStatus(matchId: String) = withContext(Dispatchers.IO) { transport.getObject("/matches/$matchId/payments").toPaymentStatus() }
    override suspend fun setPaymentStatus(matchId: String, playerId: String, status: String) = withContext(Dispatchers.IO) { transport.putObject("/matches/$matchId/payments/$playerId", JSONObject().put("status", status)).toPaymentItem() }
    override suspend fun getPaymentMethods(): List<PaymentMethod> = withContext(Dispatchers.IO) { transport.getObject("/payment-methods/me").toPaymentMethods() }
    override suspend fun putPaymentMethod(kind: String, phone: String, displayName: String, enabled: Boolean): PaymentMethod = withContext(Dispatchers.IO) {
        transport.putObject("/payment-methods/me/$kind", JSONObject().put("phone", phone).put("display_name", displayName).put("enabled", enabled)).toPaymentMethod()
    }
    override suspend fun putPaymentSetup(matchId: String, courtTotalCents: Int, methods: List<String>): PaymentSetup = withContext(Dispatchers.IO) {
        transport.putObject("/matches/$matchId/payment-setup", JSONObject().put("court_total_cents", courtTotalCents).put("methods", JSONArray(methods))).toPaymentSetup()
    }
}
