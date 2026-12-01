package pl.gotowi

import kotlin.test.Test
import kotlin.test.assertEquals

class AppInfoTest {
    @Test
    fun appNameIsGotowi() {
        assertEquals("Gotowi", AppInfo.NAME)
    }
}
