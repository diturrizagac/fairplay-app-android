package com.iturrizaga.fairplay.features.payments

import com.iturrizaga.fairplay.core.network.toPaymentMethod
import com.iturrizaga.fairplay.core.network.toPaymentSetup
import com.iturrizaga.fairplay.core.network.toMyPayment
import com.iturrizaga.fairplay.core.network.toPaymentItem
import com.iturrizaga.fairplay.core.network.toPaymentStatus
import com.iturrizaga.fairplay.core.network.payments.toPaymentMethods
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class PaymentsDecodingTest {
    @Test fun `21-4 report endpoint decodes contract example`() {
        val result = JSONObject("""{ "status": "reported", "amount_cents": 1000, "reported_at": "2026-12-08T16:00:00Z", "confirmed_at": null }""").toMyPayment()
        assertEquals("reported", result.status); assertEquals(1000, result.amountCents); assertNull(result.confirmedAt)
    }
    @Test fun `22-1 status endpoint decodes contract example`() {
        val result = JSONObject("""{ "currency": "PEN", "court_total_cents": 14000, "fee_per_player_cents": 1000, "collected_cents": 9000, "confirmed_count": 9, "reported_count": 1, "registered_count": 14, "items": [ { "player_id": "p-luis", "name": "Luis Ugarte", "status": "pending", "amount_cents": null, "reported_at": null, "confirmed_at": null, "refund_pending": false }, { "player_id": "p-renzo", "name": "Renzo Díaz", "status": "reported", "amount_cents": 1000, "reported_at": "2026-12-08T16:00:00Z", "confirmed_at": null, "refund_pending": false }, { "player_id": "p-diego", "name": "Diego Iturrizaga", "status": "confirmed", "amount_cents": 1000, "reported_at": null, "confirmed_at": "2026-12-08T17:00:00Z", "refund_pending": false } ] }""").toPaymentStatus()
        assertEquals(9000, result.collectedCents); assertEquals(3, result.items.size)
    }
    @Test fun `22-1 mark endpoint decodes contract item`() {
        val result = JSONObject("""{ "player_id": "p-diego", "name": "Diego Iturrizaga", "status": "confirmed", "amount_cents": 1000, "reported_at": null, "confirmed_at": "2026-12-08T17:00:00Z", "refund_pending": false }""").toPaymentItem()
        assertEquals("confirmed", result.status); assertFalse(result.refundPending)
    }

    @Test fun `GET payment methods contract example`() {
        val result = JSONObject("""{ "methods": [ { "kind": "yape", "phone": "987654321", "display_name": "Diego I.", "enabled": true, "updated_at": "2026-12-08T15:00:00Z" } ] }""").toPaymentMethods()
        assertEquals("yape", result.single().kind); assertTrue(result.single().enabled)
    }
    @Test fun `PUT payment method contract example`() {
        val result = JSONObject("""{ "kind": "yape", "phone": "987654321", "display_name": "Diego I.", "enabled": true, "updated_at": "2026-12-08T15:00:00Z" }""").toPaymentMethod()
        assertEquals("987654321", result.phone); assertEquals("Diego I.", result.displayName)
    }
    @Test fun `PUT setup contract example`() {
        val result = JSONObject("""{ "court_total_cents": 14000, "fee_per_player_cents": 1000, "currency": "PEN", "methods": [ { "kind": "yape", "phone": "987654321", "display_name": "Diego I." } ], "has_payments_at_previous_fee": false }""").toPaymentSetup()
        assertEquals(14000, result.courtTotalCents); assertEquals(1000, result.feePerPlayerCents); assertEquals("yape", result.methods.single().kind); assertFalse(result.hasPaymentsAtPreviousFee)
    }
}
