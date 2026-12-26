package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.preferences.AuthActionResult
import com.example.data.preferences.PortalAuthRepository
import com.example.data.preferences.PortalRole
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Assim M/L High", appName)
  }

  @Test
  fun `help resources for Tarek are present`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    assertEquals("Tarek", context.getString(R.string.help_tarek_name))
    assertEquals("Ami Tarek, apnake ki help korte pari?", context.getString(R.string.help_tarek_greeting))
    val drawable = context.getDrawable(R.drawable.tarek_help_avatar)
    assertNotNull(drawable)
  }

  @Test
  fun `official school 2027 resources and campus photos are present`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    assertEquals(
      "Happy New Year 2027 • Welcome to Assim M/L High School",
      context.getString(R.string.school_welcome_2027)
    )
    assertEquals("01731038694", context.getString(R.string.school_phone))
    assertEquals("s111393ahs@gmail.com", context.getString(R.string.school_email))
    assertNotNull(context.getDrawable(R.drawable.campus_building_real))
    assertNotNull(context.getDrawable(R.drawable.campus_assembly_real))
    assertNotNull(context.getDrawable(R.drawable.campus_students_real))
    assertNotNull(context.getDrawable(R.drawable.campus_art_real))
    assertNotNull(context.getDrawable(R.drawable.class_routine_2027_real))
    assertEquals("ই-সেবা (E-Services)", context.getString(R.string.e_services_title))
    assertEquals("জরুরী হটলাইন (Emergency Hotline)", context.getString(R.string.emergency_hotline_title))
    assertEquals("অর্ধ-বার্ষিক/বার্ষিক মূল্যায়ন", context.getString(R.string.half_yearly_annual_title))
    assertEquals(
      "আছিম বহুমূখী উচ্চ বিদ্যালয়ের ওয়েবসাইটে আপনাকে স্বাগতম | Welcome to the Assim ML High School's Website.",
      context.getString(R.string.school_marquee_notice)
    )
    assertEquals("শিক্ষাই আলো (Education is Light)", context.getString(R.string.school_motto))
    assertEquals("স্থাপিতঃ ১৯৪৭ ইং (Estd. 1947)", context.getString(R.string.school_estd))
    assertEquals("ChatGPT / AI", context.getString(R.string.help_tab_chatgpt))
    assertEquals("Open ChatGPT", context.getString(R.string.help_open_chatgpt_btn))
  }

  @Test
  fun `portal auth login signout and help settings persist cleanly`() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = PortalAuthRepository(context)

    val badResult = repo.signIn("", "123", PortalRole.STUDENT)
    assertTrue(badResult is AuthActionResult.Error)

    val loginResult = repo.signIn("admin@assimschool.edu.bd", "2027", PortalRole.HEADMASTER)
    assertTrue(loginResult is AuthActionResult.Success)
    val session = repo.sessionFlow.first()
    assertTrue(session.isLoggedIn)
    assertEquals(PortalRole.HEADMASTER, session.role)

    repo.updateHelpSettings(showBilingualHints = false)
    val help = repo.helpSettingsFlow.first()
    assertEquals(false, help.showBilingualHints)

    repo.signOut()
    val loggedOut = repo.sessionFlow.first()
    assertEquals(false, loggedOut.isLoggedIn)
  }
}
