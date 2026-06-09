package com.yt.hebrewdatepicker;

import com.kosherjava.zmanim.hebrewcalendar.HebrewDateFormatter;
import com.kosherjava.zmanim.hebrewcalendar.JewishCalendar;
import org.junit.Test;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class BenchmarkTest {

    @Test
    public void runBenchmark() {
        HebrewDateFormatter hdf = new HebrewDateFormatter();
        hdf.setHebrewFormat(true);
        List<Integer> allMonthsInYear = Arrays.asList(
                JewishCalendar.TISHREI, JewishCalendar.CHESHVAN, JewishCalendar.KISLEV,
                JewishCalendar.TEVES, JewishCalendar.SHEVAT, JewishCalendar.ADAR,
                JewishCalendar.ADAR_II, JewishCalendar.NISSAN, JewishCalendar.IYAR,
                JewishCalendar.SIVAN, JewishCalendar.TAMMUZ, JewishCalendar.AV, JewishCalendar.ELUL
        );
        int currentYear = 5784; // leap year example

        int iterations = 10000;

        long start1 = System.nanoTime();
        for (int j = 0; j < iterations; j++) {
            ArrayList<String> monthNamesToDisplay = new ArrayList<>();
            for (int monthConst : allMonthsInYear) {
                monthNamesToDisplay.add(hdf.formatMonth(new JewishCalendar(currentYear, monthConst, 1)));
            }
        }
        long end1 = System.nanoTime();

        long start2 = System.nanoTime();
        for (int j = 0; j < iterations; j++) {
            ArrayList<String> monthNamesToDisplay = new ArrayList<>();
            JewishCalendar tempCalendar = new JewishCalendar(currentYear, 1, 1);
            for (int monthConst : allMonthsInYear) {
                tempCalendar.setJewishMonth(monthConst);
                monthNamesToDisplay.add(hdf.formatMonth(tempCalendar));
            }
        }
        long end2 = System.nanoTime();

        System.out.println("Before (ms): " + (end1 - start1) / 1000000.0);
        System.out.println("After (ms): " + (end2 - start2) / 1000000.0);
    }
}
