package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.OnboardingPreferences
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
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
    assertEquals("Cuido", appName)
  }

  @Test
  fun `session persists across new preferences instances until sign out`() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val prefs1 = OnboardingPreferences(context)
    prefs1.saveSession(
      keepSignedIn = true,
      email = "cliente@cuido.co",
      userId = "uid-123",
      accessToken = "tok-abc",
      refreshToken = "ref-xyz",
      activeRoleDb = "cliente",
      cachedProfileJson = "{\"id\":\"uid-123\",\"correo\":\"cliente@cuido.co\",\"nombre\":\"Ana\",\"rol\":\"cliente\"}",
      cachedPetJson = "{\"id\":\"pet-1\",\"profileId\":\"uid-123\",\"nombre\":\"Max\",\"tipo\":\"Perro\"}"
    )

    val prefs2 = OnboardingPreferences(context)
    val restored = prefs2.persistedSession.first()
    assertTrue(restored.keepSignedIn)
    assertEquals("cliente@cuido.co", restored.userEmail)
    assertEquals("uid-123", restored.userId)
    assertEquals("tok-abc", restored.accessToken)
    assertEquals("ref-xyz", restored.refreshToken)
    assertEquals("cliente", restored.activeRoleDb)
    assertTrue(!restored.cachedProfileJson.isNullOrBlank())
    assertTrue(!restored.cachedPetJson.isNullOrBlank())

    prefs2.clearSession()
    val cleared = OnboardingPreferences(context).persistedSession.first()
    assertNull(cleared.userEmail)
    assertNull(cleared.cachedProfileJson)
  }
}
