package com.osave.storeops.util;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class DateUtil {
    private DateUtil() {}

    /** Current time as an ISO-8601 UTC string, matching what Supabase returns for created_at. */
    public static String nowIso() {
        SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US);
        f.setTimeZone(TimeZone.getTimeZone("UTC"));
        return f.format(new Date());
    }

    /**
     * Turns a Supabase/ISO timestamp (e.g. 2026-12-05T03:20:00.123+00:00) into
     * "5 Dec 2026, 10:20" in the phone's local time zone. Falls back to the
     * raw date part if it cannot be parsed, and to "" when there is no value.
     */
    public static String formatOrderDate(String iso) {
        if (iso == null || iso.isEmpty()) return "";
        try {
            String s = iso.trim().replace(' ', 'T')
                    .replaceAll("\\.\\d+", "")
                    .replaceAll("Z$", "+00:00");
            // "+00" style offsets from Postgres need minutes for the XXX pattern
            if (s.matches(".*[+-]\\d{2}$")) s = s + ":00";
            SimpleDateFormat in = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.US);
            Date d = in.parse(s);
            if (d == null) return iso;
            return new SimpleDateFormat("d MMM yyyy, HH:mm", Locale.getDefault()).format(d);
        } catch (Exception e) {
            return iso.length() >= 10 ? iso.substring(0, 10) : iso;
        }
    }
}
