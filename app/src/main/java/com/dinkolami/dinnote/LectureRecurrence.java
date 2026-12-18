package com.dinkolami.dinnote;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

/** Generates local weekly or monthly lecture dates for a calendar year. */
final class LectureRecurrence {
    private LectureRecurrence() {}

    static List<Long> weeklyDates(int year, int weekday, TimeZone zone) {
        if (year < 1900 || year > 2100 || weekday < Calendar.SUNDAY || weekday > Calendar.SATURDAY) {
            throw new IllegalArgumentException("Invalid recurrence");
        }
        List<Long> dates = new ArrayList<>();
        Calendar day = new GregorianCalendar(zone, Locale.ROOT);
        day.clear();
        day.set(year, Calendar.JANUARY, 1, 12, 0, 0);
        day.add(Calendar.DAY_OF_MONTH, (weekday - day.get(Calendar.DAY_OF_WEEK) + 7) % 7);
        while (day.get(Calendar.YEAR) == year) {
            dates.add(day.getTimeInMillis());
            day.add(Calendar.DAY_OF_MONTH, 7);
        }
        return dates;
    }

    static List<Long> monthlyDates(int year, int weekday, int ordinal, TimeZone zone) {
        if (year < 1900 || year > 2100 || weekday < Calendar.SUNDAY || weekday > Calendar.SATURDAY
                || (ordinal != -1 && (ordinal < 1 || ordinal > 5))) {
            throw new IllegalArgumentException("Invalid recurrence");
        }
        List<Long> dates = new ArrayList<>();
        for (int month = Calendar.JANUARY; month <= Calendar.DECEMBER; month++) {
            Calendar day = new GregorianCalendar(zone, Locale.ROOT);
            day.clear();
            day.set(year, month, 1, 12, 0, 0);
            int last = day.getActualMaximum(Calendar.DAY_OF_MONTH);
            int date = 1 + (weekday - day.get(Calendar.DAY_OF_WEEK) + 7) % 7;
            if (ordinal == -1) {
                while (date + 7 <= last) date += 7;
            } else {
                date += 7 * (ordinal - 1);
            }
            if (date > last) continue;
            day.set(Calendar.DAY_OF_MONTH, date);
            dates.add(day.getTimeInMillis());
        }
        return dates;
    }
}
