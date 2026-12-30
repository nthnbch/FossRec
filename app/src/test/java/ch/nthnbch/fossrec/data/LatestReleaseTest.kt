package ch.nthnbch.fossrec.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LatestReleaseTest {

    @Test
    fun readsTheVersionFromTheRedirect() {
        assertEquals("3.12", UpdateChecker.versionIn("https://github.com/nthnbch/Recordium/releases/tag/v3.12"))
    }

    @Test
    fun refusesAnythingElse() {
        // Without any release, GitHub redirects to the list.
        assertNull(UpdateChecker.versionIn("https://github.com/nthnbch/Recordium/releases"))
        assertNull(UpdateChecker.versionIn("https://github.com/nthnbch/Recordium/releases/tag/../../evil"))
        assertNull(UpdateChecker.versionIn(null))
    }
}
