package com.deadline.app.data.local;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

import java.time.LocalDate;

public class ConvertersTest {

    @Test
    public void formatIsIso() {
        assertEquals("2027-03-15", Converters.fromLocalDate(LocalDate.of(2027, 3, 15)));
        assertEquals(LocalDate.of(2027, 3, 15), Converters.toLocalDate("2027-03-15"));
    }

    @Test
    public void leapDayRoundTrip() {
        LocalDate leap = LocalDate.of(2028, 2, 29);
        assertEquals(leap, Converters.toLocalDate(Converters.fromLocalDate(leap)));
    }

    @Test
    public void nullStaysNull() {
        assertNull(Converters.fromLocalDate(null));
        assertNull(Converters.toLocalDate(null));
    }
}