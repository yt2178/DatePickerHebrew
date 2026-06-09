package com.yt.hebrew;

import com.kosherjava.zmanim.hebrewcalendar.JewishCalendar;
import com.yt.hebrewdatepicker.HebrewDateFormatter;

public class JewishDateUtil {

    public static JewishCalendar getJewishCalendar() {
        return new JewishCalendar(); // לועזי לעברי, משתמש בזמן המערכת
    }

    public static String getHebrewDate() {
        JewishCalendar jc = getJewishCalendar();
        return HebrewDateFormatter.format(jc); // תאריך עברי
    }

    public static String getParsha() {
        JewishCalendar jc = getJewishCalendar();
        return HebrewDateFormatter.formatParsha(jc);
    }
}
