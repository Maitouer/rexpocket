package me.leaver.rexpocket.ui

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * What a window is laid out as. The classes are the platform's - a phone, a small tablet or an
 * unfolded foldable, a tablet or a desk window - and a phone held sideways is wide but has no height
 * for two panes. This is the one part of the layout a computer can check: the rest is the screen.
 */
class AdaptiveTest {
    private fun window(width: WindowWidth, height: WindowHeight) = WindowSize(width, height)

    private val phone = window(WindowWidth.Compact, WindowHeight.Expanded)
    private val phoneSideways = window(WindowWidth.Expanded, WindowHeight.Compact)
    private val foldable = window(WindowWidth.Medium, WindowHeight.Expanded)
    private val tablet = window(WindowWidth.Expanded, WindowHeight.Expanded)

    @Test
    fun `a phone keeps one column, with or without a pane open`() {
        assertEquals(WindowLayout.OneColumn, layoutFor(phone, hasHosts = true, terminalOpen = false))
        assertEquals(WindowLayout.OneColumn, layoutFor(phone, hasHosts = true, terminalOpen = true))
    }

    @Test
    fun `a window too narrow for two panes holds the list to the width it reads at`() {
        assertEquals(WindowLayout.CappedColumn, layoutFor(foldable, hasHosts = true, terminalOpen = false))
    }

    @Test
    fun `a pane takes the whole window when there is no room beside it`() {
        assertEquals(WindowLayout.OneColumn, layoutFor(foldable, hasHosts = true, terminalOpen = true))
    }

    @Test
    fun `a tablet or a desk window keeps the list beside the pane`() {
        assertEquals(WindowLayout.ListDetail, layoutFor(tablet, hasHosts = true, terminalOpen = false))
        assertEquals(WindowLayout.ListDetail, layoutFor(tablet, hasHosts = true, terminalOpen = true))
    }

    @Test
    fun `a phone held sideways uses the full width for navigation and terminal`() {
        // Landscape has little vertical room: do not centre the project list in a narrow column.
        assertEquals(WindowLayout.OneColumn, layoutFor(phoneSideways, hasHosts = true, terminalOpen = false))
        assertEquals(WindowLayout.OneColumn, layoutFor(phoneSideways, hasHosts = true, terminalOpen = true))
    }

    @Test
    fun `landscape phone uses workspace only with complete pane geometry`() {
        assertEquals(true, workspaceModeFor(phoneSideways, paneCount = 4, placementCount = 4))
        assertEquals(false, workspaceModeFor(phoneSideways, paneCount = 4, placementCount = 3))
        assertEquals(false, workspaceModeFor(phoneSideways, paneCount = 1, placementCount = 1))
    }

    @Test
    fun `portrait remains a single pane focus mode`() {
        assertEquals(false, workspaceModeFor(phone, paneCount = 4, placementCount = 4))
    }

    @Test
    fun `nothing to list leaves nothing to put beside a pane`() {
        assertEquals(WindowLayout.CappedColumn, layoutFor(tablet, hasHosts = false, terminalOpen = false))
    }

    @Test
    fun `the list takes two fifths of the window, held between a title and the terminal's room`() {
        assertEquals(336.dp, listPaneWidth(840.dp))
        assertEquals(384.dp, listPaneWidth(960.dp))
        assertEquals(420.dp, listPaneWidth(1280.dp))
        assertEquals(420.dp, listPaneWidth(2560.dp))
        assertEquals(320.dp, listPaneWidth(600.dp))
    }
}
