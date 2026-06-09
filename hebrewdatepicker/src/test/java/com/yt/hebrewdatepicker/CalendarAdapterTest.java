package com.yt.hebrewdatepicker;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.ArrayList;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public class CalendarAdapterTest {

    @Test
    public void testUpdateDays() {
        ArrayList<CalendarAdapter.DayData> initialDays = new ArrayList<>();
        initialDays.add(new CalendarAdapter.DayData("1", false));
        CalendarAdapter adapter = new CalendarAdapter(initialDays, null);

        assertEquals("Initial item count should be 1", 1, adapter.getItemCount());

        ArrayList<CalendarAdapter.DayData> newDays = new ArrayList<>();
        newDays.add(new CalendarAdapter.DayData("2", false));
        newDays.add(new CalendarAdapter.DayData("3", true));

        boolean[] observerCalled = {false};
        androidx.recyclerview.widget.RecyclerView.AdapterDataObserver observer = new androidx.recyclerview.widget.RecyclerView.AdapterDataObserver() {
            @Override
            public void onChanged() {
                observerCalled[0] = true;
            }
        };
        adapter.registerAdapterDataObserver(observer);

        // Call updateDays
        adapter.updateDays(newDays);

        // Verify the internal list was updated correctly by checking getItemCount
        assertEquals("Item count should be 2 after update", 2, adapter.getItemCount());

        // Verify notifyDataSetChanged was called correctly without crashing
        assertTrue("Observer should have been called", observerCalled[0]);
    }
}
