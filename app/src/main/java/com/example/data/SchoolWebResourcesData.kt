package com.example.data

enum class LinkCategory(val title: String) {
    EDUCATION_BOARD("Education & Boards"),
    STUDENT_TEACHER("Student & Teacher Portals"),
    DIGITAL_MEDIA("Literature, News & Tech")
}

data class ImportantPortalLink(
    val id: String,
    val titleBangla: String,
    val titleEnglish: String,
    val url: String,
    val category: LinkCategory
)

data class EmergencyHotlineItem(
    val id: String,
    val number: String,
    val titleBangla: String,
    val titleEnglish: String,
    val description: String,
    val isSchoolDirect: Boolean = false
)

object SchoolWebResourcesRepository {

    const val OFFICIAL_SCHOOL_SECTION_URL = "http://assimhs.edu.bd/site-section-list.php?page_id=149"

    val officialSchoolWebLink = ImportantPortalLink(
        id = "assimhs_official",
        titleBangla = "আছিম বহুমূখী উচ্চ বিদ্যালয় ওয়েব পোর্টাল",
        titleEnglish = "Assim M/L High School Official Website (page_id=149)",
        url = OFFICIAL_SCHOOL_SECTION_URL,
        category = LinkCategory.STUDENT_TEACHER
    )

    val importantLinks: List<ImportantPortalLink> = listOf(
        ImportantPortalLink(
            id = "dpe",
            titleBangla = "প্রাথমিক শিক্ষা অধিদপ্তর",
            titleEnglish = "Directorate of Primary Education (DPE)",
            url = "https://www.dpe.gov.bd",
            category = LinkCategory.EDUCATION_BOARD
        ),
        ImportantPortalLink(
            id = "student_profile",
            titleBangla = "ছাত্র প্রোফাইল",
            titleEnglish = "Student Profile (CRVS / EMIS)",
            url = "https://crvs.emis.gov.bd",
            category = LinkCategory.STUDENT_TEACHER
        ),
        ImportantPortalLink(
            id = "dme",
            titleBangla = "মাদ্রাসা শিক্ষা অধিদপ্তর",
            titleEnglish = "Directorate of Madrasah Education",
            url = "https://dme.gov.bd",
            category = LinkCategory.EDUCATION_BOARD
        ),
        ImportantPortalLink(
            id = "sec_student_profile",
            titleBangla = "মাধ্যমিক ছাত্র প্রোফাইল",
            titleEnglish = "Secondary Student Profile & HSP",
            url = "https://hsp.pmeat.gov.bd",
            category = LinkCategory.STUDENT_TEACHER
        ),
        ImportantPortalLink(
            id = "bmeb",
            titleBangla = "বাংলাদেশ মাদ্রাসা শিক্ষা বোর্ড",
            titleEnglish = "Bangladesh Madrasah Education Board",
            url = "https://bmeb.gov.bd",
            category = LinkCategory.EDUCATION_BOARD
        ),
        ImportantPortalLink(
            id = "nctb",
            titleBangla = "জাতীয় শিক্ষাক্রম ও পাঠ্যপুস্তক বোর্ড",
            titleEnglish = "National Curriculum & Textbook Board (NCTB)",
            url = "https://nctb.gov.bd",
            category = LinkCategory.EDUCATION_BOARD
        ),
        ImportantPortalLink(
            id = "shed",
            titleBangla = "মাধ্যমিক ও উচ্চ শিক্ষা বিভাগ",
            titleEnglish = "Secondary and Higher Education Division",
            url = "https://shed.gov.bd",
            category = LinkCategory.EDUCATION_BOARD
        ),
        ImportantPortalLink(
            id = "stipend_entry",
            titleBangla = "উপবৃত্তি ডাটা এন্ট্রি",
            titleEnglish = "Stipend Data Entry (HSP-MIS)",
            url = "https://hsp.pmeat.gov.bd/HSP-MIS/login",
            category = LinkCategory.STUDENT_TEACHER
        ),
        ImportantPortalLink(
            id = "banbeis",
            titleBangla = "বাংলাদেশ শিক্ষাতথ্য ও পরিসংখ্যান ব্যুরো (ব্যানবেইস)",
            titleEnglish = "BANBEIS Education Statistics",
            url = "https://banbeis.gov.bd",
            category = LinkCategory.EDUCATION_BOARD
        ),
        ImportantPortalLink(
            id = "bangladesh_portal",
            titleBangla = "বাংলাদেশ জাতীয় তথ্য বাতায়ন",
            titleEnglish = "Bangladesh National Portal",
            url = "https://bangladesh.gov.bd/",
            category = LinkCategory.STUDENT_TEACHER
        ),
        ImportantPortalLink(
            id = "teachers_portal",
            titleBangla = "শিক্ষক বাতায়ন",
            titleEnglish = "Teachers Portal (Shikkhok Batayon)",
            url = "https://www.teachers.gov.bd",
            category = LinkCategory.STUDENT_TEACHER
        ),
        ImportantPortalLink(
            id = "newspapers",
            titleBangla = "বাংলাদেশের জাতীয় পত্রিকাসমূহ",
            titleEnglish = "National Newspapers of Bangladesh",
            url = "https://www.allbanglanewspaperlist.com",
            category = LinkCategory.DIGITAL_MEDIA
        ),
        ImportantPortalLink(
            id = "dainik_shiksha",
            titleBangla = "দৈনিক শিক্ষা",
            titleEnglish = "Dainik Shiksha Education News",
            url = "https://www.dainikshiksha.com",
            category = LinkCategory.DIGITAL_MEDIA
        ),
        ImportantPortalLink(
            id = "bangla_academy",
            titleBangla = "বাংলা একাডেমি",
            titleEnglish = "Bangla Academy",
            url = "https://banglaacademy.gov.bd",
            category = LinkCategory.DIGITAL_MEDIA
        ),
        ImportantPortalLink(
            id = "ekushey_boimela",
            titleBangla = "অমর একুশে বই মেলা",
            titleEnglish = "Amar Ekushey Book Fair",
            url = "https://banglaacademy.gov.bd",
            category = LinkCategory.DIGITAL_MEDIA
        ),
        ImportantPortalLink(
            id = "bcc",
            titleBangla = "বাংলাদেশ কম্পিউটার কাউন্সিল (বিসিসি)",
            titleEnglish = "Bangladesh Computer Council (BCC)",
            url = "https://bcc.gov.bd/",
            category = LinkCategory.DIGITAL_MEDIA
        ),
        ImportantPortalLink(
            id = "muktopaath",
            titleBangla = "মুক্তপাঠ",
            titleEnglish = "Muktopaath E-Learning Platform",
            url = "https://www.muktopaath.gov.bd",
            category = LinkCategory.STUDENT_TEACHER
        ),
        ImportantPortalLink(
            id = "mopme",
            titleBangla = "প্রাথমিক ও গণশিক্ষা মন্ত্রনালয়",
            titleEnglish = "Ministry of Primary & Mass Education",
            url = "https://mopme.gov.bd",
            category = LinkCategory.EDUCATION_BOARD
        )
    )

    val emergencyHotlines: List<EmergencyHotlineItem> = listOf(
        EmergencyHotlineItem(
            id = "school_office",
            number = "01731038694",
            titleBangla = "আছিম বহুমূখী উচ্চ বিদ্যালয় অফিস",
            titleEnglish = "School Office & Headmaster Hotline",
            description = "Direct campus office & emergency contact",
            isSchoolDirect = true
        ),
        EmergencyHotlineItem(
            id = "national_999",
            number = "999",
            titleBangla = "জাতীয় জরুরি সেবা",
            titleEnglish = "National Emergency Service (Police/Fire/Ambulance)",
            description = "24/7 Toll-Free National Emergency"
        ),
        EmergencyHotlineItem(
            id = "govt_333",
            number = "333",
            titleBangla = "সরকারি তথ্য ও সেবা",
            titleEnglish = "National Information & Govt. Helpline",
            description = "Citizen & educational public service info"
        ),
        EmergencyHotlineItem(
            id = "child_1098",
            number = "1098",
            titleBangla = "শিশু সহায়তা হটলাইন",
            titleEnglish = "Child Helpline Bangladesh",
            description = "Student & child safety emergency assistance"
        ),
        EmergencyHotlineItem(
            id = "women_child_109",
            number = "109",
            titleBangla = "নারী ও শিশু নির্যাতন প্রতিরোধ",
            titleEnglish = "Women & Children Protection Helpline",
            description = "24/7 confidential emergency support"
        ),
        EmergencyHotlineItem(
            id = "health_16263",
            number = "16263",
            titleBangla = "স্বাস্থ্য বাতায়ন",
            titleEnglish = "Shastho Batayon (Health Care)",
            description = "24/7 medical advice & emergency health support"
        ),
        EmergencyHotlineItem(
            id = "acc_106",
            number = "106",
            titleBangla = "দুদক হটলাইন",
            titleEnglish = "Anti-Corruption Commission (ACC)",
            description = "Report public service irregularities"
        )
    )
}
