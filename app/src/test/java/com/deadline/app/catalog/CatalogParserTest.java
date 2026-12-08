package com.deadline.app.catalog;

import static org.junit.Assert.*;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import org.junit.Test;

public class CatalogParserTest {

    private static final String VALID = "{\"types\":[{\"code\":\"cin\",\"nameFr\":\"CIN\",\"nameAr\":\"بطاقة\","
            + "\"category\":\"Identité\",\"defaultReminderDays\":30,\"startLeadDays\":30,\"validityYears\":null,"
            + "\"guide\":{\"requiredDocs\":[\"a\",\"b\"],\"steps\":[\"s1\"],\"where\":\"Poste\",\"officialUrl\":\"http://x\","
            + "\"verifiedAt\":\"2026-12-08\"}}]}";

    @Test public void valid_json_is_read() throws Exception {
        CatalogParser.Parsed p = CatalogParser.parse(VALID);
        assertEquals(1, p.types.size());
        assertEquals(0, p.skipped);
        DocumentType t = p.types.get(0);
        assertEquals("cin", t.code);
        assertEquals(30, t.defaultReminderDays);
        assertEquals(Integer.valueOf(30), t.startLeadDays);
        assertEquals(2, t.guide.requiredDocs.size());
        assertEquals("2026-12-08", t.guide.verifiedAt);
        assertNull(t.guide.costNote);
    }

    @Test public void null_validityYears_is_null() throws Exception {
        assertNull(CatalogParser.parse(VALID).types.get(0).validityYears);
    }

    @Test public void missing_optional_fields_use_defaults() throws Exception {
        String j = "{\"types\":[{\"code\":\"x\",\"nameFr\":\"X\",\"category\":\"Autre\"}]}";
        DocumentType t = CatalogParser.parse(j).types.get(0);
        assertEquals(CatalogParser.FALLBACK_REMINDER_DAYS, t.defaultReminderDays);
        assertNull(t.startLeadDays);
        assertNull(t.guide);
        assertEquals("X", t.nameFor("ar"));    // pas de nom arabe : repli sur le français
    }

    @Test public void entry_missing_required_field_is_skipped_others_kept() throws Exception {
        String j = "{\"types\":[{\"code\":\"a\",\"category\":\"Autre\"},{\"code\":\"b\",\"nameFr\":\"B\",\"category\":\"Autre\"}]}";
        CatalogParser.Parsed p = CatalogParser.parse(j);
        assertEquals(1, p.types.size());
        assertEquals(1, p.skipped);
        assertEquals("b", p.types.get(0).code);
    }

    @Test public void duplicate_code_is_skipped() throws Exception {
        String e = "{\"code\":\"a\",\"nameFr\":\"A\",\"category\":\"Autre\"}";
        assertEquals(1, CatalogParser.parse("{\"types\":[" + e + "," + e + "]}").types.size());
    }

    @Test(expected = CatalogFormatException.class) public void invalid_json_fails() throws Exception {
        CatalogParser.parse("{\"types\":[{");
    }

    @Test(expected = CatalogFormatException.class) public void missing_types_list_fails() throws Exception {
        CatalogParser.parse("{\"version\":1}");
    }

    @Test(expected = CatalogFormatException.class) public void empty_text_fails() throws Exception {
        CatalogParser.parse("");
    }

    @Test public void non_integer_numbers_are_ignored() throws Exception {
        String j = "{\"types\":[{\"code\":\"a\",\"nameFr\":\"A\",\"category\":\"Autre\",\"startLeadDays\":2.5}]}";
        assertNull(CatalogParser.parse(j).types.get(0).startLeadDays);
    }

    @Test public void arabic_name_is_used_in_arabic() throws Exception {
        DocumentType t = CatalogParser.parse(VALID).types.get(0);
        assertEquals("بطاقة", t.nameFor("ar"));
        assertEquals("CIN", t.nameFor("fr"));
    }

    @Test public void shipped_catalogue_is_valid_and_has_the_ten_us04_types() throws Exception {
        File f = new File("app/src/main/assets/catalog/documents_tn.json");
        if (!f.exists()) f = new File("src/main/assets/catalog/documents_tn.json");
        String json = new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8);
        CatalogParser.Parsed p = CatalogParser.parse(json);
        assertEquals(10, p.types.size());
        assertEquals(0, p.skipped);
        for (DocumentType t : p.types) {
            assertNotNull(t.startLeadDays);
            assertTrue(t.defaultReminderDays > 0);
        }
    }
}
