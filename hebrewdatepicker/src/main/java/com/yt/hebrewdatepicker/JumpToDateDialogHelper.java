package com.yt.hebrewdatepicker;

import android.content.Context;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Filter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;

import com.kosherjava.zmanim.hebrewcalendar.JewishCalendar;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class JumpToDateDialogHelper {

    private static ArrayList<String> sAllSuggestions;
    private static Map<String, JewishCalendar> sMonthMap;

    public interface OnJumpDateSelectedListener {
        void onDateSelected(JewishCalendar jumpToDate);
    }

    public static void showJumpToDateDialog(Context context, LayoutInflater inflater,
                                            boolean disablePastDates, JewishCalendar today,
                                            OnJumpDateSelectedListener listener) {
        ensureSuggestionsAreReady();
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        View dialogView = inflater.inflate(R.layout.dialog_jump_to_date, null);
        CustomAutoCompleteTextView autoCompleteTextView = dialogView.findViewById(R.id.actv_month_year);
        TextView tvInstructions = dialogView.findViewById(R.id.tv_instructions);
        TextView tvError = dialogView.findViewById(R.id.tv_error_message);

        ArrayList<String> displaySuggestions = new ArrayList<>();
        if (disablePastDates) {
            for (String suggestion : sAllSuggestions) {
                JewishCalendar cal = sMonthMap.get(suggestion);
                if (cal != null && !HebrewDateUtils.isBeforeCurrentMonth(cal, today)) {
                    displaySuggestions.add(suggestion);
                }
            }
        } else {
            displaySuggestions.addAll(sAllSuggestions);
        }

        ArrayAdapter<String> adapter = createSuggestionsAdapter(context, displaySuggestions);
        autoCompleteTextView.setAdapter(adapter);
        autoCompleteTextView.setThreshold(1);

        autoCompleteTextView.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                tvError.setVisibility(View.GONE);
                tvInstructions.setText("הקלד חודש ושנה (למשל: אלול תשפה)");
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        builder.setView(dialogView)
                .setTitle("קפיצה לחודש ושנה")
                .setPositiveButton("אישור", null)
                .setNegativeButton("ביטול", null);

        AlertDialog dialog = builder.create();

        dialog.setOnShowListener(dialogInterface -> {
            Button positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            Button negativeButton = dialog.getButton(AlertDialog.BUTTON_NEGATIVE);

            negativeButton.setOnClickListener(v -> dialog.dismiss());

            positiveButton.setOnClickListener(v -> {
                String input = autoCompleteTextView.getText().toString().trim();
                if (input.isEmpty()) {
                    tvError.setText("השדה לא יכול להיות ריק");
                    tvError.setVisibility(View.VISIBLE);
                    tvInstructions.setVisibility(View.GONE);
                    return;
                }

                String normalizedInput = HebrewDateUtils.normalizeHebrew(input);
                JewishCalendar jumpToDate = null;

                for (String key : sMonthMap.keySet()) {
                    if (HebrewDateUtils.normalizeHebrew(key).contains(normalizedInput)) {
                        jumpToDate = sMonthMap.get(key);
                        break;
                    }
                }

                if (jumpToDate != null) {
                    String[] inputParts = input.trim().split("\\s+");
                    if (inputParts.length == 1 && sMonthMap.get(input) == null) {
                        int targetYear = jumpToDate.getJewishYear();

                        List<String> monthsOfYear = new ArrayList<>();
                        Map<String, JewishCalendar> tempMap = new HashMap<>();
                        List<Integer> allMonthConstantsInYear = HebrewDateUtils.getMonthListForYear(targetYear);

                        for (int monthConst : allMonthConstantsInYear) {
                            if (disablePastDates && targetYear == today.getJewishYear() && monthConst < today.getJewishMonth()) {
                                continue;
                            }
                            JewishCalendar tempCal = new JewishCalendar(targetYear, monthConst, 1);
                            String monthName = HebrewDateFormatter.formatMonth(tempCal);
                            String yearText = HebrewDateFormatter.toGematria(targetYear % 1000);
                            String fullKey = monthName + " " + yearText;

                            monthsOfYear.add(fullKey);
                            tempMap.put(fullKey, tempCal);
                        }

                        Map<String, Integer> monthOrderMap = new HashMap<>();
                        monthOrderMap.put("תשרי", 1);
                        monthOrderMap.put("מר חשוון", 2);
                        monthOrderMap.put("חשוון", 2);
                        monthOrderMap.put("כסלו", 3);
                        monthOrderMap.put("טבת", 4);
                        monthOrderMap.put("שבט", 5);
                        monthOrderMap.put("אדר", 6);
                        monthOrderMap.put("אדר א׳", 6);
                        monthOrderMap.put("אדר ב׳", 7);
                        monthOrderMap.put("ניסן", 8);
                        monthOrderMap.put("אייר", 9);
                        monthOrderMap.put("סיון", 10);
                        monthOrderMap.put("תמוז", 11);
                        monthOrderMap.put("אב", 12);
                        monthOrderMap.put("אלול", 13);

                        Collections.sort(monthsOfYear, (a, b) -> {
                            Integer orderA = getMonthOrder(a, monthOrderMap);
                            Integer orderB = getMonthOrder(b, monthOrderMap);
                            if (orderA == null || orderB == null) return 0;
                            return orderA.compareTo(orderB);
                        });

                        AlertDialog.Builder monthBuilder = new AlertDialog.Builder(context);
                        monthBuilder.setTitle("בחר חודש לשנה " + input)
                                .setItems(monthsOfYear.toArray(new String[0]), (dialog1, whichMonth) -> {
                                    JewishCalendar selectedMonth = tempMap.get(monthsOfYear.get(whichMonth));
                                    if (selectedMonth != null) {
                                        listener.onDateSelected(selectedMonth);
                                    }
                                })
                                .show();
                        dialog.dismiss();
                        return;
                    }

                    listener.onDateSelected(jumpToDate);
                    dialog.dismiss();
                } else {
                    tvError.setText("אנא הזן תאריך חוקי מהרשימה או שנה בגימטריה");
                    tvError.setVisibility(View.VISIBLE);
                    tvInstructions.setText("הקלד את החודש והשנה (למשל: תשרי תשפ''ד). ניתן גם להזין רק את השנה, והמערכת תציע את כל החודשים שלה.");
                    tvInstructions.setVisibility(View.VISIBLE);
                }
            });
        });

        Window window = dialog.getWindow();
        if (window != null) {
            window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }

        dialog.show();

        autoCompleteTextView.requestFocus();
        InputMethodManager imm = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.toggleSoftInput(InputMethodManager.SHOW_FORCED, 0);
        }
    }

    private static Integer getMonthOrder(String monthString, Map<String, Integer> orderMap) {
        for (String monthKey : orderMap.keySet()) {
            if (monthString.startsWith(monthKey)) {
                return orderMap.get(monthKey);
            }
        }
        return null;
    }

    private static void ensureSuggestionsAreReady() {
        if (sAllSuggestions != null && sMonthMap != null) return;
        sAllSuggestions = new ArrayList<>();
        sMonthMap = new HashMap<>();
        JewishCalendar cal = new JewishCalendar();
        cal.setJewishDayOfMonth(1);
        cal.setJewishYear(cal.getJewishYear() - 25);
        int monthsToShow = 51 * 13;
        for (int i = 0; i < monthsToShow; i++) {
            String yearText = HebrewDateFormatter.toGematria(cal.getJewishYear() % 1000);
            String suggestionText = HebrewDateFormatter.formatMonth(cal) + " " + yearText;
            if (!sMonthMap.containsKey(suggestionText)) {
                sAllSuggestions.add(suggestionText);
                sMonthMap.put(suggestionText, (JewishCalendar) cal.clone());
            }
            int currentYear = cal.getJewishYear();
            int currentMonth = cal.getJewishMonth();
            List<Integer> monthList = HebrewDateUtils.getMonthListForYear(currentYear);
            int currentIndex = monthList.indexOf(currentMonth);
            if (currentIndex == -1) break;
            int newIndex = currentIndex + 1;
            int newYear = currentYear;
            int newMonth;
            if (newIndex >= monthList.size()) {
                newYear++;
                newMonth = JewishCalendar.TISHREI;
            } else {
                newMonth = monthList.get(newIndex);
            }
            cal.setJewishDate(newYear, newMonth, 1);
        }
    }

    private static ArrayAdapter<String> createSuggestionsAdapter(Context context, List<String> suggestions) {
        return new ArrayAdapter<String>(context, android.R.layout.simple_dropdown_item_1line, new ArrayList<>(suggestions)) {
            private final List<String> allItems = new ArrayList<>(suggestions);
            @NonNull
            @Override
            public Filter getFilter() {
                return new Filter() {
                    @Override
                    protected FilterResults performFiltering(CharSequence constraint) {
                        FilterResults results = new FilterResults();
                        List<String> filteredList = new ArrayList<>();
                        if (constraint == null || constraint.length() == 0) {
                            filteredList.addAll(allItems);
                        } else {
                            String filterPattern = HebrewDateUtils.normalizeHebrew(constraint);
                            for (String item : allItems) {
                                if (HebrewDateUtils.normalizeHebrew(item).contains(filterPattern)) {
                                    filteredList.add(item);
                                }
                            }
                        }
                        results.values = filteredList;
                        results.count = filteredList.size();
                        return results;
                    }

                    @Override
                    protected void publishResults(CharSequence constraint, @NonNull FilterResults results) {
                        clear();
                        if (results.values != null) {
                            //noinspection unchecked
                            addAll((List<String>) results.values);
                        }
                        notifyDataSetChanged();
                    }
                };
            }
        };
    }
}
