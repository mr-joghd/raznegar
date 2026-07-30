package com.joghdstudio.raznegar.pquvwy

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.joghdstudio.raznegar.pquvwy.viewmodel.RazNegarViewModel
import com.joghdstudio.raznegar.pquvwy.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context verifies RazNegar name`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("RazNegar", appName)
  }

  @Test
  fun `verify password strength score calculation`() {
    val viewModel = RazNegarViewModel()
    
    // Very weak secret key
    viewModel.setPassword("abc")
    assertEquals(0, viewModel.passwordStrength.value)

    // Moderate secret
    viewModel.setPassword("SecretKey123")
    assertTrue(viewModel.passwordStrength.value >= 2)

    // Extremely secure/military grade key
    viewModel.setPassword("SepehrMasterSafe99@!")
    assertEquals(4, viewModel.passwordStrength.value)
  }

  @Test
  fun `verify password generation matches cyber vault constraints`() {
    val password = com.joghdstudio.raznegar.pquvwy.crypto.PasswordUtils.generateSecurePassword(16)
    assertEquals(16, password.length)
    assertTrue("Password should be all lowercase", password.all { it.isLowerCase() || it.isDigit() })
    assertTrue("Password should only contain letters and digits", password.all { it.isLetterOrDigit() })
  }
}
