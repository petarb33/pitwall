package com.example.f1app.data;

import android.Manifest;
import android.app.Activity;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.provider.CalendarContract;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.f1app.model.Race;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class CalendarHelper {
    public static final int CALENDAR_PERMISSION_REQUEST = 100;
    public static void addRaceToCalendar(Activity activity, Race race) {
        if (ContextCompat.checkSelfPermission(activity,
                Manifest.permission.WRITE_CALENDAR)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(activity,
                    new String[]{
                            Manifest.permission.READ_CALENDAR,
                            Manifest.permission.WRITE_CALENDAR
                    },
                    CALENDAR_PERMISSION_REQUEST);
            return;
        }

        insertRaceEvent(activity, race);
    }

    private static void insertRaceEvent(Activity activity, Race race) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            Date date = sdf.parse(race.getDate());
            if (date == null) return;

            long startMillis = date.getTime();
            long endMillis = startMillis + (2 * 60 * 60 * 1000);

            Intent intent = new Intent(Intent.ACTION_INSERT);
            intent.setData(CalendarContract.Events.CONTENT_URI);
            intent.putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, startMillis);
            intent.putExtra(CalendarContract.EXTRA_EVENT_END_TIME, endMillis);
            intent.putExtra(CalendarContract.Events.TITLE, "🏎️ " + race.getRaceName());
            intent.putExtra(CalendarContract.Events.DESCRIPTION,
                    "Formula 1 - " + race.getCircuit() + ", " + race.getCountry());
            intent.putExtra(CalendarContract.Events.EVENT_LOCATION,
                    race.getCircuit() + ", " + race.getCountry());

            activity.startActivity(intent);

        } catch (Exception e) {
            Toast.makeText(activity,
                    "Greška: " + e.getMessage(),
                    Toast.LENGTH_SHORT).show();
        }
    }
}
