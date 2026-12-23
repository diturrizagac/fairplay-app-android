package com.iturrizaga.fairplay.core.network

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NetworkLoggerTest {
    @Test
    fun redactsPrivateValuesAtAnyDepth() {
        val output = NetworkLogger.describe(
            """[{"user":{"email":"a@example.com","name":"Ana"},"token":"abc","code":"123456",
            "methods":[{"phone":"987654321","display_name":"Ana P."}],"error_code":"MATCH_FULL"}]"""
        )
        listOf("a@example.com", "abc", "123456", "987654321", "Ana P.").forEach { assertFalse(it, output.contains(it)) }
        assertTrue(output.contains("MATCH_FULL"))
    }

    @Test
    fun hidesBodiesThatAreNotJson() {
        assertFalse(NetworkLogger.describe("<html>a@example.com</html>").contains("example.com"))
    }
}
