package com.example.data

import com.example.data.entity.GradeRecord
import com.example.data.entity.Student
import com.example.domain.GradingEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HalfYearlyAnnualTest {

    private val sampleStudent = Student(
        id = 1L,
        studentId = "AML-2027-001",
        rollNumber = 1,
        classId = 1L,
        name = "Test Student",
        gender = "Male",
        guardianName = "Parent",
        guardianPhone = "01700000000",
        address = "Assim, Fulbaria"
    )

    @Test
    fun `half yearly and annual schedules each contain 7 subjects with 30+70 or 25+25 marks`() {
        val hy = HalfYearlyAnnualRepository.halfYearlySchedule
        val an = HalfYearlyAnnualRepository.annualSchedule

        assertEquals(7, hy.size)
        assertEquals(7, an.size)

        (hy + an).forEach { slot ->
            assertEquals(slot.continuousMarks + slot.summativeMarks, slot.totalMarks)
            assertTrue(slot.totalMarks == 100 || slot.totalMarks == 50)
            assertEquals("Class 6 – 10", slot.classRange)
        }
    }

    @Test
    fun `exam term options include both half yearly and annual terms`() {
        val options = HalfYearlyAnnualRepository.allExamTermOptions
        assertTrue(options.contains(AssessmentTerm.HALF_YEARLY.dbExamName))
        assertTrue(options.contains(AssessmentTerm.ANNUAL.dbExamName))
    }

    @Test
    fun `combined evaluation returns PROMOTED when passing both terms`() {
        val hyGrades = listOf(
            GradeRecord(studentId = 1L, subjectId = 1L, classId = 1L, examName = AssessmentTerm.HALF_YEARLY.dbExamName, marksObtained = 80.0),
            GradeRecord(studentId = 1L, subjectId = 2L, classId = 1L, examName = AssessmentTerm.HALF_YEARLY.dbExamName, marksObtained = 70.0)
        )
        val anGrades = listOf(
            GradeRecord(studentId = 1L, subjectId = 1L, classId = 1L, examName = AssessmentTerm.ANNUAL.dbExamName, marksObtained = 85.0),
            GradeRecord(studentId = 1L, subjectId = 2L, classId = 1L, examName = AssessmentTerm.ANNUAL.dbExamName, marksObtained = 75.0)
        )

        val summary = GradingEngine.calculateCombinedEvaluation(sampleStudent, hyGrades, anGrades)
        assertEquals("PROMOTED", summary.promotionStatus)
        assertEquals(75.0, summary.halfYearlyAverage!!, 0.01)
        assertEquals(4.5, summary.halfYearlyGpa!!, 0.01)
        assertEquals(80.0, summary.annualAverage!!, 0.01)
        assertEquals(4.5, summary.annualGpa!!, 0.01)
        assertEquals(4.5, summary.combinedGpa!!, 0.01)
    }

    @Test
    fun `combined evaluation returns NEEDS REVIEW when failing either term`() {
        val hyGrades = listOf(
            GradeRecord(studentId = 1L, subjectId = 1L, classId = 1L, examName = AssessmentTerm.HALF_YEARLY.dbExamName, marksObtained = 82.0)
        )
        val anGrades = listOf(
            GradeRecord(studentId = 1L, subjectId = 1L, classId = 1L, examName = AssessmentTerm.ANNUAL.dbExamName, marksObtained = 28.0)
        )

        val summary = GradingEngine.calculateCombinedEvaluation(sampleStudent, hyGrades, anGrades)
        assertEquals("NEEDS REVIEW", summary.promotionStatus)
        assertEquals(0.0, summary.combinedGpa!!, 0.01)
    }

    @Test
    fun `combined evaluation returns PENDING when no grades recorded`() {
        val summary = GradingEngine.calculateCombinedEvaluation(sampleStudent, emptyList(), emptyList())
        assertEquals("PENDING", summary.promotionStatus)
        assertNull(summary.halfYearlyAverage)
        assertNull(summary.annualAverage)
        assertNull(summary.combinedGpa)
    }
}
