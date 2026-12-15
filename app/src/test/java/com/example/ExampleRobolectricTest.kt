package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.repo.DroidPodRepository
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
    fun `app name matches DroidPod`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("DroidPod", appName)
    }

    @Test
    fun `repository seeds default virtual phones and supports isolated files`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = DroidPodRepository(context)
        repo.ensureSeeded()

        val phones = repo.observePhones().first()
        assertTrue(phones.size >= 2)

        val vmId = phones.first().id
        val created = repo.createOrUpdateFile(
            vmId = vmId,
            parentPath = "/home/droidpod",
            name = "test_note.txt",
            isDirectory = false,
            content = "hello virtual android"
        )
        assertEquals("/home/droidpod/test_note.txt", created.path)

        val fetched = repo.getFileByPath(vmId, "/home/droidpod/test_note.txt")
        assertNotNull(fetched)
        assertEquals("hello virtual android", fetched?.content)
    }
}
