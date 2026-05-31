package com.yt.hebrewdatepicker;

import com.kosherjava.zmanim.hebrewcalendar.HebrewDateFormatter;
import com.kosherjava.zmanim.hebrewcalendar.JewishCalendar;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class OptimizationBenchmark {

    @Test
    public void benchmark() {
        int currentYear = 5784;
        List<Integer> allMonthsInYear = Arrays.asList(
                JewishCalendar.TISHREI, JewishCalendar.CHESHVAN, JewishCalendar.KISLEV,
                JewishCalendar.TEVES, JewishCalendar.SHEVAT, JewishCalendar.ADAR,
                JewishCalendar.ADAR_II, JewishCalendar.NISSAN, JewishCalendar.IYAR,
                JewishCalendar.SIVAN, JewishCalendar.TAMMUZ, JewishCalendar.AV, JewishCalendar.ELUL
        );

        HebrewDateFormatter hdf = new HebrewDateFormatter();
        hdf.setHebrewFormat(true);

        ArrayList<String> monthNamesToDisplay = new ArrayList<>();
        ArrayList<Integer> displayedMonthConstants = new ArrayList<>();

        for (int monthConst : allMonthsInYear) {
            monthNamesToDisplay.add(hdf.formatMonth(new JewishCalendar(currentYear, monthConst, 1)));
            displayedMonthConstants.add(monthConst);
        }

        // Warmup
        for (int i = 0; i < 10000; i++) {
            oldMethod(allMonthsInYear, hdf, currentYear, monthNamesToDisplay, 6);
            newMethod(displayedMonthConstants, 6);
        }

        long start = System.nanoTime();
        for (int i = 0; i < 10000; i++) {
            oldMethod(allMonthsInYear, hdf, currentYear, monthNamesToDisplay, 6);
        }
        long oldTime = System.nanoTime() - start;

        start = System.nanoTime();
        for (int i = 0; i < 10000; i++) {
            newMethod(displayedMonthConstants, 6);
        }
        long newTime = System.nanoTime() - start;

        System.out.println("Old method time (ns): " + oldTime);
        System.out.println("New method time (ns): " + newTime);
        System.out.println("Improvement: " + (oldTime / (double) newTime) + "x");
    }

    private int oldMethod(List<Integer> allMonthsInYear, HebrewDateFormatter hdf, int currentYear, ArrayList<String> monthNamesToDisplay, int which) {
        String selectedMonthName = monthNamesToDisplay.get(which);
        for (int monthConst : allMonthsInYear) {
            String name = hdf.formatMonth(new JewishCalendar(currentYear, monthConst, 1));
            if (name.equals(selectedMonthName)) {
                return monthConst;
            }
        }
        return -1;
    }

    private int newMethod(ArrayList<Integer> displayedMonthConstants, int which) {
        return displayedMonthConstants.get(which);
    }
}
