package com.dinkolami.dinnote;

import org.junit.Test;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import static org.junit.Assert.*;

public class LectureRecurrenceTest {
    private static final TimeZone ZONE = TimeZone.getTimeZone("Asia/Kuala_Lumpur");
    private String date(long time) {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT);
        format.setTimeZone(ZONE);
        return format.format(new java.util.Date(time));
    }

    @Test public void firstSunday2027() {
        List<Long> dates = LectureRecurrence.monthlyDates(2027, Calendar.SUNDAY, 1, ZONE);
        assertEquals(12, dates.size());
        assertEquals("2027-01-03", date(dates.get(0)));
        assertEquals("2027-02-07", date(dates.get(1)));
        assertEquals("2027-12-05", date(dates.get(11)));
    }

    @Test public void fifthSundaySkipsMonthsWithoutOne() {
        List<Long> dates = LectureRecurrence.monthlyDates(2027, Calendar.SUNDAY, 5, ZONE);
        assertEquals(4, dates.size());
        assertEquals("2027-01-31", date(dates.get(0)));
        assertEquals("2027-10-31", date(dates.get(3)));
    }

    @Test public void lastThursdayHandlesLeapFebruary() {
        List<Long> dates = LectureRecurrence.monthlyDates(2024, Calendar.THURSDAY, -1, ZONE);
        assertEquals(12, dates.size());
        assertEquals("2024-02-29", date(dates.get(1)));
    }
}
