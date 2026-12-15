package util;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Utility methods shared by the application.
 */
public class utils {
    /**
     * Formats a date and time for display in the application.
     *
     * @param dateTime the date and time to format
     * @return the formatted date and time
     */
    public static String getNiceDateTime(LocalDateTime dateTime){
        String hour = Integer.toString(dateTime.getHour());
        if(dateTime.getHour() < 10){
            hour = "0" + hour;
        }
        String minute = Integer.toString(dateTime.getMinute());
        if(dateTime.getMinute() < 10){
            minute = "0" + minute;
        }
        String second = Integer.toString(dateTime.getSecond());
        if(dateTime.getSecond() < 10){
            second = "0" + second;
        }
        return dateTime.getDayOfMonth() + " " + dateTime.getMonth() + " " + dateTime.getYear() + ", at " + hour + ":" + minute + ":" + second;
    }
}
