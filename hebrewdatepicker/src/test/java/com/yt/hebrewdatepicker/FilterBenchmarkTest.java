package com.yt.hebrewdatepicker;

import org.junit.Test;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class FilterBenchmarkTest {

    private String normalizeHebrew(CharSequence cs) {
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

    @Test
    public void testFilteringPerformance() {
        // Generate mock data mimicking HebrewDatePickerDialog behavior
        List<String> allItems = new ArrayList<>();
        for (int i = 0; i < 663; i++) {
            allItems.add("תשרי תשפ\"" + (char)('א' + (i % 22)));
        }

        String filterPatternRaw = "תשפ";
        String filterPattern = normalizeHebrew(filterPatternRaw);

        int iterations = 10000;

        // 1. Unoptimized (Current implementation)
        long startTimeRaw = System.currentTimeMillis();
        for (int iter = 0; iter < iterations; iter++) {
            List<String> filteredList = new ArrayList<>();
            for (String item : allItems) {
                if (normalizeHebrew(item).contains(filterPattern)) {
                    filteredList.add(item);
                }
            }
        }
        long endTimeRaw = System.currentTimeMillis();
        long unoptimizedDuration = endTimeRaw - startTimeRaw;
        System.out.println("Unoptimized filtering took: " + unoptimizedDuration + "ms");

        // 2. Optimized implementation
        Map<String, String> cache = new HashMap<>();
        for (String item : allItems) {
            cache.put(item, normalizeHebrew(item));
        }

        long startTimeOpt = System.currentTimeMillis();
        for (int iter = 0; iter < iterations; iter++) {
            List<String> filteredList = new ArrayList<>();
            for (String item : allItems) {
                String normalized = cache.get(item);
                if (normalized != null && normalized.contains(filterPattern)) {
                    filteredList.add(item);
                }
            }
        }
        long endTimeOpt = System.currentTimeMillis();
        long optimizedDuration = endTimeOpt - startTimeOpt;
        System.out.println("Optimized filtering took: " + optimizedDuration + "ms");
    }
}
