package com.yt.hebrewdatepicker;

import com.kosherjava.zmanim.hebrewcalendar.JewishCalendar;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class HebrewDateUtils {

    public static String normalizeHebrew(CharSequence cs) {
        if (cs == null) return "";
        return cs.toString()
                .replace("״", "")
                .replace("׳", "")
                .replace("\"", "")
                .replace("'", "")
                .replace("’", "")
                .replace("`", "")
                .replaceAll("\\s+", "")
                .toLowerCase(Locale.ROOT)
                .trim();
    }

    public static boolean isBeforeToday(JewishCalendar date, JewishCalendar today) {
        if (date == null || today == null) return false;
        return date.compareTo(today) < 0;
    }

    public static boolean isSameMonth(JewishCalendar a, JewishCalendar b) {
        if (a == null || b == null) return false;
        return a.getJewishYear() == b.getJewishYear() && a.getJewishMonth() == b.getJewishMonth();
    }

    public static boolean isAfterCurrentMonth(JewishCalendar date, JewishCalendar today) {
        if (date == null || today == null) return false;
        JewishCalendar firstDayOfDate = (JewishCalendar) date.clone();
        firstDayOfDate.setJewishDayOfMonth(1);
        JewishCalendar firstDayOfToday = (JewishCalendar) today.clone();
        firstDayOfToday.setJewishDayOfMonth(1);
        return firstDayOfDate.compareTo(firstDayOfToday) > 0;
    }

    public static boolean isBeforeCurrentMonth(JewishCalendar date, JewishCalendar today) {
        if (date == null || today == null) return false;
        JewishCalendar todayInFirstDayOfMonth = (JewishCalendar) today.clone();
        todayInFirstDayOfMonth.setJewishDayOfMonth(1);
        JewishCalendar dateInFirstDayOfMonth = (JewishCalendar) date.clone();
        dateInFirstDayOfMonth.setJewishDayOfMonth(1);
        return dateInFirstDayOfMonth.compareTo(todayInFirstDayOfMonth) < 0;
    }

    public static List<Integer> getMonthListForYear(int year) {
        if (new JewishCalendar(year, 1, 1).isJewishLeapYear()) {
            return Arrays.asList(
                    JewishCalendar.TISHREI, JewishCalendar.CHESHVAN, JewishCalendar.KISLEV,
                    JewishCalendar.TEVES, JewishCalendar.SHEVAT, JewishCalendar.ADAR,
                    JewishCalendar.ADAR_II, JewishCalendar.NISSAN, JewishCalendar.IYAR,
                    JewishCalendar.SIVAN, JewishCalendar.TAMMUZ, JewishCalendar.AV, JewishCalendar.ELUL
            );
        } else {
            return Arrays.asList(
                    JewishCalendar.TISHREI, JewishCalendar.CHESHVAN, JewishCalendar.KISLEV,
                    JewishCalendar.TEVES, JewishCalendar.SHEVAT, JewishCalendar.ADAR,
                    JewishCalendar.NISSAN, JewishCalendar.IYAR, JewishCalendar.SIVAN,
                    JewishCalendar.TAMMUZ, JewishCalendar.AV, JewishCalendar.ELUL
            );
        }
    }
}
