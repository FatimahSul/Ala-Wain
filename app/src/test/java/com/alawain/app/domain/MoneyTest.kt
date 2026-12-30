package com.alawain.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MoneyTest {

    @Test
    fun `cleans what people type`() {
        assertEquals("45", Money.clean("45"))
        assertEquals("45.5", Money.clean("٤٥٫٥"))
        assertEquals("45.", Money.clean("45,"))
        assertEquals("", Money.clean(""))
    }

    @Test
    fun `refuses what cannot be an amount`() {
        listOf("abc", "-5", "1.2.3", "1.234", "123456789", "1,500").forEach { assertNull(it, Money.clean(it)) }
    }

    @Test
    fun `counts in halalas without losing any`() {
        assertEquals(4550, Money.toHalalas("45.5"))
        assertEquals(4505, Money.toHalalas("45.05"))
        assertEquals(50, Money.toHalalas(".5"))
        assertEquals(0, Money.toHalalas(""))
        assertEquals(0, Money.toHalalas("."))
        assertEquals(9_999_999_999, Money.toHalalas("99999999.99"))
        assertEquals(30, Money.toHalalas("0.1") + Money.toHalalas("0.2"))
    }

    @Test
    fun `writes amounts the way people read them`() {
        assertEquals("1,500", Money.format(150_000))
        assertEquals("45.50", Money.format(4550))
        assertEquals("0.05", Money.format(5))
        assertEquals("1500.75", Money.toEditable(150_075))
    }
}
