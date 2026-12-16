package com.example.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ClassRoutineDataTest {

    @Test
    fun `all five classes from Class 6 to Class 10 have full 7-period schedules`() {
        RoutineClassLevel.entries.forEach { level ->
            val entries = ClassRoutineRepository2027.entriesForClass(level)
            assertFalse("${level.title} should have routine entries", entries.isEmpty())
            val coveredPeriods = entries.map { it.periodNumber }.toSet()
            assertEquals(
                "${level.title} should cover periods 1 through 7",
                setOf(1, 2, 3, 4, 5, 6, 7),
                coveredPeriods
            )
        }
    }

    @Test
    fun `periods list includes Assembly, periods 1-7, and Tiffin Break`() {
        val periodNumbers = ClassRoutineRepository2027.periods.map { it.periodNumber }
        assertEquals(listOf(0, 1, 2, 3, 4, 99, 5, 6, 7), periodNumbers)
        assertTrue(ClassRoutineRepository2027.periods.first().isBreakOrAssembly)
        assertTrue(ClassRoutineRepository2027.periods.find { it.periodNumber == 99 }!!.isBreakOrAssembly)
    }

    @Test
    fun `key teacher assignments from 2027 routine sheet match`() {
        val headmasterEntries = ClassRoutineRepository2027.entriesForTeacher("Janab Abu Sufian")
        assertTrue(headmasterEntries.any { it.classLevel == RoutineClassLevel.CLASS_10 && it.periodNumber == 3 && it.subject.contains("English 2nd") })
        assertTrue(headmasterEntries.any { it.classLevel == RoutineClassLevel.CLASS_7 && it.periodNumber == 6 })

        val class6Entries = ClassRoutineRepository2027.entriesForClass(RoutineClassLevel.CLASS_6)
        assertTrue(class6Entries.any { it.periodNumber == 4 && it.subject == "Science" && it.teacherName.contains("Sabitri Rani Pandit") })
        assertTrue(class6Entries.any { it.periodNumber == 3 && it.subject == "Mathematics" && it.teacherName.contains("Nezam Uddin") })

        assertTrue(ClassRoutineRepository2027.allTeachers().isNotEmpty())
    }
}
