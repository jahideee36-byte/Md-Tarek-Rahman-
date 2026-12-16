package com.example.data

enum class RoutineClassLevel(
    val grade: Int,
    val title: String,
    val banglaTitle: String
) {
    CLASS_6(6, "Class 6", "৬ষ্ঠ শ্রেণি"),
    CLASS_7(7, "Class 7", "৭ম শ্রেণি"),
    CLASS_8(8, "Class 8", "৮ম শ্রেণি"),
    CLASS_9(9, "Class 9", "৯ম শ্রেণি"),
    CLASS_10(10, "Class 10", "১০ম শ্রেণি")
}

data class RoutinePeriodSlot(
    val periodNumber: Int, // 0 = Assembly, 1..4, 99 = Break, 5..7
    val periodLabel: String,
    val banglaPeriod: String,
    val timeRange: String,
    val isBreakOrAssembly: Boolean = false
)

data class RoutineEntry(
    val classLevel: RoutineClassLevel,
    val periodNumber: Int,
    val subject: String,
    val banglaSubject: String,
    val daysNote: String,
    val teacherName: String,
    val teacherRole: String
)

object ClassRoutineRepository2027 {

    val periods: List<RoutinePeriodSlot> = listOf(
        RoutinePeriodSlot(0, "Assembly", "সমাবেশ", "09:45 - 10:00", isBreakOrAssembly = true),
        RoutinePeriodSlot(1, "1st Period", "১ম পিরিয়ড", "10:00 - 10:50"),
        RoutinePeriodSlot(2, "2nd Period", "২য় পিরিয়ড", "10:50 - 11:35"),
        RoutinePeriodSlot(3, "3rd Period", "৩য় পিরিয়ড", "11:35 - 12:20"),
        RoutinePeriodSlot(4, "4th Period", "৪র্থ পিরিয়ড", "12:20 - 01:05"),
        RoutinePeriodSlot(99, "Tiffin Break", "বিরতি", "01:05 - 02:00", isBreakOrAssembly = true),
        RoutinePeriodSlot(5, "5th Period", "৫ম পিরিয়ড", "02:00 - 02:40"),
        RoutinePeriodSlot(6, "6th Period", "৬ষ্ঠ পিরিয়ড", "02:40 - 03:20"),
        RoutinePeriodSlot(7, "7th Period", "৭ম পিরিয়ড", "03:20 - 04:00")
    )

    val allEntries: List<RoutineEntry> = listOf(
        // ==================== CLASS 6 (৬ষ্ঠ শ্রেণি) ====================
        RoutineEntry(
            classLevel = RoutineClassLevel.CLASS_6,
            periodNumber = 1,
            subject = "Bangla 1st & 2nd Paper",
            banglaSubject = "বাংলা ১ম/২য় পত্র",
            daysNote = "3 + 2 Days",
            teacherName = "Janab Babu Giridhari Bhowmik",
            teacherRole = "Asst. Teacher"
        ),
        RoutineEntry(
            classLevel = RoutineClassLevel.CLASS_6,
            periodNumber = 2,
            subject = "English 1st & 2nd Paper",
            banglaSubject = "ইংরেজি ১ম/২য় পত্র",
            daysNote = "3 + 2 Days",
            teacherName = "Mrs. Shahana Akter",
            teacherRole = "Asst. Teacher"
        ),
        RoutineEntry(
            classLevel = RoutineClassLevel.CLASS_6,
            periodNumber = 3,
            subject = "Mathematics",
            banglaSubject = "গণিত",
            daysNote = "5 Days",
            teacherName = "Janab Md. Nezam Uddin",
            teacherRole = "Asst. Teacher"
        ),
        RoutineEntry(
            classLevel = RoutineClassLevel.CLASS_6,
            periodNumber = 4,
            subject = "Science",
            banglaSubject = "বিজ্ঞান",
            daysNote = "5 Days",
            teacherName = "Mrs. Sabitri Rani Pandit",
            teacherRole = "Asst. Teacher"
        ),
        RoutineEntry(
            classLevel = RoutineClassLevel.CLASS_6,
            periodNumber = 5,
            subject = "Bangladesh & Global Studies (BGS)",
            banglaSubject = "বা.বি.প",
            daysNote = "3 Days",
            teacherName = "Janab Babu Ratan Das",
            teacherRole = "Asst. Teacher (Non-MPO)"
        ),
        RoutineEntry(
            classLevel = RoutineClassLevel.CLASS_6,
            periodNumber = 5,
            subject = "Agriculture Studies",
            banglaSubject = "কৃষি শিক্ষা",
            daysNote = "Last 2 Days",
            teacherName = "Janab Babu Giridhari Bhowmik",
            teacherRole = "Asst. Teacher"
        ),
        RoutineEntry(
            classLevel = RoutineClassLevel.CLASS_6,
            periodNumber = 6,
            subject = "Islam & Moral Ed. / ICT",
            banglaSubject = "ইসলাম ধর্ম (৩) ও তথ্য (২)",
            daysNote = "3 + 2 Days",
            teacherName = "Janab Md. Belal Hossain",
            teacherRole = "Asst. Teacher"
        ),
        RoutineEntry(
            classLevel = RoutineClassLevel.CLASS_6,
            periodNumber = 6,
            subject = "Hindu Religion",
            banglaSubject = "হিন্দু ধর্ম",
            daysNote = "3 Days",
            teacherName = "Mrs. Sabitri Rani Pandit",
            teacherRole = "Asst. Teacher"
        ),
        RoutineEntry(
            classLevel = RoutineClassLevel.CLASS_6,
            periodNumber = 7,
            subject = "Co-curricular Activities",
            banglaSubject = "সহপাঠ্যক্রমিক",
            daysNote = "3 Days (Ratan) / 2 Days (Giridhari)",
            teacherName = "Janab Babu Ratan Das & Giridhari Bhowmik",
            teacherRole = "Asst. Teachers"
        ),

        // ==================== CLASS 7 (৭ম শ্রেণি) ====================
        RoutineEntry(
            classLevel = RoutineClassLevel.CLASS_7,
            periodNumber = 1,
            subject = "Mathematics",
            banglaSubject = "গণিত",
            daysNote = "5 Days",
            teacherName = "Janab Md. Nezam Uddin",
            teacherRole = "Asst. Teacher"
        ),
        RoutineEntry(
            classLevel = RoutineClassLevel.CLASS_7,
            periodNumber = 2,
            subject = "Science",
            banglaSubject = "বিজ্ঞান",
            daysNote = "5 Days",
            teacherName = "Mrs. Sabitri Rani Pandit",
            teacherRole = "Asst. Teacher"
        ),
        RoutineEntry(
            classLevel = RoutineClassLevel.CLASS_7,
            periodNumber = 3,
            subject = "English 1st & 2nd Paper",
            banglaSubject = "ইংরেজি ১ম ও ২য় পত্র",
            daysNote = "3 + 2 Days",
            teacherName = "Janab Amir Hossain",
            teacherRole = "Asst. Teacher"
        ),
        RoutineEntry(
            classLevel = RoutineClassLevel.CLASS_7,
            periodNumber = 4,
            subject = "Islam & Moral Education",
            banglaSubject = "ইসলাম ধর্ম",
            daysNote = "3 Days",
            teacherName = "Janab Md. Belal Hossain",
            teacherRole = "Asst. Teacher"
        ),
        RoutineEntry(
            classLevel = RoutineClassLevel.CLASS_7,
            periodNumber = 4,
            subject = "Agriculture / Physical Ed. & Hindu Religion",
            banglaSubject = "কৃষি/শারী (২ দিন) ও হিন্দু ধর্ম (৩)",
            daysNote = "2 + 3 Days",
            teacherName = "Janab Babu Ratan Das",
            teacherRole = "Asst. Teacher (Non-MPO)"
        ),
        RoutineEntry(
            classLevel = RoutineClassLevel.CLASS_7,
            periodNumber = 5,
            subject = "Bangla 1st & 2nd Paper",
            banglaSubject = "বাংলা ১ম, ২য় পত্র",
            daysNote = "3 + 2 Days",
            teacherName = "Mrs. Shahana Akter",
            teacherRole = "Asst. Teacher"
        ),
        RoutineEntry(
            classLevel = RoutineClassLevel.CLASS_7,
            periodNumber = 6,
            subject = "Bangladesh & Global Studies (BGS)",
            banglaSubject = "বাংলাদেশ ও বি.প",
            daysNote = "First 3 Days",
            teacherName = "Janab Abu Sufian",
            teacherRole = "Headmaster"
        ),
        RoutineEntry(
            classLevel = RoutineClassLevel.CLASS_7,
            periodNumber = 6,
            subject = "ICT (Information & Comm. Tech)",
            banglaSubject = "তথ্য ও যোগাযোগ প্রযুক্তি",
            daysNote = "2 Days",
            teacherName = "Janab Babu Giridhari Bhowmik",
            teacherRole = "Asst. Teacher"
        ),
        RoutineEntry(
            classLevel = RoutineClassLevel.CLASS_7,
            periodNumber = 7,
            subject = "Co-curricular Activities",
            banglaSubject = "সহপাঠ্যক্রমিক",
            daysNote = "First 3 Days (Amir) / Last 2 Days (Shahana)",
            teacherName = "Janab Amir Hossain & Mrs. Shahana Akter",
            teacherRole = "Asst. Teachers"
        ),

        // ==================== CLASS 8 (৮ম শ্রেণি) ====================
        RoutineEntry(
            classLevel = RoutineClassLevel.CLASS_8,
            periodNumber = 1,
            subject = "Mathematics",
            banglaSubject = "গণিত",
            daysNote = "5 Days",
            teacherName = "Janab Amir Hossain",
            teacherRole = "Asst. Teacher"
        ),
        RoutineEntry(
            classLevel = RoutineClassLevel.CLASS_8,
            periodNumber = 2,
            subject = "Islam & Moral Education",
            banglaSubject = "ইসলাম ধর্ম",
            daysNote = "3 Days",
            teacherName = "Janab Md. Belal Hossain",
            teacherRole = "Asst. Teacher"
        ),
        RoutineEntry(
            classLevel = RoutineClassLevel.CLASS_8,
            periodNumber = 2,
            subject = "Hindu Religion",
            banglaSubject = "হিন্দু ধর্ম",
            daysNote = "3 Days",
            teacherName = "Janab Babu Ratan Das",
            teacherRole = "Asst. Teacher (Non-MPO)"
        ),
        RoutineEntry(
            classLevel = RoutineClassLevel.CLASS_8,
            periodNumber = 2,
            subject = "Bangladesh & Global Studies (BGS)",
            banglaSubject = "বা.বি.প",
            daysNote = "Last 2 Days",
            teacherName = "Janab Md. Shahjahan",
            teacherRole = "Asst. Teacher"
        ),
        RoutineEntry(
            classLevel = RoutineClassLevel.CLASS_8,
            periodNumber = 3,
            subject = "Bangla 1st & 2nd Paper",
            banglaSubject = "বাংলা ১ম/২য় পত্র",
            daysNote = "3 + 2 Days",
            teacherName = "Janab Babu Ratan Das",
            teacherRole = "Asst. Teacher (Non-MPO)"
        ),
        RoutineEntry(
            classLevel = RoutineClassLevel.CLASS_8,
            periodNumber = 4,
            subject = "Science",
            banglaSubject = "বিজ্ঞান",
            daysNote = "5 Days",
            teacherName = "Mrs. Shahana Akter",
            teacherRole = "Asst. Teacher"
        ),
        RoutineEntry(
            classLevel = RoutineClassLevel.CLASS_8,
            periodNumber = 5,
            subject = "English 1st Paper",
            banglaSubject = "ইংরেজি ১ম পত্র",
            daysNote = "Last 3 Days",
            teacherName = "Janab Amir Hossain",
            teacherRole = "Asst. Teacher"
        ),
        RoutineEntry(
            classLevel = RoutineClassLevel.CLASS_8,
            periodNumber = 5,
            subject = "Bangladesh & Global Studies (BGS)",
            banglaSubject = "বা.বি.প",
            daysNote = "First 2 Days",
            teacherName = "Janab Md. Nezam Uddin",
            teacherRole = "Asst. Teacher"
        ),
        RoutineEntry(
            classLevel = RoutineClassLevel.CLASS_8,
            periodNumber = 6,
            subject = "English 2nd Paper",
            banglaSubject = "ইংরেজি ২য় পত্র",
            daysNote = "First 2 Days",
            teacherName = "Janab Abul Kalam Azad",
            teacherRole = "Asst. Teacher (Non-MPO)"
        ),
        RoutineEntry(
            classLevel = RoutineClassLevel.CLASS_8,
            periodNumber = 6,
            subject = "ICT & Physical Ed. / Agriculture",
            banglaSubject = "তথ্য (শেষ ২ দিন) ও শা/কৃষি (১ দিন)",
            daysNote = "2 + 1 Days",
            teacherName = "Janab Babu Giridhari Bhowmik",
            teacherRole = "Asst. Teacher"
        ),
        RoutineEntry(
            classLevel = RoutineClassLevel.CLASS_8,
            periodNumber = 7,
            subject = "Co-curricular Activities",
            banglaSubject = "সহপাঠ্যক্রমিক",
            daysNote = "Weekly Schedule",
            teacherName = "Janab Md. Belal Hossain",
            teacherRole = "Asst. Teacher"
        ),

        // ==================== CLASS 9 (৯ম শ্রেণি) ====================
        RoutineEntry(
            classLevel = RoutineClassLevel.CLASS_9,
            periodNumber = 1,
            subject = "English 1st & 2nd Paper",
            banglaSubject = "ইংরেজি ১ম, ২য় পত্র",
            daysNote = "3 + 2 Days",
            teacherName = "Janab Babu Ratan Das",
            teacherRole = "Asst. Teacher (Non-MPO)"
        ),
        RoutineEntry(
            classLevel = RoutineClassLevel.CLASS_9,
            periodNumber = 2,
            subject = "Bangla 1st & 2nd Paper",
            banglaSubject = "বাংলা ১ম/২য় পত্র",
            daysNote = "3 + 2 Days",
            teacherName = "Janab Babu Giridhari Bhowmik",
            teacherRole = "Asst. Teacher"
        ),
        RoutineEntry(
            classLevel = RoutineClassLevel.CLASS_9,
            periodNumber = 3,
            subject = "Mathematics",
            banglaSubject = "গণিত",
            daysNote = "5 Days",
            teacherName = "Janab Md. Shahjahan",
            teacherRole = "Asst. Teacher"
        ),
        RoutineEntry(
            classLevel = RoutineClassLevel.CLASS_9,
            periodNumber = 4,
            subject = "Geography",
            banglaSubject = "ভূ-গোল",
            daysNote = "First 3 Days",
            teacherName = "Janab Abul Kalam Azad",
            teacherRole = "Asst. Teacher (Non-MPO)"
        ),
        RoutineEntry(
            classLevel = RoutineClassLevel.CLASS_9,
            periodNumber = 4,
            subject = "Accounting 1st",
            banglaSubject = "হিসাব বি. ১ম",
            daysNote = "3 Days",
            teacherName = "Janab Amir Hossain",
            teacherRole = "Asst. Teacher"
        ),
        RoutineEntry(
            classLevel = RoutineClassLevel.CLASS_9,
            periodNumber = 4,
            subject = "Islam & Moral Education",
            banglaSubject = "ইসলাম ধর্ম",
            daysNote = "2 Days",
            teacherName = "Janab Md. Belal Hossain",
            teacherRole = "Asst. Teacher"
        ),
        RoutineEntry(
            classLevel = RoutineClassLevel.CLASS_9,
            periodNumber = 5,
            subject = "Agriculture, ICT & Physical/Career Ed.",
            banglaSubject = "কৃষি, তথ্য, শারীর/কারি.",
            daysNote = "3 + 1 + 1 Days",
            teacherName = "Mrs. Sabitri Rani Pandit",
            teacherRole = "Asst. Teacher"
        ),
        RoutineEntry(
            classLevel = RoutineClassLevel.CLASS_9,
            periodNumber = 6,
            subject = "History",
            banglaSubject = "ইতিহাস",
            daysNote = "First 3 Days",
            teacherName = "Mrs. Shahana Akter",
            teacherRole = "Asst. Teacher"
        ),
        RoutineEntry(
            classLevel = RoutineClassLevel.CLASS_9,
            periodNumber = 6,
            subject = "Business Entrepreneurship",
            banglaSubject = "ব্যবসা উদ্যোগ",
            daysNote = "3 Days",
            teacherName = "Janab Amir Hossain",
            teacherRole = "Asst. Teacher"
        ),
        RoutineEntry(
            classLevel = RoutineClassLevel.CLASS_9,
            periodNumber = 6,
            subject = "Civics & Finance",
            banglaSubject = "পৌরনীতি ও ফিন্যান্স",
            daysNote = "Last 2 Days",
            teacherName = "Abul Kalam Azad & Md. Nezam Uddin",
            teacherRole = "Asst. Teachers"
        ),
        RoutineEntry(
            classLevel = RoutineClassLevel.CLASS_9,
            periodNumber = 7,
            subject = "Science",
            banglaSubject = "বিজ্ঞান",
            daysNote = "5 Days",
            teacherName = "Janab Md. Shahjahan",
            teacherRole = "Asst. Teacher"
        ),

        // ==================== CLASS 10 (১০ম শ্রেণি) ====================
        RoutineEntry(
            classLevel = RoutineClassLevel.CLASS_10,
            periodNumber = 1,
            subject = "Mathematics",
            banglaSubject = "গণিত",
            daysNote = "5 Days",
            teacherName = "Janab Md. Shahjahan",
            teacherRole = "Asst. Teacher"
        ),
        RoutineEntry(
            classLevel = RoutineClassLevel.CLASS_10,
            periodNumber = 2,
            subject = "English 1st Paper",
            banglaSubject = "ইংরেজি ১ম পত্র",
            daysNote = "5 Days",
            teacherName = "Janab Abul Kalam Azad",
            teacherRole = "Asst. Teacher (Non-MPO)"
        ),
        RoutineEntry(
            classLevel = RoutineClassLevel.CLASS_10,
            periodNumber = 2,
            subject = "Finance & Banking / Islam Ed.",
            banglaSubject = "ফিন্যান্স (৩ দিন) ও ইসলাম (২)",
            daysNote = "3 + 2 Days",
            teacherName = "Md. Nezam Uddin & Md. Belal Hossain",
            teacherRole = "Asst. Teachers"
        ),
        RoutineEntry(
            classLevel = RoutineClassLevel.CLASS_10,
            periodNumber = 3,
            subject = "English 2nd Paper",
            banglaSubject = "ইংরেজি ২য় পত্র",
            daysNote = "5 Days",
            teacherName = "Janab Abu Sufian",
            teacherRole = "Headmaster"
        ),
        RoutineEntry(
            classLevel = RoutineClassLevel.CLASS_10,
            periodNumber = 4,
            subject = "Bangla 1st & 2nd Paper",
            banglaSubject = "বাংলা ১ম/২য় পত্র",
            daysNote = "3 + 2 Days",
            teacherName = "Janab Babu Giridhari Bhowmik",
            teacherRole = "Asst. Teacher"
        ),
        RoutineEntry(
            classLevel = RoutineClassLevel.CLASS_10,
            periodNumber = 5,
            subject = "Science",
            banglaSubject = "বিজ্ঞান",
            daysNote = "5 Days",
            teacherName = "Janab Md. Shahjahan",
            teacherRole = "Asst. Teacher"
        ),
        RoutineEntry(
            classLevel = RoutineClassLevel.CLASS_10,
            periodNumber = 6,
            subject = "Accounting 1st & Business Ent.",
            banglaSubject = "হিসাব বি. ১ম (৩ দিন) ও ব্যবসা (২)",
            daysNote = "3 + 2 Days",
            teacherName = "Md. Nezam Uddin & Amir Hossain",
            teacherRole = "Asst. Teachers"
        ),
        RoutineEntry(
            classLevel = RoutineClassLevel.CLASS_10,
            periodNumber = 6,
            subject = "History & Geography",
            banglaSubject = "ইতিহাস ও ভূগোল",
            daysNote = "3 + 2 Days",
            teacherName = "Janab Babu Ratan Das",
            teacherRole = "Asst. Teacher (Non-MPO)"
        ),
        RoutineEntry(
            classLevel = RoutineClassLevel.CLASS_10,
            periodNumber = 7,
            subject = "Civics / Finance & Banking",
            banglaSubject = "পৌরনীতি (শেষ ২) ও ফিন্যান্স (শেষ ২)",
            daysNote = "Last 2 Days",
            teacherName = "Abul Kalam Azad & Md. Nezam Uddin",
            teacherRole = "Asst. Teachers"
        ),
        RoutineEntry(
            classLevel = RoutineClassLevel.CLASS_10,
            periodNumber = 7,
            subject = "Agriculture, ICT & Physical Ed.",
            banglaSubject = "কৃষি-২ / তথ্য / শারী-১",
            daysNote = "2 + 1 + 1 Days",
            teacherName = "Mrs. Shahana Akter",
            teacherRole = "Asst. Teacher"
        )
    )

    fun entriesForClass(classLevel: RoutineClassLevel): List<RoutineEntry> =
        allEntries.filter { it.classLevel == classLevel }

    fun allTeachers(): List<String> =
        allEntries.map { it.teacherName }.distinct().sorted()

    fun entriesForTeacher(teacherName: String): List<RoutineEntry> =
        allEntries.filter { it.teacherName == teacherName }
}
