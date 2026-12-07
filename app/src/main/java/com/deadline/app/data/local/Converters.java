package com.deadline.app.data.local;

import androidx.room.TypeConverter;

import java.time.LocalDate;

/** LocalDate <-> "AAAA-MM-JJ". Jamais de millisecondes ni de fuseau (RM-05). */
public class Converters {
    @TypeConverter
    public static String fromLocalDate(LocalDate date) {
        return date == null ? null : date.toString();
    }

    @TypeConverter
    public static LocalDate toLocalDate(String text) {
        return text == null ? null : LocalDate.parse(text);
    }
}