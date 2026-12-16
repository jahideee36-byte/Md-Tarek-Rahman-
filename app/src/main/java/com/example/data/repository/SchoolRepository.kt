package com.example.data.repository

import com.example.data.dao.SchoolDao
import com.example.data.entity.AttendanceRecord
import com.example.data.entity.AttendanceStatus
import com.example.data.entity.ClassRoom
import com.example.data.entity.GradeRecord
import com.example.data.entity.Student
import com.example.data.entity.Subject
import com.example.domain.GradingEngine
import com.example.domain.StudentAttendanceSummary
import com.example.domain.StudentReportCard
import com.example.domain.StudentWithMetrics
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first

class SchoolRepository(private val schoolDao: SchoolDao) {

    val allClasses: Flow<List<ClassRoom>> = schoolDao.getAllClasses()
    val allStudents: Flow<List<Student>> = schoolDao.getAllStudents()
    val allSubjects: Flow<List<Subject>> = schoolDao.getAllSubjects()
    val allAttendance: Flow<List<AttendanceRecord>> = schoolDao.getAllAttendance()
    val allGrades: Flow<List<GradeRecord>> = schoolDao.getAllGrades()

    fun getStudentsByClass(classId: Long): Flow<List<Student>> {
        return schoolDao.getStudentsByClass(classId)
    }

    fun getSubjectsForClass(classId: Long): Flow<List<Subject>> {
        return schoolDao.getSubjectsForClass(classId)
    }

    fun getAttendanceForDate(date: String): Flow<List<AttendanceRecord>> {
        return schoolDao.getAttendanceForDate(date)
    }

    fun getAttendanceForClassAndDate(classId: Long, date: String): Flow<List<AttendanceRecord>> {
        return schoolDao.getAttendanceForClassAndDate(classId, date)
    }

    fun getAttendanceForStudent(studentId: Long): Flow<List<AttendanceRecord>> {
        return schoolDao.getAttendanceForStudent(studentId)
    }

    fun getGradesForStudent(studentId: Long): Flow<List<GradeRecord>> {
        return schoolDao.getGradesForStudent(studentId)
    }

    fun getGradesForClassAndExam(classId: Long, examName: String): Flow<List<GradeRecord>> {
        return schoolDao.getGradesForClassAndExam(classId, examName)
    }

    suspend fun saveStudent(student: Student): Long {
        return if (student.id == 0L) {
            schoolDao.insertStudent(student)
        } else {
            schoolDao.updateStudent(student)
            student.id
        }
    }

    suspend fun deleteStudent(student: Student) {
        schoolDao.deleteStudent(student)
    }

    suspend fun saveAttendanceRecord(
        studentId: Long,
        classId: Long,
        date: String,
        status: AttendanceStatus,
        remarks: String = ""
    ) {
        val record = AttendanceRecord(
            studentId = studentId,
            classId = classId,
            date = date,
            status = status,
            remarks = remarks,
            timestamp = System.currentTimeMillis()
        )
        schoolDao.insertAttendanceRecord(record)
    }

    suspend fun markAllAttendance(
        students: List<Student>,
        classId: Long,
        date: String,
        status: AttendanceStatus
    ) {
        val records = students.map { student ->
            AttendanceRecord(
                studentId = student.id,
                classId = classId,
                date = date,
                status = status,
                remarks = if (status == AttendanceStatus.PRESENT) "Auto marked" else "",
                timestamp = System.currentTimeMillis()
            )
        }
        schoolDao.insertAttendanceRecords(records)
    }

    suspend fun saveGrade(
        studentId: Long,
        subjectId: Long,
        classId: Long,
        examName: String,
        marksObtained: Double,
        maxMarks: Double = 100.0,
        comments: String = ""
    ): Long {
        val record = GradeRecord(
            studentId = studentId,
            subjectId = subjectId,
            classId = classId,
            examName = examName,
            marksObtained = marksObtained,
            maxMarks = maxMarks,
            comments = comments,
            date = ""
        )
        return schoolDao.insertGradeRecord(record)
    }

    suspend fun saveBatchGrades(grades: List<GradeRecord>) {
        schoolDao.insertGradeRecords(grades)
    }

    // High level combined flow of students with attendance & academic summary
    fun getStudentsWithMetrics(classId: Long?): Flow<List<StudentWithMetrics>> {
        val studentsFlow = if (classId != null && classId != 0L) {
            schoolDao.getStudentsByClass(classId)
        } else {
            schoolDao.getAllStudents()
        }

        return combine(
            studentsFlow,
            schoolDao.getAllClasses(),
            schoolDao.getAllAttendance(),
            schoolDao.getAllGrades()
        ) { students, classes, attendance, grades ->
            val classMap = classes.associateBy { it.id }
            students.map { student ->
                val attendanceSummary = GradingEngine.calculateAttendanceSummary(student.id, attendance)
                val studentGrades = grades.filter { it.studentId == student.id }
                val latestGpa = if (studentGrades.isNotEmpty()) {
                    val points = studentGrades.map {
                        GradingEngine.calculateSubjectResult(
                            Subject(name = "", code = ""),
                            it.marksObtained,
                            it.maxMarks
                        ).gradePoint
                    }
                    val avg = points.average()
                    Math.round(avg * 100.0) / 100.0
                } else null

                val latestGrade = when {
                    latestGpa == null -> null
                    latestGpa >= 5.0 -> "A+"
                    latestGpa >= 4.0 -> "A"
                    latestGpa >= 3.5 -> "A-"
                    latestGpa >= 3.0 -> "B"
                    latestGpa >= 2.0 -> "C"
                    latestGpa >= 1.0 -> "D"
                    else -> "F"
                }

                StudentWithMetrics(
                    student = student,
                    className = classMap[student.classId]?.name ?: "Class ${student.classId}",
                    attendanceSummary = attendanceSummary,
                    latestGpa = latestGpa,
                    latestGrade = latestGrade
                )
            }
        }
    }

    suspend fun generateReportCard(
        studentId: Long,
        examName: String
    ): StudentReportCard? {
        val student = schoolDao.getAllStudents().first().find { it.id == studentId } ?: return null
        val classes = schoolDao.getAllClasses().first()
        val classObj = classes.find { it.id == student.classId }
        val className = classObj?.name ?: "Class ${student.classId}"

        val subjects = schoolDao.getSubjectsForClass(student.classId).first()
        val studentGrades = schoolDao.getGradesForStudentAndExam(studentId, examName).first()
        val allClassStudents = schoolDao.getStudentsByClass(student.classId).first()
        val allClassGrades = schoolDao.getGradesForClassAndExam(student.classId, examName).first()
        val studentAttendance = schoolDao.getAttendanceForStudent(studentId).first()
        val attendanceSummary = GradingEngine.calculateAttendanceSummary(studentId, studentAttendance)

        return GradingEngine.calculateReportCard(
            student = student,
            className = className,
            examName = examName,
            subjects = subjects,
            gradeRecords = studentGrades,
            allStudentsInClass = allClassStudents,
            allClassGradesForExam = allClassGrades,
            attendanceSummary = attendanceSummary
        )
    }
}
