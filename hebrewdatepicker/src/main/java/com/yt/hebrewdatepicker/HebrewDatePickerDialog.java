package com.yt.hebrewdatepicker;
import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.Filter;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.kosherjava.zmanim.hebrewcalendar.JewishCalendar;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class HebrewDatePickerDialog extends DialogFragment implements CalendarAdapter.OnItemListener {
    private boolean disablePastDates = false;
    private boolean disableHolidaysAndShabbat = false;

    private OnDateSetListener listener;
    private JewishCalendar selectedDate;
    private JewishCalendar displayedMonth;
    private JewishCalendar today;

    private int startDayOffset;

    private ImageView prevYearButton, nextYearButton, prevMonthButton, nextMonthButton;
    private TextView yearText, monthText;
    private RecyclerView calendarRecyclerView;
    private CalendarAdapter adapter;

    public interface OnDateSetListener {
        void onDateSet(JewishCalendar selectedDate, String formattedDate);
    }

    public void setOnDateSetListener(OnDateSetListener listener) {
        this.listener = listener;
    }

    public static class Builder {
        private boolean disablePast = false;
        private boolean disableHolidays = false;
        private OnDateSetListener dateSetListener;
        public Builder setDisablePastDates(boolean disable) {
            this.disablePast = disable;
            return this;
        }
        public Builder setDisableHolidaysAndShabbat(boolean disable) {
            this.disableHolidays = disable;
            return this;
        }
        public Builder setOnDateSetListener(OnDateSetListener listener) {
            this.dateSetListener = listener;
            return this;
        }
        public HebrewDatePickerDialog build() {
            HebrewDatePickerDialog dialog = new HebrewDatePickerDialog();
            Bundle args = new Bundle();
            args.putBoolean("disablePast", disablePast);
            args.putBoolean("disableHolidays", disableHolidays);
            dialog.setArguments(args);
            dialog.setOnDateSetListener(dateSetListener);
            return dialog;
        }
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            disablePastDates = getArguments().getBoolean("disablePast", false);
            disableHolidaysAndShabbat = getArguments().getBoolean("disableHolidays", false);
        }
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        Dialog dialog = new Dialog(requireContext());
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View view = inflater.inflate(R.layout.dialog_hebrew_calendar, null);
        dialog.setContentView(view);

        yearText = view.findViewById(R.id.tv_year);
        monthText = view.findViewById(R.id.tv_month);
        calendarRecyclerView = view.findViewById(R.id.calendar_recycler_view);
        prevYearButton = view.findViewById(R.id.btn_prev_year);
        nextYearButton = view.findViewById(R.id.btn_next_year);
        prevMonthButton = view.findViewById(R.id.btn_prev_month);
        nextMonthButton = view.findViewById(R.id.btn_next_month);
        Button jumpButton = view.findViewById(R.id.btn_jump_to_date);
        Button okButton = view.findViewById(R.id.btn_ok);
        Button cancelButton = view.findViewById(R.id.btn_cancel);

        today = new JewishCalendar();
        selectedDate = new JewishCalendar();
        if (disablePastDates && HebrewDateUtils.isBeforeToday(selectedDate, today)) {
            selectedDate = (JewishCalendar) today.clone();
        }
        displayedMonth = (JewishCalendar) selectedDate.clone();
        displayedMonth.setJewishDayOfMonth(1);

        calendarRecyclerView.setLayoutManager(new GridLayoutManager(getContext(), 7));
        adapter = new CalendarAdapter(new ArrayList<>(), this);
        calendarRecyclerView.setAdapter(adapter);

        prevYearButton.setOnClickListener(v -> changeYear(-1));
        nextYearButton.setOnClickListener(v -> changeYear(1));
        prevMonthButton.setOnClickListener(v -> changeMonth(-1));
        nextMonthButton.setOnClickListener(v -> changeMonth(1));
        yearText.setOnClickListener(v -> showYearSelectionDialog());
        monthText.setOnClickListener(v -> showMonthSelectionDialog());
        jumpButton.setOnClickListener(v -> JumpToDateDialogHelper.showJumpToDateDialog(
                requireContext(),
                requireActivity().getLayoutInflater(),
                disablePastDates,
                today,
                jumpToDate -> {
                    displayedMonth.setJewishDate(jumpToDate.getJewishYear(), jumpToDate.getJewishMonth(), 1);
                    selectedDate.setJewishDate(jumpToDate.getJewishYear(), jumpToDate.getJewishMonth(), 1);
                    updateCalendar();
                }
        ));
        okButton.setOnClickListener(v -> {
            if (listener != null) {
                String formattedDate = HebrewDateFormatter.format(selectedDate);
                listener.onDateSet(selectedDate, formattedDate);
            }
            dismiss();
        });
        cancelButton.setOnClickListener(v -> dismiss());
        updateCalendar();
        return dialog;
    }

    private void updateCalendar() {
        yearText.setText("ה'" + HebrewDateFormatter.toGematria(displayedMonth.getJewishYear() % 1000));
        monthText.setText(HebrewDateFormatter.formatMonth(displayedMonth));
        ArrayList<CalendarAdapter.DayData> days = new ArrayList<>();
        JewishCalendar temp = (JewishCalendar) displayedMonth.clone();
        temp.setJewishDayOfMonth(1);
        startDayOffset = temp.getDayOfWeek() - 1;
        for (int i = 0; i < startDayOffset; i++) {
            days.add(new CalendarAdapter.DayData("", false));
        }
        for (int d = 1; d <= displayedMonth.getDaysInJewishMonth(); d++) {
            temp.setJewishDayOfMonth(d);
            boolean isDisabled = false;
            if (disablePastDates && HebrewDateUtils.isBeforeToday(temp, today)) {
                isDisabled = true;
            }
            int yomTovIndex = temp.getYomTovIndex();
            boolean isYomTovOrShabbat = (yomTovIndex != -1 && yomTovIndex != JewishCalendar.YOM_KIPPUR) || temp.getDayOfWeek() == 7;
            boolean isFastDay = temp.isTaanis();
            if (disableHolidaysAndShabbat && (isYomTovOrShabbat || isFastDay)) {
                isDisabled = true;
            }
            days.add(new CalendarAdapter.DayData(HebrewDateFormatter.toGematria(d), isDisabled));
        }
        adapter.updateDays(days);
        if (HebrewDateUtils.isSameMonth(displayedMonth, selectedDate)) {
            int position = selectedDate.getJewishDayOfMonth() + startDayOffset - 1;
            adapter.setSelectedPosition(position);
        } else {
            adapter.setSelectedPosition(-1);
        }
        updateNavigationButtonsVisibility();
    }
    private void updateNavigationButtonsVisibility() {
        if (disablePastDates) {
           // בדוק אם החודש המוצג הוא החודש הנוכחי או בעתיד
            boolean canGoBack = HebrewDateUtils.isAfterCurrentMonth(displayedMonth, today);
            prevMonthButton.setVisibility(canGoBack ? View.VISIBLE : View.INVISIBLE);
            prevYearButton.setVisibility(canGoBack ? View.VISIBLE : View.INVISIBLE);
        } else {
            // תמיד הצג לחצנים אם תאריכי העבר אינם מושבתים
            prevMonthButton.setVisibility(View.VISIBLE);
            prevYearButton.setVisibility(View.VISIBLE);
        }
    }
    private void showYearSelectionDialog() {
        int currentYear = displayedMonth.getJewishYear();
        int startYear = disablePastDates ? today.getJewishYear() : currentYear - 50;
        int endYear = startYear + 100; // Show a 100-year range
        ArrayList<String> yearList = new ArrayList<>();
        for (int i = startYear; i <= endYear; i++) {
            yearList.add("ה'" + HebrewDateFormatter.toGematria(i % 1000));
        }
        new AlertDialog.Builder(requireContext())
                .setTitle("בחר שנה")
                .setItems(yearList.toArray(new String[0]), (d, which) -> {
                    int selectedYear = startYear + which;
                   // אם תעבור לשנה הנוכחית מהעתיד, אל תקפוץ לחודש האחרון
                    if (disablePastDates && selectedYear == today.getJewishYear() && displayedMonth.getJewishMonth() < today.getJewishMonth()) {
                        displayedMonth.setJewishMonth(today.getJewishMonth());
                    }
                    displayedMonth.setJewishYear(selectedYear);
                    updateCalendar();
                })
                .show();
    }
    /**
     * מציג דיאלוג לבחירה מהירה של חודש מתוך השנה המוצגת.
     * הפונקציה מסננת באופן דינמי חודשים מהעבר אם האפשרות {@code disablePastDates} מופעלת
     * והמשתמש צופה בשנה הנוכחית.
     */
    private void showMonthSelectionDialog() {
        int currentYear = displayedMonth.getJewishYear();
        // --- שלב 1: הכנת רשימת החודשים לתצוגה ---
        List<Integer> allMonthsInYear = HebrewDateUtils.getMonthListForYear(currentYear);
        ArrayList<String> monthNamesToDisplay = new ArrayList<>();

        com.kosherjava.zmanim.hebrewcalendar.HebrewDateFormatter hdf = new com.kosherjava.zmanim.hebrewcalendar.HebrewDateFormatter();
        hdf.setHebrewFormat(true);

        if (disablePastDates && currentYear == today.getJewishYear()) {
            // אם אסור להציג עבר ואנחנו בשנה הנוכחית:
            // התחל מהחודש הנוכחי ורוץ עד סוף השנה.
            int currentMonthIndex = allMonthsInYear.indexOf(today.getJewishMonth());
            if (currentMonthIndex != -1) {
                for (int i = currentMonthIndex; i < allMonthsInYear.size(); i++) {
                    int monthConst = allMonthsInYear.get(i);
                    monthNamesToDisplay.add(hdf.formatMonth(new JewishCalendar(currentYear, monthConst, 1)));
                }
            }
        } else {
            // אם מותר להציג עבר, או שאנחנו לא בשנה הנוכחית:
            // הצג את כל חודשי השנה ללא סינון.
            for (int monthConst : allMonthsInYear) {
                monthNamesToDisplay.add(hdf.formatMonth(new JewishCalendar(currentYear, monthConst, 1)));
            }
        }

        // --- שלב 2: הצגת הדיאלוג ובחירה ---
        new AlertDialog.Builder(requireContext())
                .setTitle("בחר חודש")
                .setItems(monthNamesToDisplay.toArray(new String[0]), (d, which) -> {
                    // 'which' הוא המיקום ברשימה (המסוננת או המלאה) שהצגנו.
                    // אנחנו צריכים למצוא את מספר החודש האמיתי שתואם לבחירה הזו.
                    String selectedMonthName = monthNamesToDisplay.get(which);

                    for (int monthConst : allMonthsInYear) {
                        String name = hdf.formatMonth(new JewishCalendar(currentYear, monthConst, 1));
                        if (name.equals(selectedMonthName)) {
                            displayedMonth.setJewishMonth(monthConst);
                            updateCalendar();
                            break; // מצאנו, אין צורך להמשיך
                        }
                    }
                })
                .show();
    }
  /**
     * מציג דיאלוג המאפשר למשתמש לקפוץ לחודש ושנה ספציפיים באמצעות חיפוש טקסט.
     * <p>
     * ההצעות מסוננות כדי להציג רק תאריכים עתידיים אם האפשרות {@code disablePastDates} מופעלת.
     */
    private void changeMonth(int monthDifference) {
        int currentYear = displayedMonth.getJewishYear();
        int currentMonth = displayedMonth.getJewishMonth();
        List<Integer> monthList = HebrewDateUtils.getMonthListForYear(currentYear);
        int currentIndex = monthList.indexOf(currentMonth);
        int newIndex = currentIndex + monthDifference;
        int newYear = currentYear;
        int newMonth;
        if (newIndex < 0) {
            newYear--;
            List<Integer> prevYearMonthList = HebrewDateUtils.getMonthListForYear(newYear);
            newMonth = prevYearMonthList.get(prevYearMonthList.size() - 1);
        } else if (newIndex >= monthList.size()) {
            newYear++;
            newMonth = JewishCalendar.TISHREI;
        } else {
            newMonth = monthList.get(newIndex);
        }
        displayedMonth.setJewishDate(newYear, newMonth, 1);
        updateCalendar();
    }
    private void changeYear(int yearDifference) {
        int newYear = displayedMonth.getJewishYear() + yearDifference;
        int currentMonth = displayedMonth.getJewishMonth();
        if (currentMonth == JewishCalendar.ADAR_II) {
            if (!new JewishCalendar(newYear, 1, 1).isJewishLeapYear()) {
                currentMonth = JewishCalendar.ADAR;
            }
        }
        displayedMonth.setJewishDate(newYear, currentMonth, 1);
        updateCalendar();
    }
    @Override
    public void onItemClick(int position) {
        int day = position - startDayOffset + 1;
        if (day < 1) return;
        selectedDate.setJewishDate(
                displayedMonth.getJewishYear(),
                displayedMonth.getJewishMonth(),
                day
        );
        adapter.setSelectedPosition(position);
    }
}
