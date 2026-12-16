package com.example.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SchoolWebResourcesTest {

    @Test
    fun `all 18 requested important links are present with valid https urls`() {
        val links = SchoolWebResourcesRepository.importantLinks
        assertEquals(18, links.size)
        links.forEach { link ->
            assertTrue("${link.id} URL must start with https://", link.url.startsWith("https://"))
            assertTrue(link.titleBangla.isNotBlank())
            assertTrue(link.titleEnglish.isNotBlank())
        }

        val banglaTitles = links.map { it.titleBangla }
        assertTrue(banglaTitles.contains("প্রাথমিক শিক্ষা অধিদপ্তর"))
        assertTrue(banglaTitles.contains("জাতীয় শিক্ষাক্রম ও পাঠ্যপুস্তক বোর্ড"))
        assertTrue(banglaTitles.contains("উপবৃত্তি ডাটা এন্ট্রি"))
        assertTrue(banglaTitles.contains("বাংলাদেশ শিক্ষাতথ্য ও পরিসংখ্যান ব্যুরো (ব্যানবেইস)"))
        assertTrue(banglaTitles.contains("শিক্ষক বাতায়ন"))
        assertTrue(banglaTitles.contains("মুক্তপাঠ"))
        assertTrue(banglaTitles.contains("প্রাথমিক ও গণশিক্ষা মন্ত্রনালয়"))
        assertTrue(banglaTitles.contains("বাংলাদেশ জাতীয় তথ্য বাতায়ন"))
        assertTrue(banglaTitles.contains("বাংলাদেশ কম্পিউটার কাউন্সিল (বিসিসি)"))

        val bdPortal = links.firstOrNull { it.id == "bangladesh_portal" }
        assertEquals("https://bangladesh.gov.bd/", bdPortal?.url)

        val bccPortal = links.firstOrNull { it.id == "bcc" }
        assertEquals("https://bcc.gov.bd/", bccPortal?.url)
    }

    @Test
    fun `official school website section url matches assimhs page 149`() {
        assertEquals(
            "http://assimhs.edu.bd/site-section-list.php?page_id=149",
            SchoolWebResourcesRepository.OFFICIAL_SCHOOL_SECTION_URL
        )
        assertEquals(
            SchoolWebResourcesRepository.OFFICIAL_SCHOOL_SECTION_URL,
            SchoolWebResourcesRepository.officialSchoolWebLink.url
        )
    }

    @Test
    fun `emergency hotlines include national and school numbers`() {
        val numbers = SchoolWebResourcesRepository.emergencyHotlines.map { it.number }
        assertTrue(numbers.contains("01731038694"))
        assertTrue(numbers.contains("999"))
        assertTrue(numbers.contains("333"))
        assertTrue(numbers.contains("1098"))
    }
}
