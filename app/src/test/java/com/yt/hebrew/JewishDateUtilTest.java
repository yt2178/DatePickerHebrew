package com.yt.hebrew;

import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import com.kosherjava.zmanim.hebrewcalendar.JewishCalendar;

public class JewishDateUtilTest {

    @Test
    public void testGetHebrewDate() {
        // September 19, 2023 was 4 Tishrei 5784
        JewishCalendar jc = new JewishCalendar(5784, JewishCalendar.TISHREI, 4);
        String hebrewDate = JewishDateUtil.getHebrewDate(jc);

        assertNotNull("Hebrew date should not be null", hebrewDate);
        // The exact formatted string depends on the HebrewDateFormatter defaults (usually "ד׳ תשרי תשפ״ד")
        // But we expect it to contain "תשרי" and "תשפ״ד"
        org.junit.Assert.assertTrue(hebrewDate.contains("תשרי"));
        org.junit.Assert.assertTrue(hebrewDate.contains("תשפ״ד"));
    }

    @Test
    public void testGetParsha_Shabbat() {
        // September 23, 2023 was 8 Tishrei 5784 (Shabbat Shuva / Ha'Azinu)
        JewishCalendar jc = new JewishCalendar(5784, JewishCalendar.TISHREI, 8);
        String parsha = JewishDateUtil.getParsha(jc);

        assertNotNull("Parsha should not be null", parsha);
        // The parsha string for this date should be "האזינו"
        org.junit.Assert.assertTrue(parsha.contains("האזינו"));
    }

    @Test
    public void testGetParsha_Bereshit() {
        // October 14, 2023 was 29 Tishrei 5784 (Shabbat Bereshit)
        JewishCalendar jc = new JewishCalendar(5784, JewishCalendar.TISHREI, 29);
        String parsha = JewishDateUtil.getParsha(jc);

        assertNotNull("Parsha should not be null", parsha);
        org.junit.Assert.assertTrue(parsha.contains("בראשית"));
    }
}
