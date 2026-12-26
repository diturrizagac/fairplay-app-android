package com.iturrizaga.fairplay.fakes

import com.iturrizaga.fairplay.core.models.*
import com.iturrizaga.fairplay.features.auth.AuthUser

/** Shared mutable fixture for debug clients; feature lanes can extend it with their own data. */
class ContractFakeBackend {
    var paymentsEnabled = true
    var accountDeleted = false
    var user = AuthUser("user-1", "player@example.com", "Alex", true, "player-1")
    val players = (1..14).map { n ->
        Player("player-$n", "user-$n", "Jugador $n", PlayerPosition.MIDFIELDER, null, 0, 0, 0, 0, 50.0, 25, birthDate = 946684800000L)
    }.toMutableList()
    private val roster = players.map { RegisteredPlayer(it.userId!!, it.id, it.name, it.position, it.secondaryPosition, it.performance) }
    private val teams = (0..1).map { index ->
        Team("team-${index + 1}", "Equipo ${index + 1}", null, null,
            players.drop(index * 7).take(7).map { TeamMember("member-${it.id}", it.id, it.name, it.position, 0, it.position, it.performance) }, 50.0)
    }
    var failNextTeamsBuild = true
    var failNextFinish = true
    private val now = System.currentTimeMillis()
    val waitlists = mutableMapOf<String, MutableList<String>>()
    val matches = (1..7).map { n ->
        val status = when (n) { 5 -> MatchStatus.READY; 6 -> MatchStatus.FINISHED; 7 -> MatchStatus.CANCELLED; else -> MatchStatus.CREATED }
        val members = if (n == 4 || n == 5 || n == 6) roster else emptyList()
        Match("match-$n", "Partido $n", now + (if (n == 6) -1 else n).toLong() * 86400000L,
            "Cancha", MatchType.FUTBOL_7, 2, status, if (n == 6) now - 86400000L else null,
            14, members.size, members, if (n >= 5) teams else emptyList(),
            slug = "partido0$n", shareUrl = "https://convocados.pe/m/partido0$n", balance = if (n >= 5) Balance(100, "even") else null,
            payment = MatchPayment("PEN", 1000, listOf(PaymentMethodPublic("yape", "999999999", "Alex")), null, PaymentSummary(14000, 0, 0, 0, members.size)))
    }.associateBy { it.id }.toMutableMap().apply {
        put("match-teams-retry", Match("match-teams-retry", "Equipos: reintento", now + 6 * 86400000L,
            "Cancha", MatchType.FUTBOL_7, 2, MatchStatus.CREATED, null, 14, 14, roster,
            slug = "equiposretry", shareUrl = "https://convocados.pe/m/equiposretry"))
        val extra = (15..28).map { n ->
            Player("player-$n", "user-$n", "Jugador $n", PlayerPosition.MIDFIELDER, null, 0, 0, 0, 0, 50.0, 25)
        }
        val fourRoster = roster + extra.map { RegisteredPlayer(it.userId!!, it.id, it.name, it.position, it.secondaryPosition, it.performance) }
        put("match-4-teams", Match("match-4-teams", "Partido de 4 equipos", now + 7 * 86400000L,
            "Cancha", MatchType.FUTBOL_7, 4, MatchStatus.CREATED, null, 28, 28, fourRoster,
            slug = "partido04teams", shareUrl = "https://convocados.pe/m/partido04teams"))
    }
}
