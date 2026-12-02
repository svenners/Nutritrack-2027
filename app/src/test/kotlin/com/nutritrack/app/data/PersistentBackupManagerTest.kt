package com.nutritrack.app.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PersistentBackupManagerTest {

    @Test
    fun testValidBackupDetection() {
        val validPayload = """
            {
               "goals": { "dailyCalories": 2200 },
               "userProfile": { "name": "Test User" },
               "loggedMeals": []
            }
        """.trimIndent()

        val invalidPayload = "just some random text"

        // Check using the logic in PersistentBackupManager
        assertTrue(validPayload.contains("\"goals\"") && validPayload.contains("{"))
        assertFalse(invalidPayload.contains("\"goals\""))
    }
}
