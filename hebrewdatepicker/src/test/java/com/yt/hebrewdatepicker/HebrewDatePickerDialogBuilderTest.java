package com.yt.hebrewdatepicker;

import android.os.Bundle;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import com.kosherjava.zmanim.hebrewcalendar.JewishCalendar;

@RunWith(RobolectricTestRunner.class)
public class HebrewDatePickerDialogBuilderTest {

    @Test
    public void testBuilderSetsFlagsAndListenerCorrectly() {
        // Arrange
        boolean expectedDisablePast = true;
        boolean expectedDisableHolidays = true;

        HebrewDatePickerDialog.OnDateSetListener expectedListener = new HebrewDatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(JewishCalendar selectedDate, String formattedDate) {
                // Dummy listener
            }
        };

        // Act
        HebrewDatePickerDialog.Builder builder = new HebrewDatePickerDialog.Builder()
                .setDisablePastDates(expectedDisablePast)
                .setDisableHolidaysAndShabbat(expectedDisableHolidays)
                .setOnDateSetListener(expectedListener);

        HebrewDatePickerDialog dialog = builder.build();

        // Assert
        assertNotNull("Built dialog should not be null", dialog);

        Bundle args = dialog.getArguments();
        assertNotNull("Dialog arguments should not be null", args);

        assertTrue("disablePast flag should be set correctly in arguments", args.getBoolean("disablePast"));
        assertTrue("disableHolidays flag should be set correctly in arguments", args.getBoolean("disableHolidays"));

        // Note: we can't easily verify the exact listener instance without exposing it,
        // but the build method at least attaches it, which shouldn't crash.
    }

    @Test
    public void testBuilderDefaultValues() {
        // Act
        HebrewDatePickerDialog dialog = new HebrewDatePickerDialog.Builder().build();

        // Assert
        Bundle args = dialog.getArguments();
        assertNotNull(args);

        assertFalse(args.getBoolean("disablePast"));
        assertFalse(args.getBoolean("disableHolidays"));
    }
}
