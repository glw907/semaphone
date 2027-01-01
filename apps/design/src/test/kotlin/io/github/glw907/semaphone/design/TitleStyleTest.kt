package io.github.glw907.semaphone.design

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.junit.Assert.assertEquals
import org.junit.Test

class TitleStyleTest {
    @Test
    fun aTitleTheDrawingsSetAtTheOrdinarySizeKeepsIt() = assertEquals(48.sp, sizeAt(303.dp))

    @Test
    fun morningStartsIsSetSmaller() = assertEquals(40.sp, sizeAt(341.dp))

    @Test
    fun onlyATitleWiderThanTheWidestIsSetSmaller() {
        assertEquals(48.sp, sizeAt(TitleWidest))
        assertEquals(40.sp, sizeAt(TitleWidest + 1.dp))
    }

    private fun sizeAt(width: Dp) = titleStyle(width, TitleWidest).fontSize
}
