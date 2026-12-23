package com.iturrizaga.fairplay.core.network

import com.iturrizaga.fairplay.core.models.*
import org.json.JSONArray
import org.json.JSONObject

private fun JSONArray.objects() = (0 until length()).map { getJSONObject(it) }
private fun JSONObject.stringOrNull(key: String): String? = if (isNull(key)) null else getString(key)
private fun JSONObject.intOrNull(key: String): Int? = if (isNull(key)) null else getInt(key)
private fun JSONObject.publicMethod() = PaymentMethodPublic(getString("kind"), getString("phone"), getString("display_name"))

internal fun JSONObject.toAppConfig(): AppConfig {
    val flags = optJSONObject("features")
    return AppConfig(FeatureFlags(flags?.optBoolean("payments", false) ?: false, flags?.optBoolean("password_recovery", false) ?: false))
}
internal fun JSONObject.toTeamsPreview() = TeamsPreview(
    getJSONArray("teams").objects().map { TeamPreview(it.getString("team_id"), if (it.isNull("average_level")) null else it.getDouble("average_level")) },
    getJSONObject("balance").let { Balance(it.getInt("percent"), it.getString("label")) }
)
internal fun JSONObject.toPaymentMethod() = PaymentMethod(getString("kind"), getString("phone"), getString("display_name"), getBoolean("enabled"), getString("updated_at"))
internal fun JSONObject.toPaymentSetup() = PaymentSetup(getInt("court_total_cents"), getInt("fee_per_player_cents"), getString("currency"), getJSONArray("methods").objects().map { it.publicMethod() }, getBoolean("has_payments_at_previous_fee"))
internal fun JSONObject.toMyPayment() = MyPayment(getString("status"), intOrNull("amount_cents"), stringOrNull("reported_at"), stringOrNull("confirmed_at"))
internal fun JSONObject.toPaymentItem() = PaymentItem(getString("player_id"), getString("name"), getString("status"), intOrNull("amount_cents"), stringOrNull("reported_at"), stringOrNull("confirmed_at"), getBoolean("refund_pending"))
internal fun JSONObject.toPaymentStatus() = PaymentStatus(getString("currency"), getInt("court_total_cents"), getInt("fee_per_player_cents"), getInt("collected_cents"), getInt("confirmed_count"), getInt("reported_count"), getInt("registered_count"), getJSONArray("items").objects().map { it.toPaymentItem() })
internal fun JSONObject.toWaitlistEntry() = WaitlistEntry(getString("match_id"), getInt("position"), getInt("waitlist_count"))
