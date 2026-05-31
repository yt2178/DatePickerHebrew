package com.yt.hebrew;

import com.kosherjava.zmanim.hebrewcalendar.JewishCalendar;
import com.kosherjava.zmanim.hebrewcalendar.HebrewDateFormatter;

public class JewishDateUtil {

    public static JewishCalendar getJewishCalendar() {
        return new JewishCalendar(); // לועזי לעברי, משתמש בזמן המערכת
    }

    public static String getHebrewDate() {
        return getHebrewDate(getJewishCalendar());
    }

    static String getHebrewDate(JewishCalendar jc) {
        HebrewDateFormatter hdf = new HebrewDateFormatter();
        hdf.setHebrewFormat(true);
        return hdf.format(jc); // תאריך עברי
    }

    public static String getParsha() {
        return getParsha(getJewishCalendar());
    }

    static String getParsha(JewishCalendar jc) {
        HebrewDateFormatter hdf = new HebrewDateFormatter();
        hdf.setHebrewFormat(true);
        return hdf.formatParsha(jc);
    }
}
