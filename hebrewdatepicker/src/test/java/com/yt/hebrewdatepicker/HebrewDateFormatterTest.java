package com.yt.hebrewdatepicker;

import org.junit.Test;
import static org.junit.Assert.*;

public class HebrewDateFormatterTest {

    @Test
    public void testToGematria_SingleDigits() {
        assertEquals("א׳", HebrewDateFormatter.toGematria(1));
        assertEquals("ב׳", HebrewDateFormatter.toGematria(2));
        assertEquals("י׳", HebrewDateFormatter.toGematria(10));
    }

    @Test
    public void testToGematria_SpecialCases() {
        assertEquals("ט״ו", HebrewDateFormatter.toGematria(15));
        assertEquals("ט״ז", HebrewDateFormatter.toGematria(16));
    }

    @Test
    public void testToGematria_TensAndCombinations() {
        assertEquals("ל׳", HebrewDateFormatter.toGematria(30));
        assertEquals("ל״א", HebrewDateFormatter.toGematria(31));
    }

    @Test
    public void testToGematria_LargeNumbers() {
        assertEquals("תשפ״ד", HebrewDateFormatter.toGematria(5784));
    }

    @Test
    public void testToGematria_Zero() {
        assertEquals("אפס", HebrewDateFormatter.toGematria(0));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToGematria_NegativeNumbers_ThrowsException() {
        HebrewDateFormatter.toGematria(-1);
    }
}
