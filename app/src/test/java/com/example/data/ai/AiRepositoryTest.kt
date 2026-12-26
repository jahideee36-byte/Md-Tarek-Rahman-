package com.example.data.ai

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AiRepositoryTest {

    @Test
    fun `placeholder repository returns labeled sample responses for school topics`() = runTest {
        val repo = PlaceholderAiRepository()
        assertTrue(repo.isPlaceholderMode)

        val routineReply = repo.sendMessage("Class Routine 6-10?").getOrThrow()
        assertTrue(routineReply.contains("Sample Response"))
        assertTrue(routineReply.contains("09:45 AM"))

        val evalReply = repo.sendMessage("অর্ধ-বার্ষিক/বার্ষিক GPA?").getOrThrow()
        assertTrue(evalReply.contains("Sample Response"))
        assertTrue(evalReply.contains("30%"))

        val emptyReply = repo.sendMessage("   ")
        assertTrue(emptyReply.isFailure)
    }

    @Test
    fun `official chatgpt url is valid https`() {
        assertEquals("https://chatgpt.com/", AiChatConstants.OFFICIAL_CHATGPT_URL)
    }
}
