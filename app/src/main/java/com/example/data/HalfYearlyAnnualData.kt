package com.example.data

enum class AssessmentTerm(
    val dbExamName: String,
    val titleBangla: String,
    val titleEnglish: String,
    val seasonPeriod: String
) {
    HALF_YEARLY(
        dbExamName = "অর্ধ-বার্ষিক মূল্যায়ন (Half-Yearly)",
        titleBangla = "অর্ধ-বার্ষিক মূল্যায়ন",
        titleEnglish = "Half-Yearly Assessment",
        seasonPeriod = "June – July 2027"
    ),
    ANNUAL(
        dbExamName = "বার্ষিক মূল্যায়ন (Annual)",
        titleBangla = "বার্ষিক মূল্যায়ন",
        titleEnglish = "Annual Assessment",
        seasonPeriod = "November – December 2027"
    )
}

data class AssessmentExamSlot(
    val id: String,
    val term: AssessmentTerm,
    val dateLabel: String,
    val timeLabel: String,
    val subjectBangla: String,
    val subjectEnglish: String,
    val classRange: String,
    val continuousMarks: Int,
    val summativeMarks: Int,
    val totalMarks: Int = continuousMarks + summativeMarks,
    val passMarks: Int = 33
)

object HalfYearlyAnnualRepository {

    val allExamTermOptions: List<String> = listOf(
        AssessmentTerm.HALF_YEARLY.dbExamName,
        AssessmentTerm.ANNUAL.dbExamName,
        "Midterm Examination",
        "Final Examination",
        "1st Term Exam",
        "Monthly Class Test"
    )

    val halfYearlySchedule: List<AssessmentExamSlot> = listOf(
        AssessmentExamSlot("hy_ban", AssessmentTerm.HALF_YEARLY, "Day 1 • 10:00 AM", "3 Hours", "বাংলা ১ম ও ২য় পত্র", "Bangla 1st & 2nd Paper", "Class 6 – 10", 30, 70),
        AssessmentExamSlot("hy_eng", AssessmentTerm.HALF_YEARLY, "Day 2 • 10:00 AM", "3 Hours", "ইংরেজি ১ম ও ২য় পত্র", "English 1st & 2nd Paper", "Class 6 – 10", 30, 70),
        AssessmentExamSlot("hy_math", AssessmentTerm.HALF_YEARLY, "Day 3 • 10:00 AM", "3 Hours", "সাধারণ গণিত", "General Mathematics", "Class 6 – 10", 30, 70),
        AssessmentExamSlot("hy_sci", AssessmentTerm.HALF_YEARLY, "Day 4 • 10:00 AM", "3 Hours", "বিজ্ঞান / পদার্থ / হিসাববিজ্ঞান", "Science / Physics / Accounting", "Class 6 – 10", 30, 70),
        AssessmentExamSlot("hy_bgs", AssessmentTerm.HALF_YEARLY, "Day 5 • 10:00 AM", "3 Hours", "বা.বি.প / ইতিহাস / ব্যবসা উদ্যোগ", "BGS / History / Business Ent.", "Class 6 – 10", 30, 70),
        AssessmentExamSlot("hy_rel", AssessmentTerm.HALF_YEARLY, "Day 6 • 10:00 AM", "2.5 Hours", "ইসলাম ও নৈতিক শিক্ষা / হিন্দু ধর্ম", "Islam / Hindu Religion", "Class 6 – 10", 30, 70),
        AssessmentExamSlot("hy_ict", AssessmentTerm.HALF_YEARLY, "Day 7 • 10:00 AM", "2 Hours", "তথ্য ও যোগাযোগ প্রযুক্তি ও কৃষি", "ICT & Agriculture Studies", "Class 6 – 10", 25, 25, totalMarks = 50, passMarks = 17)
    )

    val annualSchedule: List<AssessmentExamSlot> = listOf(
        AssessmentExamSlot("an_ban", AssessmentTerm.ANNUAL, "Day 1 • 10:00 AM", "3 Hours", "বাংলা ১ম ও ২য় পত্র (চূড়ান্ত)", "Bangla 1st & 2nd Paper (Final)", "Class 6 – 10", 30, 70),
        AssessmentExamSlot("an_eng", AssessmentTerm.ANNUAL, "Day 2 • 10:00 AM", "3 Hours", "ইংরেজি ১ম ও ২য় পত্র (চূড়ান্ত)", "English 1st & 2nd Paper (Final)", "Class 6 – 10", 30, 70),
        AssessmentExamSlot("an_math", AssessmentTerm.ANNUAL, "Day 3 • 10:00 AM", "3 Hours", "সাধারণ গণিত (চূড়ান্ত)", "General Mathematics (Final)", "Class 6 – 10", 30, 70),
        AssessmentExamSlot("an_sci", AssessmentTerm.ANNUAL, "Day 4 • 10:00 AM", "3 Hours", "বিজ্ঞান / রসায়ন / ফিন্যান্স", "Science / Chemistry / Finance", "Class 6 – 10", 30, 70),
        AssessmentExamSlot("an_bgs", AssessmentTerm.ANNUAL, "Day 5 • 10:00 AM", "3 Hours", "বা.বি.প / ভূগোল / পৌরনীতি", "BGS / Geography / Civics", "Class 6 – 10", 30, 70),
        AssessmentExamSlot("an_rel", AssessmentTerm.ANNUAL, "Day 6 • 10:00 AM", "2.5 Hours", "ধর্ম ও নৈতিক শিক্ষা", "Religion & Moral Education", "Class 6 – 10", 30, 70),
        AssessmentExamSlot("an_ict", AssessmentTerm.ANNUAL, "Day 7 • 10:00 AM", "2 Hours", "তথ্য প্রযুক্তি, কৃষি ও ব্যবহারিক", "ICT, Agriculture & Practical", "Class 6 – 10", 25, 25, totalMarks = 50, passMarks = 17)
    )

    fun scheduleForTerm(term: AssessmentTerm): List<AssessmentExamSlot> = when (term) {
        AssessmentTerm.HALF_YEARLY -> halfYearlySchedule
        AssessmentTerm.ANNUAL -> annualSchedule
    }
}
