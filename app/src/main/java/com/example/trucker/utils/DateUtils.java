package com.example.trucker.utils;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
public class DateUtils {
    public static final String FORMAT_DATE = "dd-MM-yyyy";
    public static final String FORMAT_DATE_TIME = "dd-MM-yyyy HH:mm";
    public static final String FORMAT_TIME = "hh:mm a";
    public static final String FORMAT_FULL = "dd MMM yyyy, hh:mm a";
    public static final String FORMAT_BILTY = "dd/MM/yyyy";
    public static final String FORMAT_DISPLAY = "dd MMM yyyy";
    public static String getCurrentDate() {
        return new SimpleDateFormat(FORMAT_DATE, Locale.getDefault()).format(new Date());
    }
    public static String getCurrentDateTime() {
        return new SimpleDateFormat(FORMAT_DATE_TIME, Locale.getDefault()).format(new Date());
    }
    public static String getBiltyDate() {
        return new SimpleDateFormat(FORMAT_BILTY, Locale.getDefault()).format(new Date());
    }
    public static String formatTimestamp(long timestamp, String format) {
        if (timestamp == 0) return "";
        return new SimpleDateFormat(format, Locale.getDefault()).format(new Date(timestamp));
    }
    public static String formatTimestamp(long timestamp) {
        return formatTimestamp(timestamp, FORMAT_FULL);
    }
    public static String getTimeAgo(long timestamp) {
        long now = System.currentTimeMillis();
        long diff = now - timestamp;
        if (diff < TimeUnit.MINUTES.toMillis(1)) {
            return "Just now";
        } else if (diff < TimeUnit.HOURS.toMillis(1)) {
            long mins = TimeUnit.MILLISECONDS.toMinutes(diff);
            return mins + " min ago";
        } else if (diff < TimeUnit.DAYS.toMillis(1)) {
            long hours = TimeUnit.MILLISECONDS.toHours(diff);
            return hours + " hours ago";
        } else if (diff < TimeUnit.DAYS.toMillis(7)) {
            long days = TimeUnit.MILLISECONDS.toDays(diff);
            return days + " days ago";
        } else {
            return formatTimestamp(timestamp, FORMAT_DISPLAY);
        }
    }
    public static long parseDate(String dateStr, String format) {
        try {
            Date date = new SimpleDateFormat(format, Locale.getDefault()).parse(dateStr);
            return date != null ? date.getTime() : 0;
        } catch (ParseException e) {
            return 0;
        }
    }
    public static boolean isToday(long timestamp) {
        Calendar today = Calendar.getInstance();
        Calendar date = Calendar.getInstance();
        date.setTimeInMillis(timestamp);
        return today.get(Calendar.YEAR) == date.get(Calendar.YEAR) &&
                today.get(Calendar.DAY_OF_YEAR) == date.get(Calendar.DAY_OF_YEAR);
    }
}
