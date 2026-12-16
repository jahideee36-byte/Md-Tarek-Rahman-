package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.dao.SchoolDao
import com.example.data.entity.AttendanceRecord
import com.example.data.entity.AttendanceStatus
import com.example.data.entity.ClassRoom
import com.example.data.entity.GradeRecord
import com.example.data.entity.Student
import com.example.data.entity.Subject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Database(
    entities = [
        ClassRoom::class,
        Student::class,
        Subject::class,
        AttendanceRecord::class,
        GradeRecord::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SchoolDatabase : RoomDatabase() {

    abstract fun schoolDao(): SchoolDao

    companion object {
        @Volatile
        private var INSTANCE: SchoolDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): SchoolDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SchoolDatabase::class.java,
                    "assim_ml_high_school_database"
                )
                    .addCallback(SchoolDatabaseCallback(scope))
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class SchoolDatabaseCallback(
            private val scope: CoroutineScope
        ) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    scope.launch(Dispatchers.IO) {
                        populateInitialData(database.schoolDao())
                    }
                }
            }

            private suspend fun populateInitialData(dao: SchoolDao) {
                // 1. Classes
                val classes = listOf(
                    ClassRoom(id = 1, name = "Class 10 (Science)", gradeLevel = 10, section = "Science", classTeacher = "Md. Rafiqul Islam", roomNumber = "Room 201"),
                    ClassRoom(id = 2, name = "Class 10 (Arts)", gradeLevel = 10, section = "Arts", classTeacher = "Nasima Begum", roomNumber = "Room 202"),
                    ClassRoom(id = 3, name = "Class 9 (Section A)", gradeLevel = 9, section = "A", classTeacher = "Shahidul Alam", roomNumber = "Room 104"),
                    ClassRoom(id = 4, name = "Class 9 (Section B)", gradeLevel = 9, section = "B", classTeacher = "Farzana Akter", roomNumber = "Room 105"),
                    ClassRoom(id = 5, name = "Class 8 (Section A)", gradeLevel = 8, section = "A", classTeacher = "Kamal Hossain", roomNumber = "Room 102")
                )
                dao.insertClasses(classes)

                // 2. Subjects
                val subjects = listOf(
                    Subject(id = 1, name = "Bangla", code = "BAN-101", totalMarks = 100.0, passMarks = 33.0),
                    Subject(id = 2, name = "English", code = "ENG-102", totalMarks = 100.0, passMarks = 33.0),
                    Subject(id = 3, name = "General Mathematics", code = "MATH-103", totalMarks = 100.0, passMarks = 33.0),
                    Subject(id = 4, name = "Higher Mathematics", code = "HM-104", totalMarks = 100.0, passMarks = 33.0),
                    Subject(id = 5, name = "Physics", code = "PHY-105", totalMarks = 100.0, passMarks = 33.0),
                    Subject(id = 6, name = "Chemistry", code = "CHE-106", totalMarks = 100.0, passMarks = 33.0),
                    Subject(id = 7, name = "Biology", code = "BIO-107", totalMarks = 100.0, passMarks = 33.0),
                    Subject(id = 8, name = "ICT", code = "ICT-108", totalMarks = 100.0, passMarks = 33.0),
                    Subject(id = 9, name = "Bangladesh & Global Studies", code = "BGS-109", totalMarks = 100.0, passMarks = 33.0)
                )
                dao.insertSubjects(subjects)

                // 3. Students
                val students = listOf(
                    Student(id = 1, studentId = "AML-26-101", rollNumber = 1, classId = 1, name = "Tanvir Ahmed", gender = "Male", guardianName = "Abdul Karim", guardianPhone = "+880 1712-345678", address = "Assim Bazar, Fulbaria", bloodGroup = "A+"),
                    Student(id = 2, studentId = "AML-26-102", rollNumber = 2, classId = 1, name = "Sadia Sultana", gender = "Female", guardianName = "Dr. Mizanur Rahman", guardianPhone = "+880 1819-234567", address = "Fulbaria Town", bloodGroup = "B+"),
                    Student(id = 3, studentId = "AML-26-103", rollNumber = 3, classId = 1, name = "Mehedi Hasan", gender = "Male", guardianName = "Nurul Huda", guardianPhone = "+880 1911-876543", address = "Bakta, Fulbaria", bloodGroup = "O+"),
                    Student(id = 4, studentId = "AML-26-104", rollNumber = 4, classId = 1, name = "Nusrat Jahan", gender = "Female", guardianName = "Jahangir Alam", guardianPhone = "+880 1715-998877", address = "Assim Road", bloodGroup = "AB+"),
                    Student(id = 5, studentId = "AML-26-105", rollNumber = 5, classId = 1, name = "Arifur Rahman", gender = "Male", guardianName = "Abul Kashem", guardianPhone = "+880 1612-445566", address = "Santoshpur, Assim", bloodGroup = "B-"),
                    Student(id = 6, studentId = "AML-26-106", rollNumber = 6, classId = 1, name = "Tahsin Farhan", gender = "Male", guardianName = "Fazlul Haque", guardianPhone = "+880 1723-112233", address = "Radhakanai, Fulbaria", bloodGroup = "O+"),
                    Student(id = 7, studentId = "AML-26-107", rollNumber = 7, classId = 1, name = "Rifat Hossain", gender = "Male", guardianName = "Serajul Islam", guardianPhone = "+880 1914-776655", address = "Assim Station", bloodGroup = "A-"),

                    Student(id = 8, studentId = "AML-26-201", rollNumber = 1, classId = 2, name = "Mahmudul Hasan", gender = "Male", guardianName = "Anwar Hossain", guardianPhone = "+880 1718-223344", address = "Dapunia, Mymensingh", bloodGroup = "B+"),
                    Student(id = 9, studentId = "AML-26-202", rollNumber = 2, classId = 2, name = "Jannatul Ferdous", gender = "Female", guardianName = "Matiur Rahman", guardianPhone = "+880 1817-665544", address = "Assim Bazar", bloodGroup = "O+"),
                    Student(id = 10, studentId = "AML-26-203", rollNumber = 3, classId = 2, name = "Al-Amin Miah", gender = "Male", guardianName = "Abdul Mannan", guardianPhone = "+880 1729-887766", address = "Kushmail, Fulbaria", bloodGroup = "A+"),

                    Student(id = 11, studentId = "AML-26-301", rollNumber = 1, classId = 3, name = "Anika Tabassum", gender = "Female", guardianName = "Zahirul Islam", guardianPhone = "+880 1711-334455", address = "Assim Village", bloodGroup = "A+"),
                    Student(id = 12, studentId = "AML-26-302", rollNumber = 2, classId = 3, name = "Shakib Al Mahmud", gender = "Male", guardianName = "Golam Mostafa", guardianPhone = "+880 1812-556677", address = "Bhabanipur", bloodGroup = "B+"),
                    Student(id = 13, studentId = "AML-26-303", rollNumber = 3, classId = 3, name = "Fatima Tuj Johra", gender = "Female", guardianName = "Mohammad Ali", guardianPhone = "+880 1913-990011", address = "Fulbaria Gate", bloodGroup = "O-"),
                    Student(id = 14, studentId = "AML-26-304", rollNumber = 4, classId = 3, name = "Rayhan Kabir", gender = "Male", guardianName = "Delwar Hossain", guardianPhone = "+880 1614-223388", address = "Assim Chowrasta", bloodGroup = "AB-"),
                    Student(id = 15, studentId = "AML-26-305", rollNumber = 5, classId = 3, name = "Sumaiya Akter", gender = "Female", guardianName = "Mokbul Hossain", guardianPhone = "+880 1716-445577", address = "Kaladaha", bloodGroup = "B+")
                )
                dao.insertStudents(students)

                // 4. Generate Past Attendance (Last 5 days)
                val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                val calendar = Calendar.getInstance()
                val attendanceRecords = mutableListOf<AttendanceRecord>()

                for (dayOffset in 0..4) {
                    calendar.time = Date()
                    calendar.add(Calendar.DAY_OF_YEAR, -dayOffset)
                    val dateStr = dateFormat.format(calendar.time)

                    students.forEach { s ->
                        // Realistic attendance pattern: most present, few absent or late
                        val status = when {
                            s.id == 5L && dayOffset in 0..2 -> AttendanceStatus.ABSENT // Arifur has low attendance
                            s.id == 5L && dayOffset == 3 -> AttendanceStatus.LATE
                            (s.id + dayOffset) % 11L == 0L -> AttendanceStatus.ABSENT
                            (s.id + dayOffset) % 7L == 0L -> AttendanceStatus.LATE
                            (s.id + dayOffset) % 17L == 0L -> AttendanceStatus.EXCUSED
                            else -> AttendanceStatus.PRESENT
                        }
                        val remarks = when (status) {
                            AttendanceStatus.ABSENT -> if (s.id == 5L) "Medical fever" else "Uninformed"
                            AttendanceStatus.LATE -> "School bus delayed"
                            AttendanceStatus.EXCUSED -> "Family emergency approved"
                            else -> ""
                        }
                        attendanceRecords.add(
                            AttendanceRecord(
                                studentId = s.id,
                                classId = s.classId,
                                date = dateStr,
                                status = status,
                                remarks = remarks,
                                timestamp = calendar.timeInMillis
                            )
                        )
                    }
                }
                dao.insertAttendanceRecords(attendanceRecords)

                // 5. Generate Exam Grades for "Midterm Examination"
                val exam1 = "Midterm Examination"
                val gradeRecords = mutableListOf<GradeRecord>()

                // Science subjects for Class 10 Science (Class 1)
                val class1Subjects = listOf(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L)
                val marksDistribution = mapOf(
                    1L to mapOf(1L to 86.0, 2L to 92.0, 3L to 95.0, 4L to 91.0, 5L to 89.0, 6L to 88.0, 7L to 90.0, 8L to 94.0), // Tanvir (Top)
                    2L to mapOf(1L to 91.0, 2L to 88.0, 3L to 90.0, 4L to 85.0, 5L to 87.0, 6L to 89.0, 7L to 93.0, 8L to 96.0), // Sadia (High)
                    3L to mapOf(1L to 78.0, 2L to 75.0, 3L to 82.0, 4L to 79.0, 5L to 74.0, 6L to 80.0, 7L to 81.0, 8L to 85.0), // Mehedi
                    4L to mapOf(1L to 83.0, 2L to 80.0, 3L to 85.0, 4L to 82.0, 5L to 79.0, 6L to 77.0, 7L to 84.0, 8L to 88.0), // Nusrat
                    5L to mapOf(1L to 55.0, 2L to 48.0, 3L to 38.0, 4L to 28.0, 5L to 42.0, 6L to 35.0, 7L to 49.0, 8L to 60.0), // Arifur (Failing Higher Math)
                    6L to mapOf(1L to 72.0, 2L to 70.0, 3L to 68.0, 4L to 65.0, 5L to 66.0, 6L to 71.0, 7L to 75.0, 8L to 78.0), // Tahsin
                    7L to mapOf(1L to 65.0, 2L to 62.0, 3L to 70.0, 4L to 60.0, 5L to 58.0, 6L to 63.0, 7L to 69.0, 8L to 74.0)  // Rifat
                )

                marksDistribution.forEach { (studentId, subjectMarks) ->
                    subjectMarks.forEach { (subId, mark) ->
                        gradeRecords.add(
                            GradeRecord(
                                studentId = studentId,
                                subjectId = subId,
                                classId = 1,
                                examName = exam1,
                                marksObtained = mark,
                                maxMarks = 100.0,
                                date = "2026-10-10"
                            )
                        )
                    }
                }

                // Add grades for Class 9 Section A
                val class3Students = listOf(11L, 12L, 13L, 14L, 15L)
                val generalSubjects = listOf(1L, 2L, 3L, 8L, 9L)
                class3Students.forEachIndexed { index, studentId ->
                    val baseScore = 75.0 - (index * 4.0)
                    generalSubjects.forEach { subId ->
                        gradeRecords.add(
                            GradeRecord(
                                studentId = studentId,
                                subjectId = subId,
                                classId = 3,
                                examName = exam1,
                                marksObtained = (baseScore + ((subId * 3) % 15)).coerceIn(40.0, 98.0),
                                maxMarks = 100.0,
                                date = "2026-10-10"
                            )
                        )
                    }
                }

                dao.insertGradeRecords(gradeRecords)
            }
        }
    }
}
