package com.deadline.app.domain;

import static org.junit.Assert.*;
import org.junit.Test;

public class LanguagesTest {
    @Test public void known_codes() { assertEquals("ar", Languages.normalize("ar")); assertEquals("fr", Languages.normalize("fr")); }
    @Test public void regional_arabic() { assertEquals("ar", Languages.normalize("ar-TN")); assertEquals("ar", Languages.normalize(" AR ")); }
    @Test public void unknown_or_empty_falls_back_to_french() {
        assertEquals("fr", Languages.normalize(null)); assertEquals("fr", Languages.normalize(""));
        assertEquals("fr", Languages.normalize("en")); assertEquals("fr", Languages.normalize("xx"));
    }
    @Test public void rtl_only_for_arabic() { assertTrue(Languages.isRtl("ar")); assertFalse(Languages.isRtl("fr")); }
}
