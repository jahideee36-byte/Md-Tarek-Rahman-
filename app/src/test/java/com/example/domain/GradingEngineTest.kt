package com.example.domain

import com.example.data.entity.AttendanceRecord
import com.example.data.entity.AttendanceStatus
import com.example.data.entity.GradeRecord
import com.example.data.entity.Student
import com.example.data.entity.Subject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GradingEngineTest {

    @Test
    fun calculateSubjectResult_gradesCorrectly() {
        val math = Subject(id = 1, name = "Mathematics", code = "MATH-101", totalMarks = 100.0, passMarks = 33.0)

        val aPlusResult = GradingEngine.calculateSubjectResult(math, 85.0, 100.0)
        assertEquals("A+", aPlusResult.letterGrade)
        assertEquals(5.0, aPlusResult.gradePoint, 0.01)
        assertTrue(aPlusResult.isPassed)

        val aResult = GradingEngine.calculateSubjectResult(math, 72.0, 100.0)
        assertEquals("A", aResult.letterGrade)
        assertEquals(4.0, aResult.gradePoint, 0.01)
        assertTrue(aResult.isPassed)

        val fResult = GradingEngine.calculateSubjectResult(math, 25.0, 100.0)
        assertEquals("F", fResult.letterGrade)
        assertEquals(0.0, fResult.gradePoint, 0.01)
        assertFalse(fResult.isPassed)
    }

    @Test
    fun calculateAttendanceSummary_computesPercentageAndAlert() {
        val studentId = 1L
        val records = listOf(
            AttendanceRecord(id = 1, studentId = studentId, classId = 1, date = "2026-10-01", status = AttendanceStatus.PRESENT),
            AttendanceRecord(id = 2, studentId = studentId, classId = 1, date = "2026-10-02", status = AttendanceStatus.PRESENT),
            AttendanceRecord(id = 3, studentId = studentId, classId = 1, date = "2026-10-03", status = AttendanceStatus.ABSENT),
            AttendanceRecord(id = 4, studentId = studentId, classId = 1, date = "2026-10-04", status = AttendanceStatus.ABSENT),
            AttendanceRecord(id = 5, studentId = studentId, classId = 1, date = "2026-10-05", status = AttendanceStatus.ABSENT)
        )

        val summary = GradingEngine.calculateAttendanceSummary(studentId, records)
        assertEquals(5, summary.totalDays)
        assertEquals(2, summary.presentCount)
        assertEquals(3, summary.absentCount)
        assertEquals(40.0f, summary.percentage, 0.1f)
        assertTrue(summary.isLowAttendance)
    }

    @Test
    fun calculateReportCard_generatesPassedReportCard() {
        val student = Student(id = 1, studentId = "AML-001", rollNumber = 1, classId = 1, name = "Tanvir Ahmed", gender = "Male", guardianName = "Karim", guardianPhone = "01712", address = "Assim")
        val subjects = listOf(
            Subject(id = 1, name = "Bangla", code = "BAN", totalMarks = 100.0, passMarks = 33.0),
            Subject(id = 2, name = "English", code = "ENG", totalMarks = 100.0, passMarks = 33.0),
            Subject(id = 3, name = "Math", code = "MTH", totalMarks = 100.0, passMarks = 33.0)
        )
        val grades = listOf(
            GradeRecord(id = 1, studentId = 1, subjectId = 1, classId = 1, examName = "Midterm", marksObtained = 85.0),
            GradeRecord(id = 2, studentId = 1, subjectId = 2, classId = 1, examName = "Midterm", marksObtained = 80.0),
            GradeRecord(id = 3, studentId = 1, subjectId = 3, classId = 1, examName = "Midterm", marksObtained = 90.0)
        )
        val attSummary = StudentAttendanceSummary(studentId = 1, totalDays = 10, presentCount = 9, absentCount = 1, lateCount = 0, excusedCount = 0, percentage = 90f)

        val report = GradingEngine.calculateReportCard(
            student = student,
            className = "Class 10 (Science)",
            examName = "Midterm",
            subjects = subjects,
            gradeRecords = grades,
            allStudentsInClass = listOf(student),
            allClassGradesForExam = grades,
            attendanceSummary = attSummary
        )

        assertEquals("PASSED", report.resultStatus)
        assertEquals(5.0, report.gpa, 0.01)
        assertEquals("A+", report.overallGrade)
        assertEquals(255.0, report.totalMarksObtained, 0.01)
        assertEquals(1, report.rankInClass)
    }
}
