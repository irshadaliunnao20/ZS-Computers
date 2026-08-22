package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.repository.ZsRepository
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("ZS Computers", appName)
    }

    @Test
    fun `parse staff member with standard fields`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = ZsRepository(context)

        val json = JSONObject().apply {
            put("name", "Arun Kumar")
            put("user", "arun123")
            put("pass", "pass@123")
            put("role", "staff")
            put("status", "Active")
        }

        val staff = repo.parseStaffMember(json)
        assertNotNull(staff)
        assertEquals("Arun Kumar", staff?.name)
        assertEquals("arun123", staff?.user)
        assertEquals("pass@123", staff?.pass)
        assertEquals("staff", staff?.role)
        assertEquals("Active", staff?.status)
    }

    @Test
    fun `parse staff member with alternative field names and missing status`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = ZsRepository(context)

        val json = JSONObject().apply {
            put("fullName", "Vikram Singh")
            put("username", "rider_vikram")
            put("password", "rider999")
            put("role", "rider")
        }

        val staff = repo.parseStaffMember(json)
        assertNotNull(staff)
        assertEquals("Vikram Singh", staff?.name)
        assertEquals("rider_vikram", staff?.user)
        assertEquals("rider999", staff?.pass)
        assertEquals("rider", staff?.role)
        assertEquals("Active", staff?.status) // Default to Active when not provided
    }

    @Test
    fun `test secure staff session persistence without raw password`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = ZsRepository(context)

        repo.saveStaffSession(user = "staff_rahul", name = "Rahul Verma", role = "staff")

        val session = repo.getSavedStaffSession()
        assertNotNull(session)
        assertEquals("staff_rahul", session?.user)
        assertEquals("Rahul Verma", session?.name)
        assertEquals("staff", session?.role)

        repo.clearStaffSession()
        assertNull(repo.getSavedStaffSession())
    }
}

