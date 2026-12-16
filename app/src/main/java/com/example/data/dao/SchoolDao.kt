package com.example.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.entity.AttendanceRecord
import com.example.data.entity.ClassRoom
import com.example.data.entity.GradeRecord
import com.example.data.entity.Student
import com.example.data.entity.Subject
import kotlinx.coroutines.flow.Flow

@Dao
interface SchoolDao {
    // Classes
    @Query("SELECT * FROM classes ORDER BY gradeLevel ASC, section ASC")
    fun getAllClasses(): Flow<List<ClassRoom>>

    @Query("SELECT * FROM classes WHERE id = :id LIMIT 1")
    suspend fun getClassById(id: Long): ClassRoom?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClass(classRoom: ClassRoom): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClasses(classes: List<ClassRoom>)

    // Students
    @Query("SELECT * FROM students WHERE isActive = 1 ORDER BY rollNumber ASC")
    fun getAllStudents(): Flow<List<Student>>

    @Query("SELECT * FROM students WHERE classId = :classId AND isActive = 1 ORDER BY rollNumber ASC")
    fun getStudentsByClass(classId: Long): Flow<List<Student>>

    @Query("SELECT * FROM students WHERE id = :id LIMIT 1")
    fun getStudentById(id: Long): Flow<Student?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudent(student: Student): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudents(students: List<Student>)

    @Update
    suspend fun updateStudent(student: Student)

    @Delete
    suspend fun deleteStudent(student: Student)

    // Subjects
    @Query("SELECT * FROM subjects ORDER BY name ASC")
    fun getAllSubjects(): Flow<List<Subject>>

    @Query("SELECT * FROM subjects WHERE classId = 0 OR classId = :classId ORDER BY name ASC")
    fun getSubjectsForClass(classId: Long): Flow<List<Subject>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubjects(subjects: List<Subject>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubject(subject: Subject): Long

    // Attendance
    @Query("SELECT * FROM attendance_records WHERE date = :date")
    fun getAttendanceForDate(date: String): Flow<List<AttendanceRecord>>

    @Query("SELECT * FROM attendance_records WHERE classId = :classId AND date = :date")
    fun getAttendanceForClassAndDate(classId: Long, date: String): Flow<List<AttendanceRecord>>

    @Query("SELECT * FROM attendance_records WHERE studentId = :studentId ORDER BY date DESC")
    fun getAttendanceForStudent(studentId: Long): Flow<List<AttendanceRecord>>

    @Query("SELECT * FROM attendance_records ORDER BY date DESC")
    fun getAllAttendance(): Flow<List<AttendanceRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendanceRecord(record: AttendanceRecord): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendanceRecords(records: List<AttendanceRecord>)

    @Query("DELETE FROM attendance_records WHERE classId = :classId AND date = :date")
    suspend fun deleteAttendanceForClassAndDate(classId: Long, date: String)

    // Grades
    @Query("SELECT * FROM grade_records ORDER BY date DESC")
    fun getAllGrades(): Flow<List<GradeRecord>>

    @Query("SELECT * FROM grade_records WHERE studentId = :studentId")
    fun getGradesForStudent(studentId: Long): Flow<List<GradeRecord>>

    @Query("SELECT * FROM grade_records WHERE studentId = :studentId AND examName = :examName")
    fun getGradesForStudentAndExam(studentId: Long, examName: String): Flow<List<GradeRecord>>

    @Query("SELECT * FROM grade_records WHERE classId = :classId AND examName = :examName")
    fun getGradesForClassAndExam(classId: Long, examName: String): Flow<List<GradeRecord>>

    @Query("SELECT * FROM grade_records WHERE examName = :examName AND subjectId = :subjectId")
    fun getGradesForExamAndSubject(examName: String, subjectId: Long): Flow<List<GradeRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGradeRecord(grade: GradeRecord): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGradeRecords(grades: List<GradeRecord>)

    @Delete
    suspend fun deleteGrade(grade: GradeRecord)
}
