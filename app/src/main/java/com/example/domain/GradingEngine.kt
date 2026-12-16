package com.example.domain

import com.example.data.entity.AttendanceRecord
import com.example.data.entity.AttendanceStatus
import com.example.data.entity.GradeRecord
import com.example.data.entity.Student
import com.example.data.entity.Subject

data class SubjectGradeResult(
    val subject: Subject,
    val marksObtained: Double,
    val maxMarks: Double,
    val percentage: Double,
    val letterGrade: String,
    val gradePoint: Double,
    val isPassed: Boolean
)

data class StudentReportCard(
    val student: Student,
    val className: String,
    val examName: String,
    val subjectResults: List<SubjectGradeResult>,
    val totalMarksObtained: Double,
    val totalMaxMarks: Double,
    val overallPercentage: Double,
    val gpa: Double,
    val overallGrade: String,
    val resultStatus: String, // "PASSED" or "FAILED"
    val rankInClass: Int,
    val totalStudentsInClass: Int,
    val attendancePercentage: Float,
    val remarks: String
)

data class StudentAttendanceSummary(
    val studentId: Long,
    val totalDays: Int,
    val presentCount: Int,
    val absentCount: Int,
    val lateCount: Int,
    val excusedCount: Int,
    val percentage: Float
) {
    val isLowAttendance: Boolean get() = totalDays >= 5 && percentage < 75.0f
}

data class StudentWithMetrics(
    val student: Student,
    val className: String,
    val attendanceSummary: StudentAttendanceSummary,
    val latestGpa: Double?,
    val latestGrade: String?
)

data class CombinedEvaluationSummary(
    val student: Student,
    val halfYearlyAverage: Double?,
    val halfYearlyGpa: Double?,
    val annualAverage: Double?,
    val annualGpa: Double?,
    val combinedGpa: Double?,
    val promotionStatus: String // "PROMOTED", "NEEDS REVIEW", "PENDING"
)

object GradingEngine {

    fun calculateSubjectResult(subject: Subject, marksObtained: Double, maxMarks: Double = 100.0): SubjectGradeResult {
        val percentage = if (maxMarks > 0) (marksObtained / maxMarks) * 100.0 else 0.0
        val (letterGrade, gradePoint) = when {
            percentage >= 80.0 -> "A+" to 5.0
            percentage >= 70.0 -> "A" to 4.0
            percentage >= 60.0 -> "A-" to 3.5
            percentage >= 50.0 -> "B" to 3.0
            percentage >= 40.0 -> "C" to 2.0
            percentage >= 33.0 -> "D" to 1.0
            else -> "F" to 0.0
        }
        val isPassed = marksObtained >= subject.passMarks && letterGrade != "F"
        return SubjectGradeResult(
            subject = subject,
            marksObtained = marksObtained,
            maxMarks = maxMarks,
            percentage = percentage,
            letterGrade = letterGrade,
            gradePoint = gradePoint,
            isPassed = isPassed
        )
    }

    fun calculateReportCard(
        student: Student,
        className: String,
        examName: String,
        subjects: List<Subject>,
        gradeRecords: List<GradeRecord>,
        allStudentsInClass: List<Student>,
        allClassGradesForExam: List<GradeRecord>,
        attendanceSummary: StudentAttendanceSummary
    ): StudentReportCard {
        val gradeMap = gradeRecords.associateBy { it.subjectId }
        val subjectResults = subjects.map { subject ->
            val mark = gradeMap[subject.id]?.marksObtained ?: 0.0
            val maxMark = gradeMap[subject.id]?.maxMarks ?: subject.totalMarks
            calculateSubjectResult(subject, mark, maxMark)
        }

        val totalMarksObtained = subjectResults.sumOf { it.marksObtained }
        val totalMaxMarks = subjectResults.sumOf { it.maxMarks }
        val overallPercentage = if (totalMaxMarks > 0) (totalMarksObtained / totalMaxMarks) * 100.0 else 0.0

        val hasFailedSubject = subjectResults.any { !it.isPassed }
        val totalGradePoints = subjectResults.sumOf { it.gradePoint }
        val rawGpa = if (subjectResults.isNotEmpty()) totalGradePoints / subjectResults.size else 0.0

        val finalGpa = if (hasFailedSubject) 0.0 else (Math.round(rawGpa * 100.0) / 100.0)
        val overallGrade = when {
            hasFailedSubject -> "F"
            finalGpa >= 5.0 -> "A+"
            finalGpa >= 4.0 -> "A"
            finalGpa >= 3.5 -> "A-"
            finalGpa >= 3.0 -> "B"
            finalGpa >= 2.0 -> "C"
            finalGpa >= 1.0 -> "D"
            else -> "F"
        }

        val resultStatus = if (hasFailedSubject) "FAILED" else "PASSED"

        // Rank calculation in class
        val studentTotalScores = allStudentsInClass.associate { s ->
            val sGrades = allClassGradesForExam.filter { it.studentId == s.id }
            val total = sGrades.sumOf { it.marksObtained }
            s.id to total
        }
        val sortedScores = studentTotalScores.toList().sortedByDescending { it.second }
        val rank = (sortedScores.indexOfFirst { it.first == student.id } + 1).coerceAtLeast(1)

        val remarks = when {
            hasFailedSubject -> "Needs urgent academic improvement in failed subjects. Consult class teacher."
            finalGpa >= 4.8 -> "Outstanding performance! Exemplary academic discipline."
            finalGpa >= 4.0 -> "Excellent work! Keep maintaining this commendable standard."
            finalGpa >= 3.0 -> "Good effort. Has strong potential for higher achievement."
            else -> "Satisfactory. Additional revision recommended."
        }

        return StudentReportCard(
            student = student,
            className = className,
            examName = examName,
            subjectResults = subjectResults,
            totalMarksObtained = totalMarksObtained,
            totalMaxMarks = totalMaxMarks,
            overallPercentage = overallPercentage,
            gpa = finalGpa,
            overallGrade = overallGrade,
            resultStatus = resultStatus,
            rankInClass = rank,
            totalStudentsInClass = allStudentsInClass.size,
            attendancePercentage = attendanceSummary.percentage,
            remarks = remarks
        )
    }

    fun calculateAttendanceSummary(studentId: Long, records: List<AttendanceRecord>): StudentAttendanceSummary {
        val studentRecords = records.filter { it.studentId == studentId }
        val totalDays = studentRecords.size
        val presentCount = studentRecords.count { it.status == AttendanceStatus.PRESENT }
        val absentCount = studentRecords.count { it.status == AttendanceStatus.ABSENT }
        val lateCount = studentRecords.count { it.status == AttendanceStatus.LATE }
        val excusedCount = studentRecords.count { it.status == AttendanceStatus.EXCUSED }

        val attendedDays = presentCount + (lateCount * 0.8f) // Late counts as 80% credit
        val percentage = if (totalDays > 0) ((attendedDays / totalDays) * 100.0f).coerceIn(0f, 100f) else 100f

        return StudentAttendanceSummary(
            studentId = studentId,
            totalDays = totalDays,
            presentCount = presentCount,
            absentCount = absentCount,
            lateCount = lateCount,
            excusedCount = excusedCount,
            percentage = Math.round(percentage * 10f) / 10f
        )
    }

    fun calculateCombinedEvaluation(
        student: Student,
        halfYearlyGrades: List<GradeRecord>,
        annualGrades: List<GradeRecord>
    ): CombinedEvaluationSummary {
        fun termMetrics(records: List<GradeRecord>): Pair<Double?, Double?> {
            if (records.isEmpty()) return null to null
            val avgMarks = Math.round(records.map { it.marksObtained }.average() * 10.0) / 10.0
            val results = records.map {
                calculateSubjectResult(Subject(name = "", code = ""), it.marksObtained, it.maxMarks)
            }
            val failed = results.any { !it.isPassed }
            val gpa = if (failed) 0.0 else Math.round(results.map { it.gradePoint }.average() * 100.0) / 100.0
            return avgMarks to gpa
        }

        val (hyAvg, hyGpa) = termMetrics(halfYearlyGrades)
        val (anAvg, anGpa) = termMetrics(annualGrades)

        val combinedGpa = when {
            hyGpa != null && anGpa != null -> {
                if (hyGpa == 0.0 || anGpa == 0.0) 0.0
                else Math.round(((hyGpa + anGpa) / 2.0) * 100.0) / 100.0
            }
            anGpa != null -> anGpa
            hyGpa != null -> hyGpa
            else -> null
        }

        val status = when {
            combinedGpa == null -> "PENDING"
            combinedGpa > 0.0 -> "PROMOTED"
            else -> "NEEDS REVIEW"
        }

        return CombinedEvaluationSummary(
            student = student,
            halfYearlyAverage = hyAvg,
            halfYearlyGpa = hyGpa,
            annualAverage = anAvg,
            annualGpa = anGpa,
            combinedGpa = combinedGpa,
            promotionStatus = status
        )
    }
}
