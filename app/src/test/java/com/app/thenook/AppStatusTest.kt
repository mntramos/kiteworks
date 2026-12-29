package com.app.thenook

import com.app.thenook.data.AppStatus
import com.app.thenook.data.appStatus
import org.junit.Assert.assertEquals
import org.junit.Test

class AppStatusTest {
    @Test
    fun notInstalledMeansInstall() {
        assertEquals(AppStatus.INSTALL, appStatus(null, 10000))
    }

    @Test
    fun olderInstalledMeansUpdate() {
        assertEquals(AppStatus.UPDATE, appStatus(10003, 10004))
    }

    @Test
    fun sameVersionMeansOpen() {
        assertEquals(AppStatus.OPEN, appStatus(10004, 10004))
    }

    @Test
    fun newerInstalledThanCatalogMeansOpen() {
        assertEquals(AppStatus.OPEN, appStatus(10005, 10004))
    }
}
