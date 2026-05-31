package com.yt.hebrewdatepicker;

import com.kosherjava.zmanim.hebrewcalendar.JewishCalendar;
import com.kosherjava.zmanim.hebrewcalendar.HebrewDateFormatter;
import org.junit.Test;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class BenchmarkTest {

    @Test
    public void benchmark() {
        int iterations = 1000000;
        int currentYear = 5784;
        List<Integer> allMonthsInYear = Arrays.asList(
            JewishCalendar.TISHREI, JewishCalendar.CHESHVAN, JewishCalendar.KISLEV,
            JewishCalendar.TEVES, JewishCalendar.SHEVAT, JewishCalendar.ADAR,
            JewishCalendar.ADAR_II, JewishCalendar.NISSAN, JewishCalendar.IYAR,
            JewishCalendar.SIVAN, JewishCalendar.TAMMUZ, JewishCalendar.AV, JewishCalendar.ELUL
        );

        HebrewDateFormatter hdf = new HebrewDateFormatter();
        hdf.setHebrewFormat(true);

        long startOld = System.nanoTime();
        for (int i = 0; i < iterations; i++) {
            ArrayList<String> monthNamesToDisplay = new ArrayList<>();
            for (int monthConst : allMonthsInYear) {
                monthNamesToDisplay.add(hdf.formatMonth(new JewishCalendar(currentYear, monthConst, 1)));
            }
        }
        long endOld = System.nanoTime();

        long startNew = System.nanoTime();
        for (int i = 0; i < iterations; i++) {
            ArrayList<String> monthNamesToDisplay = new ArrayList<>();
            JewishCalendar tempCal = new JewishCalendar(currentYear, JewishCalendar.TISHREI, 1);
            for (int monthConst : allMonthsInYear) {
                tempCal.setJewishMonth(monthConst);
                monthNamesToDisplay.add(hdf.formatMonth(tempCal));
            }
        }
        long endNew = System.nanoTime();

        System.out.println("Old method took: " + (endOld - startOld) / 1_000_000 + " ms");
        System.out.println("New method took: " + (endNew - startNew) / 1_000_000 + " ms");
    }
}
