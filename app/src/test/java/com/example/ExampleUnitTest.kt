package com.example

import com.example.ui.theme.ResolvedVisualTheme
import com.example.ui.theme.resolveVisualTheme
import org.junit.Assert.assertEquals
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }

    @Test
    fun themeMode_explicitAndDefaultMapping_isAccurate() {
        assertEquals(ResolvedVisualTheme.WHITE, resolveVisualTheme("White", 22))
        assertEquals(ResolvedVisualTheme.BLACK, resolveVisualTheme("Black", 12))
        assertEquals(ResolvedVisualTheme.SUNSET, resolveVisualTheme("Sunset", 10))
        assertEquals(ResolvedVisualTheme.WHITE, resolveVisualTheme("Unknown", 23))
    }

    @Test
    fun autoThemeMode_switchesAcrossDaySunsetNight() {
        assertEquals(ResolvedVisualTheme.WHITE, resolveVisualTheme("Auto", 6))
        assertEquals(ResolvedVisualTheme.WHITE, resolveVisualTheme("Auto", 12))
        assertEquals(ResolvedVisualTheme.WHITE, resolveVisualTheme("Auto", 16))

        assertEquals(ResolvedVisualTheme.SUNSET, resolveVisualTheme("Auto", 17))
        assertEquals(ResolvedVisualTheme.SUNSET, resolveVisualTheme("Auto", 19))

        assertEquals(ResolvedVisualTheme.BLACK, resolveVisualTheme("Auto", 20))
        assertEquals(ResolvedVisualTheme.BLACK, resolveVisualTheme("Auto", 0))
        assertEquals(ResolvedVisualTheme.BLACK, resolveVisualTheme("Auto", 5))
    }
}
