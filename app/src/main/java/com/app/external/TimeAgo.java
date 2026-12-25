package com.app.external;

import android.content.Context;

import java.util.Calendar;
import java.util.Date;

/**
 * Created by hitasoft on 9/1/17.
 */

public class TimeAgo {
    protected Context context;

    public TimeAgo(Context context) {
        this.context = context;
    }

    public String timeAgo(Date date) {
        return timeAgo(date.getTime());
    }

    public String timeAgo(long millis) {
        if (millis <= 0) {
            return "";
        }
        long diff = System.currentTimeMillis() - millis;
        // Server/device clock skew can put "now" slightly (or hours) in the future.
        // Never show absolute date for future timestamps — treat as just posted.
        if (diff < 0) {
            return "1s";
        }
        long seconds = diff / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;
        long days = hours / 24;

        // Always Latin digits + English units (1h, 3d) — not Arabic ث/د/س/ي
        if (seconds < 60) {
            return Math.max(1, seconds) + "s";
        }
        if (minutes < 60) {
            return minutes + "m";
        }
        if (hours < 24) {
            return hours + "h";
        }
        if (days < 7) {
            return days + "d";
        }
        if (days < 28) {
            return (days / 7) + "w";
        }
        return formatPostedDate(millis);
    }

    private String formatPostedDate(long millis) {
        Calendar posted = Calendar.getInstance();
        posted.setTimeInMillis(millis);
        int day = posted.get(Calendar.DAY_OF_MONTH);
        int month = posted.get(Calendar.MONTH) + 1;
        int year = posted.get(Calendar.YEAR);
        int thisYear = Calendar.getInstance().get(Calendar.YEAR);
        if (year == thisYear) {
            return day + "-" + month;
        }
        return day + "-" + month + "-" + year;
    }
}
