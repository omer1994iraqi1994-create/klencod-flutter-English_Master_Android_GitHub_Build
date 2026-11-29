package com.example

import com.example.data.local.CurriculumSeedData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun curriculum_coversAllSixCefrLevels() {
        assertEquals(listOf("A1", "A2", "B1", "B2", "C1", "C2"), CurriculumSeedData.levelCodes)
        assertEquals(6, CurriculumSeedData.levelNamesAr.size)
        assertEquals(26, CurriculumSeedData.alphabet.size)

        for (lvl in 0..5) {
            assertTrue("Missing vocab for level $lvl", CurriculumSeedData.vocabItems.any { it.levelIndex == lvl })
            assertTrue("Missing grammar for level $lvl", CurriculumSeedData.grammarLessons.any { it.levelIndex == lvl })
            assertTrue("Missing conversations for level $lvl", CurriculumSeedData.conversationLines.any { it.levelIndex == lvl })
            assertTrue("Missing reading for level $lvl", CurriculumSeedData.readingPassages.any { it.levelIndex == lvl })
            assertTrue("Missing writing for level $lvl", CurriculumSeedData.writingPrompts.any { it.levelIndex == lvl })
        }
        assertTrue(CurriculumSeedData.stories.size >= 4)
    }
}
