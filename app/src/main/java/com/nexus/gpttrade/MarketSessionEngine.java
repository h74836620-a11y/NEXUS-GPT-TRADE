package com.nexus.gpttrade;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.TimeZone;

public final class MarketSessionEngine {

    private MarketSessionEngine() {}

    private static String session(
        String name,
        String zoneId,
        int openHour,
        int closeHour
    ) {
        TimeZone zone = TimeZone.getTimeZone(zoneId);
        Calendar now = Calendar.getInstance(zone);

        int day = now.get(Calendar.DAY_OF_WEEK);
        int hour = now.get(Calendar.HOUR_OF_DAY);

        boolean weekend =
            day == Calendar.SATURDAY ||
            day == Calendar.SUNDAY;

        boolean open = !weekend &&
            hour >= openHour && hour < closeHour;

        SimpleDateFormat format =
            new SimpleDateFormat("HH:mm", Locale.US);
        format.setTimeZone(zone);

        String currentTime = format.format(now.getTime());

        return name + " | " +
            (open ? "OPEN" : "CLOSED / OUTSIDE HOURS") +
            " | " + currentTime +
            " local time | " +
            String.format(Locale.US, "%02d:00-%02d:00",
                openHour, closeHour);
    }

    public static String getReport() {
        StringBuilder report = new StringBuilder();

        report.append("GLOBAL MARKET SESSIONS\n\n");

        report.append(session(
            "SYDNEY", "Australia/Sydney", 8, 17
        )).append("\n\n");

        report.append(session(
            "TOKYO", "Asia/Tokyo", 9, 18
        )).append("\n\n");

        report.append(session(
            "LONDON", "Europe/London", 8, 17
        )).append("\n\n");

        report.append(session(
            "NEW YORK", "America/New_York", 8, 17
        )).append("\n\n");

        report.append(
            "Times use each city's local timezone, including DST. "
        );
        report.append(
            "These are indicative session windows, not exchange status."
        );

        return report.toString();
    }
}
