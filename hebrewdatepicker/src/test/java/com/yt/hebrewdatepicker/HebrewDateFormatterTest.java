package com.yt.hebrewdatepicker;

import com.kosherjava.zmanim.hebrewcalendar.JewishCalendar;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class HebrewDateFormatterTest {

    @Test
    public void testFormat() {
        JewishCalendar jc = new JewishCalendar(5784, JewishCalendar.TISHREI, 1);
        assertEquals("א׳ תשרי תשפ״ד", HebrewDateFormatter.format(jc));
    }

    @Test
    public void testFormatMonth() {
        JewishCalendar jc = new JewishCalendar(5784, JewishCalendar.TISHREI, 1);
        assertEquals("תשרי", HebrewDateFormatter.formatMonth(jc));
    }

    @Test
    public void testToGematria() {
        assertEquals("ל׳", HebrewDateFormatter.toGematria(30));
        assertEquals("א׳", HebrewDateFormatter.toGematria(1));
        assertEquals("ט״ו", HebrewDateFormatter.toGematria(15));
    }
}
