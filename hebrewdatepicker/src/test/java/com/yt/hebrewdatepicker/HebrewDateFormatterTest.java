package com.yt.hebrewdatepicker;

import com.kosherjava.zmanim.hebrewcalendar.JewishCalendar;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class HebrewDateFormatterTest {

    @Test
    public void testFormat() {
        // September 16, 2023 -> 1 Tishrei 5784
        JewishCalendar jc = new JewishCalendar(5784, JewishCalendar.TISHREI, 1);
        String formatted = HebrewDateFormatter.format(jc);
        assertEquals("א׳ תשרי תשפ״ד", formatted);
    }

    @Test
    public void testFormatMonth() {
        // September 16, 2023 -> 1 Tishrei 5784
        JewishCalendar jc = new JewishCalendar(5784, JewishCalendar.TISHREI, 1);
        String formattedMonth = HebrewDateFormatter.formatMonth(jc);
        assertEquals("תשרי", formattedMonth);

        // Leap year: Adar I and Adar II
        // Adar I
        JewishCalendar jcAdar1 = new JewishCalendar(5784, JewishCalendar.ADAR, 1);
        assertEquals("אדר א׳", HebrewDateFormatter.formatMonth(jcAdar1));

        // Adar II
        JewishCalendar jcAdar2 = new JewishCalendar(5784, JewishCalendar.ADAR_II, 1);
        assertEquals("אדר ב׳", HebrewDateFormatter.formatMonth(jcAdar2));
    }

    @Test
    public void testToGematria() {
        assertEquals("א׳", HebrewDateFormatter.toGematria(1));
        assertEquals("ב׳", HebrewDateFormatter.toGematria(2));
        assertEquals("י׳", HebrewDateFormatter.toGematria(10));
        assertEquals("ט״ו", HebrewDateFormatter.toGematria(15));
        assertEquals("ט״ז", HebrewDateFormatter.toGematria(16));
        assertEquals("ל׳", HebrewDateFormatter.toGematria(30));
    }
}
