package com.yt.hebrewdatepicker;

import org.junit.Test;
import java.lang.reflect.Method;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import com.kosherjava.zmanim.hebrewcalendar.JewishCalendar;
import java.io.FileWriter;
import java.io.IOException;

public class PerformanceBenchmarkTest {

    @Test
    public void benchmarkEnsureSuggestionsAreReady() throws Exception {
        HebrewDatePickerDialog dialog = new HebrewDatePickerDialog();

        Method method = HebrewDatePickerDialog.class.getDeclaredMethod("ensureSuggestionsAreReady");
        method.setAccessible(true);

        Field allSuggestionsField = HebrewDatePickerDialog.class.getDeclaredField("sAllSuggestions");
        allSuggestionsField.setAccessible(true);

        Field monthMapField = HebrewDatePickerDialog.class.getDeclaredField("sMonthMap");
        monthMapField.setAccessible(true);

        // Warmup
        for (int i = 0; i < 5; i++) {
            allSuggestionsField.set(null, null);
            monthMapField.set(null, null);
            method.invoke(dialog);
        }

        // Measure
        long totalTime = 0;
        int iterations = 100;
        for (int i = 0; i < iterations; i++) {
            allSuggestionsField.set(null, null);
            monthMapField.set(null, null);

            long start = System.nanoTime();
            method.invoke(dialog);
            totalTime += (System.nanoTime() - start);
        }

        double avgMs = totalTime / (double)iterations / 1_000_000.0;
        System.out.println("Average time for ensureSuggestionsAreReady: " + avgMs + " ms");
        try (FileWriter writer = new FileWriter("benchmark_output.txt")) {
            writer.write("Average time for ensureSuggestionsAreReady: " + avgMs + " ms\n");
        }
    }
}
