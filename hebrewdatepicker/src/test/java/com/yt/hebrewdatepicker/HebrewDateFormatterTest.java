package com.yt.hebrewdatepicker;

import static org.junit.Assert.assertEquals;

import com.kosherjava.zmanim.hebrewcalendar.JewishCalendar;

import org.junit.Test;

public class HebrewDateFormatterTest {

    @Test
    public void testFormatMonth_regularMonths() {
        // Tishrei
        JewishCalendar tishrei = new JewishCalendar(5785, JewishCalendar.TISHREI, 1);
        assertEquals("תשרי", HebrewDateFormatter.formatMonth(tishrei));

        // Nisan
        JewishCalendar nisan = new JewishCalendar(5785, JewishCalendar.NISSAN, 1);
        assertEquals("ניסן", HebrewDateFormatter.formatMonth(nisan));
    }

    @Test
    public void testFormatMonth_leapYear() {
        // 5784 is a leap year (has Adar I and Adar II)
        JewishCalendar adarI = new JewishCalendar(5784, JewishCalendar.ADAR, 1);
        assertEquals("אדר א׳", HebrewDateFormatter.formatMonth(adarI));

        JewishCalendar adarII = new JewishCalendar(5784, JewishCalendar.ADAR_II, 1);
        assertEquals("אדר ב׳", HebrewDateFormatter.formatMonth(adarII));
    }

    @Test
    public void testFormatMonth_nonLeapYear() {
        // 5785 is not a leap year (has only Adar)
        JewishCalendar adar = new JewishCalendar(5785, JewishCalendar.ADAR, 1);
        assertEquals("אדר", HebrewDateFormatter.formatMonth(adar));
    }
}
