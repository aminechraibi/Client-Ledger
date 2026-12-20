package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.util.FormatUtils
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `app name matches Client Ledger`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Client Ledger", appName)
  }

  @Test
  fun `extract initials handles full and single names`() {
    assertEquals("ES", FormatUtils.extractInitials("Emma Stone"))
    assertEquals("AM", FormatUtils.extractInitials("Amine"))
    assertEquals("??", FormatUtils.extractInitials("   "))
  }
}
