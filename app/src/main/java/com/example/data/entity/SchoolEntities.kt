package com.example.data.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

enum class AttendanceStatus {
    PRESENT,
    ABSENT,
    LATE,
    EXCUSED
}

@Entity(tableName = "classes")
data class ClassRoom(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,             // e.g. "Class 10 (Science)", "Class 9 (Section A)"
    val gradeLevel: Int,          // 6, 7, 8, 9, 10
    val section: String,          // "A", "B", "Science", "Commerce", "Arts"
    val classTeacher: String,     // e.g. "Mr. Rafiqul Islam"
    val roomNumber: String        // "Room 201"
)

@Entity(
    tableName = "students",
    indices = [
        Index(value = ["classId"]),
        Index(value = ["studentId"], unique = true)
    ]
)
data class Student(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentId: String,        // e.g. "AML-2026-001"
    val rollNumber: Int,          // 1, 2, 3...
    val classId: Long,
    val name: String,
    val gender: String,           // "Male", "Female"
    val guardianName: String,
    val guardianPhone: String,
    val address: String,
    val bloodGroup: String = "O+",
    val isActive: Boolean = true
)

@Entity(
    tableName = "subjects",
    indices = [Index(value = ["classId"])]
)
data class Subject(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,             // e.g. "Bangla", "English", "Mathematics", "Science"
    val code: String,             // e.g. "BAN-101", "ENG-102", "MATH-103"
    val classId: Long = 0,        // 0 if applicable to all, or specific classId
    val totalMarks: Double = 100.0,
    val passMarks: Double = 33.0
)

@Entity(
    tableName = "attendance_records",
    indices = [
        Index(value = ["studentId", "date"], unique = true),
        Index(value = ["classId", "date"]),
        Index(value = ["date"])
    ]
)
data class AttendanceRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentId: Long,
    val classId: Long,
    val date: String,             // "YYYY-MM-DD"
    val status: AttendanceStatus,
    val remarks: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "grade_records",
    indices = [
        Index(value = ["studentId", "subjectId", "examName"], unique = true),
        Index(value = ["classId", "examName"]),
        Index(value = ["studentId"])
    ]
)
data class GradeRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentId: Long,
    val subjectId: Long,
    val classId: Long,
    val examName: String,         // e.g. "Final Examination", "Midterm Examination", "1st Term"
    val marksObtained: Double,
    val maxMarks: Double = 100.0,
    val comments: String = "",
    val date: String = ""
)
